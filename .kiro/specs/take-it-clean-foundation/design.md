# Design Document: Foundation Unit

## Summary
- **Architecture**: Layered Monolith — Angular SPA + Spring Boot REST API + MySQL
- **Stack**: Angular 17+ / Spring Boot 3.x / MySQL 8.x / Docker Compose
- **Components**: 8 — Angular App Shell, HTTP Interceptor, Auth Guard, Spring Boot App, JWT Filter, Global Exception Handler, Flyway Migrations, Shared DTOs
- **Entities**: 6 — User, Device, AirQualityReading, ServiceTicket, DeviceAlias, PasswordResetToken
- **Endpoints**: 0 (Foundation ไม่มี business endpoints — เป็น infrastructure เท่านั้น)
- **Integrations**: MySQL database
- **Testing**: PBT No — NFR No (Foundation phase)
- **Key Decisions**: Multi-repo, JWT stateless, Custom error envelope

## Architecture

### System Context Diagram
```
┌─────────────────────────────────────────────────────────┐
│                    take-it-clean-frontend               │
│  Angular 17+ SPA                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  App Shell   │  │ HTTP Intercep│  │  Auth Guard  │  │
│  │  (Routing)   │  │  (JWT + Err) │  │  (Route Prot)│  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │ HTTP REST /api/v1/
┌─────────────────────────────────────────────────────────┐
│                   take-it-clean-backend                 │
│  Spring Boot 3.x                                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  JWT Filter  │  │ Global Excep │  │  ApiResponse │  │
│  │  (Security)  │  │  Handler     │  │  Wrapper     │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │ JPA/Hibernate
┌─────────────────────────────────────────────────────────┐
│  MySQL 8.x — takeitclean database                       │
│  Flyway migrations (V1__ → V6__)                        │
└─────────────────────────────────────────────────────────┘
```

### Technology Stack
- **Frontend**: Angular 17+, Angular Material, RxJS, TypeScript 5.x
- **Backend**: Java 17, Spring Boot 3.x, Spring Security, JJWT
- **Database**: MySQL 8.x, Spring Data JPA + Hibernate, Flyway
- **Infrastructure**: Docker Compose (local dev)
- **Key Libraries**: JJWT (JWT), Flyway (migrations), SpringDoc OpenAPI (API docs)

### Key Design Decisions
1. **Multi-repo**: แยก frontend/backend repo เพื่อ deploy อิสระและ team ownership ชัดเจน
2. **JWT Stateless**: ไม่เก็บ session บน server ลด complexity, scale ได้ง่าย
3. **Custom Error Envelope**: `{ success, message, code, data, timestamp }` ทุก response ใช้ format เดียวกัน

## Open Questions & Risks

| # | Question/Risk | Impact | Status |
|---|--------------|--------|--------|
| 1 | Email service สำหรับ forgot password ยังไม่กำหนด | Medium | Open |
| 2 | JWT secret management ใน production | High | Open |

## Detailed Specifications

- [Data Model](design/data-model.md) — database schema ทุก table
- [Implementation](design/implementation.md) — directory structure, setup, conventions
