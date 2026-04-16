# Requirements Decisions (D1)

## Context Summary
- **Project**: Take it Clean — ระบบติดตามคุณภาพแอร์อัจฉริยะ
- **Type**: Greenfield, Angular + Spring Boot + MySQL
- **Domains**: Auth, Device Monitoring, Technician Management, System Settings
- **User Types**: ผู้ใช้งาน (User), ช่างเทคนิค (Technician)
- **Key Constraint**: ข้อมูลแอร์ส่งมาทุก 5 วินาที (real-time polling)

---

## Decision Questions

### D1-1: Personas
**Question**: ระบบมี 2 user types (ผู้ใช้งานและช่างเทคนิค) ต้องการสร้าง Persona documents แยกไหม?
- 1) Yes — สร้าง personas.md แยกสำหรับแต่ละ user type **(Recommended)**
- 2) No — รวม user types ไว้ใน requirements.md เลย
- 4) Other (please specify): _______

**Answer**: 1

---

### D1-2: ขอบเขต Authentication
**Question**: ระบบ Login/Logout ต้องการฟีเจอร์อะไรบ้าง?
- 1) Basic login/logout ด้วย username/password เท่านั้น **(Recommended)**
- 2) Login/logout + remember me + forgot password
- 3) Login/logout + JWT token + refresh token
- 4) Other (please specify): _______

**Answer**: 2

---

### D1-3: การแสดงผลคุณภาพแอร์
**Question**: ค่าคุณภาพแอร์ที่แสดงใน card คืออะไร และแบ่งระดับอย่างไร?
- 1) เปอร์เซ็นต์ 0-100% แบ่ง 3 ระดับ: ดีเยี่ยม (≥70%), ปานกลาง (40-69%), แย่ (<40%) **(Recommended — ตาม Figma)**
- 2) เปอร์เซ็นต์ 0-100% แบ่ง 4 ระดับ: ดีเยี่ยม/ดี/ปานกลาง/แย่
- 3) ค่าตัวเลขดิบจาก sensor โดยไม่แปลงเป็น %
- 4) Other (please specify): _______

**Answer**: 3 — backend รับค่าดิบจาก sensor แล้วแปลงเป็น % และระดับคุณภาพก่อนส่งให้ frontend

---

### D1-4: สถานะของอุปกรณ์
**Question**: อุปกรณ์แต่ละเครื่องมีสถานะอะไรได้บ้าง?
- 1) ออนไลน์, ออฟไลน์, กำลังซ่อม, รอช่าง **(Recommended — ตาม Figma)**
- 2) ออนไลน์, ออฟไลน์ เท่านั้น
- 3) ออนไลน์, ออฟไลน์, เสีย, ซ่อมแซม, รอช่าง, ช่างกำลังมา
- 4) Other (please specify): _______

**Answer**: 3

---

### D1-5: Real-time Data Update
**Question**: การอัปเดตข้อมูลแอร์ทุก 5 วินาทีจะใช้วิธีใด?
- 1) Frontend polling — Angular เรียก API ทุก 5 วินาที **(Recommended — ง่ายกว่า, เหมาะกับ Spring Boot)**
- 2) WebSocket — server push ข้อมูลมาที่ client
- 3) Server-Sent Events (SSE)
- 4) Other (please specify): _______

**Answer**: 1

---

### D1-6: ขอบเขตหน้าประวัติ (History)
**Question**: หน้าประวัติต้องการแสดงข้อมูลย้อนหลังนานแค่ไหน และ filter อะไรได้บ้าง?
- 1) ย้อนหลัง 1 ชม., 6 ชม., 1 วัน, 1 สัปดาห์ — เลือก IP ได้ **(Recommended — ตาม Figma)**
- 2) ย้อนหลัง 24 ชม. เท่านั้น — เลือก IP ได้
- 3) กำหนดช่วงวันที่เองได้ (date range picker)
- 4) Other (please specify): _______

**Answer**: 1,2

---

### D1-7: การเรียกช่าง
**Question**: flow การเรียกช่างเป็นอย่างไร?
- 1) User กดเรียกช่างจาก card ที่หน้าหลัก → สร้าง ticket → แสดงที่หน้าเรียกช่าง **(Recommended — ตาม Figma)**
- 2) User กรอกฟอร์มรายละเอียดก่อนเรียกช่าง
- 3) ระบบเรียกช่างอัตโนมัติเมื่อคุณภาพต่ำกว่า threshold
- 4) Other (please specify): _______

**Answer**: 1 , มีสถานะจากระบบขึ้นตรงรายละเอียดอัตโนมัติ และ แก้ไขเองได้

