# Tasks Decisions (D4) — Foundation Unit

## Context Summary
- **Unit**: Foundation — project scaffold, DB schema, shared config, auth middleware
- **Design**: 2 repos (frontend/backend), JWT, Custom error envelope, Flyway migrations
- **Components**: JWT Filter, HTTP Interceptor, Auth Guard, ApiResponse, GlobalExceptionHandler, 6 Flyway migrations
- **No user stories** (infrastructure unit)

---

## Decision Questions

### D4-1: Task Breakdown Strategy
**Question**: จะแบ่ง tasks อย่างไร?
- 1) Layer-by-Layer — Backend scaffold ก่อน แล้ว Frontend scaffold **(Recommended)**
- 2) Parallel — Backend และ Frontend พร้อมกัน
- 3) Other (please specify): _______

**Answer**: 1

---

### D4-2: Testing Approach
**Question**: จะ test Foundation components อย่างไร?
- 1) Test-after — เขียน code ก่อน แล้วเขียน test **(Recommended — เหมาะกับ infrastructure)**
- 2) TDD — เขียน test ก่อน
- 3) ไม่เขียน test สำหรับ Foundation
- 4) Other (please specify): _______

**Answer**: 1

---

## Decisions Summary
- D4-1 Task Strategy: Layer-by-Layer (Backend → Frontend)
- D4-2 Testing: Test-after

---
