# 02 – Admin Web Architecture

## High-Level
```
┌─────────────────────────────────────────┐
│           Admin Web (Browser)            │
│  ┌───────────────────────────────────┐  │
│  │  Pages (React Router)              │  │
│  ├───────────────────────────────────┤  │
│  │  Components (MUI/Tailwind)         │  │
│  ├───────────────────────────────────┤  │
│  │  Hooks + State (React Query/Redux) │  │
│  ├───────────────────────────────────┤  │
│  │  API Layer (Axios + JWT)           │  │
│  └───────────────────────────────────┘  │
└──────────────────┬──────────────────────┘
                   │ HTTPS REST + JWT
┌──────────────────▼──────────────────────┐
│        Spring Boot Backend               │
│  /auth  /complaints  /reports  /upload   │
└──────────────────┬──────────────────────┘
                   │
        ┌──────────┼──────────┐
        ▼          ▼          ▼
    Firestore   Storage      FCM
```

## Folder Architecture (Feature-based)

```
src/
├── api/
│   ├── axios.ts           # base instance + interceptors
│   ├── auth.api.ts
│   ├── complaint.api.ts
│   └── report.api.ts
├── components/
│   ├── common/            # Button, Card, Table, Modal, Toast
│   └── layout/            # Sidebar, Header, Layout
├── features/
│   ├── auth/
│   │   ├── LoginPage.tsx
│   │   └── useAuth.ts
│   ├── dashboard/
│   │   ├── DashboardPage.tsx
│   │   └── StatCard.tsx
│   ├── complaints/
│   │   ├── ComplaintListPage.tsx
│   │   ├── ComplaintDetailPage.tsx
│   │   └── useComplaints.ts
│   └── reports/
│       └── ReportsPage.tsx
├── routes/
│   ├── AppRoutes.tsx
│   └── ProtectedRoute.tsx
├── store/
│   └── authStore.ts
├── types/
│   └── index.ts
└── utils/
    ├── format.ts
    └── constants.ts
```

## Layer Responsibilities
| Layer | দায়িত্ব |
|-------|---------|
| Pages | Route-level UI, data fetch trigger |
| Components | Reusable presentational UI |
| Hooks | Data fetching, business logic (React Query) |
| API | HTTP call, error handling, token attach |
| Store | Global state (auth user, token) |
| Routes | Protection, role check |

## Routing & Protection
```
/login                → Public
/dashboard            → Protected (ADMIN)
/complaints           → Protected (ADMIN)
/complaints/:id       → Protected (ADMIN)
/reports              → Protected (ADMIN)
/profile              → Protected (ADMIN)
*                     → 404
```

`ProtectedRoute` → token + role যাচাই; না হলে `/login`-এ redirect।

## Error Handling
- Axios interceptor: 401 → token clear → `/login`
- 403 → "Access denied" toast
- 400 → field-level validation message
- 500 → generic error toast