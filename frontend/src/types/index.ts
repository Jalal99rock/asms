export type Role = 'ADMIN' | 'TEACHER' | 'STUDENT';

// export interface LoginResponse {
//   token: string;
//   userId: number;
//   fullName: string;
//   email: string;
//   role: Role;
// }

export interface LoginResponse {
  success: boolean;
  code: number;
  message: string;
  data: {
    token: string;
    userId: number;
    fullName: string;
    email: string;
    role: Role;
  };
}

export interface UserResponse {
  id: number;
  fullName: string;
  email: string;
  role: Role;
  active: boolean;
  classId: number | null;
  className: string | null;
}

export interface ClassResponse {
  id: number;
  name: string;
  description: string | null;
}

export interface SubjectResponse {
  id: number;
  name: string;
  classId: number;
  className: string;
}

export interface TeacherAssignmentResponse {
  id: number;
  teacherId: number;
  teacherName: string;
  subjectId: number;
  subjectName: string;
  classId: number;
  className: string;
}

export type AssignmentStatus = 'DRAFT' | 'PUBLISHED';

export interface AssignmentResponse {
  id: number;
  title: string;
  description: string | null;
  subjectId: number;
  subjectName: string;
  classId: number;
  className: string;
  teacherId: number;
  teacherName: string;
  deadline: string;
  maxMarks: number;
  status: AssignmentStatus;
  createdAt: string;
}

export type SubmissionStatus = 'SUBMITTED' | 'LATE' | 'GRADED' | 'RESUBMIT_REQUESTED';

export interface SubmissionResponse {
  id: number;
  assignmentId: number;
  assignmentTitle: string;
  studentId: number;
  studentName: string;
  content: string;
  submittedAt: string;
  updatedAt: string;
  status: SubmissionStatus;
  marksObtained: number | null;
  maxMarks: number;
  feedback: string | null;
  gradedAt: string | null;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message?: string;
  fieldErrors?: Record<string, string>;
  path: string;
}
