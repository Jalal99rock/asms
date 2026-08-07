'use client';

import { useEffect, useState, useCallback } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import RequireRole from '@/components/RequireRole';
import AppShell from '@/components/AppShell';
import { AssignmentStatusBadge, SubmissionStatusBadge } from '@/components/StatusBadge';
import { api, getErrorMessage } from '@/lib/api';
import { AssignmentResponse, SubmissionResponse, TeacherAssignmentResponse } from '@/types';
import { format } from 'date-fns';

// ---------- Helper to extract array from API response ----------
function extractData<T>(response: any): T[] {
  // If response.data is an array, use it.
  if (Array.isArray(response.data)) {
    return response.data;
  }
  // If response.data has a 'data' property that is an array, use that.
  if (response.data && Array.isArray(response.data.data)) {
    return response.data.data;
  }
  // If response itself is an array (unlikely but safe).
  if (Array.isArray(response)) {
    return response;
  }
  // Fallback: empty array.
  return [];
}

const assignmentSchema = z.object({
  title: z.string().min(1, 'Title is required').max(200),
  description: z.string().optional(),
  subjectId: z.string().min(1, 'Select a subject'),
  deadline: z.string().min(1, 'Deadline is required'),
  maxMarks: z.coerce.number().min(1, 'Max marks must be at least 1'),
  publish: z.boolean(),
});
type AssignmentFormValues = z.infer<typeof assignmentSchema>;

const gradeSchema = z.object({
  marksObtained: z.coerce.number().min(0, 'Marks cannot be negative'),
  feedback: z.string().optional(),
});
type GradeFormValues = z.infer<typeof gradeSchema>;

