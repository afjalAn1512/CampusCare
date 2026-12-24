# 08 – UI Screen Design

## Screen Flow

```
[Splash] → [Login/Register]
   ├─▶ Student: [Home] → [Submit] / [My Complaints] → [Detail]
   │                    → [Notifications] / [Profile]
   └─▶ Admin: [Dashboard] → [All Complaints] → [Detail + Update]
                          → [Reports] / [Profile]
```

## Student Screens

### 1. Splash
- লোগো + "CampusCare"
- ২ সেকেন্ড পর Login/Home

### 2. Login / Register
- Email, Password, Login button
- Register link → Name, Email, Phone, Password

### 3. Home
- Greeting, "+ Submit Complaint" button
- Recent complaints list (Status badge)

### 4. Submit Complaint
- Category dropdown (Electrical, Internet, Classroom, Washroom, Laboratory, Other)
- Title, Description, Room Number
- Upload Image (camera/gallery)
- Submit button

### 5. My Complaints
- Filter chips: All / Pending / In Progress / Resolved
- Cards: Category, Room, Title, Status, Date

### 6. Complaint Detail / Track
- Image preview
- Category, Room, Description
- Status timeline (Submitted → In Progress → Resolved)
- Admin remarks

### 7. Notifications
- List: Complaint ID, new status, time

### 8. Profile
- Name, Email, Phone, Role, Logout

## Admin Screens

### 1. Dashboard
- Cards: Total, Pending, In Progress, Resolved
- Recent complaints

### 2. All Complaints
- Search bar, Category dropdown, Status chips
- Cards with student name

### 3. Complaint Detail + Manage
- Image, student info, description
- Status dropdown
- Assign Staff dropdown
- Remarks field
- Update button

### 4. Assign Staff
- Staff list (department-wise)

### 5. Reports
- Category-wise chart
- Status breakdown
- Date filter

### 6. Profile
- Admin info, Logout

## Design Guidelines
| উপাদান | মান |
|--------|-----|
| Primary Color | #1E88E5 |
| Secondary | #43A047 |
| Pending | #FB8C00 |
| In Progress | #1E88E5 |
| Resolved | #43A047 |
| Typography | Material 3 (Roboto) |
| Spacing | 8dp grid |
| Navigation | Bottom Navigation (Student), Navigation Drawer (Admin) |