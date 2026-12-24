# CampusCare

CampusCare একটি ক্যাম্পাস-ভিত্তিক Complaint Management অ্যাপ, যেখানে শিক্ষার্থীরা সহজে তাদের সমস্যা (Electrical, Internet, Classroom, Washroom, Laboratory, Other) জমা দিতে পারে এবং Admin তা ট্র্যাক ও সমাধান করতে পারে।

## ✨ Features

### Student Panel
- Registration / Login
- Submit Complaint (Category, Room Number, Description, Image Upload)
- Track Complaint (Pending → In Progress → Resolved)
- Complaint History
- Notifications

### Admin Panel
- Admin Login
- View All Complaints
- Manage Complaints (Assign Staff, Update Status)
- View Reports

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Mobile App | Kotlin Multiplatform (KMP), Jetpack Compose / Compose Multiplatform |
| Networking | Ktor Client |
| Backend | Spring Boot 3.x, Spring Security (JWT) |
| Database | Firebase Firestore |
| Auth | Firebase Authentication |
| Storage | Firebase Storage |
| Notification | Firebase Cloud Messaging (FCM) |

## 📁 Project Structure

```
campuscare/
├── backend/          # Spring Boot REST API
├── shared/           # KMP shared module (domain + data)
├── androidApp/       # Android UI (Jetpack Compose)
├── iosApp/           # iOS UI
└── docs/             # Documentation
```

## 🚀 Getting Started

### Prerequisites
- JDK 17+
- Android Studio (latest)
- Xcode (iOS build-এর জন্য)
- Firebase project

### Backend Setup
```bash
cd backend
cp .env.example .env    # Firebase credentials বসান
./gradlew bootRun
```

### Android App
```bash
cd androidApp
./gradlew assembleDebug
```

### iOS App
```bash
cd iosApp
open iosApp.xcodeproj
```

## 📚 Documentation

- [Requirements](docs/02-requirements.md)
- [User Flows](docs/03-user-flows.md)
- [Architecture](docs/04-architecture.md)
- [Tech Stack](docs/05-tech-stack.md)
- [Database Design](docs/06-database-design.md)
- [API Spec](docs/07-api-spec.md)
- [UI Screens](docs/08-ui-screens.md)

## 🤝 Contributing
দেখুন [CONTRIBUTING.md](CONTRIBUTING.md)

## 📄 License
MIT License — দেখুন [LICENSE.md](LICENSE.md)