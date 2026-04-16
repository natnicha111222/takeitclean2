# Implementation Tasks — Foundation Unit

## Overview
Tasks สำหรับ setup project infrastructure ทั้ง frontend และ backend

**Derived From**:
- Design: 8 components, 6 entities, 6 Flyway migrations จาก `design/` folder
- Requirements: ไม่มี user stories (infrastructure unit)

**Strategy**: Layer-by-Layer (Backend scaffold → Frontend scaffold)
**Rationale**: Backend เป็น dependency หลัก ต้องมี API และ DB ก่อน frontend จึงจะ connect ได้

---

- [ ] 1. Backend Project Setup
  - [x] 1.1 สร้าง Spring Boot project และ configure dependencies
    - **Deps**: None | **Ref**: `design/implementation.md` — Backend Directory Structure
    - สร้าง Spring Boot project ด้วย Spring Initializr (Web, Security, JPA, MySQL, Validation)
    - เพิ่ม dependencies ใน pom.xml: JJWT, Flyway, SpringDoc OpenAPI, Lombok
    - สร้าง package structure: config/, common/, auth/, device/, technician/, settings/
    - สร้าง `TakeItCleanApplication.java`
  - [ ] 1.2 Configure application.yml
    - **Deps**: 1.1 | **Ref**: `design/implementation.md` — Environment Variables
    - สร้าง `application.yml` พร้อม datasource, JPA, JWT, server config
    - สร้าง `application-dev.yml` สำหรับ local development
    - กำหนด Flyway config: `spring.flyway.locations=classpath:db/migration`

- [ ] 2. Database Schema (Flyway Migrations)
  - [ ] 2.1 สร้าง Flyway migration scripts
    - **Deps**: 1.1, 1.2 | **Ref**: `design/data-model.md` — ทุก entity
    - สร้าง `V1__create_users_table.sql` — users table พร้อม indexes
    - สร้าง `V2__create_devices_table.sql` — devices table + FK
    - สร้าง `V3__create_air_quality_readings_table.sql` — readings table + composite index
    - สร้าง `V4__create_service_tickets_table.sql` — tickets table + FKs
    - สร้าง `V5__create_device_aliases_table.sql` — aliases table + unique constraint
    - สร้าง `V6__create_password_reset_tokens_table.sql` — reset tokens table
  - [ ] 2.2 สร้าง JPA Entity classes
    - **Deps**: 2.1 | **Ref**: `design/data-model.md` — ทุก entity
    - สร้าง `User.java` entity พร้อม @Entity, @Table, fields, relationships
    - สร้าง `Device.java` entity พร้อม DeviceStatus enum
    - สร้าง `AirQualityReading.java` entity พร้อม QualityLevel enum
    - สร้าง `ServiceTicket.java` entity พร้อม TicketStatus enum
    - สร้าง `DeviceAlias.java` entity
    - สร้าง `PasswordResetToken.java` entity

- [ ] 3. Shared Infrastructure (Backend)
  - [ ] 3.1 สร้าง ApiResponse wrapper
    - **Deps**: 1.1 | **Ref**: `design/implementation.md` — ApiResponse Wrapper
    - สร้าง `ApiResponse<T>.java` พร้อม static factory methods: `success()`, `error()`
    - สร้าง `ErrorCode.java` enum: SUCCESS, VALIDATION_001, AUTH_001, AUTH_002, AUTH_003, NOT_FOUND, CONFLICT_001, INTERNAL
  - [ ] 3.2 สร้าง Exception handling
    - **Deps**: 3.1 | **Ref**: `design/implementation.md` — GlobalExceptionHandler
    - สร้าง `AppException.java` base exception class
    - สร้าง `GlobalExceptionHandler.java` ด้วย @RestControllerAdvice
    - Handle: AppException, MethodArgumentNotValidException, Exception (fallback)
    - ทุก handler ต้อง return `ApiResponse.error()`
  - [ ] 3.3 สร้าง JWT utilities
    - **Deps**: 1.1 | **Ref**: `design/implementation.md` — JWT Filter
    - สร้าง `JwtUtil.java`: generateToken(), validateToken(), extractUsername(), extractRole()
    - สร้าง `JwtAuthFilter.java` extends OncePerRequestFilter
    - Filter ดึง token จาก Authorization header → validate → set SecurityContextHolder
    - เขียน unit test: `JwtUtilTest.java`
  - [ ] 3.4 Configure Spring Security
    - **Deps**: 3.3 | **Ref**: `design/implementation.md` — SecurityConfig
    - สร้าง `SecurityConfig.java` ด้วย @EnableWebSecurity
    - กำหนด public endpoints: POST /api/v1/auth/login, POST /api/v1/auth/forgot-password
    - กำหนด protected endpoints: ทุก route อื่น ต้องมี JWT
    - เพิ่ม JwtAuthFilter ใน filter chain
    - สร้าง `UserDetailsServiceImpl.java`
  - [ ] 3.5 Configure CORS
    - **Deps**: 3.4 | **Ref**: `design/implementation.md` — CorsConfig
    - สร้าง `CorsConfig.java` อนุญาต origin: http://localhost:4200
    - กำหนด allowed methods: GET, POST, PUT, DELETE, OPTIONS
    - กำหนด allowed headers: Authorization, Content-Type

