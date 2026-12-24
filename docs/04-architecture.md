# 04 – System Architecture

## High-Level Architecture

```
┌─────────────────────────────────────────────────────┐
│                  KMP Client (App)                    │
│  ┌───────────────────────────────────────────────┐  │
│  │  Presentation (Compose UI + ViewModel)        │  │
│  ├───────────────────────────────────────────────┤  │
│  │  Domain (UseCases, Models)                    │  │
│  ├───────────────────────────────────────────────┤  │
│  │  Data (Repository, Ktor API, Local DB)        │  │
│  └───────────────────────────────────────────────┘  │
└───────────────────────┬─────────────────────────────┘
                        │ HTTPS / REST + JWT
┌───────────────────────▼─────────────────────────────┐
│              Spring Boot Backend                     │
│  Controller → Service → Repository                   │
│  Security (JWT) │ Validation │ Exception Handling   │
└───────────────────────┬─────────────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        ▼               ▼               ▼
   Firestore      Firebase Storage   FCM
```

## App Architecture (Clean + MVVM + UDF)

```
shared/commonMain/
├── domain/
│   ├── model/          Complaint, User, ComplaintUpdate
│   ├── repository/     ComplaintRepository (interface)
│   └── usecase/        SubmitComplaint, GetMyComplaints
├── data/
│   ├── remote/         Ktor ApiService, DTOs
│   ├── local/          SQLDelight / DataStore
│   └── repository/     ComplaintRepositoryImpl
└── presentation/       Shared ViewModels

androidApp/ui/
├── login/  home/  submit/  track/
iosApp/
```

### Layer Responsibilities
| Layer | দায়িত্ব |
|-------|---------|
| Presentation | UI রেন্ডার, user event handle, state |
| Domain | Business rules, use cases |
| Data | API call, cache, mapping |

### Unidirectional Data Flow
```
UI Event → ViewModel → UseCase → Repository → API
                ↑                              │
                └────── StateFlow ◀────────────┘
```

## Backend Architecture (Layered)

```
com.campuscare
├── config/          SecurityConfig, FirebaseConfig, CORS
├── controller/      AuthController, ComplaintController, AdminController
├── service/         AuthService, ComplaintService, NotificationService
├── repository/      FirestoreComplaintRepository
├── model/           Entity/Document
├── dto/             Request/Response DTOs
├── security/        JwtFilter, JwtUtil
├── exception/       GlobalExceptionHandler
└── util/            Mapper
```

## Authentication Architecture
```
App → Firebase Auth (login) → ID Token
App → Spring Boot API (Bearer token)
Backend → Token verify → Role check
```

## Architecture Decisions
- **Backend-centric** — সব business logic Backend-এ, App শুধু REST API ব্যবহার করে
- **Clean Architecture (App)** — টেস্টেবল, platform-independent
- **Layered (Backend)** — ছোট-মাঝারি স্কেলে pragmatic

ADR দেখুন: `docs/adr/`