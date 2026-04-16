# Data Model — Foundation Unit

## Overview
**Database**: MySQL 8.x, database name: `takeitclean`
**ORM**: Spring Data JPA + Hibernate
**Migration**: Flyway

---

## Entities

### User

**Purpose**: บัญชีผู้ใช้งานและช่างเทคนิค

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| username | VARCHAR(50) | Yes | UNIQUE, NOT NULL | ชื่อผู้ใช้ |
| email | VARCHAR(100) | Yes | UNIQUE, NOT NULL | อีเมล |
| password_hash | VARCHAR(255) | Yes | NOT NULL | bcrypt hash |
| role | ENUM | Yes | USER/TECHNICIAN | บทบาท |
| created_at | TIMESTAMP | Yes | DEFAULT NOW() | วันที่สร้าง |
| updated_at | TIMESTAMP | Yes | ON UPDATE NOW() | วันที่แก้ไขล่าสุด |

**Relationships**:
- Has Many: `Device` via `user_id`
- Has Many: `ServiceTicket` via `user_id` (as requester)
- Has Many: `ServiceTicket` via `technician_id` (as technician)
- Has Many: `DeviceAlias` via `user_id`

**Indexes**: UNIQUE on `username`, UNIQUE on `email`

**Business Rules**:
1. role ต้องเป็น USER หรือ TECHNICIAN เท่านั้น
2. password ต้อง hash ด้วย bcrypt ก่อนบันทึก

---

### Device

**Purpose**: เครื่องปรับอากาศแต่ละเครื่องที่ผูกกับ user

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| ip_address | VARCHAR(45) | Yes | NOT NULL | IP address ของอุปกรณ์ |
| user_id | BIGINT | Yes | FK → users.id | เจ้าของอุปกรณ์ |
| status | ENUM | Yes | DEFAULT 'OFFLINE' | สถานะอุปกรณ์ |
| created_at | TIMESTAMP | Yes | DEFAULT NOW() | วันที่เพิ่ม |

**Status Values**: ONLINE, OFFLINE, BROKEN, REPAIRING, WAITING_TECH, TECH_COMING

**Relationships**:
- Belongs To: `User` via `user_id`
- Has Many: `AirQualityReading` via `device_id`
- Has Many: `ServiceTicket` via `device_id`
- Has One: `DeviceAlias` via `device_id` + `user_id`

**Indexes**: INDEX on `user_id`

**Business Rules**:
1. ip_address + user_id ต้องไม่ซ้ำกัน (user ไม่มี IP เดียวกัน 2 เครื่อง)

---

### AirQualityReading

**Purpose**: บันทึกค่าคุณภาพแอร์จาก sensor ทุก 5 วินาที

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| device_id | BIGINT | Yes | FK → devices.id | อุปกรณ์ที่วัด |
| raw_value | DOUBLE | Yes | NOT NULL | ค่าดิบจาก sensor |
| quality_percent | DOUBLE | Yes | NOT NULL, 0-100 | ค่าที่แปลงเป็น % |
| quality_level | ENUM | Yes | NOT NULL | ระดับคุณภาพ |
| recorded_at | TIMESTAMP | Yes | NOT NULL | เวลาที่บันทึก |

**Quality Level Values**: EXCELLENT (≥70%), MODERATE (40-69%), POOR (<40%)

**Relationships**:
- Belongs To: `Device` via `device_id`

**Indexes**: COMPOSITE INDEX on `(device_id, recorded_at)` — สำหรับ query ประวัติตามช่วงเวลา

**Business Rules**:
1. quality_percent ต้องอยู่ระหว่าง 0-100
2. quality_level ต้องสอดคล้องกับ quality_percent

---

### ServiceTicket

**Purpose**: บันทึกการเรียกช่างแต่ละครั้ง

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| device_id | BIGINT | Yes | FK → devices.id | อุปกรณ์ที่มีปัญหา |
| user_id | BIGINT | Yes | FK → users.id | ผู้เรียกช่าง |
| technician_id | BIGINT | No | FK → users.id | ช่างที่รับงาน |
| status | ENUM | Yes | DEFAULT 'WAITING' | สถานะ ticket |
| description | TEXT | No | | รายละเอียดปัญหา |
| quality_at_call | DOUBLE | No | | ค่าคุณภาพ ณ เวลาที่เรียก |
| called_at | TIMESTAMP | Yes | DEFAULT NOW() | เวลาที่เรียกช่าง |
| completed_at | TIMESTAMP | No | | เวลาที่เสร็จสิ้น |

**Status Values**: WAITING → TECH_COMING → COMPLETED

**Relationships**:
- Belongs To: `Device` via `device_id`
- Belongs To: `User` (requester) via `user_id`
- Belongs To: `User` (technician) via `technician_id`

**Indexes**: INDEX on `user_id`, INDEX on `device_id`, INDEX on `status`

**Business Rules**:
1. device ต้องไม่มี ticket ที่ status = WAITING หรือ TECH_COMING มากกว่า 1 รายการพร้อมกัน
2. status เปลี่ยนได้เฉพาะตาม flow: WAITING → TECH_COMING → COMPLETED
3. completed_at ต้องบันทึกเมื่อ status เปลี่ยนเป็น COMPLETED

---

### DeviceAlias

**Purpose**: ชื่อที่ user ตั้งให้แต่ละ IP

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| device_id | BIGINT | Yes | FK → devices.id | อุปกรณ์ |
| user_id | BIGINT | Yes | FK → users.id | เจ้าของ |
| alias_name | VARCHAR(100) | Yes | NOT NULL | ชื่อที่ตั้ง |

**Relationships**:
- Belongs To: `Device` via `device_id`
- Belongs To: `User` via `user_id`

**Indexes**: UNIQUE on `(device_id, user_id)`

---

### PasswordResetToken

**Purpose**: Token สำหรับ reset password

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| id | BIGINT | Yes | PK, AUTO_INCREMENT | Unique identifier |
| user_id | BIGINT | Yes | FK → users.id | เจ้าของ token |
| token | VARCHAR(255) | Yes | UNIQUE, NOT NULL | Reset token |
| expires_at | TIMESTAMP | Yes | NOT NULL | วันหมดอายุ (24 ชม.) |
| used | BOOLEAN | Yes | DEFAULT FALSE | ใช้แล้วหรือยัง |

**Indexes**: UNIQUE on `token`, INDEX on `user_id`

**Business Rules**:
1. token หมดอายุใน 24 ชั่วโมง
2. token ใช้ได้ครั้งเดียว (used = true หลังใช้)

---

## Entity Relationship Diagram

```
┌──────────┐       ┌──────────┐       ┌─────────────────────┐
│  users   │──1:N──│ devices  │──1:N──│ air_quality_readings │
│          │       │          │       └─────────────────────┘
│          │       │          │──1:N──┐
│          │──1:N──┤          │       │ service_tickets
│          │       └──────────┘       │
│          │──1:N──────────────────── │ device_aliases
│          │──1:N──PasswordResetToken │
└──────────┘                          └──────────────────────
```

---

## Data Access Patterns

| Query | Frequency | Index Used |
|-------|-----------|------------|
| ดึง devices ของ user | High (ทุก 5 วิ) | idx_devices_user_id |
| ดึง history ตาม device + time range | Medium | idx_readings_device_recorded |
| ดึง tickets ตาม user + status | Medium | idx_tickets_user_id, idx_tickets_status |
| ดึง alias ตาม device + user | High | uk_device_alias |
