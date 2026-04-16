# Implementation Tasks — Take it Clean (Comprehensive)

## Overview
Tasks ครอบคลุมทุก unit: Foundation, Auth, Device Monitoring, Technician Management, Settings

**Derived From**:
- Requirements: 18 user stories จาก `requirements.md`
- Design: 10 components, 6 entities, 22 endpoints จาก `design/`

**Strategy**: Layer-by-Layer ตาม dependency order (Foundation → Auth → Device → Technician → Settings)
**Rationale**: แต่ละ unit ขึ้นกับ unit ก่อนหน้า ต้องทำตามลำดับ

---

- [x] 1. Foundation — Project Setup
  - [x] 1.1 สร้าง Spring Boot project และ configure dependencies
    - **Deps**: None | **Ref**: `design/implementation.md` (Foundation)
    - สร้าง Spring Boot project: Web, Security, JPA, MySQL, Validation, Actuator
    - เพิ่ม pom.xml: JJWT, Flyway, SpringDoc OpenAPI, Lombok, jqwik (test)
    - สร้าง package structure: config/, common/, auth/, device/, technician/, settings/
  - [x] 1.2 สร้าง Angular project และ configure dependencies
    - **Deps**: None | **Ref**: `design/implementation.md` (Foundation)
    - `ng new take-it-clean-frontend --routing --style=scss`
    - ติดตั้ง Tailwind CSS, Chart.js, ng2-charts
    - สร้าง folder structure: core/, shared/, features/
  - [x] 1.3 Configure application.yml และ environments
    - **Deps**: 1.1, 1.2 | **Ref**: `design/implementation.md`
    - Backend: datasource, JPA, JWT config, Flyway, CORS, Actuator
    - Frontend: `environments/environment.ts` พร้อม apiUrl
  - [x] 1.4 สร้าง Flyway migration scripts (6 tables)
    - **Deps**: 1.1 | **Ref**: `design/data-model.md`
    - V1: users, V2: devices, V3: air_quality_readings (+ composite index)
    - V4: service_tickets, V5: device_aliases, V6: password_reset_tokens
  - [x] 1.5 สร้าง JPA Entity classes
    - **Deps**: 1.4 | **Ref**: `design/data-model.md`
    - User, Device (+ DeviceStatus enum), AirQualityReading (+ QualityLevel enum)
    - ServiceTicket (+ TicketStatus enum), DeviceAlias, PasswordResetToken
  - [x] 1.6 สร้าง Shared Infrastructure (Backend)
    - **Deps**: 1.1 | **Ref**: `design/components.md` — Common
    - `ApiResponse<T>.java` พร้อม success()/error() factory methods
    - `ErrorCode.java` enum, `AppException.java`, `GlobalExceptionHandler.java`
    - `JwtUtil.java`, `JwtAuthFilter.java`, `UserDetailsServiceImpl.java`
    - `SecurityConfig.java`, `CorsConfig.java`, `OpenApiConfig.java`
  - [x] 1.7 สร้าง Shared Models (Frontend)
    - **Deps**: 1.2 | **Ref**: `design/components.md` — Shared
    - `api-response.model.ts`, `user.model.ts`, `device.model.ts`, `ticket.model.ts`
    - `http.interceptor.ts` (JWT header + 401 handler)
    - `auth.guard.ts`, `role.guard.ts`, `app.routes.ts`
  - [x] 1.8 สร้าง docker-compose.yml
    - **Deps**: 1.1 | **Ref**: `design/nfr.md`
    - MySQL 8.x service พร้อม volume persistence

