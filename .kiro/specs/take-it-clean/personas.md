# Personas

## Overview
ระบบ Take it Clean รองรับ 2 user types ที่มี workflow และความต้องการแตกต่างกัน

---

## Persona 1: ผู้ใช้งาน (User)

**Demographics**:
- Role: เจ้าของบ้าน/อาคารที่ติดตั้งเครื่องปรับอากาศหลายเครื่อง
- Technical Proficiency: Novice — ใช้งานแอปทั่วไปได้ ไม่มีความรู้ด้าน IT
- Usage Frequency: Daily — เช็คสถานะแอร์ทุกวัน

**Goals**:
- Primary: ติดตามสถานะและคุณภาพของแอร์แต่ละเครื่องแบบ real-time
- Secondary: เรียกช่างได้ทันทีเมื่อแอร์มีปัญหา, ดูประวัติการทำงานของแอร์

**Pain Points**:
- ไม่รู้ว่าแอร์เครื่องไหนมีปัญหาจนกว่าจะรู้สึกร้อนหรือแอร์ดับ
- ต้องโทรหาช่างเองและไม่รู้ว่าช่างจะมาเมื่อไหร่
- ไม่มีข้อมูลประวัติการทำงานของแอร์เพื่อวางแผนการบำรุงรักษา

**User Journey**:
1. Entry: Login เข้าระบบด้วย username/password
2. Action: ดู dashboard หน้าหลัก → เห็น card แต่ละเครื่อง → กดเรียกช่างเมื่อคุณภาพต่ำ
3. Outcome: รู้สถานะแอร์ทุกเครื่อง และติดตามสถานะการซ่อมได้

**Implications for Requirements**:
- UI ต้องเรียบง่าย อ่านสถานะได้ทันทีจาก card
- ต้องแสดงสีและ label ที่ชัดเจนสำหรับระดับคุณภาพ
- การเรียกช่างต้องทำได้ด้วยการกดปุ่มเดียว

---

## Persona 2: ช่างเทคนิค (Technician)

**Demographics**:
- Role: ช่างซ่อมเครื่องปรับอากาศที่รับงานผ่านระบบ
- Technical Proficiency: Intermediate — ใช้สมาร์ทโฟนและแอปได้คล่อง
- Usage Frequency: Daily — รับและอัปเดตงานทุกวัน

**Goals**:
- Primary: ดูรายการงานที่ได้รับมอบหมายและอัปเดตสถานะงาน
- Secondary: ดูรายละเอียดปัญหาของแอร์ก่อนไปซ่อม

**Pain Points**:
- ไม่มีข้อมูลรายละเอียดปัญหาก่อนไปถึงที่หมาย
- ต้องโทรแจ้งสถานะงานแทนที่จะอัปเดตผ่านระบบ

**User Journey**:
1. Entry: Login เข้าระบบด้วย account ช่าง
2. Action: ดูรายการ ticket ที่ได้รับ → อัปเดตสถานะ (ช่างกำลังมา → เสร็จสิ้น)
3. Outcome: จัดการงานได้อย่างมีระบบ ลูกค้าทราบสถานะ real-time

**Implications for Requirements**:
- ต้องมี role-based access — ช่างเห็นเฉพาะ ticket ที่เกี่ยวข้อง
- การอัปเดตสถานะต้องทำได้ง่ายและรวดเร็ว
- ต้องแสดงรายละเอียดปัญหา (IP, ค่าคุณภาพ, เวลาที่เรียก)

---

## Persona-Requirement Matrix

| Requirement Area | ผู้ใช้งาน (User) | ช่างเทคนิค (Technician) | Priority |
|-----------------|-----------------|------------------------|----------|
| Authentication | Primary | Primary | High |
| Dashboard / หน้าหลัก | Primary | N/A | High |
| ประวัติ (History) | Primary | N/A | Medium |
| เรียกช่าง (Ticket Create) | Primary | N/A | High |
| จัดการ Ticket | Secondary (ยกเลิก) | Primary (อัปเดตสถานะ) | High |
| ตั้งค่าระบบ | Primary | N/A | Medium |

**Legend**: Primary (core), Secondary (nice-to-have), N/A (not relevant)

---

## Design Implications

**Architecture**: ต้องมี Role-Based Access Control (RBAC) — USER role และ TECHNICIAN role
**UI/UX**: User ต้องการ UI เรียบง่าย อ่านสถานะได้ทันที; Technician ต้องการ list view ที่จัดการงานได้รวดเร็ว
**Data & Privacy**: User เห็นเฉพาะอุปกรณ์ของตัวเอง; Technician เห็นเฉพาะ ticket ที่ได้รับมอบหมาย
