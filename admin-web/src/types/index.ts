export type Role = 'STUDENT' | 'STAFF' | 'ADMIN';
export type ApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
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
  studentId?: string;
  department?: string;
  departments?: string[];
  role: Role;
  approvalStatus?: ApprovalStatus;
  createdAt?: string;
}

export interface LoginResponse {
  token: string;
  role: Role;
  userId: string;
  name: string;
  email: string;
  phone?: string;
  studentId?: string;
  department?: string;
  departments?: string[];
  approvalStatus: ApprovalStatus;
}

export interface RegisterInput {
  name: string;
  email: string;
  phone: string;
  password: string;
  role: 'STUDENT' | 'STAFF';
  studentId?: string;
  department?: string;
  departments?: string[];
}

export interface CreateComplaintInput {
  category: Category | string;
  title: string;
  description: string;
  location: string;
  imageUrl?: string | null;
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
  userId?: string;
  name: string;
  email?: string;
  department: string;
  departments?: string[];
  phone: string;
}

export type CategoryLocationType =
  | 'CLASSROOM'
  | 'WASHROOM'
  | 'LAB'
  | 'ELECTRICAL'
  | 'INTERNET'
  | 'TEXT';

export type RoomType = 'CLASSROOM' | 'WASHROOM' | 'LAB' | 'ELECTRICAL' | 'INTERNET' | 'OTHER';
export type WashroomGender = 'Male' | 'Female';
export type DepartmentType = 'STUDENT' | 'STAFF';

export interface CategoryItem {
  categoryId: string;
  name: string;
  locationType: CategoryLocationType;
  createdAt?: string;
}

export interface RoomItem {
  roomId: string;
  type: RoomType;
  name: string;
  building?: string;
  gender?: WashroomGender;
  createdAt?: string;
}

export interface DepartmentItem {
  departmentId: string;
  name: string;
  type: DepartmentType;
  createdAt?: string;
}

export interface ReportSummary {
  total: number;
  pending: number;
  inProgress: number;
  resolved: number;
  byCategory: Record<string, number>;
}
