# Foundation Specification

## Summary
- **Team**: Small team (2-4 คน)
- **Repo**: Multi-repo (take-it-clean-frontend / take-it-clean-backend)
- **Architecture**: Layered Monolith (Angular SPA + Spring Boot REST API)
- **Gateway**: N/A (Direct — Monolith)
- **Auth**: JWT stateless — token ใน Authorization header, refresh token ใน httpOnly cookie
- **Error Format**: Custom envelope `{ success, message, code, data, timestamp }`
- **Inter-Unit Comms**: Direct method calls (Spring @Service injection)
- **Database**: Shared DB, shared schema (MySQL)
- **Shared Types**: Manual sync — TypeScript interfaces ตรงกับ Java DTOs
- **Frontend**: Separate repo (take-it-clean-frontend)
- **Infrastructure Units**: Foundation (combined — project scaffold + DB + auth middleware)

---

## Team Assignments

| Unit | Priority | Sequence |
|------|----------|----------|
| Foundation | Foundation | 1st — ต้องเสร็จก่อนทุก unit |
| Auth | High | 2nd — ทุก unit ต้องการ auth |
| Device Monitoring | High | 3rd — core feature หลัก |
| Technician Management | High | 4th — ขึ้นกับ Device Monitoring |
| Settings | Medium | 5th — independent ที่สุด |

**Parallel Work**: Auth (backend) และ Foundation (frontend scaffold) สามารถทำพร้อมกันได้บางส่วน

---

## Repository Structure

**Strategy**: Multi-repo
**Rationale**: ทีม 2-4 คน แยก repo ทำให้ deploy frontend/backend อิสระกัน และ manage permissions แยกกันได้

```
take-it-clean-frontend/          # Angular SPA
├── src/
│   ├── app/
│   │   ├── core/                # Guards, interceptors, services หลัก
│   │   │   ├── auth/
│   │   │   ├── interceptors/
│   │   │   └── guards/
│   │   ├── shared/              # Shared components, pipes, directives
│   │   │   ├── components/
│   │   │   ├── models/          # TypeScript interfaces (manual sync กับ backend DTOs)
│   │   │   └── utils/
│   │   ├── features/
│   │   │   ├── auth/            # Login, forgot-password
│   │   │   ├── dashboard/       # Home page, device cards
│   │   │   ├── history/         # History graphs and tables
│   │   │   ├── technician/      # Ticket management
│   │   │   └── settings/        # System settings
│   │   └── app.routes.ts
│   ├── environments/
│   └── assets/
├── angular.json
└── package.json

take-it-clean-backend/           # Spring Boot REST API
├── src/main/java/com/takeitclean/
│   ├── config/                  # Security, CORS, JWT config
│   ├── common/                  # Shared DTOs, exceptions, response wrapper
│   │   ├── dto/
│   │   ├── exception/
│   │   └── response/
│   ├── auth/                    # Auth module (Unit 1)
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   └── dto/
│   ├── device/                  # Device Monitoring module (Unit 2)
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   └── dto/
│   ├── technician/              # Technician Management module (Unit 3)
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   └── dto/
│   └── settings/                # Settings module (Unit 4)
│       ├── controller/
│       ├── service/
│       ├── repository/
│       └── dto/
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/            # Flyway migration scripts
└── pom.xml
```

**Ownership Rules**:
- `take-it-clean-frontend` — Frontend team owns, PR review required
- `take-it-clean-backend` — Backend team owns, PR review required
- `common/` package — ทุกคน review ก่อน merge

---

## Authentication & Authorization

**Approach**: JWT Stateless

**Token Strategy**:
- Access Token: JWT, อายุ 1 ชั่วโมง, ส่งใน `Authorization: Bearer <token>` header
- Refresh Token: opaque token, อายุ 30 วัน (ถ้า remember me), เก็บใน httpOnly cookie

**Shared Auth Contract**:
```typescript
// Frontend (TypeScript)
interface AuthUser {
  userId: number;
  username: string;
  email: string;
  role: 'USER' | 'TECHNICIAN';
}

interface JwtPayload {
  sub: string;       // userId
  username: string;
  role: string;
  iat: number;
  exp: number;
}
```

```java
// Backend (Java)
public class AuthContext {
    private Long userId;
    private String username;
    private String role; // "USER" | "TECHNICIAN"
}
```

**Authorization**: RBAC — 2 roles
- `USER`: เข้าถึง dashboard, history, ticket (create/cancel), settings
- `TECHNICIAN`: เข้าถึง ticket list (assigned), update ticket status

