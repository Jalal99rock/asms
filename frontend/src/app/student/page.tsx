'use client';

import { useEffect, useState, useCallback } from 'react';
import RequireRole from '@/components/RequireRole';
import AppShell from '@/components/AppShell';
import { AssignmentStatusBadge, SubmissionStatusBadge } from '@/components/StatusBadge';
import { api, getErrorMessage } from '@/lib/api';
import { AssignmentResponse, SubmissionResponse } from '@/types';
import { format, isPast } from 'date-fns';

// ---------- Helper to extract array from API response ----------
function extractData<T>(response: any): T[] {
  if (Array.isArray(response.data)) {
    return response.data;
  }
  if (response.data && Array.isArray(response.data.data)) {
    return response.data.data;
  }
  if (Array.isArray(response)) {
    return response;
  }
  return [];
}

function StudentDashboard() {
  const [assignments, setAssignments] = useState<AssignmentResponse[]>([]);
  const [submissions, setSubmissions] = useState<Record<number, SubmissionResponse>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [activeId, setActiveId] = useState<number | null>(null);
  const [answer, setAnswer] = useState('');
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [assignmentsRes, submissionsRes] = await Promise.all([
        api.get<AssignmentResponse[]>('/assignments'),
        api.get<SubmissionResponse[]>('/submissions/mine'),
      ]);
      const assignmentsData = extractData<AssignmentResponse>(assignmentsRes);
      const submissionsData = extractData<SubmissionResponse>(submissionsRes);
      setAssignments(assignmentsData);

      const map: Record<number, SubmissionResponse> = {};
      submissionsData.forEach((s) => (map[s.assignmentId] = s));
      setSubmissions(map);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  function openAssignment(a: AssignmentResponse) {
    setActiveId(a.id);
    setFormError(null);
    setAnswer(submissions[a.id]?.content ?? '');
  }

  async function handleSubmit(assignment: AssignmentResponse) {
    setSaving(true);
    setFormError(null);
    try {
      const existing = submissions[assignment.id];
      if (existing) {
        const res = await api.put<SubmissionResponse>(`/submissions/${existing.id}/answer`, { content: answer });
        // extract data (though it's a single object, but we'll get it directly)
        const updated = res.data;
        setSubmissions((prev) => ({ ...prev, [assignment.id]: updated }));
      } else {
        const res = await api.post<SubmissionResponse>('/submissions', {
          assignmentId: assignment.id,
          content: answer,
        });
        const created = res.data;
        setSubmissions((prev) => ({ ...prev, [assignment.id]: created }));
      }
      setActiveId(null);
    } catch (err) {
      setFormError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <AppShell title="My Assignments" subtitle="Assignments published for your class">
      {loading && <p className="text-sm text-ink-500">Loading assignments…</p>}
      {error && <p className="text-sm text-danger">{error}</p>}

      {!loading && assignments.length === 0 && (
        <div className="card p-8 text-center text-sm text-ink-500">
          No assignments have been published for your class yet.
        </div>
      )}

      <div className="space-y-4">
        {assignments.map((a) => {
          const submission = submissions[a.id];
          const deadlinePassed = isPast(new Date(a.deadline));
          const graded = submission?.status === 'GRADED';
          const canEdit = !deadlinePassed && !graded;

          return (
            <div key={a.id} className="card p-5">
              <div className="flex items-start justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2">
                    <h3 className="font-display text-lg font-semibold text-ink-900">{a.title}</h3>
                    {submission ? (
                      <SubmissionStatusBadge status={submission.status} />
                    ) : (
                      <span className="badge border-ink-300 bg-ink-50 text-ink-500">NOT SUBMITTED</span>
                    )}
                  </div>
                  <p className="mt-1 text-sm text-ink-500">
                    {a.subjectName} · Max marks {a.maxMarks} · Deadline{' '}
                    {format(new Date(a.deadline), 'dd MMM yyyy, h:mm a')}
                    {deadlinePassed && !submission && <span className="text-danger"> (deadline passed)</span>}
                  </p>
                </div>
                <button className="btn-secondary shrink-0" onClick={() => openAssignment(a)}>
                  {submission ? 'View' : 'Submit'}
                </button>
              </div>

              {a.description && <p className="mt-3 text-sm text-ink-700">{a.description}</p>}

              {submission?.status === 'GRADED' && (
                <div className="mt-4 rounded-md border border-success bg-green-50 p-3 text-sm">
                  <p className="font-semibold text-success">
                    Marks: {submission.marksObtained} / {submission.maxMarks}
                  </p>
                  {submission.feedback && <p className="mt-1 text-ink-700">Feedback: {submission.feedback}</p>}
                </div>
              )}

              {activeId === a.id && (
                <div className="mt-4 border-t border-rule pt-4">
                  <label className="label" htmlFor={`answer-${a.id}`}>Your answer</label>
                  <textarea
                    id={`answer-${a.id}`}
                    className="input min-h-[120px]"
                    value={answer}
                    disabled={!canEdit}
                    onChange={(e) => setAnswer(e.target.value)}
                  />
                  {formError && <p className="mt-1 text-xs text-danger">{formError}</p>}
                  {!canEdit && (
                    <p className="mt-1 text-xs text-ink-500">
                      {graded ? 'This submission has been graded and can no longer be edited.' : 'The deadline has passed; this submission can no longer be edited.'}
                    </p>
                  )}
                  <div className="mt-3 flex gap-2">
                    {canEdit && (
                      <button
                        className="btn-gold"
                        disabled={saving || !answer.trim()}
                        onClick={() => handleSubmit(a)}
                      >
                        {saving ? 'Saving…' : submission ? 'Update Answer' : 'Submit Answer'}
                      </button>
                    )}
                    <button className="btn-secondary" onClick={() => setActiveId(null)}>
                      Close
                    </button>
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </AppShell>
  );
}

export default function Page() {
  return (
    <RequireRole role="STUDENT">
      <StudentDashboard />
    </RequireRole>
  );
}