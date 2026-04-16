# Requirements

## Summary
- **Total Stories**: 18 across 5 functional areas
- **Priority**: 12 High, 4 Medium, 2 Low
- **User Types**: ผู้ใช้งาน (User), ช่างเทคนิค (Technician)
- **Key Entities**: User, Device (IP), AirQualityReading, ServiceTicket, DeviceAlias
- **Integrations**: IoT sensor data (HTTP polling ทุก 5 วินาที)
- **Core Flows**:
  - User login → ดู dashboard → เห็นสถานะแอร์ real-time
  - User กดเรียกช่าง → สร้าง ticket → ช่างรับงาน → อัปเดตสถานะ → เสร็จสิ้น
  - User เลือก IP → ดูกราฟ/ตารางประวัติ
  - User ตั้งชื่อ IP → ชื่อแสดงแทน IP ทั่วทั้งระบบ
  - ช่าง login → ดู ticket → อัปเดตสถานะงาน

## Overview
User stories จัดกลุ่มตาม functional area พร้อม EARS acceptance criteria

---

## Functional Area 1: Authentication

### US-001: Login เข้าระบบ
**As a** ผู้ใช้งาน หรือ ช่างเทคนิค
**I want** login ด้วย username และ password
**So that** เข้าถึงระบบได้อย่างปลอดภัย

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** user กรอก username และ password ที่ถูกต้องแล้วกด login, **THEN** ระบบ redirect ไปหน้าหลัก (User) หรือหน้า ticket list (Technician) ตาม role
2. **WHEN** user กรอก username หรือ password ผิด, **THEN** แสดงข้อความ "ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง" และไม่ redirect
3. **IF** user เลือก "จดจำฉัน", **THEN** session คงอยู่ 30 วัน, **ELSE** session หมดอายุเมื่อปิด browser
4. The system shall ไม่แสดง password ในรูปแบบ plain text

**Dependencies**: None

---

### US-002: Forgot Password
**As a** ผู้ใช้งาน หรือ ช่างเทคนิค
**I want** รีเซ็ต password เมื่อลืม
**So that** กลับเข้าใช้งานระบบได้โดยไม่ต้องติดต่อ admin

**Priority**: Medium

**Acceptance Criteria**:
1. **WHEN** user กดลิงก์ "ลืมรหัสผ่าน", **THEN** แสดงหน้ากรอก username หรือ email
2. **WHEN** user กรอก username/email ที่มีในระบบ, **THEN** ส่ง link รีเซ็ต password ไปยัง email ที่ผูกไว้
3. **IF** username/email ไม่มีในระบบ, **THEN** แสดงข้อความ "ไม่พบบัญชีผู้ใช้นี้", **ELSE** แสดงข้อความ "ส่ง link ไปยัง email แล้ว"
4. **WHEN** user คลิก reset link ที่ยังไม่หมดอายุ (24 ชม.), **THEN** แสดงฟอร์มตั้ง password ใหม่

**Dependencies**: US-001

---

### US-003: Logout ออกจากระบบ
**As a** ผู้ใช้งาน หรือ ช่างเทคนิค
**I want** logout ออกจากระบบ
**So that** ป้องกันผู้อื่นเข้าถึงข้อมูลของฉัน

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** user กดปุ่ม logout, **THEN** ระบบล้าง session และ redirect ไปหน้า login
2. **WHILE** user ไม่ได้ login, **IF** user พยายามเข้าหน้าใดก็ตาม, **THEN** redirect ไปหน้า login

**Dependencies**: US-001


---

## Functional Area 2: Dashboard (หน้าหลัก)

