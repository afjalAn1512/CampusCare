# CampusCare Backend

Spring Boot 3.x (Kotlin) REST API backed by Firebase (Authentication, Cloud Firestore, Storage, and Cloud Messaging).

## Prerequisites
- JDK 17+
- Firebase project with:
  - **Authentication** (Email/Password enabled)
  - **Cloud Firestore** (deploy `firebase/firestore.rules` and `firebase/firestore.indexes.json`)
  - **Firebase Storage** (bucket initialized)
  - **Cloud Messaging (FCM)**
  - **Service Account JSON** downloaded from Firebase Console → Project Settings → Service Accounts

## Setup
```bash
cd backend
cp .env.example .env
# Edit .env with FIREBASE_CREDENTIALS, FIREBASE_STORAGE_BUCKET, FIREBASE_API_KEY, and JWT_SECRET
```

## Run Locally
```bash
# macOS / Linux
./gradlew bootRun

# Windows (PowerShell)
.\gradlew.bat bootRun
```
Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

## Environment Variables
| Variable | Description |
|----------|-------------|
| `FIREBASE_CREDENTIALS` | Path to Firebase service account JSON file |
| `FIREBASE_STORAGE_BUCKET` | Firebase Storage bucket name |
| `FIREBASE_API_KEY` | Firebase Web API Key (for email/password login) |
| `JWT_SECRET` | Secret key (≥ 32 chars) for signing JWTs |
| `JWT_EXPIRATION_MS` | Access token TTL in ms (default: `86400000` = 24h) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins (default: `http://localhost:5173,http://localhost:3000`) |
| `SERVER_PORT` | HTTP port (default: `8080`) |

## Endpoints
See [API Spec](../docs/07-api-spec.md) and Swagger UI (`/swagger-ui.html`).

## Build & Test
```bash
./gradlew test
./gradlew bootJar
```