**Enforced at**: Spring Security filter chain (backend), Route Guards (frontend)

**Angular Auth Guard**:
```typescript
// core/guards/auth.guard.ts
canActivate(): boolean {
  if (!authService.isLoggedIn()) {
    router.navigate(['/login']);
    return false;
  }
  return true;
}
```

**Spring Security JWT Filter**:
```java
// config/JwtAuthenticationFilter.java
// ดึง token จาก Authorization header → validate → set SecurityContext
```

---

## Error Handling

**Format**: Custom Envelope

**Standard Response Shape**:
```typescript
// ใช้ทั้ง success และ error responses
interface ApiResponse<T> {
  success: boolean;
  message: string;
  code: string;        // "SUCCESS", "AUTH_001", "NOT_FOUND", etc.
  data: T | null;
  timestamp: string;   // ISO 8601
}
```

```java
// common/response/ApiResponse.java
@Data
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private String code;
    private T data;
    private String timestamp;

    public static <T> ApiResponse<T> success(T data) { ... }
    public static <T> ApiResponse<T> error(String code, String message) { ... }
}
```

**Error Code Convention**: `[DOMAIN]_[NUMBER]`

**Shared Error Codes**:
| Code | HTTP Status | ความหมาย |
|------|-------------|----------|
| SUCCESS | 200 | สำเร็จ |
| VALIDATION_001 | 400 | ข้อมูลไม่ถูกต้อง |
| AUTH_001 | 401 | Token ไม่ถูกต้องหรือหมดอายุ |
| AUTH_002 | 403 | ไม่มีสิทธิ์เข้าถึง |
| AUTH_003 | 401 | Username/password ไม่ถูกต้อง |
| NOT_FOUND | 404 | ไม่พบข้อมูล |
| CONFLICT_001 | 409 | ข้อมูลซ้ำ (เช่น ticket ซ้ำ) |
| INTERNAL | 500 | ข้อผิดพลาดภายในระบบ |

**Global Exception Handler**:
```java
// common/exception/GlobalExceptionHandler.java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<?>> handleAppException(AppException ex) { ... }
}
```

---

## Inter-Unit Communication

**Pattern**: Direct method calls (Spring @Service injection)

เนื่องจากเป็น Layered Monolith ทุก unit อยู่ใน JVM เดียวกัน การสื่อสารระหว่าง unit ทำผ่าน Spring dependency injection

```java
// ตัวอย่าง: Technician unit เรียก Device unit
@Service
public class TicketService {
    private final DeviceService deviceService; // inject จาก Device unit

    public TicketResponse createTicket(CreateTicketRequest req) {
        DeviceDto device = deviceService.getDeviceById(req.getDeviceId());
        // ...
    }
}
```

**Rule**: Unit ที่ downstream ต้องการข้อมูลจาก upstream ให้ inject Service โดยตรง ห้าม circular dependency

---

## Database Strategy

**Approach**: Shared database, shared schema

**Database**: MySQL 8.x, database name: `takeitclean`

**Migration Tool**: Flyway — scripts อยู่ที่ `src/main/resources/db/migration/`

**Naming Convention**:
- Tables: `snake_case` (users, devices, air_quality_readings, service_tickets, device_aliases)
- Migration files: `V{version}__{description}.sql` เช่น `V1__create_users_table.sql`

**Core Tables** (สร้างใน Foundation phase):
```sql
-- users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'TECHNICIAN') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- devices
CREATE TABLE devices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ip_address VARCHAR(45) NOT NULL,
    user_id BIGINT NOT NULL,
    status ENUM('ONLINE','OFFLINE','BROKEN','REPAIRING','WAITING_TECH','TECH_COMING') DEFAULT 'OFFLINE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- air_quality_readings
CREATE TABLE air_quality_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL,
    raw_value DOUBLE NOT NULL,
    quality_percent DOUBLE NOT NULL,
    quality_level ENUM('EXCELLENT','MODERATE','POOR') NOT NULL,
    recorded_at TIMESTAMP NOT NULL,
    INDEX idx_device_recorded (device_id, recorded_at),
    FOREIGN KEY (device_id) REFERENCES devices(id)
);

-- service_tickets
CREATE TABLE service_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    technician_id BIGINT,
    status ENUM('WAITING','TECH_COMING','COMPLETED') DEFAULT 'WAITING',
    description TEXT,
    quality_at_call DOUBLE,
    called_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES devices(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (technician_id) REFERENCES users(id)
);

-- device_aliases
CREATE TABLE device_aliases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    alias_name VARCHAR(100) NOT NULL,
    UNIQUE KEY uk_device_user (device_id, user_id),
    FOREIGN KEY (device_id) REFERENCES devices(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- password_reset_tokens
CREATE TABLE password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## Shared Types & Contracts

**Strategy**: Manual sync

**Frontend TypeScript Models** (ใน `src/app/shared/models/`):
```typescript
// models/device.model.ts
export type DeviceStatus = 'ONLINE' | 'OFFLINE' | 'BROKEN' | 'REPAIRING' | 'WAITING_TECH' | 'TECH_COMING';
export type QualityLevel = 'EXCELLENT' | 'MODERATE' | 'POOR';