### US-004: ดู Card คุณภาพแอร์
**As a** ผู้ใช้งาน
**I want** เห็น card แสดงสถานะแอร์แต่ละเครื่องในหน้าหลัก
**So that** รู้สถานะแอร์ทุกเครื่องได้ทันที

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าหลัก, **THEN** แสดง card จำนวนเท่ากับจำนวน IP ที่ผูกกับ user นั้น
2. The system shall แสดงข้อมูลใน card: ชื่ออุปกรณ์ (หรือ IP ถ้ายังไม่ตั้งชื่อ), ค่าคุณภาพ (%), ระดับคุณภาพ, สถานะอุปกรณ์
3. The system shall แสดงสีตามระดับคุณภาพ: ดีเยี่ยม (>=70% สีเขียว), ปานกลาง (40-69% สีเหลือง), แย่ (<40% สีแดง)
4. **WHILE** อุปกรณ์ออฟไลน์, **THEN** แสดงสถานะ "ออฟไลน์" และ card เป็นสีเทา

**Dependencies**: US-001, US-014

---

### US-005: Real-time Update ข้อมูลแอร์
**As a** ผู้ใช้งาน
**I want** ข้อมูลคุณภาพแอร์อัปเดตอัตโนมัติทุก 5 วินาที
**So that** เห็นสถานะล่าสุดโดยไม่ต้อง refresh หน้า

**Priority**: High

**Acceptance Criteria**:
1. The system shall เรียก API ดึงข้อมูลคุณภาพแอร์ทุก 5 วินาทีโดยอัตโนมัติ
2. **WHEN** ได้รับข้อมูลใหม่, **THEN** อัปเดต card ทันทีโดยไม่ reload หน้า
3. **IF** API call ล้มเหลว, **THEN** แสดง indicator "กำลังเชื่อมต่อ..." และ retry ใน 5 วินาที
4. The system shall แสดงเวลาอัปเดตล่าสุดบน card

**Dependencies**: US-004

---

### US-006: เรียกช่างจากหน้าหลัก
**As a** ผู้ใช้งาน
**I want** กดปุ่มเรียกช่างจาก card ที่มีคุณภาพต่ำ
**So that** ขอความช่วยเหลือได้ทันทีโดยไม่ต้องไปหน้าอื่น

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** ค่าคุณภาพแอร์ต่ำกว่า 40% หรือสถานะเป็น "เสีย", **THEN** แสดงปุ่ม "เรียกช่าง" บน card
2. **WHEN** user กดปุ่ม "เรียกช่าง", **THEN** ระบบสร้าง ticket อัตโนมัติพร้อมข้อมูล: IP, ชื่ออุปกรณ์, ค่าคุณภาพ, เวลาที่เรียก
3. **WHEN** ticket ถูกสร้าง, **THEN** แสดง dialog ยืนยันพร้อมรายละเอียด ticket และ user แก้ไขรายละเอียดได้ก่อน confirm
4. **IF** อุปกรณ์มี ticket ที่ยังไม่เสร็จสิ้นอยู่แล้ว, **THEN** แสดงข้อความ "มีการเรียกช่างอยู่แล้ว" และไม่สร้าง ticket ซ้ำ

**Dependencies**: US-004, US-010

---

## Functional Area 3: ประวัติ (History)

### US-007: เลือกอุปกรณ์เพื่อดูประวัติ
**As a** ผู้ใช้งาน
**I want** เลือก IP/อุปกรณ์ที่ต้องการดูประวัติ
**So that** ดูข้อมูลเฉพาะเครื่องที่สนใจได้

**Priority**: Medium

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าประวัติ, **THEN** แสดง dropdown เลือกอุปกรณ์ที่มีทั้งหมด
2. The system shall แสดงชื่ออุปกรณ์ (หรือ IP ถ้ายังไม่ตั้งชื่อ) ใน dropdown
3. **WHEN** user เลือกอุปกรณ์, **THEN** โหลดข้อมูลประวัติของอุปกรณ์นั้น

**Dependencies**: US-001, US-014

---

### US-008: ดูกราฟประวัติคุณภาพแอร์
**As a** ผู้ใช้งาน
**I want** ดูกราฟแสดงประวัติค่าคุณภาพแอร์ตามช่วงเวลา
**So that** เห็น trend และความผิดปกติของแอร์

**Priority**: Medium

