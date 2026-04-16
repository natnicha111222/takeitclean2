# Units of Work

## Summary
- **Units**: 5 units — Foundation, Auth, Device Monitoring, Technician Management, Settings
- **Strategy**: Domain-Driven
- **Architecture**: Layered Monolith (Angular SPA + Spring Boot REST API + MySQL)
- **Story Distribution**: Foundation: 0 stories (infra), Auth: 3, Device Monitoring: 6, Technician Management: 4, Settings: 4, System: 1
- **Key Dependencies**: Auth → Foundation, Device Monitoring → Auth, Technician Management → Auth + Device Monitoring, Settings → Auth
- **Development Sequence**: Phase 0: Foundation, Phase 1: Auth, Phase 2: Device Monitoring, Phase 3: Technician Management, Phase 4: Settings

## Overview
ระบบ Take it Clean แบ่งออกเป็น 5 units ตาม Domain-Driven strategy เพื่อพัฒนาแบบ incremental

**Strategy**: Domain-Driven
**Rationale**: มี 4 business domains ที่ชัดเจน (Auth, Monitoring, Technician, Settings) แต่ละ domain มี data ownership และ business logic แยกกัน เหมาะกับการพัฒนาทีละ domain

---

## Unit 0: Foundation (Infrastructure)

**Purpose**: Project scaffold, shared configuration, database schema, shared utilities และ auth middleware สำหรับทุก unit
**Priority**: Foundation (ต้องทำก่อนทุก unit)
**Complexity**: Medium
**Type**: Infrastructure

**Stories**: 0 stories (infrastructure only)

### Responsibilities
- Angular project setup (routing, modules, shared components, HTTP interceptors)
- Spring Boot project setup (security config, CORS, exception handling, JWT filter)
- MySQL database schema (ทุก table)
- Shared DTOs และ response format
- Docker/docker-compose setup (optional)
- CI/CD pipeline setup (optional)

### Domain Model
**Shared Entities**: User, Device, AirQualityReading, ServiceTicket, DeviceAlias
**Shared Value Objects**: QualityLevel (EXCELLENT/MODERATE/POOR), DeviceStatus, TicketStatus
**Shared Response Format**: `{ success, data, message, timestamp }`

### Dependencies
| Depends On | Type | Description |
|------------|------|-------------|
| None | — | Foundation ไม่ขึ้นกับ unit ใด |

---

## Unit 1: Authentication (Auth)

**Purpose**: จัดการ login, logout, forgot password และ JWT token สำหรับ USER และ TECHNICIAN roles
**Priority**: High
**Complexity**: Medium

**Stories**: 3 stories — US-001, US-002, US-003

### Commands
| Command | Description | Actor |
|---------|-------------|-------|
| Login | ตรวจสอบ credentials และออก JWT token | User/Technician |
| Logout | ยกเลิก session/token | User/Technician |
| RequestPasswordReset | ส่ง reset link ไปยัง email | User/Technician |
| ResetPassword | ตั้ง password ใหม่ด้วย reset token | User/Technician |

### Domain Model
**Aggregates**: User (root: User entity)
**Entities**: User (id, username, email, passwordHash, role, rememberMeToken)
**Value Objects**: Role (USER/TECHNICIAN), ResetToken (token, expiresAt)

### Domain Events
**Publishes**: UserLoggedIn, PasswordResetRequested
**Subscribes**: ไม่มี

### Dependencies
| Depends On | Type | Description |
|------------|------|-------------|
| Foundation | Infrastructure | JWT config, shared response format, DB connection |

---

## Unit 2: Device Monitoring (หน้าหลัก + ประวัติ)

**Purpose**: แสดงสถานะแอร์ real-time, รับข้อมูลจาก sensor, แสดงประวัติกราฟและตาราง
**Priority**: High
**Complexity**: High

**Stories**: 6 stories — US-004, US-005, US-006 (trigger only), US-007, US-008, US-009, US-018

### Commands
| Command | Description | Actor |
|---------|-------------|-------|
| GetDeviceStatus | ดึงสถานะแอร์ทุกเครื่องของ user | User |
| RecordSensorData | รับและบันทึกค่าดิบจาก sensor | System (IoT) |
| GetDeviceHistory | ดึงประวัติตามช่วงเวลา | User |
| ConvertSensorToQuality | แปลงค่าดิบเป็น % และระดับคุณภาพ | System |

### Domain Model
**Aggregates**: Device (root: Device entity), AirQualityReading
**Entities**: Device (id, ipAddress, userId, status), AirQualityReading (id, deviceId, rawValue, qualityPercent, qualityLevel, timestamp)
**Value Objects**: QualityLevel (EXCELLENT ≥70%, MODERATE 40-69%, POOR <40%), DeviceStatus (ONLINE/OFFLINE/BROKEN/REPAIRING/WAITING_TECH/TECH_COMING)

### Domain Events
**Publishes**: DeviceQualityDropped (เมื่อ quality < 40%) — consumed by Technician Management
**Subscribes**: TicketCreated from Technician Management (อัปเดต device status เป็น WAITING_TECH)

