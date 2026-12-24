# 03 – User Flows

## 4.1 Student Complaint Submission Flow (10 ধাপ)

1. শিক্ষার্থী CampusCare App খুলবে।
2. Login করবে।
3. **Submit Complaint**-এ ক্লিক করবে।
4. **Category** নির্বাচন করবে – Electrical।
5. **Room Number** লিখবে – 301।
6. সমস্যার **ছবি Upload** করবে।
7. **Submit** করবে।
8. **Admin** Complaint দেখতে পাবে।
9. Admin **Status** পরিবর্তন করবে – In Progress অথবা Resolved।
10. শিক্ষার্থী নিজের অ্যাপে **Status** দেখতে পাবে।

### Flow Diagram
```
Student                App                  Backend              Admin
   │                    │                     │                   │
   │──Open App─────────▶│                     │                   │
   │──Login────────────▶│──POST /auth/login──▶│                   │
   │                    │◀──JWT token─────────│                   │
   │──Submit Complaint─▶│                     │                   │
   │  (Electrical, 301) │                     │                   │
   │──Upload Image─────▶│──POST /upload──────▶│                   │
   │                    │◀──imageUrl──────────│                   │
   │──Submit───────────▶│──POST /complaints──▶│                   │
   │                    │◀──complaintId───────│                   │
   │                    │                     │──Notify Admin────▶│
   │                    │                     │                   │──View Complaint
   │                    │                     │◀──PATCH status────│
   │                    │                     │──FCM Notify──────▶│ (Student)
   │◀──Status Update───│◀──GET /complaints/my│                   │
```

## 4.2 Admin Complaint Management Flow

1. Admin লগইন করবে।
2. Dashboard-এ মোট/Pending/In Progress/Resolved সংখ্যা দেখবে।
3. **All Complaints**-এ যাবে।
4. একটি অভিযোগে ট্যাপ করবে।
5. ছবি ও বিবরণ দেখবে।
6. **Assign Staff** করবে (ঐচ্ছিক)।
7. **Status** পরিবর্তন করবে।
8. **Remarks** লিখে **Update** করবে।
9. Student নোটিফিকেশন পাবে।

## 4.3 Registration Flow

1. Register স্ক্রিনে যাবে।
2. Name, Email, Phone, Password দেবে।
3. Firebase Auth-এ অ্যাকাউন্ট তৈরি হবে।
4. `users` collection-এ role=STUDENT সহ ডকুমেন্ট তৈরি হবে।
5. Login স্ক্রিনে রিডাইরেক্ট।

## 4.4 Notification Flow

1. Admin Status আপডেট করবে।
2. Backend `complaintUpdates`-এ রেকর্ড করবে।
3. FCM-এর মাধ্যমে Student-এর ডিভাইসে পুশ পাঠাবে।
4. Student নোটিফিকেশন ট্যাপ করলে Complaint Detail খুলবে।