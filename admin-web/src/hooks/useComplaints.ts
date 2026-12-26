import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  assignComplaintStaff,
  createComplaint,
  getAssignedComplaints,
  getComplaint,
  getComplaints,
  getMyComplaints,
  getStaffList,
  updateComplaintStatus,
  type ComplaintQueryParams,
} from '../api/complaint.api';
import {
  createCategory,
  createDepartment,
  createRoom,
  deleteCategory,
  deleteDepartment,
  deleteRoom,
  getCategories,
  getDepartments,
  getRooms,
  updateCategory,
  updateDepartment,
  updateRoom,
  type RoomInput,
} from '../api/catalog.api';
import {
  getMaintenanceConfig,
  updateMaintenanceConfig,
  type MaintenanceConfig,
} from '../api/maintenance.api';
import { getReportSummary } from '../api/report.api';
import {
  createStaffByAdmin,
  getAllUsers,
  updateStaffByAdmin,
  updateUserApproval,
  type CreateStaffInput,
  type UpdateStaffInput,
} from '../api/user.api';
import type {
  ApprovalStatus,
  CategoryLocationType,
  CreateComplaintInput,
  DepartmentType,
  Status,
} from '../types';

export const useComplaints = (params: ComplaintQueryParams) =>
  useQuery({
    queryKey: ['complaints', params],
    queryFn: () => getComplaints(params),
  });

export const useMyComplaints = (userId: string) =>
  useQuery({
    queryKey: ['my-complaints', userId],
    queryFn: () => getMyComplaints(userId),
    enabled: Boolean(userId),
  });

export const useAssignedComplaints = (staffName: string) =>
  useQuery({
    queryKey: ['assigned-complaints', staffName],
    queryFn: () => getAssignedComplaints(staffName),
    enabled: Boolean(staffName),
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

export const useUsers = () =>
  useQuery({
    queryKey: ['users'],
    queryFn: getAllUsers,
  });

export const useUpdateUserApproval = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ userId, approvalStatus }: { userId: string; approvalStatus: ApprovalStatus }) =>
      updateUserApproval(userId, approvalStatus),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] });
      qc.invalidateQueries({ queryKey: ['staff'] });
    },
  });
};

export const useCreateStaff = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: CreateStaffInput) => createStaffByAdmin(input),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] });
      qc.invalidateQueries({ queryKey: ['staff'] });
    },
  });
};

export const useUpdateStaff = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: UpdateStaffInput) => updateStaffByAdmin(input),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['users'] });
      qc.invalidateQueries({ queryKey: ['staff'] });
    },
  });
};

export const useCreateComplaint = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: CreateComplaintInput) => createComplaint(input),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['complaints'] });
      qc.invalidateQueries({ queryKey: ['my-complaints'] });
      qc.invalidateQueries({ queryKey: ['report-summary'] });
    },
  });
};

export const useUpdateStatus = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status, remarks }: { id: string; status: Status; remarks: string }) =>
      updateComplaintStatus(id, status, remarks),
    onSuccess: (_, { id }) => {
      qc.invalidateQueries({ queryKey: ['complaint', id] });
      qc.invalidateQueries({ queryKey: ['complaints'] });
      qc.invalidateQueries({ queryKey: ['assigned-complaints'] });
      qc.invalidateQueries({ queryKey: ['my-complaints'] });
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
      qc.invalidateQueries({ queryKey: ['assigned-complaints'] });
    },
  });
};

// ─── Dynamic Categories, Rooms, Departments ───────────────────────────────────

export const useCategories = () =>
  useQuery({
    queryKey: ['categories'],
    queryFn: getCategories,
  });

export const useCreateCategory = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ name, locationType }: { name: string; locationType: CategoryLocationType }) =>
      createCategory(name, locationType),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['categories'] }),
  });
};

export const useUpdateCategory = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({
      categoryId,
      name,
      locationType,
    }: {
      categoryId: string;
      name: string;
      locationType: CategoryLocationType;
    }) => updateCategory(categoryId, name, locationType),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['categories'] }),
  });
};

export const useDeleteCategory = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (categoryId: string) => deleteCategory(categoryId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['categories'] }),
  });
};

export const useRooms = () =>
  useQuery({
    queryKey: ['rooms'],
    queryFn: getRooms,
  });

export const useCreateRoom = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: RoomInput) => createRoom(input),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['rooms'] }),
  });
};

export const useUpdateRoom = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ roomId, input }: { roomId: string; input: RoomInput }) =>
      updateRoom(roomId, input),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['rooms'] }),
  });
};

export const useDeleteRoom = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (roomId: string) => deleteRoom(roomId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['rooms'] }),
  });
};

export const useDepartments = (type?: DepartmentType) =>
  useQuery({
    queryKey: ['departments', type ?? 'ALL'],
    queryFn: () => getDepartments(type),
  });

export const useCreateDepartment = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ name, type }: { name: string; type: DepartmentType }) =>
      createDepartment(name, type),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['departments'] }),
  });
};

export const useUpdateDepartment = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({
      departmentId,
      name,
      type,
    }: {
      departmentId: string;
      name: string;
      type: DepartmentType;
    }) => updateDepartment(departmentId, name, type),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['departments'] }),
  });
};

export const useDeleteDepartment = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (departmentId: string) => deleteDepartment(departmentId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['departments'] }),
  });
};

export const useMaintenance = () =>
  useQuery({
    queryKey: ['maintenance'],
    queryFn: getMaintenanceConfig,
  });

export const useUpdateMaintenance = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (config: MaintenanceConfig) => updateMaintenanceConfig(config),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['maintenance'] }),
  });
};
