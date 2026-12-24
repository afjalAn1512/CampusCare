# 12 – Testing Strategy

## Backend
| Type | Tool | Scope |
|------|------|-------|
| Unit | JUnit 5 + Mockito | Service layer |
| Integration | Spring Boot Test | Controller + Firestore emulator |
| API | Postman / REST Assured | Endpoints |

### Sample Test
```kotlin
@Test
fun `submit complaint returns 201`() {
    val request = ComplaintRequest("Electrical", "Fan", "desc", "301", null)
    mockMvc.perform(post("/api/complaints")
        .header("Authorization", "Bearer $studentToken")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated)
}
```

## App (KMP)
| Type | Tool |
|------|------|
| Unit (shared) | kotlin.test |
| UI (Android) | Compose UI Test |
| UI (iOS) | XCTest |

## Test Cases (মূল)
- Login সফল/ব্যর্থ
- Complaint submit (সব field সহ)
- Admin status update → Student notification
- Role mismatch → 403
- Invalid category → 400

## Coverage Target
- Backend: ≥ 70%
- Shared module: ≥ 60%