import { AssignmentStatus, SubmissionStatus } from '@/types';

const ASSIGNMENT_CLASSES: Record<string, string> = {
  DRAFT: 'badge-draft',
  PUBLISHED: 'badge-published',
};

const SUBMISSION_CLASSES: Record<string, string> = {
  SUBMITTED: 'badge-submitted',
  LATE: 'badge-late',
  GRADED: 'badge-graded',
  RESUBMIT_REQUESTED: 'badge-resubmit',
};

export function AssignmentStatusBadge({ status }: { status: AssignmentStatus }) {
  const safeStatus = status ?? 'UNKNOWN';
  const className = ASSIGNMENT_CLASSES[safeStatus] || 'badge-unknown';
  return <span className={className}>{safeStatus}</span>;
}

export function SubmissionStatusBadge({ status }: { status: SubmissionStatus }) {
  const safeStatus = status ?? 'UNKNOWN';
  const className = SUBMISSION_CLASSES[safeStatus] || 'badge-unknown';
  // Replace underscores with spaces for display
  const displayText = safeStatus.replace(/_/g, ' ');
  return <span className={className}>{displayText}</span>;
}