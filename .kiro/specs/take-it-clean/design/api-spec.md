# API Specification

## Overview
**API Style**: REST
**Base URL**: `http://localhost:8080/api/v1`
**Auth**: JWT via `Authorization: Bearer <token>`
**Docs**: Swagger UI ที่ `/swagger-ui.html`

## API Conventions
- **Response Format**: `{ success, message, code, data, timestamp }`
- **Error Format**: `{ success: false, message, code, data: null, timestamp }`
- **Versioning**: URL-based `/api/v1/`

---

## Authentication Endpoints

### POST /api/v1/auth/login
- **Auth**: Public
- **Request**:
```json
{ "username": "string", "password": "string", "rememberMe": false }
```
- **Response 200**:
```json
{
  "success": true, "code": "SUCCESS",
  "data": { "accessToken": "jwt...", "role": "USER", "username": "string" }
}
```
- **Errors**: 401 AUTH_003 (credentials ผิด)

### POST /api/v1/auth/logout
- **Auth**: Required
- **Response 200**: `{ "success": true, "code": "SUCCESS", "data": null }`

### POST /api/v1/auth/forgot-password
- **Auth**: Public
- **Request**: `{ "email": "string" }`
- **Response 200**: `{ "success": true, "message": "ส่ง link ไปยัง email แล้ว" }`

### POST /api/v1/auth/reset-password
- **Auth**: Public
- **Request**: `{ "token": "string", "newPassword": "string" }`
- **Response 200**: `{ "success": true }`
- **Errors**: 400 VALIDATION_001 (token หมดอายุหรือใช้แล้ว)

### PUT /api/v1/auth/password
- **Auth**: Required (USER/TECHNICIAN)
- **Request**: `{ "currentPassword": "string", "newPassword": "string" }`
- **Response 200**: `{ "success": true }`
- **Errors**: 401 AUTH_003 (password เดิมผิด)

---

## Device Endpoints

### GET /api/v1/devices
- **Auth**: Required (USER)
- **Description**: ดึง device ทั้งหมดของ user พร้อม latest quality
- **Response 200**:
```json
{
  "success": true, "code": "SUCCESS",
  "data": [
    {
      "id": 1, "ipAddress": "192.168.1.101",
      "aliasName": "ห้องนอน", "status": "ONLINE",
      "qualityPercent": 88.0, "qualityLevel": "EXCELLENT",
      "lastUpdated": "2026-04-07T10:00:00Z"
    }
  ]
}
```

### GET /api/v1/devices/{id}/history
- **Auth**: Required (USER)
- **Query Params**: `range=1h|6h|1d|1w` (default: 1h)
- **Response 200**:
```json
{
  "success": true, "code": "SUCCESS",
  "data": {
    "deviceId": 1, "aliasName": "ห้องนอน", "range": "1h",
    "readings": [
      { "qualityPercent": 88.0, "qualityLevel": "EXCELLENT", "recordedAt": "2026-04-07T10:00:00Z" }
    ]
  }
}
```

### POST /api/v1/sensor/data
- **Auth**: Public (IoT sensor)
- **Request**:
```json
{ "ipAddress": "192.168.1.101", "rawValue": 750.5, "timestamp": "2026-04-07T10:00:00Z" }
```
- **Response 201**: `{ "success": true, "data": { "qualityPercent": 88.0, "qualityLevel": "EXCELLENT" } }`

---

## Ticket Endpoints

### POST /api/v1/tickets
- **Auth**: Required (USER)
- **Request**:
```json
{ "deviceId": 1, "description": "คุณภาพแอร์ต่ำมาก ต้องตรวจสอบ" }
```
- **Response 201**:
```json
{
  "success": true, "code": "SUCCESS",
  "data": { "id": 1, "deviceId": 1, "deviceName": "ห้องนอน", "status": "WAITING", "calledAt": "..." }
}
```
- **Errors**: 409 CONFLICT_001 (มี ticket ที่ยังไม่เสร็จอยู่แล้ว)

### GET /api/v1/tickets
- **Auth**: Required (USER/TECHNICIAN)
- **Query Params**: `status=WAITING|TECH_COMING|COMPLETED` (optional)
- **Description**: USER เห็นเฉพาะ ticket ของตัวเอง, TECHNICIAN เห็นเฉพาะที่ได้รับมอบหมาย
- **Response 200**: `{ "data": [ { ticket objects } ] }`

### GET /api/v1/tickets/{id}
- **Auth**: Required
- **Response 200**: `{ "data": { ticket detail with history } }`

### PUT /api/v1/tickets/{id}/status
- **Auth**: Required (TECHNICIAN)
- **Request**: `{ "status": "TECH_COMING|COMPLETED" }`
- **Response 200**: `{ "data": { updated ticket } }`
- **Errors**: 403 AUTH_002 (ไม่ใช่ TECHNICIAN), 400 VALIDATION_001 (status ไม่ถูก flow)

### DELETE /api/v1/tickets/{id}
- **Auth**: Required (USER)
- **Description**: ยกเลิก ticket ที่ status = WAITING เท่านั้น
- **Response 204**: No content
- **Errors**: 400 VALIDATION_001 (status ไม่ใช่ WAITING)

---

## Settings Endpoints

### PUT /api/v1/settings/devices/{id}/alias
- **Auth**: Required (USER)
- **Request**: `{ "aliasName": "ห้องนอน" }`
- **Response 200**: `{ "data": { "deviceId": 1, "aliasName": "ห้องนอน" } }`

### POST /api/v1/settings/devices
- **Auth**: Required (USER)
- **Request**: `{ "ipAddress": "192.168.1.105" }`
- **Response 201**: `{ "data": { "id": 5, "ipAddress": "192.168.1.105" } }`
- **Errors**: 400 VALIDATION_001 (IP format ผิด), 409 CONFLICT_001 (IP ซ้ำ)

### DELETE /api/v1/settings/devices/{id}
- **Auth**: Required (USER)
- **Response 204**: No content

### GET /api/v1/settings/app-info
- **Auth**: Required (USER)
- **Response 200**:
```json
{
  "data": {
    "appName": "Take it Clean", "version": "1.0.0",
    "deviceCount": 4, "developer": "TakeITSolution",
    "lastUpdated": "มี.ค. 2026"
  }
}
```
