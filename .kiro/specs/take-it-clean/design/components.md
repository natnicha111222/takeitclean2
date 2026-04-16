# Components

## Overview
ระบบแบ่งเป็น 2 ฝั่ง: Angular SPA (Frontend) และ Spring Boot REST API (Backend) สื่อสารผ่าน REST API พร้อม JWT authentication

---

## Frontend Components

### AuthModule
**Purpose**: จัดการ login, logout, forgot password
**Technology**: Angular 17+, Tailwind CSS, Angular Reactive Forms

**Responsibilities**:
- แสดงหน้า login พร้อม form validation
- จัดการ JWT token (store/clear ใน localStorage)
- แสดงหน้า forgot password และ reset password
- Redirect ตาม role หลัง login สำเร็จ

**Exposes**:
- `LoginComponent` — หน้า login
- `ForgotPasswordComponent` — หน้า forgot password
- `AuthService.login()`, `AuthService.logout()`, `AuthService.isLoggedIn()`

**Consumes**:
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/forgot-password`
- `POST /api/v1/auth/reset-password`

---

### DashboardModule
**Purpose**: หน้าหลักแสดง card คุณภาพแอร์ real-time
**Technology**: Angular 17+, Tailwind CSS, RxJS interval

**Responsibilities**:
- แสดง card แต่ละ device พร้อมสี status
- Polling API ทุก 5 วินาทีด้วย RxJS interval
- แสดงปุ่ม "เรียกช่าง" เมื่อ quality < 40%
- แสดง greeting และ notification badge

**Exposes**:
- `DashboardComponent` — หน้าหลัก
- `DeviceCardComponent` — card แต่ละเครื่อง
- `DeviceService.getDevices()`, `DeviceService.startPolling()`

**Consumes**:
- `GET /api/v1/devices` (polling ทุก 5 วินาที)
- `POST /api/v1/tickets` (เรียกช่าง)

---

### HistoryModule
**Purpose**: แสดงประวัติคุณภาพแอร์เป็นกราฟและตาราง
**Technology**: Angular 17+, Chart.js + ng2-charts, Tailwind CSS

**Responsibilities**:
- Dropdown เลือก device
- Filter ช่วงเวลา: 1ชม./6ชม./1วัน/1สัปดาห์
- แสดง bar chart ด้วย Chart.js
- แสดงตารางข้อมูลเรียงจากใหม่ไปเก่า

**Exposes**:
- `HistoryComponent` — หน้าประวัติ
- `HistoryChartComponent` — กราฟ
- `HistoryTableComponent` — ตาราง

**Consumes**:
- `GET /api/v1/devices` (dropdown)
- `GET /api/v1/devices/{id}/history?range=1h|6h|1d|1w`

---

### TechnicianModule
**Purpose**: จัดการ ticket การเรียกช่าง
**Technology**: Angular 17+, Tailwind CSS

**Responsibilities**:
- แสดง tab: ทั้งหมด/รอช่าง/ช่างกำลังมา/เสร็จสิ้น
- แสดง ticket card พร้อมรายละเอียด
- ปุ่มยกเลิก (USER) และอัปเดตสถานะ (TECHNICIAN)
- Dialog ยืนยันการยกเลิก

**Exposes**:
- `TechnicianComponent` — หน้าเรียกช่าง
- `TicketCardComponent` — ticket card
- `TicketService.getTickets()`, `TicketService.updateStatus()`

**Consumes**:
- `GET /api/v1/tickets?status=...`
- `PUT /api/v1/tickets/{id}/status`
- `DELETE /api/v1/tickets/{id}`

---

### SettingsModule
**Purpose**: ตั้งค่าระบบ — ชื่ออุปกรณ์, จัดการ IP, เปลี่ยน password, ข้อมูลแอป
**Technology**: Angular 17+, Tailwind CSS

**Responsibilities**:
- แสดงรายการ IP พร้อมชื่อ และปุ่มแก้ไข
- Form ตั้งชื่อ IP (inline edit)
- เพิ่ม/ลบ IP
- เปลี่ยน password
- แสดงข้อมูลแอป (version, device count, developer)

**Exposes**:
- `SettingsComponent` — หน้าตั้งค่า
- `DeviceAliasComponent` — ส่วนตั้งชื่อ
- `AppInfoComponent` — ข้อมูลแอป

**Consumes**:
- `PUT /api/v1/settings/devices/{id}/alias`
- `POST /api/v1/settings/devices`
- `DELETE /api/v1/settings/devices/{id}`
- `PUT /api/v1/auth/password`
- `GET /api/v1/settings/app-info`

---

## Backend Components

### AuthController + AuthService
**Purpose**: Login, logout, forgot/reset password, เปลี่ยน password
**Technology**: Spring Boot, Spring Security, JJWT, bcrypt

**Responsibilities**:
- ตรวจสอบ credentials และออก JWT access token
- จัดการ remember me (refresh token)
- ส่ง reset password email
- เปลี่ยน password

**Exposes**:
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/logout`
- `POST /api/v1/auth/forgot-password`
- `POST /api/v1/auth/reset-password`
- `PUT /api/v1/auth/password`

