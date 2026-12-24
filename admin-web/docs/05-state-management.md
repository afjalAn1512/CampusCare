# 05 – State Management

## Strategy
| State Type | Tool | مثال |
|-----------|------|------|
| Server state | **React Query (TanStack)** | complaints, reports |
| Global auth | **Zustand / Redux** | token, user |
| Local UI | `useState` | modal open, form |
| URL state | React Router search params | filters, pagination |

## Auth Store (`src/store/authStore.ts`) – Zustand
```typescript
import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { User } from '../types';

interface AuthState {
  token: string | null;
  user: User | null;
  login: (token: string, user: User) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      user: null,
      login: (token, user) => set({ token, user }),
      logout: () => set({ token: null, user: null }),
    }),
    { name: 'campuscare-auth' }
  )
);
```

## React Query Hooks

### `src/features/complaints/useComplaints.ts`
```typescript
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getComplaints, getComplaint, updateStatus } from '../../api/complaint.api';

export const useComplaints = (params: any) =>
  useQuery({
    queryKey: ['complaints', params],
    queryFn: () => getComplaints(params),
  });

export const useComplaint = (id: string) =>
  useQuery({
    queryKey: ['complaint', id],
    queryFn: () => getComplaint(id),
    enabled: !!id,
  });

export const useUpdateStatus = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status, remarks }: any) =>
      updateStatus(id, status, remarks),
    onSuccess: (_, { id }) => {
      qc.invalidateQueries({ queryKey: ['complaint', id] });
      qc.invalidateQueries({ queryKey: ['complaints'] });
      qc.invalidateQueries({ queryKey: ['report-summary'] });
    },
  });
};
```

## Filter State (URL Params)
```typescript
const [searchParams, setSearchParams] = useSearchParams();
const status = searchParams.get('status') ?? '';
const category = searchParams.get('category') ?? '';
const q = searchParams.get('q') ?? '';
```

## Data Flow
```
Page → React Query hook → API layer → Backend
  ↑                                        │
  └── cache update (invalidate) ◀──────────┘
```