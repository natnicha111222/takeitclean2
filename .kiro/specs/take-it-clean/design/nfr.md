# Non-Functional Requirements & Infrastructure

---

## Performance

- **Response Time**: API response < 500ms p95 สำหรับทุก endpoint
- **Polling Load**: รองรับ polling ทุก 5 วินาทีจาก 50 users พร้อมกัน (600 req/min)
- **Concurrent Users**: Normal 20, Peak 50
- **History Query**: Query ประวัติ 1 สัปดาห์ต้องเสร็จใน < 1 วินาที

---

## Scalability

- **Horizontal Scaling**: รองรับการเพิ่ม instance ของ Spring Boot ได้ (stateless JWT)
- **Data Growth**: ข้อมูล sensor ทุก 5 วินาที × 4 devices = ~69,120 records/วัน
- **DB Index**: ต้องมี composite index บน `(device_id, recorded_at)` สำหรับ history query

---

## Security

- **Authentication**: JWT stateless, access token อายุ 1 ชม.
- **Authorization**: RBAC — USER และ TECHNICIAN roles
- **Encryption**: In transit — HTTPS (production), At rest — MySQL encryption (optional)
- **Password**: bcrypt hashing (strength 10)
- **Secret Management**: JWT secret ผ่าน environment variable (ห้าม hardcode)
- **CORS**: อนุญาตเฉพาะ frontend origin

**Roles & Permissions**:
| Role | Permissions |
|------|-------------|
| USER | ดู devices ของตัวเอง, ดูประวัติ, สร้าง/ยกเลิก ticket, ตั้งค่าระบบ |
| TECHNICIAN | ดู ticket ที่ได้รับมอบหมาย, อัปเดตสถานะ ticket |

---

## Availability & Reliability

- **Uptime SLA**: Best effort (development/staging)
- **Data Retention**: เก็บ AirQualityReading อย่างน้อย 30 วัน
- **Graceful Degradation**: ถ้า sensor offline แสดงสถานะ "ออฟไลน์" ไม่ crash
- **Health Check**: `GET /actuator/health` (Spring Boot Actuator)

---

## Infrastructure

### Local Development (Docker Compose)
| Component | Service | Configuration |
|-----------|---------|---------------|
| Database | MySQL 8.x | Port 3306, volume persistence |
| Backend | Spring Boot | Port 8080, hot reload |
| Frontend | Angular CLI | Port 4200, hot reload |

### Production (Future)
| Component | Service | Configuration |
|-----------|---------|---------------|
| Backend | Container (Docker) | TBD |
| Database | MySQL managed | TBD |
| Frontend | Static hosting (Nginx/CDN) | TBD |

---

## Data Management

- **Migration Tool**: Flyway — scripts ใน `db/migration/V{n}__*.sql`
- **Retention**: AirQualityReading — 30 วัน, ServiceTicket — ไม่จำกัด
- **Deletion**: Hard delete (ไม่ใช้ soft delete)
- **Backup**: TBD (production)

---

## Observability

| Concern | Tool | Configuration |
|---------|------|---------------|
| Logging | Spring Boot Logback | INFO level, structured |
| Health | Spring Actuator | /actuator/health |
| API Docs | SpringDoc OpenAPI | /swagger-ui.html |

---

## CI/CD & Deployment

**Local Dev**:
```bash
# Backend
docker-compose up -d  # MySQL
mvn spring-boot:run

# Frontend
ng serve
```

**Build**:
```bash
# Backend
mvn clean package -DskipTests

# Frontend
ng build --configuration=production
```