export interface Device {
  id: number;
  ipAddress: string;
  aliasName?: string;
  status: DeviceStatus;
  qualityPercent?: number;
  qualityLevel?: QualityLevel;
  lastUpdated?: string;
}

// models/ticket.model.ts
export type TicketStatus = 'WAITING' | 'TECH_COMING' | 'COMPLETED';

export interface ServiceTicket {
  id: number;
  deviceId: number;
  deviceName: string;
  status: TicketStatus;
  description: string;
  qualityAtCall: number;
  calledAt: string;
  completedAt?: string;
  technicianName?: string;
}

// models/api-response.model.ts
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  code: string;
  data: T | null;
  timestamp: string;
}
```

---

## Code & Data Conventions

### Code
- **Backend Language**: Java 17+, Spring Boot 3.x
- **Frontend Language**: TypeScript 5.x, Angular 17+
- **Naming (Backend)**: camelCase methods, PascalCase classes, UPPER_SNAKE_CASE constants
- **Naming (Frontend)**: camelCase variables/functions, PascalCase components/interfaces, kebab-case files
- **Testing (Backend)**: JUnit 5 + Mockito, test class suffix `*Test`
- **Testing (Frontend)**: Jasmine + Karma, spec file suffix `*.spec.ts`
- **Linting (Backend)**: Checkstyle (optional)
- **Linting (Frontend)**: ESLint + Prettier

### Data
- **IDs**: Auto-increment BIGINT (MySQL)
- **Timestamps**: ISO 8601 UTC (`2026-04-07T10:00:00Z`)
- **Soft deletes**: ไม่ใช้ (hard delete)
- **API Base URL**: `/api/v1/`

---

## Integration Contracts (Sketches)

### Auth → Device Monitoring
Device Monitoring ต้องการ userId จาก JWT token เพื่อ filter devices

```
GET /api/v1/devices          → ดึง devices ของ user ที่ login อยู่
GET /api/v1/devices/{id}/history?range=1h|6h|1d|1w
POST /api/v1/sensor/data     → รับข้อมูลจาก IoT sensor
```

### Device Monitoring → Technician Management
```
POST /api/v1/tickets         → สร้าง ticket (ส่ง deviceId, description)
GET  /api/v1/tickets         → ดู tickets (filter by status, role)
PUT  /api/v1/tickets/{id}/status → อัปเดตสถานะ (TECHNICIAN only)
DELETE /api/v1/tickets/{id}  → ยกเลิก ticket (USER only, WAITING status)
```

### Auth → Settings
```
PUT  /api/v1/settings/devices/{id}/alias → ตั้งชื่อ device
POST /api/v1/settings/devices            → เพิ่ม device
DELETE /api/v1/settings/devices/{id}     → ลบ device
PUT  /api/v1/auth/password               → เปลี่ยน password
GET  /api/v1/settings/app-info           → ดูข้อมูลแอป
```

---

## Logging & Observability

**Log Format**: Structured (Spring Boot default + Logback)
**Correlation**: Request ID via `X-Request-Id` header (generate ใน filter ถ้าไม่มี)
**Log Levels**: ERROR (exceptions), WARN (business rule violations), INFO (key operations), DEBUG (dev only)

**Angular HTTP Interceptor** (logging + auth token):
```typescript
// core/interceptors/http.interceptor.ts
// 1. เพิ่ม Authorization header
// 2. Handle 401 → redirect to login
// 3. Handle errors → show toast notification
```

---

## Sync Schedule

| Activity | Frequency | Purpose |
|----------|-----------|---------|
| Code review | Per PR | ตรวจสอบ code quality |
| Integration check | Weekly | ตรวจสอบ API contract ระหว่าง frontend/backend |
| Design review | Per unit | ตรวจสอบ design ก่อน implement |