- [ ] 4. Docker Setup (Backend)
  - [ ] 4.1 สร้าง docker-compose.yml
    - **Deps**: 1.2 | **Ref**: `design/implementation.md` — Docker Compose Setup
    - สร้าง `docker-compose.yml` สำหรับ MySQL 8.x service
    - กำหนด environment: MYSQL_DATABASE, MYSQL_USER, MYSQL_PASSWORD
    - กำหนด port mapping: 3306:3306
    - กำหนด volume สำหรับ data persistence

- [ ] 5. Frontend Project Setup
  - [ ] 5.1 สร้าง Angular project
    - **Deps**: None | **Ref**: `design/implementation.md` — Frontend Directory Structure
    - สร้าง Angular project: `ng new take-it-clean-frontend --routing --style=scss`
    - ติดตั้ง Angular Material: `ng add @angular/material`
    - สร้าง folder structure: core/, shared/, features/
    - สร้าง feature modules: auth, dashboard, history, technician, settings
  - [ ] 5.2 สร้าง Shared Models (TypeScript interfaces)
    - **Deps**: 5.1 | **Ref**: `design/data-model.md` + `foundation.md` — Shared Types
    - สร้าง `src/app/shared/models/api-response.model.ts`
    - สร้าง `src/app/shared/models/user.model.ts` (AuthUser, JwtPayload)
    - สร้าง `src/app/shared/models/device.model.ts` (Device, DeviceStatus, QualityLevel)
    - สร้าง `src/app/shared/models/ticket.model.ts` (ServiceTicket, TicketStatus)
    - สร้าง `src/app/shared/models/index.ts` (re-export ทั้งหมด)
  - [ ] 5.3 สร้าง HTTP Interceptor
    - **Deps**: 5.2 | **Ref**: `design/implementation.md` — HTTP Interceptor
    - สร้าง `core/interceptors/http.interceptor.ts`
    - เพิ่ม Authorization header จาก localStorage
    - Handle 401 → logout + redirect to /login
    - Handle network errors → show error notification
  - [ ] 5.4 สร้าง Auth Guard และ Route configuration
    - **Deps**: 5.3 | **Ref**: `design/implementation.md` — Frontend Directory Structure
    - สร้าง `core/guards/auth.guard.ts` — redirect to /login ถ้าไม่มี token
    - สร้าง `core/guards/role.guard.ts` — redirect ถ้า role ไม่ตรง
    - สร้าง `app.routes.ts` พร้อม lazy-loaded routes และ canActivate guards
    - กำหนด routes: /login, /dashboard, /history, /technician, /settings
  - [ ] 5.5 Configure environments
    - **Deps**: 5.1 | **Ref**: `design/implementation.md` — Frontend Environment Variables
    - สร้าง `environments/environment.ts`: `{ production: false, apiUrl: 'http://localhost:8080/api/v1' }`
    - สร้าง `environments/environment.prod.ts`: `{ production: true, apiUrl: '/api/v1' }`

- [ ] 6. Verification
  - [ ] 6.1 ทดสอบ backend startup และ DB connection
    - **Deps**: 2.1, 3.5, 4.1 | **Ref**: `design/implementation.md` — Backend Setup
    - รัน `docker-compose up -d` เพื่อ start MySQL
    - รัน `mvn spring-boot:run` ตรวจสอบ Flyway migrations รันสำเร็จ
    - ตรวจสอบ tables ถูกสร้างครบ 6 tables
    - เปิด Swagger UI: http://localhost:8080/swagger-ui.html
  - [ ] 6.2 ทดสอบ frontend startup
    - **Deps**: 5.4, 5.5 | **Ref**: `design/implementation.md` — Frontend Setup
    - รัน `ng serve` ตรวจสอบ compile ไม่มี error
    - เปิด http://localhost:4200 ตรวจสอบ app โหลดได้
    - ตรวจสอบ route /login redirect ถูกต้อง
  - [ ] 6.3 รัน unit tests
    - **Deps**: 3.3, 5.3 | **Ref**: `design/implementation.md` — Testing
    - รัน `mvn test` ตรวจสอบ JwtUtilTest ผ่าน
    - รัน `ng test --watch=false` ตรวจสอบ interceptor spec ผ่าน