- [x] 2. Auth Unit — Authentication
  - [x] 2.1 สร้าง Auth Backend (Controller + Service + Repository)
    - **Deps**: 1.5, 1.6 | **Ref**: `design/api-spec.md` — Auth Endpoints
    - `UserRepository.java` extends JpaRepository
    - `AuthService.java`: login(), logout(), forgotPassword(), resetPassword(), changePassword()
    - `AuthController.java`: POST /auth/login, /auth/logout, /auth/forgot-password, /auth/reset-password, PUT /auth/password
    - Auth DTOs: LoginRequest, LoginResponse, ForgotPasswordRequest, ResetPasswordRequest
  - [x] 2.2 สร้าง Auth Frontend (AuthModule)
    - **Deps**: 1.7 | **Ref**: `design/components.md` — AuthModule
    - `AuthService.ts`: login(), logout(), isLoggedIn(), getRole()
    - `LoginComponent`: form validation, remember me checkbox, forgot password link
    - `ForgotPasswordComponent`: email input form
    - Tailwind CSS styling ตาม Figma design
  - [x] 2.3 เขียน Auth Unit Tests + PBT
    - **Deps**: 2.1 | **Ref**: `design/correctness.md`
    - `AuthServiceTest.java`: test login success/fail, token generation
    - `LoginComponentSpec.ts`: test form validation

- [x] 3. Device Monitoring Unit — Dashboard + History
  - [x] 3.1 สร้าง SensorDataProcessor
    - **Deps**: 1.5, 1.6 | **Ref**: `design/components.md` — SensorDataProcessor
    - `SensorDataProcessor.java`: convertToPercent(), determineLevel()
    - Logic: EXCELLENT(≥70%), MODERATE(40-69%), POOR(<40%)
  - [x] 3.2 เขียน PBT สำหรับ SensorDataProcessor
    - **Deps**: 3.1 | **Ref**: `design/correctness.md` — Property 1-3
    - `SensorDataProcessorPropertyTest.java` ด้วย jqwik
    - P1: qualityPercent อยู่ใน 0-100, P2: level สอดคล้องกับ percent, P3: boundary values
  - [x] 3.3 สร้าง Device Backend (Controller + Service + Repository)
    - **Deps**: 3.1 | **Ref**: `design/api-spec.md` — Device Endpoints
    - `DeviceRepository.java`, `AirQualityReadingRepository.java`
    - `DeviceService.java`: getDevicesForUser(), recordSensorData(), getHistory()
    - `DeviceController.java`: GET /devices, POST /sensor/data, GET /devices/{id}/history
    - Device DTOs: DeviceResponse, SensorDataRequest, HistoryResponse
  - [x] 3.4 สร้าง Dashboard Frontend (DashboardModule)
    - **Deps**: 1.7, 2.2 | **Ref**: `design/components.md` — DashboardModule
    - `DeviceService.ts`: getDevices(), startPolling() ด้วย RxJS interval(5000)
    - `DashboardComponent`: greeting, device cards grid, notification badge
    - `DeviceCardComponent`: แสดง quality %, level badge, status, ปุ่มเรียกช่าง
    - Tailwind CSS color coding: green(EXCELLENT), yellow(MODERATE), red(POOR), gray(OFFLINE)
  - [x] 3.5 สร้าง History Frontend (HistoryModule)
    - **Deps**: 3.4 | **Ref**: `design/components.md` — HistoryModule
    - `HistoryComponent`: device dropdown, time range filter tabs
    - `HistoryChartComponent`: Chart.js bar chart พร้อม color coding
    - `HistoryTableComponent`: ตารางเรียงจากใหม่ไปเก่า

- [x] 4. Technician Management Unit — Ticket System
  - [x] 4.1 สร้าง Ticket Backend (Controller + Service + Repository)
    - **Deps**: 3.3 | **Ref**: `design/api-spec.md` — Ticket Endpoints
    - `TicketRepository.java`
    - `TicketService.java`: createTicket(), getTickets(), updateStatus(), cancelTicket()
    - `TicketController.java`: POST /tickets, GET /tickets, GET /tickets/{id}, PUT /tickets/{id}/status, DELETE /tickets/{id}
    - Ticket DTOs: CreateTicketRequest, TicketResponse, UpdateStatusRequest
  - [x] 4.2 เขียน PBT สำหรับ Ticket Status Transitions
    - **Deps**: 4.1 | **Ref**: `design/correctness.md` — Property 4-6
    - `TicketStatusPropertyTest.java` ด้วย jqwik
    - P4: valid transitions สำเร็จ, P5: invalid transitions ล้มเหลว, P6: COMPLETED เป็น terminal state
  - [x] 4.3 สร้าง Technician Frontend (TechnicianModule)
    - **Deps**: 3.4 | **Ref**: `design/components.md` — TechnicianModule
    - `TicketService.ts`: getTickets(), createTicket(), updateStatus(), cancelTicket()
    - `TechnicianComponent`: tab navigation (ทั้งหมด/รอช่าง/ช่างกำลังมา/เสร็จสิ้น)
    - `TicketCardComponent`: ticket details, ปุ่มยกเลิก (USER), ปุ่มอัปเดตสถานะ (TECHNICIAN)
    - Dialog ยืนยันการยกเลิก

