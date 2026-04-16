# Units of Work Decisions (D2)

## Context Summary
- **Project**: Take it Clean — Greenfield, Angular + Spring Boot + postgresql
- **Stories**: 18 stories across 5 areas (Auth, Dashboard, History, Technician, Settings)
- **Domains**: Authentication, Device Monitoring, Technician Management, System Settings
- **User Types**: ผู้ใช้งาน (User), ช่างเทคนิค (Technician)
- **Key Concern**: Real-time polling ทุก 5 วินาที, RBAC (USER/TECHNICIAN roles)

---

## Decision Questions

### D2-1: ความจำเป็นในการแบ่ง Units
**Question**: โปรเจกต์นี้มี 4 domains ที่ชัดเจน ต้องการแบ่งเป็น units แยกกันไหม?
- 1) Yes — แบ่งเป็น units ตาม domain เพื่อพัฒนาแบบ incremental **(Recommended)**
- 2) No — พัฒนาทั้งหมดเป็น single unit (comprehensive mode)
- 3) Other (please specify): _______

**Answer**: 1

---

### D2-2: Architecture Pattern
**Question**: ระบบนี้ควรใช้ architecture pattern แบบใด?
- 1) Layered Monolith — Angular SPA + Spring Boot REST API เดียว **(Recommended — เหมาะกับทีมเล็ก, scope ชัดเจน)**
- 2) Microservices — แยก service ต่อ domain
- 3) Modular Monolith — monolith แต่แบ่ง module ชัดเจน
- 4) Other (please specify): _______

**Answer**: 1

---

### D2-3: Decomposition Strategy
**Question**: จะแบ่ง units ตาม strategy ใด?
- 1) Domain-Driven — แบ่งตาม business domain (Auth, Monitoring, Technician, Settings) **(Recommended)**
- 2) Layer-Based — แบ่งตาม technical layer (Frontend, Backend, Database)
- 3) User Journey-Based — แบ่งตาม user flow หลัก
- 4) Other (please specify): _______

**Answer**: 1

---

### D2-4: Unit Proposals
**Question**: units ที่เสนอมีดังนี้ ต้องการปรับเปลี่ยนไหม?
- 1) คงตามที่เสนอ: Auth, Device Monitoring, Technician Management, Settings **(Recommended)**
- 2) รวม Auth เข้ากับ unit อื่น (เช่น รวมกับ Settings)
- 3) แยก Device Monitoring ออกเป็น 2 units (Real-time Dashboard + History)
- 4) Other (please specify): _______

**Answer**: 1

---

### D2-5: Development Sequence
**Question**: ต้องการพัฒนา units ตามลำดับใด?
- 1) Auth → Device Monitoring → Technician Management → Settings **(Recommended — dependency order)**
- 2) Auth → Settings → Device Monitoring → Technician Management
- 3) พัฒนาพร้อมกันทั้งหมด (parallel)
- 4) Other (please specify): _______

**Answer**: 1

---

### D2-6: Foundation Unit
**Question**: ต้องการสร้าง Foundation unit สำหรับ project scaffold, shared config, auth middleware ก่อนไหม?
- 1) Yes — สร้าง Foundation unit ก่อน (project setup, DB schema, shared utilities) **(Recommended)**
- 2) No — รวม setup เข้ากับ Auth unit
- 3) Other (please specify): _______

**Answer**: 1

---

## Decisions Summary
<!-- Auto-populated after user fills answers above -->
- D2-1 Units Needed: Yes — แบ่งเป็น units ตาม domain (incremental mode)
- D2-2 Architecture Pattern: Layered Monolith — Angular SPA + Spring Boot REST API
- D2-3 Decomposition Strategy: Domain-Driven
- D2-4 Unit Proposals: Auth, Device Monitoring, Technician Management, Settings (4 units)
- D2-5 Development Sequence: Auth → Device Monitoring → Technician Management → Settings
- D2-6 Foundation Unit: Yes — Foundation unit ก่อน (project setup, DB schema, shared utilities)

## Validation Notes
**Conflicts Detected**: 0 | **Resolved**: 0
(ใช้ recommended options ทั้งหมด — ไม่มี conflict)

---

**Instructions**: ตอบคำถามด้านบนแล้วพิมพ์ "units decisions complete" หรือพิมพ์ "use recommendations" เพื่อใช้ตัวเลือกที่แนะนำทั้งหมด