### Dependencies
| Depends On | Type | Description |
|------------|------|-------------|
| Foundation | Infrastructure | DB, shared types |
| Auth | API | ตรวจสอบ user identity และ device ownership |

---

## Unit 3: Technician Management (เรียกช่าง)

**Purpose**: จัดการ ticket การเรียกช่าง ตั้งแต่สร้าง ticket จนถึงเสร็จสิ้น
**Priority**: High
**Complexity**: Medium

**Stories**: 4 stories — US-010, US-011, US-012, US-013

### Commands
| Command | Description | Actor |
|---------|-------------|-------|
| CreateTicket | สร้าง ticket เรียกช่างพร้อมรายละเอียดอัตโนมัติ | User |
| CancelTicket | ยกเลิก ticket ที่อยู่ในสถานะ "รอช่าง" | User |
| UpdateTicketStatus | อัปเดตสถานะ ticket (ช่างกำลังมา → เสร็จสิ้น) | Technician |
| GetTickets | ดูรายการ ticket ตาม role และ filter | User/Technician |

### Domain Model
**Aggregates**: ServiceTicket (root: ServiceTicket entity)
**Entities**: ServiceTicket (id, deviceId, userId, technicianId, status, description, qualityAtCall, calledAt, completedAt)
**Value Objects**: TicketStatus (WAITING → TECH_COMING → COMPLETED)

### Domain Events
**Publishes**: TicketCreated — consumed by Device Monitoring (อัปเดต device status)
**Publishes**: TicketCompleted — consumed by Device Monitoring (reset device status)
**Subscribes**: DeviceQualityDropped from Device Monitoring (optional — สำหรับ auto-suggest)

### Dependencies
| Depends On | Type | Description |
|------------|------|-------------|
| Foundation | Infrastructure | DB, shared types |
| Auth | API | ตรวจสอบ role (USER/TECHNICIAN) |
| Device Monitoring | API | ดึงข้อมูล device และ quality ณ เวลาที่เรียก |

---

## Unit 4: Settings (ตั้งค่าระบบ)

**Purpose**: ตั้งชื่ออุปกรณ์, จัดการ IP, เปลี่ยน password, ดูข้อมูลแอป
**Priority**: Medium
**Complexity**: Low

**Stories**: 4 stories — US-014, US-015, US-016, US-017

### Commands
| Command | Description | Actor |
|---------|-------------|-------|
| SetDeviceAlias | ตั้งหรือแก้ไขชื่อ IP | User |
| AddDevice | เพิ่ม IP อุปกรณ์ใหม่ | User |
| RemoveDevice | ลบ IP อุปกรณ์ | User |
| ChangePassword | เปลี่ยน password | User/Technician |
| GetAppInfo | ดูข้อมูลแอป | User |

### Domain Model
**Aggregates**: DeviceAlias (root: DeviceAlias entity)
**Entities**: DeviceAlias (id, deviceId, userId, aliasName)
**Value Objects**: AppInfo (name, version, deviceCount, developer, lastUpdated)

### Domain Events
**Publishes**: DeviceAliasUpdated — consumed by Device Monitoring และ Technician Management (refresh display names)
**Subscribes**: ไม่มี

### Dependencies
| Depends On | Type | Description |
|------------|------|-------------|
| Foundation | Infrastructure | DB, shared types |
| Auth | API | ตรวจสอบ user identity, เปลี่ยน password |
| Device Monitoring | API | ดึงรายการ device ของ user |

---

## Context Map

### Relationships
| Upstream | Downstream | Pattern |
|----------|------------|---------|
| Foundation | Auth | Customer/Supplier |
| Foundation | Device Monitoring | Customer/Supplier |
| Foundation | Technician Management | Customer/Supplier |
| Foundation | Settings | Customer/Supplier |
| Auth | Device Monitoring | Customer/Supplier |
| Auth | Technician Management | Customer/Supplier |
| Auth | Settings | Customer/Supplier |
| Device Monitoring | Technician Management | Publisher/Subscriber (DeviceQualityDropped) |
| Technician Management | Device Monitoring | Publisher/Subscriber (TicketCreated, TicketCompleted) |
| Device Monitoring | Settings | Customer/Supplier (device list) |

---

## Development Sequence

### Phase 0: Foundation
- [ ] Unit 0: Foundation — project scaffold, DB schema, shared config, auth middleware

### Phase 1: Core Auth
- [ ] Unit 1: Auth — login, logout, forgot password, JWT, RBAC

### Phase 2: Core Feature
- [ ] Unit 2: Device Monitoring — dashboard, real-time polling, history

### Phase 3: Service Flow
- [ ] Unit 3: Technician Management — ticket create, update, cancel

### Phase 4: Configuration
- [ ] Unit 4: Settings — device alias, IP management, password change, app info

---

## Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| Device status sync ระหว่าง Device Monitoring และ Technician Management | High | กำหนด event contract ชัดเจนใน Foundation |
| Real-time polling ทุก 5 วินาที อาจ overload DB | Medium | ใช้ index บน timestamp + deviceId, limit query |
| DeviceAlias ต้องแสดงทุกหน้า — อาจเกิด N+1 query | Medium | Cache alias ใน frontend หรือ join ใน API |