**Acceptance Criteria**:
1. **WHEN** user เลือกอุปกรณ์และช่วงเวลา, **THEN** แสดงกราฟ bar chart ค่าคุณภาพตามเวลา
2. The system shall รองรับ filter ช่วงเวลา: 1 ชม., 6 ชม., 1 วัน, 1 สัปดาห์
3. **WHEN** user เลือก filter ช่วงเวลา, **THEN** กราฟอัปเดตทันที
4. The system shall แสดงสีของ bar ตามระดับคุณภาพ (เขียว/เหลือง/แดง)

**Dependencies**: US-007

---

### US-009: ดูตารางประวัติคุณภาพแอร์
**As a** ผู้ใช้งาน
**I want** ดูตารางข้อมูลประวัติคุณภาพแอร์
**So that** ดูข้อมูลรายละเอียดแต่ละช่วงเวลาได้

**Priority**: Medium

**Acceptance Criteria**:
1. **WHEN** user เลือกอุปกรณ์และช่วงเวลา, **THEN** แสดงตารางข้อมูล: เวลา, ค่าคุณภาพ (%), สถานะ
2. The system shall เรียงข้อมูลจากใหม่ไปเก่า (ล่าสุดอยู่บนสุด)
3. The system shall แสดงสีของแถวตามระดับคุณภาพ

**Dependencies**: US-007, US-008

---

## Functional Area 4: เรียกช่าง (Technician Management)

### US-010: ดูรายการ Ticket ทั้งหมด
**As a** ผู้ใช้งาน
**I want** ดูรายการ ticket การเรียกช่างทั้งหมดของฉัน
**So that** ติดตามสถานะการซ่อมแอร์ทุกเครื่องได้

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าเรียกช่าง, **THEN** แสดง tab เมนูย่อย: ทั้งหมด, รอช่าง, ช่างกำลังมา, เสร็จสิ้น
2. **WHEN** user กด tab ใด, **THEN** กรอง ticket ตามสถานะนั้น
3. The system shall แสดงข้อมูลใน ticket card: ชื่ออุปกรณ์, IP, สถานะ, รายละเอียดปัญหา, เวลาที่เรียก
4. **WHEN** สถานะเป็น "ช่างกำลังมา", **THEN** แสดงชื่อช่างและ ETA (ถ้ามี)

**Dependencies**: US-001, US-006

---

### US-011: ยกเลิก Ticket
**As a** ผู้ใช้งาน
**I want** ยกเลิก ticket ที่ยังอยู่ในสถานะ "รอช่าง"
**So that** ยกเลิกการเรียกช่างได้เมื่อไม่ต้องการแล้ว

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** ticket อยู่ในสถานะ "รอช่าง", **THEN** แสดงปุ่ม "ยกเลิก" บน ticket card
2. **WHEN** user กดยกเลิก, **THEN** แสดง dialog ยืนยันการยกเลิก
3. **WHEN** user ยืนยันยกเลิก, **THEN** ลบ ticket และอัปเดตสถานะอุปกรณ์
4. **IF** ticket อยู่ในสถานะ "ช่างกำลังมา" หรือ "เสร็จสิ้น", **THEN** ไม่แสดงปุ่มยกเลิก

**Dependencies**: US-010

---

### US-012: ดูรายละเอียด Ticket
**As a** ผู้ใช้งาน หรือ ช่างเทคนิค
**I want** ดูรายละเอียดเต็มของ ticket
**So that** เข้าใจปัญหาและสถานะการซ่อมได้ครบถ้วน

**Priority**: Medium

**Acceptance Criteria**:
1. **WHEN** user กดปุ่ม "รายละเอียด" บน ticket, **THEN** แสดง modal/หน้ารายละเอียด: IP, ชื่ออุปกรณ์, ค่าคุณภาพ ณ เวลาที่เรียก, รายละเอียดปัญหา, ประวัติสถานะ, ข้อมูลช่าง
2. **WHERE** Technician role, **WHEN** ดูรายละเอียด ticket, **THEN** แสดงปุ่มอัปเดตสถานะด้วย

**Dependencies**: US-010

---

