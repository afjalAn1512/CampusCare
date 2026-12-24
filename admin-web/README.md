# CampusCare Admin Web Panel (React Native for Web)

Web-based Admin Management Panel for CampusCare, built with **Expo + Expo Router + React Native for Web (`react-native-web`)**.

## Tech Stack
- **Framework**: React Native for Web (`expo`, `expo-router`, `react-native-web`)
- **Language**: TypeScript
- **Server State**: TanStack React Query
- **Auth State**: Zustand (persisted in `localStorage`)
- **HTTP Client**: Axios (JWT Bearer interceptor)

## Prerequisites
- Node.js 18+
- Backend API running at `http://localhost:8080/api` (`backend/`)

## Setup & Run Locally
```powershell
cd admin-web
Copy-Item .env.example .env
npm.cmd install --legacy-peer-deps
npm.cmd run dev
# Opens at http://localhost:8081
```

## Type-check & Production Web Build
```powershell
npm.cmd run typecheck
npm.cmd run build
# Static SPA output generated in admin-web/dist/
```

## Environment Variables
| Variable | Default | Description |
|----------|---------|-------------|
| `EXPO_PUBLIC_API_BASE_URL` | `http://localhost:8080/api` | Spring Boot Backend API base URL |
| `EXPO_PUBLIC_APP_NAME` | `CampusCare Admin` | Header title |
