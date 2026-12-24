# 09 – Authentication & Authorization

## Flow
1. App → Firebase Auth (email/password) → ID Token
2. App → Spring Boot `/auth/login` → Backend JWT
3. পরবর্তী প্রতিটি request-এ `Authorization: Bearer <JWT>`
4. Backend JwtFilter → token verify → SecurityContext-এ role বসায়

## JWT Claims
```json
{
  "sub": "uid123",
  "role": "STUDENT",
  "iat": 1700000000,
  "exp": 1700086400
}
```

## Role-Based Access
| Endpoint | STUDENT | ADMIN |
|----------|---------|-------|
| POST /complaints | ✅ | ❌ |
| GET /complaints/my | ✅ | ❌ |
| GET /complaints | ❌ | ✅ |
| PATCH /complaints/{id}/status | ❌ | ✅ |
| POST /complaints/{id}/assign | ❌ | ✅ |
| GET /reports/summary | ❌ | ✅ |

## Password Policy
- সর্বনিম্ন ৮ অক্ষর
- Firebase Auth-এ hash করা

## Token Expiry
- Access token: 24 ঘণ্টা
- Refresh token: 7 দিন (ঐচ্ছিক)

## Security Considerations
- HTTPS বাধ্যতামূলক
- Token local storage-এ encrypted
- Logout-এ token মুছে ফেলা
- Admin অ্যাকাউন্ট ম্যানুয়ালি তৈরি (register-এ role ADMIN দেওয়া যাবে না)