### US-013: ช่างอัปเดตสถานะ Ticket
**As a** ช่างเทคนิค
**I want** อัปเดตสถานะ ticket จาก "ช่างกำลังมา" เป็น "เสร็จสิ้น"
**So that** แจ้งให้ลูกค้าทราบว่างานเสร็จแล้ว

**Priority**: High

**Acceptance Criteria**:
1. **WHERE** Technician role, **WHEN** เข้าหน้าเรียกช่าง, **THEN** แสดงเฉพาะ ticket ที่ได้รับมอบหมาย
2. **WHEN** ช่างกดอัปเดตสถานะ, **THEN** เปลี่ยนสถานะตาม flow: รอช่าง → ช่างกำลังมา → เสร็จสิ้น
3. **WHEN** สถานะเปลี่ยนเป็น "เสร็จสิ้น", **THEN** บันทึกเวลาเสร็จสิ้นและอัปเดตสถานะอุปกรณ์กลับเป็น "ออนไลน์"
4. The system shall ไม่อนุญาตให้ข้ามสถานะ (เช่น จาก "รอช่าง" ไป "เสร็จสิ้น" โดยตรง)

**Dependencies**: US-001, US-010

---

## Functional Area 5: ตั้งค่าระบบ (Settings)

### US-014: ตั้งชื่ออุปกรณ์
**As a** ผู้ใช้งาน
**I want** ตั้งชื่อแต่ละ IP เป็นชื่อที่จำง่าย เช่น "ห้องนอน"
**So that** รู้ว่าแต่ละ card คือแอร์เครื่องไหน

**Priority**: High

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าตั้งค่า, **THEN** แสดงรายการ IP ทั้งหมดพร้อมชื่อปัจจุบัน (ถ้ามี)
2. **WHEN** user กดแก้ไขชื่อ IP, **THEN** แสดง input field ให้กรอกชื่อใหม่
3. **WHEN** user บันทึกชื่อใหม่, **THEN** ชื่อนั้นแสดงแทน IP ในทุกหน้าของระบบ
4. **IF** user ลบชื่อออก (ปล่อยว่าง), **THEN** แสดง IP address แทน

**Dependencies**: US-001

---

### US-015: จัดการ IP อุปกรณ์
**As a** ผู้ใช้งาน
**I want** เพิ่มหรือลบ IP อุปกรณ์ในระบบ
**So that** จัดการอุปกรณ์ที่ติดตามได้เอง

**Priority**: Low

**Acceptance Criteria**:
1. **WHEN** user กดเพิ่มอุปกรณ์, **THEN** แสดงฟอร์มกรอก IP address
2. **IF** IP format ไม่ถูกต้อง, **THEN** แสดง validation error, **ELSE** เพิ่ม IP เข้าระบบ
3. **WHEN** user กดลบอุปกรณ์, **THEN** แสดง dialog ยืนยัน
4. **WHEN** ยืนยันลบ, **THEN** ลบ IP และข้อมูลที่เกี่ยวข้องออกจากระบบ

**Dependencies**: US-014

---

### US-016: เปลี่ยน Password
**As a** ผู้ใช้งาน หรือ ช่างเทคนิค
**I want** เปลี่ยน password ของตัวเอง
**So that** รักษาความปลอดภัยของบัญชี

**Priority**: Low

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าตั้งค่า, **THEN** แสดงส่วน "เปลี่ยนรหัสผ่าน"
2. **WHEN** user กรอก password เดิมถูกต้องและ password ใหม่ตรงกัน 2 ช่อง, **THEN** บันทึก password ใหม่
3. **IF** password เดิมไม่ถูกต้อง, **THEN** แสดงข้อความ "รหัสผ่านเดิมไม่ถูกต้อง"
4. The system shall บังคับ password ใหม่ต้องมีความยาวอย่างน้อย 8 ตัวอักษร

**Dependencies**: US-001

---

### US-017: ดูข้อมูลแอปพลิเคชัน
**As a** ผู้ใช้งาน
**I want** ดูข้อมูลเกี่ยวกับแอป
**So that** ทราบเวอร์ชันและข้อมูลพื้นฐานของระบบ

**Priority**: Low

