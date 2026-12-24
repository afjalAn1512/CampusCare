import api from './axios';
import type { Complaint, ComplaintDetail, StaffMember, Status } from '../types';

export interface ComplaintQueryParams {
  status?: string;
  category?: string;
  q?: string;
}

export const getComplaints = (params: ComplaintQueryParams): Promise<Complaint[]> => {
  const cleaned: Record<string, string> = {};
  if (params.status) cleaned.status = params.status;
  if (params.category) cleaned.category = params.category;
  if (params.q) cleaned.q = params.q;
  return api.get<Complaint[]>('/complaints', { params: cleaned }).then((r) => r.data);
};

export const getComplaint = (id: string): Promise<ComplaintDetail> =>
  api.get<ComplaintDetail>(`/complaints/${id}`).then((r) => r.data);

export const updateComplaintStatus = (id: string, status: Status, remarks: string) =>
  api.patch(`/complaints/${id}/status`, { status, remarks }).then((r) => r.data);

export const assignComplaintStaff = (id: string, staffName: string, staffPhone?: string) =>
  api.post(`/complaints/${id}/assign`, { staffName, staffPhone }).then((r) => r.data);

export const getStaffList = (): Promise<StaffMember[]> =>
  api.get<StaffMember[]>('/staff').then((r) => r.data);
