export type Role = 'STUDENT' | 'ADMIN';
export type Status = 'PENDING' | 'IN_PROGRESS' | 'RESOLVED';
export type Category =
  | 'Electrical'
  | 'Internet'
  | 'Classroom'
  | 'Washroom'
  | 'Laboratory'
  | 'Other';

export interface User {
  userId: string;
  name: string;
  email: string;
  phone?: string;
  role: Role;
}

export interface LoginResponse {
  token: string;
  role: Role;
  userId: string;
}

export interface Complaint {
  complaintId: string;
  userId: string;
  studentName?: string | null;
  category: Category | string;
  title: string;
  description?: string;
  imageUrl?: string | null;
  location: string;
  status: Status;
  assignedStaff?: string | null;
  createdAt: string;
}

export interface ComplaintUpdate {
  updateId: string;
  status: Status;
  remarks: string;
  updatedAt: string;
}

export interface ComplaintDetail extends Complaint {
  description: string;
  updates: ComplaintUpdate[];
}

export interface StaffMember {
  name: string;
  department: string;
  phone: string;
}

export interface ReportSummary {
  total: number;
  pending: number;
  inProgress: number;
  resolved: number;
  byCategory: Record<string, number>;
}
