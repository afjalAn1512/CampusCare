# 06 – Database Design

## Firestore Collections

### `users`
| Field | Type | Description |
|-------|------|-------------|
| userId | String (PK) | Firebase UID |
| name | String | নাম |
| email | String | ইমেইল |
| phone | String | মোবাইল |
| role | String | STUDENT / ADMIN |
| createdAt | Timestamp | |

### `complaints`
| Field | Type | Description |
|-------|------|-------------|
| complaintId | String (PK) | Auto ID |
| userId | String (FK) | Student |
| category | String | Electrical, Internet... |
| title | String | শিরোনাম |
| description | String | বিবরণ |
| imageUrl | String | Storage URL |
| location | String | Room Number |
| status | String | PENDING / IN_PROGRESS / RESOLVED |
| assignedStaff | String? | Staff |
| createdAt | Timestamp | |

### `complaintUpdates`
| Field | Type | Description |
|-------|------|-------------|
| updateId | String (PK) | |
| complaintId | String (FK) | |
| adminId | String (FK) | |
| status | String | |
| remarks | String | |
| updatedAt | Timestamp | |

### `notifications`
| Field | Type | Description |
|-------|------|-------------|
| notificationId | String (PK) | |
| userId | String (FK) | |
| complaintId | String | |
| message | String | |
| isRead | Boolean | |
| createdAt | Timestamp | |

## Relationships
```
users (1) ──────< (N) complaints
complaints (1) ──< (N) complaintUpdates
users (ADMIN) (1) ──< (N) complaintUpdates
users (1) ──────< (N) notifications
```

## Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAuth() { return request.auth != null; }
    function isAdmin() {
      return isAuth() &&
        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
    }
    function isOwner(uid) { return isAuth() && request.auth.uid == uid; }

    match /users/{uid} {
      allow read: if isOwner(uid) || isAdmin();
      allow create: if isAuth() && request.auth.uid == uid;
      allow update: if isOwner(uid) || isAdmin();
      allow delete: if isAdmin();
    }
    match /complaints/{id} {
      allow read: if isAuth() && (resource.data.userId == request.auth.uid || isAdmin());
      allow create: if isAuth() && request.resource.data.userId == request.auth.uid
                    && request.resource.data.status == 'PENDING';
      allow update: if isAdmin();
      allow delete: if isAdmin();
    }
    match /complaintUpdates/{id} {
      allow read: if isAuth();
      allow write: if isAdmin();
    }
    match /notifications/{id} {
      allow read: if isAuth() && resource.data.userId == request.auth.uid;
      allow write: if isAdmin();
    }
  }
}
```

## Indexes
- `complaints`: (userId ASC, createdAt DESC)
- `complaints`: (status ASC, createdAt DESC)
- `complaints`: (category ASC, status ASC)
- `complaintUpdates`: (complaintId ASC, updatedAt DESC)