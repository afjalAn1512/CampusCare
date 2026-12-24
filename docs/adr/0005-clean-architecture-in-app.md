# ADR 0005: Clean Architecture in App

## Status
Accepted

## Context
UI ও business logic আলাদা রাখা, টেস্টেবল করা দরকার।

## Decision
Presentation → Domain → Data লেয়ার; MVVM + UDF।

## Consequences
- ✅ টেস্টেবল, maintainable
- ⚠️ প্রাথমিক boilerplate বেশি