import type { Category, Status } from '../types';

export const COLORS = {
  primary: '#1E88E5',
  primaryLight: '#E3F2FD',
  secondary: '#43A047',
  pending: '#FB8C00',
  pendingBg: '#FFF3E0',
  inProgress: '#1E88E5',
  inProgressBg: '#E3F2FD',
  resolved: '#43A047',
  resolvedBg: '#E8F5E9',
  danger: '#D32F2F',
  dangerBg: '#FFEBEE',
  background: '#F5F7FA',
  surface: '#FFFFFF',
  border: '#E0E6ED',
  text: '#212121',
  textMuted: '#616161',
} as const;

export const CATEGORIES: Category[] = [
  'Electrical',
  'Internet',
  'Classroom',
  'Washroom',
  'Laboratory',
  'Other',
];

export const STUDENT_DEPARTMENTS: string[] = [
  'CSE',
  'EEE',
  'BBA',
  'English',
  'Law',
  'Pharmacy',
  'Textile',
  'Civil',
  'Agribusiness',
  'Other',
];

export const STATUSES: Status[] = ['PENDING', 'IN_PROGRESS', 'RESOLVED'];

export const STATUS_META: Record<Status, { label: string; color: string; bg: string }> = {
  PENDING: { label: 'Pending', color: COLORS.pending, bg: COLORS.pendingBg },
  IN_PROGRESS: { label: 'In Progress', color: COLORS.inProgress, bg: COLORS.inProgressBg },
  RESOLVED: { label: 'Resolved', color: COLORS.resolved, bg: COLORS.resolvedBg },
};

export function formatDate(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function formatDateTime(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
