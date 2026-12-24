# 07 – REST API Specification

Base URL: `https://api.campuscare.example.com/api`
Auth: `Authorization: Bearer <JWT>`

## Auth

### POST `/auth/register`
Request:
```json
{ "name": "Rahim", "email": "rahim@campus.edu", "phone": "017...", "password": "secret" }
```
Response `201`:
```json
{ "userId": "uid123", "name": "Rahim", "email": "rahim@campus.edu", "role": "STUDENT" }
```

### POST `/auth/login`
Request:
```json
{ "email": "rahim@campus.edu", "password": "secret" }
```
Response `200`:
```json
{ "token": "eyJhbGci...", "role": "STUDENT", "userId": "uid123" }
```

## Complaints (Student)

### POST `/complaints`
Request:
```json
{
  "category": "Electrical",
  "title": "Fan not working",
  "description": "Room 301 fan is not working since morning",
  "location": "301",
  "imageUrl": "https://storage.../img.jpg"
}
```
Response `201`:
```json
{ "complaintId": "c1023", "status": "PENDING", "createdAt": "2024-12-12T10:00:00Z" }
```

### GET `/complaints/my?status=PENDING`
Response `200`:
```json
[
  { "complaintId": "c1023", "category": "Electrical", "location": "301",
    "title": "Fan not working", "status": "IN_PROGRESS", "createdAt": "..." }
]
```

### GET `/complaints/{id}`
Response `200`:
```json
{
  "complaintId": "c1023", "userId": "uid123", "category": "Electrical",
  "title": "Fan not working", "description": "...", "imageUrl": "...",
  "location": "301", "status": "IN_PROGRESS", "assignedStaff": "Karim",
  "createdAt": "...",
  "updates": [
    { "updateId": "u1", "status": "IN_PROGRESS", "remarks": "Electrician assigned", "updatedAt": "..." }
  ]
}
```

### POST `/upload`
Multipart: `file` → Response: `{ "imageUrl": "https://..." }`

## Admin

### GET `/complaints?category=&status=&q=`
Response `200`: array of complaints (সব student-এর)

### PATCH `/complaints/{id}/status`
Request:
```json
{ "status": "IN_PROGRESS", "remarks": "Electrician assigned" }
```
Response `200`:
```json
{ "complaintId": "c1023", "status": "IN_PROGRESS", "updatedAt": "..." }
```

### POST `/complaints/{id}/assign`
Request:
```json
{ "staffName": "Karim", "staffPhone": "018..." }
```

### GET `/reports/summary`
Response `200`:
```json
{ "total": 25, "pending": 10, "inProgress": 8, "resolved": 7,
  "byCategory": { "Electrical": 12, "Internet": 6 } }
```

## Error Format
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request",
  "message": "Category is required", "path": "/api/complaints" }
```

## Status Codes
| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 400 | Validation error |
| 401 | Unauthorized |
| 403 | Forbidden (role mismatch) |
| 404 | Not found |
| 500 | Server error |