function TeacherDashboard() {
  const [assignments, setAssignments] = useState<AssignmentResponse[]>([]);
  const [subjects, setSubjects] = useState<TeacherAssignmentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showCreate, setShowCreate] = useState(false);
  const [selectedAssignment, setSelectedAssignment] = useState<AssignmentResponse | null>(null);
  const [submissions, setSubmissions] = useState<SubmissionResponse[]>([]);
  const [submissionsLoading, setSubmissionsLoading] = useState(false);
  const [submissionsError, setSubmissionsError] = useState<string | null>(null); // 👈 local error for modal
  const [gradingId, setGradingId] = useState<number | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [assignmentsRes, subjectsRes] = await Promise.all([
        api.get<AssignmentResponse[]>('/assignments'),
        api.get<TeacherAssignmentResponse[]>('/teacher-assignments'),
      ]);
      setAssignments(extractData<AssignmentResponse>(assignmentsRes));
      setSubjects(extractData<TeacherAssignmentResponse>(subjectsRes));
    } catch (err) {
      const msg = getErrorMessage(err);
      // Only show global error if it's not a 404 (which would mean no assignments/teacher-assignments)
      if (!msg.includes('404')) {
        setError(msg);
      } else {
        // Silently handle – just set empty arrays (already default)
        console.warn('Teacher assignments or subjects endpoint returned 404 – showing empty state.');
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<AssignmentFormValues>({
    resolver: zodResolver(assignmentSchema),
    defaultValues: { publish: false },
  });

  async function onCreateAssignment(values: AssignmentFormValues) {
    try {
      await api.post('/assignments', {
        title: values.title,
        description: values.description || null,
        subjectId: Number(values.subjectId),
        deadline: values.deadline,
        maxMarks: values.maxMarks,
        publish: values.publish,
      });
      reset();
      setShowCreate(false);
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  async function togglePublish(a: AssignmentResponse) {
    try {
      await api.put(`/assignments/${a.id}`, { status: a.status === 'DRAFT' ? 'PUBLISHED' : 'DRAFT' });
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  async function deleteAssignment(id: number) {
    if (!confirm('Delete this assignment? This cannot be undone.')) return;
    try {
      await api.delete(`/assignments/${id}`);
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  async function openSubmissions(a: AssignmentResponse) {
  setSelectedAssignment(a);
  setSubmissionsLoading(true);
  setSubmissionsError(null);
  setSubmissions([]);
  try {
    const res = await api.get<SubmissionResponse[]>(`/assignments/${a.id}/submissions`);
    const data = extractData<SubmissionResponse>(res);
    setSubmissions(data);
  } catch (err: any) {
    // Try to get the HTTP status code
    const status = err?.response?.status || err?.status || 0;
    if (status === 404) {
      setSubmissionsError('No submissions found for this assignment yet.');
    } else {
      // Fallback: check the message for keywords
      const msg = getErrorMessage(err);
      if (msg.includes('404') || msg.includes('Not Found')) {
        setSubmissionsError('No submissions found for this assignment yet.');
      } else {
        setSubmissionsError('Failed to load submissions. Please try again.');
      }
    }
  } finally {
    setSubmissionsLoading(false);
  }
}

  return (
    <AppShell title="My Assignments" subtitle="Create, publish, and grade assignments">
      {error && <p className="mb-4 text-sm text-danger">{error}</p>}

      <div className="mb-6 flex items-center justify-between">
        <p className="text-sm text-ink-500">{assignments.length} assignment(s)</p>
        <button className="btn-gold" onClick={() => setShowCreate((s) => !s)}>
          {showCreate ? 'Cancel' : '+ New Assignment'}
        </button>
      </div>

      {showCreate && (
        <form onSubmit={handleSubmit(onCreateAssignment)} className="card mb-6 space-y-4 p-5">
          <div>
            <label className="label" htmlFor="title">Title</label>
            <input id="title" className="input" {...register('title')} />
            {errors.title && <p className="mt-1 text-xs text-danger">{errors.title.message}</p>}
          </div>

          <div>
            <label className="label" htmlFor="description">Description</label>
            <textarea id="description" className="input min-h-[80px]" {...register('description')} />
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="label" htmlFor="subjectId">Subject</label>
              <select id="subjectId" className="input" {...register('subjectId')}>
                <option value="">Select…</option>
                {subjects.map((s) => (
                  <option key={s.subjectId} value={s.subjectId}>
                    {s.subjectName} ({s.className})
                  </option>
                ))}
              </select>
              {errors.subjectId && <p className="mt-1 text-xs text-danger">{errors.subjectId.message}</p>}
            </div>

            <div>
              <label className="label" htmlFor="deadline">Deadline</label>
              <input id="deadline" type="datetime-local" className="input" {...register('deadline')} />
              {errors.deadline && <p className="mt-1 text-xs text-danger">{errors.deadline.message}</p>}
            </div>

            <div>
              <label className="label" htmlFor="maxMarks">Max Marks</label>
              <input id="maxMarks" type="number" step="0.5" className="input" {...register('maxMarks')} />
              {errors.maxMarks && <p className="mt-1 text-xs text-danger">{errors.maxMarks.message}</p>}
            </div>
          </div>

          <label className="flex items-center gap-2 text-sm text-ink-700">
            <input type="checkbox" {...register('publish')} />
            Publish immediately (otherwise saved as draft)
          </label>

          <button type="submit" disabled={isSubmitting} className="btn-primary">
            {isSubmitting ? 'Saving…' : 'Create Assignment'}
          </button>
        </form>
      )}

      {loading && <p className="text-sm text-ink-500">Loading…</p>}

      <div className="space-y-4">
        {assignments.map((a) => (
          <div key={a.id} className="card p-5">
            <div className="flex items-start justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <h3 className="font-display text-lg font-semibold text-ink-900">{a.title}</h3>
                  <AssignmentStatusBadge status={a.status} />
                </div>
                <p className="mt-1 text-sm text-ink-500">
                  {a.subjectName} ({a.className}) · Max marks {a.maxMarks} · Deadline{' '}
                  {format(new Date(a.deadline), 'dd MMM yyyy, h:mm a')}
                </p>
              </div>
              <div className="flex shrink-0 gap-2">
                <button className="btn-secondary" onClick={() => openSubmissions(a)}>Submissions</button>
                <button className="btn-secondary" onClick={() => togglePublish(a)}>
                  {a.status === 'DRAFT' ? 'Publish' : 'Unpublish'}
                </button>
                <button
                  className="rounded-md border border-danger px-3 py-2 text-sm font-medium text-danger hover:bg-red-50"
                  onClick={() => deleteAssignment(a.id)}
                >
                  Delete
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {selectedAssignment && (
        <div className="fixed inset-0 z-10 flex items-center justify-center bg-ink-900/40 p-4">
          <div className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-lg bg-white p-6 shadow-card">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="font-display text-xl font-semibold text-ink-900">
                Submissions — {selectedAssignment.title}
              </h2>
              <button className="btn-secondary" onClick={() => setSelectedAssignment(null)}>Close</button>
            </div>

            {submissionsLoading && <p className="text-sm text-ink-500">Loading submissions…</p>}
            {submissionsError && <p className="text-sm text-danger">{submissionsError}</p>}
            {!submissionsLoading && !submissionsError && submissions.length === 0 && (
              <p className="text-sm text-ink-500">No submissions yet.</p>
            )}

            <div className="space-y-4">
              {submissions.map((s) => (
                <SubmissionRow
                  key={s.id}
                  submission={s}
                  editing={gradingId === s.id}
                  onStartGrade={() => setGradingId(s.id)}
                  onCancelGrade={() => setGradingId(null)}
                  onGraded={(updated) => {
                    setSubmissions((prev) => prev.map((x) => (x.id === updated.id ? updated : x)));
                    setGradingId(null);
                  }}
                  onError={(msg) => {
                    // Show error inside the modal instead of global
                    setSubmissionsError(msg);
                  }}
                />
              ))}
            </div>
          </div>
        </div>
      )}
    </AppShell>
  );
}

function SubmissionRow({
  submission,
  editing,
  onStartGrade,
  onCancelGrade,
  onGraded,
  onError,
}: {
  submission: SubmissionResponse;
  editing: boolean;
  onStartGrade: () => void;
  onCancelGrade: () => void;
  onGraded: (s: SubmissionResponse) => void;
  onError: (msg: string) => void;
}) {
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<GradeFormValues>({
    resolver: zodResolver(gradeSchema),
    defaultValues: {
      marksObtained: submission.marksObtained ?? undefined,
      feedback: submission.feedback ?? '',
    },
  });

  async function onSubmitGrade(values: GradeFormValues) {
    try {
      const res = await api.put<SubmissionResponse>(`/submissions/${submission.id}/grade`, values);
      onGraded(res.data);
    } catch (err) {
      onError(getErrorMessage(err));
    }
  }

  async function requestResubmission() {
    try {
      const res = await api.put<SubmissionResponse>(`/submissions/${submission.id}/status`, {
        status: 'RESUBMIT_REQUESTED',
      });
      onGraded(res.data);
    } catch (err) {
      onError(getErrorMessage(err));
    }
  }

  return (
    <div className="rounded-md border border-rule p-4">
      <div className="flex items-center justify-between">
        <div>
          <p className="font-medium text-ink-900">{submission.studentName}</p>
          <p className="text-xs text-ink-500">
            Submitted {format(new Date(submission.submittedAt), 'dd MMM yyyy, h:mm a')}
          </p>
        </div>
        <SubmissionStatusBadge status={submission.status} />
      </div>

      <p className="mt-3 whitespace-pre-wrap text-sm text-ink-700">{submission.content}</p>

      {submission.status === 'GRADED' && (
        <p className="mt-2 text-sm font-medium text-success">
          Graded: {submission.marksObtained} / {submission.maxMarks}
          {submission.feedback && ` — ${submission.feedback}`}
        </p>
      )}

      {editing ? (
        <form onSubmit={handleSubmit(onSubmitGrade)} className="mt-3 space-y-2 border-t border-rule pt-3">
          <div className="flex gap-3">
            <div className="flex-1">
              <label className="label">Marks (out of {submission.maxMarks})</label>
              <input type="number" step="0.5" className="input" {...register('marksObtained')} />
              {errors.marksObtained && <p className="mt-1 text-xs text-danger">{errors.marksObtained.message}</p>}
            </div>
          </div>
          <div>
            <label className="label">Feedback</label>
            <textarea className="input min-h-[60px]" {...register('feedback')} />
          </div>
          <div className="flex gap-2">
            <button type="submit" disabled={isSubmitting} className="btn-gold">
              {isSubmitting ? 'Saving…' : 'Save Grade'}
            </button>
            <button type="button" className="btn-secondary" onClick={onCancelGrade}>Cancel</button>
          </div>
        </form>
      ) : (
        <div className="mt-3 flex gap-2">
          <button className="btn-secondary" onClick={onStartGrade}>
            {submission.status === 'GRADED' ? 'Edit Grade' : 'Grade'}
          </button>
          {submission.status !== 'GRADED' && (
            <button className="btn-secondary" onClick={requestResubmission}>Request Resubmission</button>
          )}
        </div>
      )}
    </div>
  );
}

export default function Page() {
  return (
    <RequireRole role="TEACHER">
      <TeacherDashboard />
    </RequireRole>
  );
}