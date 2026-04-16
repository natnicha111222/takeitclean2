# Foundation Decisions (DF)

## Context Summary
- **Project**: Take it Clean — Greenfield, Incremental mode
- **Architecture**: Layered Monolith (Angular SPA + Spring Boot REST API + MySQL)
- **Units**: Foundation, Auth, Device Monitoring, Technician Management, Settings
- **Stack**: Angular 17+, Spring Boot 3.x, MySQL 8.x
- **Team**: Solo/Small team (assumed)

---

## Decision Questions

### DF-1: Team Structure
**Question**: โปรเจกต์นี้พัฒนาโดยกี่คน?
- 1) Solo developer — คนเดียว **(Recommended)**
- 2) Small team — 2-4 คน
- 3) Multiple teams — 5+ คน
- 4) Other (please specify): _______

**Answer**: 2

---

### DF-2: Repository Strategy
**Question**: จะจัด repository อย่างไร?
- 1) Monorepo — frontend/ และ backend/ ใน repo เดียว **(Recommended — ง่ายต่อการ manage สำหรับ solo/small team)**
- 2) Multi-repo — แยก repo สำหรับ frontend และ backend
- 3) Other (please specify): _______

**Answer**: 2

---

### DF-3: Authentication Approach
**Question**: จะ implement authentication อย่างไร?
- 1) JWT (stateless) — token ใน Authorization header, refresh token ใน httpOnly cookie **(Recommended)**
- 2) Session-based — server-side session + cookie
- 3) Other (please specify): _______

**Answer**: 1

---

### DF-4: Error Response Format
**Question**: จะใช้ format ใดสำหรับ error response จาก API?
- 1) Custom envelope — `{ success, message, code, data }` **(Recommended — เรียบง่าย, consistent)**
- 2) RFC 7807 Problem Details — standard format
- 3) Framework default (Spring Boot default error)
- 4) Other (please specify): _______

**Answer**: 1

---

### DF-5: Inter-Unit Communication
**Question**: units ต่างๆ จะสื่อสารกันอย่างไร? (ใน Layered Monolith นี้หมายถึง backend modules)
- 1) Direct method calls (Spring @Service injection) — เหมาะกับ Monolith **(Recommended)**
- 2) REST API calls ระหว่าง modules
- 3) Event-driven (Spring ApplicationEvent)
- 4) Other (please specify): _______

**Answer**: 1

---

### DF-6: Database Strategy
**Question**: จะจัดการ database อย่างไร?
- 1) Shared database, shared schema — ทุก unit ใช้ MySQL database เดียวกัน **(Recommended — เหมาะกับ Monolith)**
- 2) Shared database, separate schemas per unit
- 3) Other (please specify): _______

**Answer**: 1

---

### DF-7: Shared Types Strategy
**Question**: จะ share types/DTOs ระหว่าง frontend และ backend อย่างไร?
- 1) Manual sync — กำหนด TypeScript interfaces ใน frontend ให้ตรงกับ Java DTOs **(Recommended — simple)**
- 2) Code generation จาก OpenAPI spec
- 3) Other (please specify): _______

**Answer**: 1

---

### DF-8: Infrastructure Unit Strategy
**Question**: Foundation unit จะรวมอะไรบ้าง?
- 1) Combined — รวมทุกอย่างใน Foundation unit เดียว (project scaffold + DB schema + shared config + auth middleware) **(Recommended)**
- 2) Separate — แยก Foundation unit และ Auth middleware unit
- 3) Other (please specify): _______

**Answer**: 1

---

## Decisions Summary
<!-- Auto-populated after user fills answers above -->
- DF-1 Team Structure: Small team (2-4 คน)
- DF-2 Repository Strategy: Multi-repo — แยก repo frontend และ backend
- DF-3 Auth Approach: JWT stateless — token ใน Authorization header, refresh token ใน httpOnly cookie
- DF-4 Error Format: Custom envelope — { success, message, code, data }
- DF-5 Inter-Unit Comms: Direct method calls (Spring @Service injection)
- DF-6 Database Strategy: Shared database, shared schema
- DF-7 Shared Types: Manual sync — TypeScript interfaces ตรงกับ Java DTOs
- DF-8 Infrastructure Strategy: Combined — Foundation unit เดียวรวมทุกอย่าง

---

**Instructions**: ตอบคำถามด้านบนแล้วพิมพ์ "foundation decisions complete" หรือพิมพ์ "use recommendations" เพื่อใช้ตัวเลือกที่แนะนำทั้งหมด
