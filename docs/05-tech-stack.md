# 05 – Technology Stack

## Frontend (KMP)
| স্তর | প্রযুক্তি | কারণ |
|------|-----------|------|
| Framework | Kotlin Multiplatform | একই লজিক Android/iOS-এ |
| UI (Android) | Jetpack Compose | Declarative UI |
| UI (iOS) | Compose Multiplatform | KMP-এর সাথে একীভূত |
| Networking | Ktor Client | KMP-সাপোর্টেড |
| Serialization | kotlinx.serialization | JSON |
| Local Storage | SQLDelight / DataStore | Cache |
| Image | Coil | ছবি লোড |
| Push | FCM | নোটিফিকেশন |
| Navigation | Compose Navigation / Voyager | স্ক্রিন নেভিগেশন |

## Backend
| স্তর | প্রযুক্তি |
|------|-----------|
| Framework | Spring Boot 3.x (Kotlin/Java 17) |
| Security | Spring Security + JWT |
| ORM/DB Access | Firebase Admin SDK (Firestore) |
| Validation | Jakarta Validation |
| API Docs | Springdoc OpenAPI |
| Notification | FCM Admin SDK |

## Database
| স্তর | প্রযুক্তি |
|------|-----------|
| Primary DB | Firebase Firestore |
| Auth | Firebase Authentication |
| Storage | Firebase Storage |
| Security | Firestore Security Rules |

## DevOps
- Build: Gradle (KTS)
- CI/CD: GitHub Actions
- Hosting: Render / Railway / AWS EC2
- VCS: Git + GitHub
- Testing: JUnit, Kotlin Test

## Version Matrix
| Component | Version |
|-----------|---------|
| Kotlin | 2.0+ |
| Spring Boot | 3.2+ |
| JDK | 17 |
| Compose | 1.6+ |
| Ktor | 2.3+ |