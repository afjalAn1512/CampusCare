# 03 – Pages & Routes

## Route Table
| Path | Component | Auth | Description |
|------|-----------|------|-------------|
| `/login` | LoginPage | Public | Admin login |
| `/dashboard` | DashboardPage | ADMIN | Stats overview |
| `/complaints` | ComplaintListPage | ADMIN | All complaints |
| `/complaints/:id` | ComplaintDetailPage | ADMIN | Detail + manage |
| `/reports` | ReportsPage | ADMIN | Charts |
| `/profile` | ProfilePage | ADMIN | Admin info |
| `*` | NotFoundPage | Public | 404 |

## Page Specifications

### 1. LoginPage (`/login`)
- Email, Password input
- "Login" button
- Error message area
- Loading spinner
- On success → `/dashboard`

### 2. DashboardPage (`/dashboard`)
```
┌─────────────────────────────────────────────┐
│  Sidebar  │  Header: Admin Dashboard        │
│           ├─────────────────────────────────┤
│  Dash     │  [Total: 25] [Pending: 10]      │
│  Complaints│ [In Progress: 8] [Resolved: 7] │
│  Reports  │                                 │
│  Profile  │  Recent Complaints              │
│           │  ┌───────────────────────────┐  │
│           │  │ Electrical • Rm 301 • ... │  │
│           │  └───────────────────────────┘  │
└─────────────────────────────────────────────┘
```
- 4 StatCard
- Recent complaints table (৫টি)
- কার্ডে ক্লিক → `/complaints?status=...`

### 3. ComplaintListPage (`/complaints`)
- Search input (Room/Category/Student)
- Category dropdown
- Status chips (All / Pending / In Progress / Resolved)
- Data table columns:
  - Complaint ID, Student, Category, Room, Title, Status, Date, Action
- Pagination
- Row click → `/complaints/:id`

### 4. ComplaintDetailPage (`/complaints/:id`)
- Back button
- Image preview (large)
- Info card: Student, Category, Room, CreatedAt
- Description
- **Manage panel:**
  - Status dropdown
  - Assign Staff dropdown
  - Remarks textarea
  - Update button
- Status timeline (updates list)

### 5. ReportsPage (`/reports`)
- Date range picker
- Category-wise BarChart
- Status-wise PieChart
- Summary table

### 6. ProfilePage (`/profile`)
- Name, Email, Role
- Logout button

### 7. NotFoundPage (`*`)
- "404 – Page not found"
- "Go to Dashboard" link