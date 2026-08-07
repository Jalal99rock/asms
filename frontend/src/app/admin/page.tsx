'use client';

import { useEffect, useState, useCallback } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import RequireRole from '@/components/RequireRole';
import AppShell from '@/components/AppShell';
import { api, getErrorMessage } from '@/lib/api';
import {
  ClassResponse,
  SubjectResponse,
  TeacherAssignmentResponse,
  UserResponse,
} from '@/types';
import clsx from 'clsx';

type Tab = 'users' | 'classes' | 'subjects' | 'assignments';

const TABS: { key: Tab; label: string }[] = [
  { key: 'users', label: 'Users' },
  { key: 'classes', label: 'Classes' },
  { key: 'subjects', label: 'Subjects' },
  { key: 'assignments', label: 'Teacher Assignments' },
];

function AdminDashboard() {
  const [tab, setTab] = useState<Tab>('users');

  return (
    <AppShell title="Admin Console" subtitle="Manage users, classes, subjects, and teacher assignments">
      <div className="mb-6 flex gap-2 border-b border-rule">
        {TABS.map((t) => (
          <button
            key={t.key}
            onClick={() => setTab(t.key)}
            className={clsx(
              'border-b-2 px-4 py-2 text-sm font-medium',
              tab === t.key ? 'border-gold-400 text-ink-900' : 'border-transparent text-ink-500 hover:text-ink-900'
            )}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'users' && <UsersTab />}
      {tab === 'classes' && <ClassesTab />}
      {tab === 'subjects' && <SubjectsTab />}
      {tab === 'assignments' && <AssignmentsTab />}
    </AppShell>
  );
}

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

// ---------- Users ----------

const userSchema = z.object({
  fullName: z.string().min(1, 'Full name is required').max(150),
  email: z.string().email('Enter a valid email'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  role: z.enum(['ADMIN', 'TEACHER', 'STUDENT']),
  classId: z.string().optional(),
});
type UserFormValues = z.infer<typeof userSchema>;

function UsersTab() {
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [classes, setClasses] = useState<ClassResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [usersRes, classesRes] = await Promise.all([
        api.get<UserResponse[]>('/users'),
        api.get<ClassResponse[]>('/classes'),
      ]);
      setUsers(extractData<UserResponse>(usersRes));
      setClasses(extractData<ClassResponse>(classesRes));
    } catch (err) {
      setError(getErrorMessage(err));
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
    watch,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<UserFormValues>({ resolver: zodResolver(userSchema), defaultValues: { role: 'STUDENT' } });
  const selectedRole = watch('role');

  async function onCreate(values: UserFormValues) {
    setError(null);
    try {
      await api.post('/users', {
        fullName: values.fullName,
        email: values.email,
        password: values.password,
        role: values.role,
        classId: values.role === 'STUDENT' && values.classId ? Number(values.classId) : null,
      });
      reset({ role: 'STUDENT' } as UserFormValues);
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  async function toggleActive(u: UserResponse) {
    try {
      await api.put(`/users/${u.id}`, { active: !u.active });
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="space-y-6">
      {error && <p className="text-sm text-danger">{error}</p>}

      <form onSubmit={handleSubmit(onCreate)} className="card space-y-4 p-5">
        <h3 className="font-display text-lg font-semibold text-ink-900">Create User</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Full Name</label>
            <input className="input" {...register('fullName')} />
            {errors.fullName && <p className="mt-1 text-xs text-danger">{errors.fullName.message}</p>}
          </div>
          <div>
            <label className="label">Email</label>
            <input className="input" {...register('email')} />
            {errors.email && <p className="mt-1 text-xs text-danger">{errors.email.message}</p>}
          </div>
          <div>
            <label className="label">Password</label>
            <input type="password" className="input" {...register('password')} />
            {errors.password && <p className="mt-1 text-xs text-danger">{errors.password.message}</p>}
          </div>
          <div>
            <label className="label">Role</label>
            <select className="input" {...register('role')}>
              <option value="ADMIN">Admin</option>
              <option value="TEACHER">Teacher</option>
              <option value="STUDENT">Student</option>
            </select>
          </div>
          {selectedRole === 'STUDENT' && (
            <div>
              <label className="label">Class</label>
              <select className="input" {...register('classId')}>
                <option value="">Select…</option>
                {classes.map((c) => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
              {errors.classId && <p className="mt-1 text-xs text-danger">{errors.classId.message}</p>}
            </div>
          )}
        </div>
        <button type="submit" disabled={isSubmitting} className="btn-primary">
          {isSubmitting ? 'Creating…' : 'Create User'}
        </button>
      </form>

      <div className="card overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-ink-50 text-left text-xs uppercase tracking-wide text-ink-500">
            <tr>
              <th className="px-4 py-3">Name</th>
              <th className="px-4 py-3">Email</th>
              <th className="px-4 py-3">Role</th>
              <th className="px-4 py-3">Class</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3"></th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr><td className="px-4 py-4 text-ink-500" colSpan={6}>Loading…</td></tr>
            )}
            {!loading && users.map((u) => (
              <tr key={u.id} className="border-t border-rule">
                <td className="px-4 py-3 font-medium text-ink-900">{u.fullName}</td>
                <td className="px-4 py-3 text-ink-700">{u.email}</td>
                <td className="px-4 py-3 text-ink-700">{u.role}</td>
                <td className="px-4 py-3 text-ink-700">{u.className ?? '—'}</td>
                <td className="px-4 py-3">
                  <span className={u.active ? 'badge-published' : 'badge-draft'}>
                    {u.active ? 'ACTIVE' : 'INACTIVE'}
                  </span>
                </td>
                <td className="px-4 py-3 text-right">
                  <button className="btn-secondary" onClick={() => toggleActive(u)}>
                    {u.active ? 'Deactivate' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

// ---------- Classes ----------

const classSchema = z.object({
  name: z.string().min(1, 'Name is required').max(150),
  description: z.string().optional(),
});
type ClassFormValues = z.infer<typeof classSchema>;

function ClassesTab() {
  const [classes, setClasses] = useState<ClassResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get<ClassResponse[]>('/classes');
      setClasses(extractData<ClassResponse>(res));
    } catch (err) {
      setError(getErrorMessage(err));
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
  } = useForm<ClassFormValues>({ resolver: zodResolver(classSchema) });

  async function onCreate(values: ClassFormValues) {
    setError(null);
    try {
      await api.post('/classes', values);
      reset();
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="space-y-6">
      {error && <p className="text-sm text-danger">{error}</p>}
      <form onSubmit={handleSubmit(onCreate)} className="card space-y-4 p-5">
        <h3 className="font-display text-lg font-semibold text-ink-900">Create Class</h3>
        <div>
          <label className="label">Name</label>
          <input className="input" placeholder="e.g. Class 10 - Section B" {...register('name')} />
          {errors.name && <p className="mt-1 text-xs text-danger">{errors.name.message}</p>}
        </div>
        <div>
          <label className="label">Description</label>
          <input className="input" {...register('description')} />
        </div>
        <button type="submit" disabled={isSubmitting} className="btn-primary">
          {isSubmitting ? 'Creating…' : 'Create Class'}
        </button>
      </form>

      {loading ? (
        <p className="text-ink-500">Loading classes…</p>
      ) : (
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
          {classes.map((c) => (
            <div key={c.id} className="card p-4">
              <p className="font-medium text-ink-900">{c.name}</p>
              {c.description && <p className="text-sm text-ink-500">{c.description}</p>}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

// ---------- Subjects ----------

const subjectSchema = z.object({
  name: z.string().min(1, 'Name is required').max(150),
  classId: z.string().min(1, 'Select a class'),
});
type SubjectFormValues = z.infer<typeof subjectSchema>;

function SubjectsTab() {
  const [subjects, setSubjects] = useState<SubjectResponse[]>([]);
  const [classes, setClasses] = useState<ClassResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [subjectsRes, classesRes] = await Promise.all([
        api.get<SubjectResponse[]>('/subjects'),
        api.get<ClassResponse[]>('/classes'),
      ]);
      setSubjects(extractData<SubjectResponse>(subjectsRes));
      setClasses(extractData<ClassResponse>(classesRes));
    } catch (err) {
      setError(getErrorMessage(err));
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
  } = useForm<SubjectFormValues>({ resolver: zodResolver(subjectSchema) });

  async function onCreate(values: SubjectFormValues) {
    setError(null);
    try {
      await api.post('/subjects', { name: values.name, classId: Number(values.classId) });
      reset();
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="space-y-6">
      {error && <p className="text-sm text-danger">{error}</p>}
      <form onSubmit={handleSubmit(onCreate)} className="card space-y-4 p-5">
        <h3 className="font-display text-lg font-semibold text-ink-900">Create Subject</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Name</label>
            <input className="input" placeholder="e.g. Chemistry" {...register('name')} />
            {errors.name && <p className="mt-1 text-xs text-danger">{errors.name.message}</p>}
          </div>
          <div>
            <label className="label">Class</label>
            <select className="input" {...register('classId')}>
              <option value="">Select…</option>
              {classes.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
            {errors.classId && <p className="mt-1 text-xs text-danger">{errors.classId.message}</p>}
          </div>
        </div>
        <button type="submit" disabled={isSubmitting} className="btn-primary">
          {isSubmitting ? 'Creating…' : 'Create Subject'}
        </button>
      </form>

      {loading ? (
        <p className="text-ink-500">Loading subjects…</p>
      ) : (
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
          {subjects.map((s) => (
            <div key={s.id} className="card p-4">
              <p className="font-medium text-ink-900">{s.name}</p>
              <p className="text-sm text-ink-500">{s.className}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

// ---------- Teacher Assignments ----------

const assignmentSchema = z.object({
  teacherId: z.string().min(1, 'Select a teacher'),
  subjectId: z.string().min(1, 'Select a subject'),
});
type TeacherAssignmentFormValues = z.infer<typeof assignmentSchema>;

function AssignmentsTab() {
  const [teachers, setTeachers] = useState<UserResponse[]>([]);
  const [subjects, setSubjects] = useState<SubjectResponse[]>([]);
  const [assignmentsByTeacher, setAssignmentsByTeacher] = useState<Record<number, TeacherAssignmentResponse[]>>({});
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [teachersRes, subjectsRes] = await Promise.all([
        api.get<UserResponse[]>('/users', { params: { role: 'TEACHER' } }),
        api.get<SubjectResponse[]>('/subjects'),
      ]);
      const teachersData = extractData<UserResponse>(teachersRes);
      const subjectsData = extractData<SubjectResponse>(subjectsRes);
      setTeachers(teachersData);
      setSubjects(subjectsData);

      const entries = await Promise.all(
        teachersData.map(async (t) => {
          const res = await api.get<TeacherAssignmentResponse[]>('/teacher-assignments', { params: { teacherId: t.id } });
          const assignments = extractData<TeacherAssignmentResponse>(res);
          return [t.id, assignments] as const;
        })
      );
      setAssignmentsByTeacher(Object.fromEntries(entries));
    } catch (err) {
      setError(getErrorMessage(err));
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
  } = useForm<TeacherAssignmentFormValues>({ resolver: zodResolver(assignmentSchema) });

  async function onCreate(values: TeacherAssignmentFormValues) {
    setError(null);
    try {
      await api.post('/teacher-assignments', {
        teacherId: Number(values.teacherId),
        subjectId: Number(values.subjectId),
      });
      reset();
      await load();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="space-y-6">
      {error && <p className="text-sm text-danger">{error}</p>}
      <form onSubmit={handleSubmit(onCreate)} className="card space-y-4 p-5">
        <h3 className="font-display text-lg font-semibold text-ink-900">Assign Teacher to Subject</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Teacher</label>
            <select className="input" {...register('teacherId')}>
              <option value="">Select…</option>
              {teachers.map((t) => (
                <option key={t.id} value={t.id}>{t.fullName}</option>
              ))}
            </select>
            {errors.teacherId && <p className="mt-1 text-xs text-danger">{errors.teacherId.message}</p>}
          </div>
          <div>
            <label className="label">Subject</label>
            <select className="input" {...register('subjectId')}>
              <option value="">Select…</option>
              {subjects.map((s) => (
                <option key={s.id} value={s.id}>{s.name} ({s.className})</option>
              ))}
            </select>
            {errors.subjectId && <p className="mt-1 text-xs text-danger">{errors.subjectId.message}</p>}
          </div>
        </div>
        <button type="submit" disabled={isSubmitting} className="btn-primary">
          {isSubmitting ? 'Assigning…' : 'Assign'}
        </button>
      </form>

      {loading ? (
        <p className="text-ink-500">Loading assignments…</p>
      ) : (
        <div className="space-y-4">
          {teachers.map((t) => (
            <div key={t.id} className="card p-4">
              <p className="font-medium text-ink-900">{t.fullName}</p>
              <div className="mt-2 flex flex-wrap gap-2">
                {(assignmentsByTeacher[t.id] ?? []).length === 0 && (
                  <span className="text-sm text-ink-500">No subjects assigned yet</span>
                )}
                {(assignmentsByTeacher[t.id] ?? []).map((a) => (
                  <span key={a.id} className="badge border-ink-300 bg-ink-50 text-ink-700">
                    {a.subjectName} · {a.className}
                  </span>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default function Page() {
  return (
    <RequireRole role="ADMIN">
      <AdminDashboard />
    </RequireRole>
  );
}