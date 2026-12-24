# 13 – Security

## Authentication
- Firebase Auth (email/password)
- JWT (Spring Security)
- Password: min 8 chars, hashed

## Authorization
- Role-based: STUDENT / ADMIN
- Firestore Security Rules
- Backend endpoint-level @PreAuthorize

## Data Protection
- HTTPS only
- Firestore rules: owner/admin only
- Image upload: size limit 5MB, MIME check
- JWT secret environment variable-এ

## Common Threats ও প্রতিকার
| Threat | Mitigation |
|--------|-----------|
| Unauthorized access | JWT + role check |
| IDOR (অন্যের complaint দেখা) | owner check in service |
| File upload abuse | size + type validation |
| Token theft | short expiry, HTTPS |
| SQL/NoSQL injection | parameterized queries |

## Checklist
- [ ] Firestore rules deploy করা
- [ ] Admin role ম্যানুয়ালি assign
- [ ] `.env` gitignore-এ
- [ ] Service account key সুরক্ষিত
- [ ] Rate limiting (ঐচ্ছিক)