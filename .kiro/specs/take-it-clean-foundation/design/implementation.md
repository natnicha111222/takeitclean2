# Implementation Specifications — Foundation Unit

## Code Organization

**Architecture Pattern**: Layered Architecture (Controller → Service → Repository)
**Repository**: Multi-repo (take-it-clean-frontend / take-it-clean-backend)

### Frontend Directory Structure (take-it-clean-frontend)
```
take-it-clean-frontend/
├── src/
│   ├── app/
│   │   ├── core/                          # Singleton services, guards, interceptors
│   │   │   ├── auth/
│   │   │   │   ├── auth.service.ts        # Login, logout, token management
│   │   │   │   └── auth.service.spec.ts
│   │   │   ├── interceptors/
│   │   │   │   └── http.interceptor.ts    # JWT header + error handling
│   │   │   ├── guards/
│   │   │   │   ├── auth.guard.ts          # ป้องกัน route ที่ต้อง login
│   │   │   │   └── role.guard.ts          # ป้องกัน route ตาม role
│   │   │   └── core.module.ts
│   │   ├── shared/                        # Reusable components, models, utils
│   │   │   ├── components/
│   │   │   │   ├── loading-spinner/
│   │   │   │   └── toast-notification/
│   │   │   ├── models/                    # TypeScript interfaces (sync กับ Java DTOs)
│   │   │   │   ├── api-response.model.ts
│   │   │   │   ├── user.model.ts
│   │   │   │   ├── device.model.ts
│   │   │   │   ├── ticket.model.ts
│   │   │   │   └── index.ts
│   │   │   └── shared.module.ts
│   │   ├── features/
│   │   │   ├── auth/                      # Unit 1: Login, forgot-password
│   │   │   ├── dashboard/                 # Unit 2: Home page
│   │   │   ├── history/                   # Unit 2: History
│   │   │   ├── technician/                # Unit 3: Ticket management
│   │   │   └── settings/                  # Unit 4: Settings
│   │   ├── app.component.ts
│   │   ├── app.routes.ts                  # Lazy-loaded routes
│   │   └── app.config.ts
│   ├── environments/
│   │   ├── environment.ts                 # { apiUrl: 'http://localhost:8080' }
│   │   └── environment.prod.ts
│   └── assets/
├── angular.json
├── package.json
└── tsconfig.json
```

### Backend Directory Structure (take-it-clean-backend)
```
take-it-clean-backend/
├── src/
│   ├── main/
│   │   ├── java/com/takeitclean/
│   │   │   ├── TakeItCleanApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java        # Spring Security + JWT setup
│   │   │   │   ├── CorsConfig.java            # CORS สำหรับ Angular frontend
│   │   │   │   └── OpenApiConfig.java         # SpringDoc Swagger UI
│   │   │   ├── common/
│   │   │   │   ├── response/
│   │   │   │   │   └── ApiResponse.java       # { success, message, code, data, timestamp }
│   │   │   │   ├── exception/
│   │   │   │   │   ├── AppException.java      # Base exception
│   │   │   │   │   ├── ErrorCode.java         # Enum: AUTH_001, NOT_FOUND, etc.
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   └── security/
│   │   │   │       ├── JwtUtil.java           # Generate/validate JWT
│   │   │   │       ├── JwtAuthFilter.java     # Filter: extract token → set context
│   │   │   │       └── UserDetailsServiceImpl.java
│   │   │   ├── auth/                          # Unit 1 (placeholder)
│   │   │   ├── device/                        # Unit 2 (placeholder)
│   │   │   ├── technician/                    # Unit 3 (placeholder)
│   │   │   └── settings/                      # Unit 4 (placeholder)
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/
│   │           └── migration/
│   │               ├── V1__create_users_table.sql
│   │               ├── V2__create_devices_table.sql
│   │               ├── V3__create_air_quality_readings_table.sql
│   │               ├── V4__create_service_tickets_table.sql
│   │               ├── V5__create_device_aliases_table.sql
│   │               └── V6__create_password_reset_tokens_table.sql
│   └── test/
│       └── java/com/takeitclean/
│           └── common/
│               ├── JwtUtilTest.java
│               └── GlobalExceptionHandlerTest.java
├── pom.xml
└── docker-compose.yml
```

