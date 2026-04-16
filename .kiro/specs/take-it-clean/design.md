# Design Document: Take it Clean

## Summary
- **Architecture**: Layered Monolith — Angular SPA + Spring Boot REST API + MySQL
- **Stack**: Angular 17+ + Tailwind CSS / Spring Boot 3.x + JJWT / MySQL 8.x + Flyway / Docker Compose
- **Components**: 12 — AuthModule, DashboardModule, HistoryModule, TechnicianModule, SettingsModule, AuthController, DeviceController, TicketController, SettingsController, JwtFilter, GlobalExceptionHandler, SensorDataProcessor
- **Entities**: 6 — User, Device, AirQualityReading, ServiceTicket, DeviceAlias, PasswordResetToken
- **Endpoints**: 22 — /auth/*, /devices/*, /sensor/*, /tickets/*, /settings/*
- **Integrations**: IoT sensor (HTTP polling), MySQL, Docker Compose
- **Testing**: PBT Yes (quality conversion, ticket status) — NFR Yes
- **Key Decisions**: Tailwind CSS (flexible UI), Multi-repo, PBT สำหรับ business logic หลัก

## Architecture

### System Context Diagram
```
┌─────────────────────────────────────────────────────────────┐
│  take-it-clean-frontend (Angular 17+ SPA)                   │
│                                                             │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐      │
│  │  Auth    │ │Dashboard │ │ History  │ │Technician│      │
│  │  Module  │ │  Module  │ │  Module  │ │  Module  │      │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘      │
│  ┌──────────┐ ┌──────────────────────────────────────┐     │
│  │Settings  │ │  Core: HttpInterceptor + AuthGuard   │     │
│  │  Module  │ └──────────────────────────────────────┘     │
│  └──────────┘                                              │
└─────────────────────────────────────────────────────────────┘
                    │ REST /api/v1/ (JWT)
┌─────────────────────────────────────────────────────────────┐
│  take-it-clean-backend (Spring Boot 3.x)                    │
│                                                             │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐      │
│  │   Auth   │ │  Device  │ │Technician│ │Settings  │      │
│  │Controller│ │Controller│ │Controller│ │Controller│      │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘      │
│  ┌──────────────────────────────────────────────────┐      │
│  │  Common: JwtFilter + GlobalExceptionHandler      │      │
│  │          + ApiResponse + SensorDataProcessor     │      │
│  └──────────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────────┘
                    │ JPA/Hibernate
┌─────────────────────────────────────────────────────────────┐
│  MySQL 8.x — takeitclean database (Flyway migrations)       │
└─────────────────────────────────────────────────────────────┘
         ↑ HTTP POST /api/v1/sensor/data
┌──────────────────┐
│  IoT Sensors     │
│  (Air Quality)   │
└──────────────────┘
```

### Technology Stack
- **Frontend**: Angular 17+, Tailwind CSS, Chart.js + ng2-charts, RxJS
- **Backend**: Java 17, Spring Boot 3.x, Spring Security, JJWT, SpringDoc OpenAPI
- **Database**: MySQL 8.x, Spring Data JPA + Hibernate, Flyway
- **Infrastructure**: Docker Compose (local dev)
- **Testing**: JUnit 5 + Mockito + jqwik (PBT), Jasmine + Karma

### Key Design Decisions
1. **Tailwind CSS**: ยืดหยุ่นกว่า component library สำหรับ custom design ตาม Figma
2. **Multi-repo**: แยก frontend/backend เพื่อ deploy อิสระและ team ownership ชัดเจน
3. **PBT (Property-Based Testing)**: ใช้ jqwik สำหรับ quality conversion และ ticket status transitions

## Open Questions & Risks

| # | Question/Risk | Impact | Status |
|---|--------------|--------|--------|
| 1 | Email service สำหรับ forgot password ยังไม่กำหนด | Medium | Open |
| 2 | JWT secret management ใน production | High | Open |
| 3 | Sensor data format จาก IoT device ยังไม่ชัดเจน | Medium | Open |

## Detailed Specifications

- [Components](design/components.md) — component breakdown และ interfaces
- [Data Model](design/data-model.md) — entities, relationships, schemas
- [API Specification](design/api-spec.md) — endpoints และ contracts
- [Implementation](design/implementation.md) — directory structure, setup, conventions
- [Non-Functional Requirements](design/nfr.md) — performance, security, infrastructure
- [Correctness Properties](design/correctness.md) — PBT specifications