---

## Task Summary

| Task | Title | Dependencies | Status |
|------|-------|--------------|--------|
| 1.1 | สร้าง Spring Boot project | None | [ ] |
| 1.2 | Configure application.yml | 1.1 | [ ] |
| 2.1 | Flyway migration scripts | 1.1, 1.2 | [ ] |
| 2.2 | JPA Entity classes | 2.1 | [ ] |
| 3.1 | ApiResponse wrapper | 1.1 | [ ] |
| 3.2 | Exception handling | 3.1 | [ ] |
| 3.3 | JWT utilities | 1.1 | [ ] |
| 3.4 | Spring Security config | 3.3 | [ ] |
| 3.5 | CORS config | 3.4 | [ ] |
| 4.1 | docker-compose.yml | 1.2 | [ ] |
| 5.1 | สร้าง Angular project | None | [ ] |
| 5.2 | Shared Models | 5.1 | [ ] |
| 5.3 | HTTP Interceptor | 5.2 | [ ] |
| 5.4 | Auth Guard + Routes | 5.3 | [ ] |
| 5.5 | Configure environments | 5.1 | [ ] |
| 6.1 | ทดสอบ backend startup | 2.1, 3.5, 4.1 | [ ] |
| 6.2 | ทดสอบ frontend startup | 5.4, 5.5 | [ ] |
| 6.3 | รัน unit tests | 3.3, 5.3 | [ ] |

---

## Design Coverage

**Components**: 8 components → Tasks 1.1, 3.1, 3.2, 3.3, 3.4, 3.5, 5.3, 5.4
**Entities**: 6 entities → Tasks 2.1, 2.2
**Endpoints**: 0 (Foundation ไม่มี business endpoints)
**Integrations**: MySQL → Tasks 2.1, 4.1, 6.1

---

## Definition of Done

- [ ] Code written and follows standards (Layered Architecture)
- [ ] Unit tests written and passing (JwtUtil, HTTP Interceptor)
- [ ] Backend starts ไม่มี error, Flyway migrations รันสำเร็จ
- [ ] Frontend compiles ไม่มี error, routes ทำงานถูกต้อง
- [ ] Swagger UI เข้าถึงได้

---

## Execution Waves

| Wave | Tasks | Dependencies Resolved | Parallel |
|------|-------|-----------------------|----------|
| 1 | 1.1, 5.1 | None | Yes |
| 2 | 1.2, 3.1, 3.3, 5.2, 5.5 | Wave 1 | Yes |
| 3 | 2.1, 3.2, 3.3→3.4, 4.1, 5.3 | Wave 2 | Yes |
| 4 | 2.2, 3.5, 5.4 | Wave 3 | Yes |
| 5 | 6.1, 6.2 | Wave 4 | Yes |
| 6 | 6.3 | Wave 5 | No |

### File Ownership Per Wave

**Wave 1**:
- Task 1.1: `take-it-clean-backend/` (ทั้งหมด)
- Task 5.1: `take-it-clean-frontend/` (ทั้งหมด)

**Wave 2**:
- Task 1.2: `backend/src/main/resources/application.yml`
- Task 3.1: `backend/src/main/java/.../common/response/`, `common/exception/ErrorCode.java`
- Task 3.3: `backend/src/main/java/.../common/security/JwtUtil.java`, `JwtAuthFilter.java`
- Task 5.2: `frontend/src/app/shared/models/`
- Task 5.5: `frontend/src/environments/`

**Wave 3**:
- Task 2.1: `backend/src/main/resources/db/migration/`
- Task 3.2: `backend/src/main/java/.../common/exception/`
- Task 3.4: `backend/src/main/java/.../config/SecurityConfig.java`, `UserDetailsServiceImpl.java`
- Task 4.1: `backend/docker-compose.yml`
- Task 5.3: `frontend/src/app/core/interceptors/`

**Wave 4**:
- Task 2.2: `backend/src/main/java/.../common/entity/` หรือ entity classes ใน package ของแต่ละ module
- Task 3.5: `backend/src/main/java/.../config/CorsConfig.java`
- Task 5.4: `frontend/src/app/core/guards/`, `frontend/src/app/app.routes.ts`
