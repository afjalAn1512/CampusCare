# 01 – Admin Web User Flows

## 1. Login Flow
1. Admin `admin-web` খুলবে → `/login`
2. Email + Password দেবে
3. `POST /auth/login` → JWT + role
4. role == ADMIN হলে → `/dashboard`
5. role != ADMIN হলে → Error "Access denied"

## 2. Dashboard Flow
1. `/dashboard` লোড হবে
2. `GET /reports/summary` → Total, Pending, In Progress, Resolved
3. Recent complaints (সর্বশেষ ৫টি) দেখাবে
4. কার্ডে ক্লিক করলে filtered list-এ যাবে

## 3. Complaint Management Flow
1. `/complaints` → সব অভিযোগের তালিকা
2. Search bar (Room/Category/Student)
3. Filter: Category dropdown, Status chips
4. একটি row-তে ক্লিক → `/complaints/:id`
5. Detail page:
   - ছবি প্রিভিউ
   - Student info, Description, Location
   - Status dropdown (PENDING/IN_PROGRESS/RESOLVED)
   - Assign Staff dropdown
   - Remarks textarea
   - **Update** button → `PATCH /complaints/:id/status`
6. Update সফল হলে toast + list refresh

## 4. Assign Staff Flow
1. Detail page → Assign Staff dropdown
2. কর্মী নির্বাচন → `POST /complaints/:id/assign`
3. সফল হলে assignedStaff দেখাবে

## 5. Reports Flow
1. `/reports`
2. `GET /reports/summary`
3. Category-wise bar chart
4. Status-wise pie chart
5. Date range filter

## 6. Logout Flow
1. Profile menu → Logout
2. localStorage/cookie থেকে token মুছে ফেলা
3. `/login`-এ রিডাইরেক্ট

## Flow Diagram
```
[Login] → [Dashboard] → [Complaints List] → [Complaint Detail]
                │                                   │
                │                                   ├─ Update Status
                │                                   └─ Assign Staff
                └─▶ [Reports]

[Profile] → Logout → [Login]
```