---

### D1-8: สถานะ Ticket การเรียกช่าง
**Question**: ticket การเรียกช่างมีสถานะอะไรบ้าง?
- 1) รอช่าง → ช่างกำลังมา → เสร็จสิ้น (3 สถานะ) **(Recommended — ตาม Figma)**
- 2) รอช่าง → ยืนยัน → ช่างกำลังมา → กำลังซ่อม → เสร็จสิ้น (5 สถานะ)
- 3) เปิด → ปิด (2 สถานะ)
- 4) Other (please specify): _______

**Answer**: 1 — คงไว้ 3 สถานะ (รอช่าง → ช่างกำลังมา → เสร็จสิ้น)

---

### D1-9: ใครเปลี่ยนสถานะ Ticket?
**Question**: ใครเป็นคนอัปเดตสถานะ ticket การเรียกช่าง?
- 1) Admin/ระบบหลังบ้านเปลี่ยนสถานะ (ไม่มี technician login) **(Recommended — scope เล็กกว่า)**
- 2) ช่างเทคนิค login เข้าระบบและเปลี่ยนสถานะเอง
- 3) User ที่เรียกช่างสามารถยกเลิกได้, ระบบ/admin เปลี่ยนสถานะอื่น
- 4) Other (please specify): _______

**Answer**: 2 , 3

---

### D1-10: หน้าตั้งค่าระบบ
**Question**: หน้าตั้งค่าระบบมีฟีเจอร์อะไรบ้าง?
- 1) ตั้งชื่อ IP แต่ละเครื่อง + ดูข้อมูลแอป (ชื่อ, เวอร์ชัน, จำนวนอุปกรณ์, ผู้พัฒนา) **(Recommended — ตาม Figma)**
- 2) ตั้งชื่อ IP + ดูข้อมูลแอป + เปลี่ยน password
- 3) ตั้งชื่อ IP + ดูข้อมูลแอป + จัดการ IP (เพิ่ม/ลบ)
- 4) Other (please specify): _______

**Answer**: 1,2,3

---

### D1-11: NFR — Non-Functional Requirements
**Question**: ต้องการกำหนด Non-Functional Requirements ไหม?
- 1) Yes — กำหนด performance, security, availability **(Recommended)**
- 2) No — ข้ามไปก่อน
- 4) Other (please specify): _______

**Answer**: 1

---

## Decisions Summary
<!-- Auto-populated after user fills answers above -->
- D1-1 Personas: Yes — สร้าง personas.md แยก
- D1-2 Authentication Scope: Login/logout + remember me + forgot password
- D1-3 Quality Display: ค่าดิบจาก sensor, backend แปลงเป็น % และระดับคุณภาพ (3 ระดับ: ดีเยี่ยม/ปานกลาง/แย่)
- D1-4 Device Status: ออนไลน์, ออฟไลน์, เสีย, ซ่อมแซม, รอช่าง, ช่างกำลังมา (6 สถานะ)
- D1-5 Real-time Method: Frontend polling ทุก 5 วินาที
- D1-6 History Scope: ย้อนหลัง 1ชม./6ชม./1วัน/1สัปดาห์ + 24ชม. — เลือก IP ได้
- D1-7 Technician Call Flow: กดจาก card → สร้าง ticket พร้อมรายละเอียดอัตโนมัติ + แก้ไขได้
- D1-8 Ticket Status: 3 สถานะ — รอช่าง → ช่างกำลังมา → เสร็จสิ้น
- D1-9 Ticket Status Updater: ช่างเทคนิค login เปลี่ยนสถานะได้ + User ยกเลิกได้
- D1-10 Settings Scope: ตั้งชื่อ IP + ดูข้อมูลแอป + เปลี่ยน password + จัดการ IP (เพิ่ม/ลบ)
- D1-11 NFR: Yes — performance, security, availability

## Validation Notes
**Conflicts Detected**: 1 | **Resolved**: 1
### Resolved: D1-8 vs D1-9 Ticket Status → คงไว้ 3 สถานะ ช่างเปลี่ยน "ช่างกำลังมา" → "เสร็จสิ้น" โดยตรง
### Resolved: D1-3 Quality Display → backend รับค่าดิบแล้วแปลงเป็น % ก่อนส่ง frontend

---

**Instructions**: ตอบคำถามด้านบนแล้วพิมพ์ "requirements decisions complete" หรือพิมพ์ "use recommendations" เพื่อใช้ตัวเลือกที่แนะนำทั้งหมด
