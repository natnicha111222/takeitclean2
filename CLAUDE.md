# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Take It Clean** is an air quality monitoring application with:
- **Backend**: Spring Boot 3.2.5 + Java 17, REST API at `http://localhost:8080/api/v1`
- **Frontend**: Angular 17 (standalone components) with Tailwind CSS + Chart.js, with Capacitor for mobile (Android/iOS)
- **Database**: MySQL 8 managed via Flyway migrations

## Backend Commands

All commands run from `take-it-clean-backend/`:

```bash
# Start MySQL via Docker
docker-compose up -d

# Run the application
./mvnw spring-boot:run

# Build (skip tests)
./mvnw package -DskipTests

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=AuthServiceTest

# Run a single test method
./mvnw test -Dtest=AuthServiceTest#methodName
```

Swagger UI is available at `http://localhost:8080/swagger-ui.html` when running.

## Frontend Commands

All commands run from `take-it-clean-frontend/`:

```bash
# Dev server (http://localhost:4200)
npm start

# Build for production
npm run build

# Run tests (Karma/Jasmine)
npm test

# Build + sync Capacitor for mobile
npm run cap:build

# Open in Android Studio
npm run cap:android
```

## Architecture

### Backend Package Structure

Each domain (`auth`, `device`, `settings`, `technician`) follows a vertical-slice layout: `controller/` → `service/` → `repository/` → `dto/`. Shared infrastructure lives in:

- `common/entity/` — all JPA entities (`User`, `Device`, `AirQualityReading`, `ServiceTicket`, `DeviceAlias`, `PasswordResetToken`)
- `common/security/` — `JwtUtil` and `JwtAuthFilter` (stateless JWT, injected before `UsernamePasswordAuthenticationFilter`)
- `common/exception/` — `AppException` + `GlobalExceptionHandler`; error codes are constants in `ErrorCode`
- `common/response/` — generic `ApiResponse<T>` wrapper (all endpoints return this)
- `config/` — `SecurityConfig` (stateless, JWT), `CorsConfig`, `OpenApiConfig`

**Public endpoints** (no JWT required): `POST /auth/login`, `POST /auth/forgot-password`, `POST /auth/reset-password`, `POST /sensor/data`, Swagger UI, and `/actuator/health`.

**User roles**: `USER` and `TECHNICIAN` (enforced via `@EnableMethodSecurity` + method-level annotations).

**Sensor pipeline**: IoT devices POST raw values (0–1000) to `/sensor/data`. `SensorDataProcessor` converts raw → percentage and assigns `QualityLevel` (`EXCELLENT` ≥70%, `MODERATE` ≥40%, `POOR` <40%).

**Database**: Schema is managed entirely by Flyway (`V1`–`V7` in `src/main/resources/db/migration/`). `ddl-auto` is set to `validate` — never modify the schema directly, always add a new migration file.

### Frontend Structure

```
src/app/
  core/
    guards/       # authGuard (JWT presence), roleGuard (USER vs TECHNICIAN)
    interceptors/ # httpInterceptor: attaches Bearer token, redirects to /login on 401
  features/
    auth/         # login, forgot-password + AuthService
    dashboard/    # device listing + DeviceService
    history/      # air quality history + HistoryService
    settings/     # device management + SettingsService
    technician/   # service tickets + TicketService (TECHNICIAN role only)
  shared/
    models/       # TypeScript interfaces mirroring backend DTOs
```

All routes lazy-load standalone components. Auth state is stored in `localStorage` (`access_token`, `user_role`, `username`). The `httpInterceptor` is a functional interceptor (not class-based) registered in `app.config.ts`.

The `environment.ts` `apiUrl` points to `http://localhost:8080/api/v1`. For production, update `environment.prod.ts`.

## Configuration

Backend reads `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` from environment variables with defaults suitable for local development. The `docker-compose.yml` starts MySQL with database `takeitclean`, user `takeitclean`, password `takeitclean123` — the default `application.yml` connects as `root/password`, so set `DB_USERNAME=takeitclean DB_PASSWORD=takeitclean123` or adjust accordingly.

## Testing Notes

The backend test suite mixes three styles:
- **Unit tests** (`AuthServiceTest`, `TicketServiceTest`, `SensorDataProcessorTest`) — use Mockito
- **Property-based tests** (`SensorDataProcessorPropertyTest`, `TicketStatusPropertyTest`) — use jqwik
- **Integration tests** (`AuthIntegrationTest`, `SensorDataIntegrationTest`, `TicketIntegrationTest`) — require a running MySQL instance