---

### DeviceController + DeviceService
**Purpose**: จัดการ device และ air quality data
**Technology**: Spring Boot, Spring Data JPA

**Responsibilities**:
- ดึง device list ของ user พร้อม latest quality
- รับข้อมูลดิบจาก sensor และแปลงเป็น %
- ดึงประวัติตามช่วงเวลา
- อัปเดต device status

**Exposes**:
- `GET /api/v1/devices`
- `POST /api/v1/sensor/data`
- `GET /api/v1/devices/{id}/history`

---

### TicketController + TicketService
**Purpose**: จัดการ service ticket การเรียกช่าง
**Technology**: Spring Boot, Spring Data JPA

**Responsibilities**:
- สร้าง ticket พร้อมข้อมูลอัตโนมัติ
- ดึง ticket list ตาม role และ filter
- อัปเดตสถานะตาม flow
- ยกเลิก ticket

**Exposes**:
- `POST /api/v1/tickets`
- `GET /api/v1/tickets`
- `GET /api/v1/tickets/{id}`
- `PUT /api/v1/tickets/{id}/status`
- `DELETE /api/v1/tickets/{id}`

---

### SettingsController + SettingsService
**Purpose**: ตั้งชื่อ device, จัดการ IP, ข้อมูลแอป
**Technology**: Spring Boot, Spring Data JPA

**Exposes**:
- `PUT /api/v1/settings/devices/{id}/alias`
- `POST /api/v1/settings/devices`
- `DELETE /api/v1/settings/devices/{id}`
- `GET /api/v1/settings/app-info`

---

### SensorDataProcessor
**Purpose**: แปลงค่าดิบจาก sensor เป็น % และระดับคุณภาพ
**Technology**: Java (pure business logic, no framework dependency)

**Responsibilities**:
- รับ raw_value จาก sensor
- แปลงเป็น quality_percent (0-100%)
- กำหนด quality_level: EXCELLENT(≥70%), MODERATE(40-69%), POOR(<40%)
- บันทึก AirQualityReading

**Key Decisions**: Logic นี้เป็น pure function — เหมาะกับ PBT

---

## Component Interactions

```
Angular Frontend                    Spring Boot Backend
─────────────────                   ───────────────────
AuthModule ──────────────────────→ AuthController
DashboardModule ─────────────────→ DeviceController
DashboardModule (เรียกช่าง) ──────→ TicketController
HistoryModule ───────────────────→ DeviceController
TechnicianModule ────────────────→ TicketController
SettingsModule ──────────────────→ SettingsController
                                   AuthController (password)

IoT Sensor ──────────────────────→ DeviceController
                                   → SensorDataProcessor
                                   → AirQualityReading (DB)
```
