# 11 – Deployment

## Backend
### Local
```bash
cd backend
./gradlew bootRun
```

### Production (Render/Railway)
- Build: `./gradlew bootJar`
- Start: `java -jar build/libs/campuscare.jar`
- Environment variables:
  - `FIREBASE_CREDENTIALS` (JSON path)
  - `JWT_SECRET`
  - `FCM_SERVER_KEY`

### Docker
```dockerfile
FROM openjdk:17-slim
COPY build/libs/campuscare.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## Android
```bash
cd androidApp
./gradlew assembleRelease
```
- `google-services.json` যুক্ত করুন
- Play Console-এ আপলোড

## iOS
- Xcode → Archive → App Store Connect

## Firebase
1. Project তৈরি
2. Authentication (Email/Password) সক্রিয়
3. Firestore তৈরি + Security Rules deploy
4. Storage সক্রিয়
5. Cloud Messaging সক্রিয়

## CI/CD (GitHub Actions)
```yaml
name: Build
on: [push]
jobs:
  backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '17' }
      - run: cd backend && ./gradlew build
  android:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - run: cd androidApp && ./gradlew assembleDebug
```