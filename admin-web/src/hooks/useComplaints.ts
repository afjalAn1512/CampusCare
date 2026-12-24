import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  assignComplaintStaff,
  getComplaint,
  getComplaints,
  getStaffList,
  updateComplaintStatus,
  type ComplaintQueryParams,
} from '../api/complaint.api';
import { getReportSummary } from '../api/report.api';
import type { Status } from '../types';

export const useComplaints = (params: ComplaintQueryParams) =>
  useQuery({
    queryKey: ['complaints', params],
    queryFn: () => getComplaints(params),
  });

export const useComplaint = (id: string) =>
  useQuery({
    queryKey: ['complaint', id],
    queryFn: () => getComplaint(id),
    enabled: Boolean(id),
  });

export const useStaff = () =>
  useQuery({
    queryKey: ['staff'],
    queryFn: getStaffList,
  });

export const useReportSummary = () =>
  useQuery({
    queryKey: ['report-summary'],
    queryFn: getReportSummary,
  });

export const useUpdateStatus = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status, remarks }: { id: string; status: Status; remarks: string }) =>
      updateComplaintStatus(id, status, remarks),
    onSuccess: (_, { id }) => {
      qc.invalidateQueries({ queryKey: ['complaint', id] });
      qc.invalidateQueries({ queryKey: ['complaints'] });
      qc.invalidateQueries({ queryKey: ['report-summary'] });
    },
  });
};

export const useAssignStaff = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({
      id,
      staffName,
      staffPhone,
    }: {
      id: string;
      staffName: string;
      staffPhone?: string;
    }) => assignComplaintStaff(id, staffName, staffPhone),
    onSuccess: (_, { id }) => {
      qc.invalidateQueries({ queryKey: ['complaint', id] });
      qc.invalidateQueries({ queryKey: ['complaints'] });
    },
  });
};
