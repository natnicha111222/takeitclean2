# Design Decisions (D3)

## Context Summary
- **Project**: Take it Clean — Greenfield, Angular + Spring Boot + MySQL
- **Architecture**: Layered Monolith (Angular SPA + Spring Boot REST API)
- **Units**: Foundation, Auth, Device Monitoring, Technician Management, Settings
- **Key Requirements**: Real-time polling ทุก 5 วินาที, RBAC (USER/TECHNICIAN), JWT auth
- **Stack ที่กำหนดแล้ว**: Angular (Frontend), Java Spring Boot (Backend), MySQL (Database)

---

## Decision Questions

### D3-1: Angular UI Component Library
**Question**: จะใช้ UI component library ใดสำหรับ Angular frontend?
- 1) Angular Material (MDC) — official Google, ครบครัน, เข้ากับ Angular ดี **(Recommended)**
- 2) PrimeNG — component ครบมาก, มี chart built-in
- 3) Tailwind CSS + custom components — flexible แต่ต้องสร้างเอง
- 4) Other (please specify): _______

**Answer**: 3

---

### D3-2: Chart Library สำหรับหน้าประวัติ
**Question**: จะใช้ chart library ใดแสดงกราฟประวัติคุณภาพแอร์?
- 1) Chart.js + ng2-charts — lightweight, ใช้งานง่าย **(Recommended)**
- 2) Apache ECharts (ngx-echarts) — feature-rich, interactive
- 3) Highcharts — professional แต่มี license cost
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-3: Angular State Management
**Question**: จะจัดการ state ใน Angular อย่างไร?
- 1) Angular Services + RxJS BehaviorSubject — simple, เหมาะกับ project ขนาดนี้ **(Recommended)**
- 2) NgRx (Redux pattern) — powerful แต่ boilerplate มาก
- 3) Akita — simpler state management
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-4: HTTP Client และ Polling Strategy
**Question**: จะใช้วิธีใดสำหรับ HTTP calls และ polling ทุก 5 วินาที?
- 1) Angular HttpClient + RxJS interval/timer — native Angular, ไม่ต้องติดตั้งเพิ่ม **(Recommended)**
- 2) Angular HttpClient + setInterval — simple แต่ไม่ reactive
- 3) Other (please specify): _______

**Answer**: 1

---

### D3-5: Spring Boot Security & JWT
**Question**: จะ implement JWT authentication ใน Spring Boot อย่างไร?
- 1) Spring Security + JJWT library — standard approach, ครบครัน **(Recommended)**
- 2) Spring Security + Nimbus JOSE JWT — alternative JWT library
- 3) Other (please specify): _______

**Answer**: 1

---

### D3-6: Spring Boot Data Access
**Question**: จะใช้ ORM/data access layer ใดสำหรับ Spring Boot + MySQL?
- 1) Spring Data JPA + Hibernate — standard, ใช้งานง่าย, annotation-based **(Recommended)**
- 2) MyBatis — SQL-centric, control มากกว่า
- 3) JDBC Template — low-level, full control
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-7: Database Migration Tool
**Question**: จะจัดการ database schema migration อย่างไร?
- 1) Flyway — simple, SQL-based migration, integrate กับ Spring Boot ได้ดี **(Recommended)**
- 2) Liquibase — XML/YAML-based, feature-rich
- 3) Manual SQL scripts — ไม่มี migration tool
- 4) Other (please specify): _______

**Answer**: 1 — Flyway (แก้ไขจาก Liquibase เพื่อให้ตรงกับ Foundation unit)

---

### D3-8: API Documentation
**Question**: จะ document REST API อย่างไร?
- 1) SpringDoc OpenAPI (Swagger UI) — auto-generate จาก annotations **(Recommended)**
- 2) Manual Postman collection
- 3) ไม่ทำ API documentation
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-9: Backend Architecture Pattern
**Question**: จะจัด code structure ใน Spring Boot อย่างไร?
- 1) Layered Architecture (Controller → Service → Repository) — standard, เข้าใจง่าย **(Recommended)**
- 2) Clean Architecture (Domain → Application → Infrastructure)
- 3) Feature-based packages
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-10: Frontend Architecture Pattern
**Question**: จะจัด code structure ใน Angular อย่างไร?
- 1) Feature modules (auth, dashboard, history, technician, settings) — ตาม Angular best practice **(Recommended)**
- 2) Standalone components (Angular 17+)
- 3) Core/Shared/Feature structure
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-11: Repository Structure
**Question**: จะจัด repository อย่างไร?
- 1) Monorepo — frontend/ และ backend/ ใน repo เดียว **(Recommended — ง่ายต่อการ manage)**
- 2) Multi-repo — แยก repo สำหรับ frontend และ backend
- 3) Other (please specify): _______

**Answer**: 2

---

### D3-12: Testing Strategy
**Question**: จะ test ระบบอย่างไร?
- 1) Unit tests (Jasmine/Karma สำหรับ Angular, JUnit 5 สำหรับ Spring Boot) + Integration tests **(Recommended)**
- 2) Unit tests เท่านั้น
- 3) E2E tests (Cypress/Playwright) + Unit tests
- 4) Other (please specify): _______

**Answer**: 1

---

### D3-13: Correctness & Property-Based Testing (PBT)
**Question**: ต้องการใช้ Property-Based Testing เพื่อตรวจสอบ correctness properties ไหม?
- 1) Yes — ใช้ PBT สำหรับ business logic หลัก (quality conversion, ticket status transitions) **(Recommended)**
- 2) No — ใช้ unit tests ปกติเท่านั้น
- 3) Other (please specify): _______

**Answer**: 1

---

### D3-14: Deployment Strategy
**Question**: จะ deploy ระบบอย่างไร?
- 1) Docker Compose — frontend + backend + MySQL ใน containers **(Recommended — เหมาะกับ dev/staging)**
- 2) Manual deployment บน server
- 3) Cloud deployment (AWS/GCP/Azure)
- 4) Other (please specify): _______

**Answer**: 1

---

## Decisions Summary
- D3-1 UI Component Library: Tailwind CSS + custom components
- D3-2 Chart Library: Chart.js + ng2-charts
- D3-3 State Management: Angular Services + RxJS BehaviorSubject
- D3-4 HTTP/Polling: Angular HttpClient + RxJS interval/timer
- D3-5 JWT Implementation: Spring Security + JJWT
- D3-6 Data Access: Spring Data JPA + Hibernate
- D3-7 DB Migration: Flyway
- D3-8 API Documentation: SpringDoc OpenAPI (Swagger UI)
- D3-9 Backend Architecture: Layered Architecture (Controller → Service → Repository)
- D3-10 Frontend Architecture: Feature modules
- D3-11 Repository Structure: Multi-repo
- D3-12 Testing Strategy: Unit tests + Integration tests
- D3-13 PBT: Yes — quality conversion, ticket status transitions
- D3-14 Deployment: Docker Compose

## Validation Notes
**Conflicts Detected**: 1 | **Resolved**: 1
### Resolved: D3-7 DB Migration → เปลี่ยนจาก Liquibase เป็น Flyway ให้ตรงกับ Foundation unit

---

**Instructions**: ตอบคำถามด้านบนแล้วพิมพ์ "design decisions complete" หรือพิมพ์ "use recommendations" เพื่อใช้ตัวเลือกที่แนะนำทั้งหมด