- [x] 5. Settings Unit — System Configuration
  - [x] 5.1 สร้าง Settings Backend (Controller + Service + Repository)
    - **Deps**: 3.3 | **Ref**: `design/api-spec.md` — Settings Endpoints
    - `DeviceAliasRepository.java`
    - `SettingsService.java`: setAlias(), addDevice(), removeDevice(), getAppInfo()
    - `SettingsController.java`: PUT /settings/devices/{id}/alias, POST /settings/devices, DELETE /settings/devices/{id}, GET /settings/app-info
  - [x] 5.2 สร้าง Settings Frontend (SettingsModule)
    - **Deps**: 2.2 | **Ref**: `design/components.md` — SettingsModule
    - `SettingsService.ts`: setAlias(), addDevice(), removeDevice(), getAppInfo()
    - `SettingsComponent`: device list พร้อม inline edit, เพิ่ม/ลบ IP
    - `AppInfoComponent`: version, device count, developer info
    - Change password form

- [x] 6. Integration & Verification
  - [x] 6.1 Integration Tests (Backend)
    - **Deps**: 2.1, 3.3, 4.1, 5.1 | **Ref**: `design/nfr.md`
    - `AuthIntegrationTest.java`: login flow end-to-end
    - `DeviceIntegrationTest.java`: sensor data → quality conversion → history
    - `TicketIntegrationTest.java`: create → update status → complete flow
  - [x] 6.2 E2E Smoke Test (Manual)
    - **Deps**: 6.1 | **Ref**: `requirements.md` — ทุก US
    - ทดสอบ US-001 ถึง US-018 ครบทุก story
    - ตรวจสอบ Swagger UI ที่ /swagger-ui.html
  - [x] 6.3 PBT Final Run
    - **Deps**: 3.2, 4.2 | **Ref**: `design/correctness.md`
    - รัน `mvn test -Dtest="*PropertyTest"` ตรวจสอบทุก property ผ่าน

---

## Task Summary

| Task | Title | Unit | Dependencies | Status |
|------|-------|------|--------------|--------|
| 1.1 | Spring Boot project setup | Foundation | None | [ ] |
| 1.2 | Angular project setup | Foundation | None | [ ] |
| 1.3 | Configure environments | Foundation | 1.1, 1.2 | [ ] |
| 1.4 | Flyway migrations | Foundation | 1.1 | [ ] |
| 1.5 | JPA Entities | Foundation | 1.4 | [ ] |
| 1.6 | Shared Infrastructure (BE) | Foundation | 1.1 | [ ] |
| 1.7 | Shared Models (FE) | Foundation | 1.2 | [ ] |
| 1.8 | docker-compose.yml | Foundation | 1.1 | [ ] |
| 2.1 | Auth Backend | Auth | 1.5, 1.6 | [ ] |
| 2.2 | Auth Frontend | Auth | 1.7 | [ ] |
| 2.3 | Auth Tests + PBT | Auth | 2.1 | [ ] |
| 3.1 | SensorDataProcessor | Device | 1.5, 1.6 | [ ] |
| 3.2 | PBT SensorDataProcessor | Device | 3.1 | [ ] |
| 3.3 | Device Backend | Device | 3.1 | [ ] |
| 3.4 | Dashboard Frontend | Device | 1.7, 2.2 | [ ] |
| 3.5 | History Frontend | Device | 3.4 | [ ] |
| 4.1 | Ticket Backend | Technician | 3.3 | [ ] |
| 4.2 | PBT Ticket Status | Technician | 4.1 | [ ] |
| 4.3 | Technician Frontend | Technician | 3.4 | [ ] |
| 5.1 | Settings Backend | Settings | 3.3 | [ ] |
| 5.2 | Settings Frontend | Settings | 2.2 | [ ] |
| 6.1 | Integration Tests | All | 2.1, 3.3, 4.1, 5.1 | [ ] |
| 6.2 | E2E Smoke Test | All | 6.1 | [ ] |
| 6.3 | PBT Final Run | All | 3.2, 4.2 | [ ] |

