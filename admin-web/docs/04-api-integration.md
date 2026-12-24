# 04 – API Integration

## Base Configuration

### `src/api/axios.ts`
```typescript
import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export default api;
```

## Endpoints Used

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/auth/login` | Admin login |
| GET | `/reports/summary` | Dashboard stats |
| GET | `/complaints?status=&category=&q=&page=` | List |
| GET | `/complaints/:id` | Detail |
| PATCH | `/complaints/:id/status` | Update status |
| POST | `/complaints/:id/assign` | Assign staff |
| GET | `/staff` | Staff list |

## API Service Files

### `src/api/auth.api.ts`
```typescript
import api from './axios';

export const login = (email: string, password: string) =>
  api.post('/auth/login', { email, password }).then(r => r.data);
```

### `src/api/complaint.api.ts`
```typescript
import api from './axios';

export const getComplaints = (params: {
  status?: string; category?: string; q?: string; page?: number;
}) => api.get('/complaints', { params }).then(r => r.data);

export const getComplaint = (id: string) =>
  api.get(`/complaints/${id}`).then(r => r.data);

export const updateStatus = (id: string, status: string, remarks: string) =>
  api.patch(`/complaints/${id}/status`, { status, remarks }).then(r => r.data);

export const assignStaff = (id: string, staffName: string, staffPhone?: string) =>
  api.post(`/complaints/${id}/assign`, { staffName, staffPhone }).then(r => r.data);
```

### `src/api/report.api.ts`
```typescript
import api from './axios';

export const getSummary = () =>
  api.get('/reports/summary').then(r => r.data);
```

## TypeScript Types (`src/types/index.ts`)
```typescript
export type Role = 'STUDENT' | 'ADMIN';
export type Status = 'PENDING' | 'IN_PROGRESS' | 'RESOLVED';
export type Category =
  | 'Electrical' | 'Internet' | 'Classroom'
  | 'Washroom' | 'Laboratory' | 'Other';

export interface User {
  userId: string; name: string; email: string;
  phone?: string; role: Role;
}

export interface Complaint {
  complaintId: string;
  userId: string;
  studentName?: string;
  category: Category;
  title: string;
  description: string;
  imageUrl?: string;
  location: string;
  status: Status;
  assignedStaff?: string;
  createdAt: string;
}

export interface ComplaintUpdate {
  updateId: string;
  complaintId: string;
  adminId: string;
  status: Status;
  remarks: string;
  updatedAt: string;
}

export interface ReportSummary {
  total: number; pending: number;
  inProgress: number; resolved: number;
  byCategory: Record<Category, number>;
}
```

## Error Handling Pattern
```typescript
try {
  await updateStatus(id, status, remarks);
  toast.success('Status updated');
} catch (e: any) {
  toast.error(e.response?.data?.message ?? 'Something went wrong');
}
```