**Acceptance Criteria**:
1. **WHEN** user เข้าหน้าตั้งค่า, **THEN** แสดงส่วน "เกี่ยวกับแอป": ชื่อแอป, เวอร์ชัน, จำนวนอุปกรณ์ที่เชื่อมต่อ, ชื่อผู้พัฒนา, วันที่อัปเดตล่าสุด

**Dependencies**: US-001

---

### US-018: Backend แปลงค่า Sensor เป็น %
**As a** ระบบ
**I want** รับค่าดิบจาก sensor และแปลงเป็น % พร้อมระดับคุณภาพ
**So that** frontend แสดงผลได้ถูกต้องโดยไม่ต้องคำนวณเอง

**Priority**: High

**Acceptance Criteria**:
1. The system shall รับค่าดิบจาก sensor ผ่าน API endpoint
2. The system shall แปลงค่าดิบเป็น % (0-100) ตาม formula ที่กำหนด
3. The system shall กำหนดระดับคุณภาพ: ดีเยี่ยม (>=70%), ปานกลาง (40-69%), แย่ (<40%)
4. The system shall บันทึกทั้งค่าดิบและค่า % ลง database พร้อม timestamp

**Dependencies**: None

---

## Story Summary

| ID | Title | Area | Priority | Dependencies |
|----|-------|------|----------|--------------|
| US-001 | Login เข้าระบบ | Authentication | High | None |
| US-002 | Forgot Password | Authentication | Medium | US-001 |
| US-003 | Logout | Authentication | High | US-001 |
| US-004 | ดู Card คุณภาพแอร์ | Dashboard | High | US-001, US-014 |
| US-005 | Real-time Update | Dashboard | High | US-004 |
| US-006 | เรียกช่างจากหน้าหลัก | Dashboard | High | US-004, US-010 |
| US-007 | เลือกอุปกรณ์ดูประวัติ | History | Medium | US-001, US-014 |
| US-008 | ดูกราฟประวัติ | History | Medium | US-007 |
| US-009 | ดูตารางประวัติ | History | Medium | US-007 |
| US-010 | ดูรายการ Ticket | Technician | High | US-001, US-006 |
| US-011 | ยกเลิก Ticket | Technician | High | US-010 |
| US-012 | ดูรายละเอียด Ticket | Technician | Medium | US-010 |
| US-013 | ช่างอัปเดตสถานะ | Technician | High | US-001, US-010 |
| US-014 | ตั้งชื่ออุปกรณ์ | Settings | High | US-001 |
| US-015 | จัดการ IP | Settings | Low | US-014 |
| US-016 | เปลี่ยน Password | Settings | Low | US-001 |
| US-017 | ดูข้อมูลแอป | Settings | Low | US-001 |
| US-018 | Backend แปลงค่า Sensor | System | High | None |

---

## Story-Persona Matrix

| Story | ผู้ใช้งาน (User) | ช่างเทคนิค (Technician) |
|-------|-----------------|------------------------|
| US-001 | Primary | Primary |
| US-002 | Primary | Primary |
| US-003 | Primary | Primary |
| US-004 | Primary | - |
| US-005 | Primary | - |
| US-006 | Primary | - |
| US-007 | Primary | - |
| US-008 | Primary | - |
| US-009 | Primary | - |
| US-010 | Primary | Secondary |
| US-011 | Primary | - |
| US-012 | Secondary | Primary |
| US-013 | - | Primary |
| US-014 | Primary | - |
| US-015 | Primary | - |
| US-016 | Primary | Primary |
| US-017 | Primary | - |
| US-018 | System | System |

---

## Non-Functional Considerations

- **Performance**: API response ไม่เกิน 500ms; รองรับ polling ทุก 5 วินาทีจาก multiple users พร้อมกัน
- **Security**: JWT authentication; RBAC (USER/TECHNICIAN roles); HTTPS only; password hashing (bcrypt)
- **Availability**: ระบบพร้อมใช้งาน 24/7; graceful degradation เมื่อ sensor offline
- **Data Retention**: เก็บข้อมูล sensor history อย่างน้อย 30 วัน