---

## Requirements Coverage

| Requirement | Implemented By |
|-------------|----------------|
| US-001 Login | 2.1, 2.2 |
| US-002 Forgot Password | 2.1, 2.2 |
| US-003 Logout | 2.1, 2.2 |
| US-004 Device Cards | 3.3, 3.4 |
| US-005 Real-time Update | 3.3, 3.4 |
| US-006 เรียกช่างจากหน้าหลัก | 4.1, 3.4 |
| US-007 เลือก Device ประวัติ | 3.3, 3.5 |
| US-008 กราฟประวัติ | 3.3, 3.5 |
| US-009 ตารางประวัติ | 3.3, 3.5 |
| US-010 ดู Ticket List | 4.1, 4.3 |
| US-011 ยกเลิก Ticket | 4.1, 4.3 |
| US-012 รายละเอียด Ticket | 4.1, 4.3 |
| US-013 ช่างอัปเดตสถานะ | 4.1, 4.3 |
| US-014 ตั้งชื่อ Device | 5.1, 5.2 |
| US-015 จัดการ IP | 5.1, 5.2 |
| US-016 เปลี่ยน Password | 2.1, 5.2 |
| US-017 ข้อมูลแอป | 5.1, 5.2 |
| US-018 Backend แปลงค่า Sensor | 3.1, 3.2 |

---

## Definition of Done

- [ ] Code written and follows Layered Architecture
- [ ] Unit tests passing (JUnit 5 + Jasmine)
- [ ] PBT properties passing (jqwik)
- [ ] Integration tests passing
- [ ] Swagger UI accessible
- [ ] All 18 user stories verified

---

## Execution Waves

| Wave | Tasks | Parallel |
|------|-------|----------|
| 1 | 1.1, 1.2 | Yes |
| 2 | 1.3, 1.4, 1.6, 1.7, 1.8 | Yes |
| 3 | 1.5 | No |
| 4 | 2.1, 2.2 | Yes |
| 5 | 2.3, 3.1 | Yes |
| 6 | 3.2, 3.3, 3.4 | Yes |
| 7 | 3.5, 4.1 | Yes |
| 8 | 4.2, 4.3, 5.1, 5.2 | Yes |
| 9 | 6.1 | No |
| 10 | 6.2, 6.3 | Yes |

### File Ownership Per Wave

**Wave 1**:
- Task 1.1: `take-it-clean-backend/`
- Task 1.2: `take-it-clean-frontend/`

**Wave 2**:
- Task 1.3: `backend/src/main/resources/`, `frontend/src/environments/`
- Task 1.4: `backend/src/main/resources/db/migration/`
- Task 1.6: `backend/src/main/java/.../common/`, `backend/src/main/java/.../config/`
- Task 1.7: `frontend/src/app/shared/`, `frontend/src/app/core/`
- Task 1.8: `backend/docker-compose.yml`

**Wave 4**:
- Task 2.1: `backend/src/main/java/.../auth/`
- Task 2.2: `frontend/src/app/features/auth/`

**Wave 6**:
- Task 3.2: `backend/src/test/.../device/SensorDataProcessorPropertyTest.java`
- Task 3.3: `backend/src/main/java/.../device/`
- Task 3.4: `frontend/src/app/features/dashboard/`

**Wave 8**:
- Task 4.2: `backend/src/test/.../technician/TicketStatusPropertyTest.java`
- Task 4.3: `frontend/src/app/features/technician/`
- Task 5.1: `backend/src/main/java/.../settings/`
- Task 5.2: `frontend/src/app/features/settings/`
