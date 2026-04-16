# Context Assessment

## Summary
- **Type**: Greenfield
- **Stack**: Angular (Frontend) / Java Spring Boot (Backend) / MySQL (Database)
- **Architecture**: Layered Monolith (Frontend SPA + REST API Backend)
- **Feature**: ระบบติดตามคุณภาพแอร์อัจฉริยะ "Take it Clean" — แอปพลิเคชันเว็บสำหรับตรวจสอบและจัดการคุณภาพเครื่องปรับอากาศแบบ real-time
- **Impact**: New standalone — ระบบใหม่ทั้งหมด
- **Complexity**: High — ประมาณ 10+ stories, 4 domains (Auth, Device Monitoring, Technician, Settings), 2 user types
- **Recommendations**: Personas Yes, Units Yes, NFR Yes

## Project Overview
- **Type**: Greenfield
- **Assessment Date**: 2026-04-07T00:00:00Z

## Technology Stack
- **Languages**: TypeScript (Angular Frontend), Java (Spring Boot Backend)
- **Frameworks**: Angular 17+, Spring Boot 3.x
- **Build System**: npm (Frontend), Maven (Backend)
- **Testing**: Jasmine/Karma (Frontend), JUnit 5 (Backend)
- **Infrastructure**: MySQL 8.x, WebSocket/SSE สำหรับ real-time data

## Codebase Analysis
ไม่มี codebase เดิม — Greenfield project

## Feature Impact

**Affected Areas**:
- [x] New standalone feature — ระบบใหม่ทั้งหมด

**Files Likely to Change**:
| File | Change Type | Reason |
|------|-------------|--------|
| frontend/ | New | Angular SPA project |
| backend/ | New | Spring Boot REST API |
| database/ | New | MySQL schema และ migrations |

## Recommendations

**Complexity Indicators**:
- Story Count: High (10+ stories)
- Domain Boundaries: Auth, Device Monitoring, Technician Management, System Settings
- User Types: ผู้ใช้งานทั่วไป (User), ช่างเทคนิค (Technician)
- Integration Points: IoT device data (HTTP polling ทุก 5 วินาที), WebSocket/SSE สำหรับ real-time update

**Decision Gate Recommendations**:
- **Personas**: Yes — มี 2 user types ที่ชัดเจน (User, Technician)
- **Units**: Yes — มี 4 domains ที่แยกกันชัดเจน
- **NFR**: Yes — มี real-time requirement และ performance concern

## Business Context

### ข้อมูลจาก Business Requirement Document
ระบบ "Take it Clean" เป็นเว็บแอปพลิเคชันสำหรับติดตามคุณภาพเครื่องปรับอากาศแบบ real-time โดยมีฟีเจอร์หลักดังนี้:

1. **Authentication**: Login/Logout ด้วย username/password
2. **หน้าหลัก (Home)**: แสดง card คุณภาพแอร์แต่ละเครื่อง ตามจำนวน IP ที่ user ได้รับ
   - แต่ละ card แสดง: ชื่อแอร์, คุณภาพ, ค่าคุณภาพปัจจุบัน, สถานะ (เรียกช่าง/ซ่อม/เสีย/ออนไลน์/ออฟไลน์)
3. **ประวัติ (History)**: เลือกดูประวัติแต่ละ IP ได้ แสดงเป็นกราฟและตาราง (ข้อมูลส่งมาทุก 5 วินาที)
4. **เรียกช่าง (Technician)**: เรียกช่างเมื่อคุณภาพแอร์ไม่ดี มีเมนูย่อย: ทั้งหมด, รอช่าง, ช่างกำลังมา, เสร็จสิ้น
5. **ตั้งค่าระบบ (Settings)**: ตั้งชื่อแต่ละ IP (เช่น ห้องนอน), ดูข้อมูลแอป (ชื่อ, เวอร์ชัน, จำนวนอุปกรณ์)

### UI/UX Reference
Figma: https://www.figma.com/design/QItQAWK8iPNPyqM783GQ43/take-it-clean
- 5 หน้าจอ: Login, Home, History, Technician (เรียกช่าง), Settings
- Mobile-first design (300x800px per screen)
- Color scheme: มี status colors (ดีเยี่ยม/ปานกลาง/แย่/ออฟไลน์)

## Next Steps
Proceed to Requirements phase (D1 → Personas → Requirements)
