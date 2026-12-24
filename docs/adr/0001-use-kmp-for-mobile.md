# ADR 0001: Use Kotlin Multiplatform for Mobile

## Status
Accepted

## Context
Android ও iOS উভয় প্ল্যাটফর্মে অ্যাপ দরকার, কিন্তু টিম ছোট।

## Decision
Kotlin Multiplatform ব্যবহার করা হবে; business logic shared, UI platform-specific (Compose/CMP)।

## Consequences
- ✅ কোড ডুপ্লিকেশন কম
- ✅ একই domain/data লজিক
- ⚠️ iOS টুলচেইন শেখার প্রয়োজন