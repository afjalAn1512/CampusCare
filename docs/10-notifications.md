# 10 – Notifications (FCM)

## Setup
1. Firebase Console → Cloud Messaging সক্রিয়
2. Android: `google-services.json` → `androidApp/`
3. iOS: `GoogleService-Info.plist` → `iosApp/`
4. Backend: Firebase Admin SDK service account key

## Flow
```
Admin Status Update
   → Backend complaintUpdates-এ save
   → FCM Admin SDK → Student device token
   → Push notification
   → Tap → Complaint Detail screen
```

## Payload
```json
{
  "to": "<deviceToken>",
  "notification": {
    "title": "Complaint Update",
    "body": "Your complaint #C1023 is now In Progress"
  },
  "data": {
    "complaintId": "c1023",
    "status": "IN_PROGRESS"
  }
}
```

## Device Token Management
- App লগইনের পর FCM token নিয়ে `POST /users/device-token`-এ পাঠাবে
- Firestore `users/{uid}.fcmToken`-এ সংরক্ষণ
- Logout-এ token মুছে ফেলা

## Notification Types
| Event | Receiver | Message |
|-------|----------|---------|
| Status → IN_PROGRESS | Student | "Your complaint is being processed" |
| Status → RESOLVED | Student | "Your complaint has been resolved" |
| New complaint | Admin | "New complaint submitted" |