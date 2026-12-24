# 02 – Requirements

## Functional Requirements

### Student
| ID | Requirement |
|----|-------------|
| S1 | ইমেইল/পাসওয়ার্ড দিয়ে রেজিস্ট্রেশন ও লগইন |
| S2 | Category নির্বাচন করে অভিযোগ জমা দেওয়া |
| S3 | Room Number ও Description দেওয়া |
| S4 | সমস্যার ছবি আপলোড করা |
| S5 | নিজের সব অভিযোগের তালিকা দেখা |
| S6 | প্রতিটি অভিযোগের Status (Pending/In Progress/Resolved) দেখা |
| S7 | Status পরিবর্তনের নোটিফিকেশন পাওয়া |

### Admin
| ID | Requirement |
|----|-------------|
| A1 | Admin লগইন |
| A2 | সব অভিযোগের তালিকা দেখা (filter/search সহ) |
| A3 | অভিযোগের বিস্তারিত ও ছবি দেখা |
| A4 | Status পরিবর্তন করা |
| A5 | Staff Assign করা |
| A6 | Remarks যোগ করা |
| A7 | Category/Status-wise রিপোর্ট দেখা |

## Non-Functional Requirements

| ID | Requirement |
|----|-------------|
| N1 | App response time < 2s (সাধারণ নেটওয়ার্কে) |
| N2 | Password salted hash-এ সংরক্ষিত (Firebase Auth) |
| N3 | Role-based access control (Security Rules + JWT) |
| N4 | ছবির সর্বোচ্চ সাইজ 5 MB |
| N5 | Offline-এ জমা দেওয়া অভিযোগ পরে sync হবে (ঐচ্ছিক) |
| N6 | বাংলা ও ইংরেজি ভাষা সাপোর্ট (ঐচ্ছিক) |
| N7 | 99% uptime (backend hosting) |

## Complaint Categories
| Category | সমস্যা |
|----------|--------|
| Electrical | Fan, Light নষ্ট |
| Internet | Wi-Fi সমস্যা |
| Classroom | বেঞ্চ, চেয়ার সমস্যা |
| Washroom | পানি বা পরিচ্ছন্নতা |
| Laboratory | Lab Equipment সমস্যা |
| Other | অন্যান্য সমস্যা |

## Status Lifecycle
```
PENDING ──▶ IN_PROGRESS ──▶ RESOLVED
   │             │
   └─────────────┴──▶ (Admin যেকোনো সময় পরিবর্তন করতে পারে)
```