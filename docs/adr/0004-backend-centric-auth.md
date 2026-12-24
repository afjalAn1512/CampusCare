# ADR 0004: Backend-Centric Authentication

## Status
Accepted

## Context
Role-based access ও business logic এক জায়গায় রাখা দরকার।

## Decision
App শুধু Spring Boot REST API ব্যবহার করবে; Firebase Auth শুধু identity provider।

## Consequences
- ✅ Security এক জায়গায়
- ✅ App lightweight
- ⚠️ Backend availability-র উপর নির্ভরতা