### Module Boundaries
- Controllers ต้องไม่มี business logic — delegate ไปที่ Service เท่านั้น
- Services ต้องไม่ access database โดยตรง — ใช้ผ่าน Repository
- `common/` package เป็น shared infrastructure — ห้าม import จาก feature packages
- Feature packages (auth, device, technician, settings) ต้องไม่ import ซึ่งกันและกันโดยตรง ยกเว้นผ่าน Service injection

---

## Technology Stack

### Frontend Dependencies
| Package | Version | Purpose |
|---------|---------|---------|
| @angular/core | 17.x | Angular framework |
| @angular/material | 17.x | UI components |
| @angular/router | 17.x | Routing |
| rxjs | 7.x | Reactive programming |
| typescript | 5.x | Language |

### Backend Dependencies (pom.xml)
| Dependency | Version | Purpose |
|-----------|---------|---------|
| spring-boot-starter-web | 3.x | REST API |
| spring-boot-starter-security | 3.x | Security |
| spring-boot-starter-data-jpa | 3.x | ORM |
| mysql-connector-j | 8.x | MySQL driver |
| jjwt-api + jjwt-impl | 0.12.x | JWT |
| flyway-core | 9.x | DB migrations |
| springdoc-openapi-starter-webmvc-ui | 2.x | Swagger UI |
| lombok | latest | Boilerplate reduction |
| spring-boot-starter-test | 3.x | Testing |

---

## Development Setup

### Prerequisites
- Node.js 20+ และ npm
- Java 17+ และ Maven 3.8+
- MySQL 8.x (หรือ Docker)
- Docker + Docker Compose (optional)

### Frontend Setup
```bash
git clone https://github.com/[org]/take-it-clean-frontend.git
cd take-it-clean-frontend
npm install
# แก้ไข src/environments/environment.ts ให้ชี้ไปที่ backend
ng serve
# เปิด http://localhost:4200
```

### Backend Setup
```bash
git clone https://github.com/[org]/take-it-clean-backend.git
cd take-it-clean-backend
# สร้าง database
mysql -u root -p -e "CREATE DATABASE takeitclean;"
# แก้ไข application.yml
mvn spring-boot:run
# เปิด http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### Docker Compose Setup (ทั้งระบบ)
```bash
# ใน take-it-clean-backend/
docker-compose up -d
# จะ start: MySQL + Spring Boot backend
# Frontend ยังต้อง run แยก: ng serve
```

### Environment Variables (application.yml)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/takeitclean
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:password}
  jpa:
    hibernate:
      ddl-auto: validate  # Flyway จัดการ schema
    show-sql: false

app:
  jwt:
    secret: ${JWT_SECRET:your-secret-key-min-256-bits}
    expiration: 3600000        # 1 hour (ms)
    refresh-expiration: 2592000000  # 30 days (ms)

server:
  port: 8080

springdoc:
  swagger-ui:
    path: /swagger-ui.html
```

### Frontend Environment Variables
```typescript
// src/environments/environment.ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api/v1'
};
```

---

## Key Implementation Details

### JWT Filter (Backend)
```java
// common/security/JwtAuthFilter.java
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.validateToken(token)) {
                // set SecurityContextHolder
            }
        }
        chain.doFilter(request, response);
    }
}
```

### HTTP Interceptor (Frontend)
```typescript
// core/interceptors/http.interceptor.ts
export const httpInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('access_token');
  if (token) {
    req = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` }
    });
  }
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        authService.logout();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    })
  );
};
```

### ApiResponse Wrapper (Backend)
```java
// common/response/ApiResponse.java
@Data
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private String code;
    private T data;
    private String timestamp;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", "SUCCESS", data,
            Instant.now().toString());
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(false, message, code, null,
            Instant.now().toString());
    }
}
```

---

## Testing

**Unit Tests (Backend)**: JUnit 5 + Mockito — `mvn test`
**Unit Tests (Frontend)**: Jasmine + Karma — `ng test --watch=false`

**Coverage Target**: 70% สำหรับ common/ package

---

## Git Workflow

**Branching**: GitHub Flow (main + feature branches)
**Branch Naming**: `feature/[unit]-[description]`, `bugfix/[description]`
**Commit Messages**: Conventional Commits — `feat:`, `fix:`, `chore:`, `test:`
