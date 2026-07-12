# Driver Management System - Backend Core (v2)

Backend core viết lại từ source gốc: **Spring Boot 3.2 + Java 21 + Spring Data JPA + PostgreSQL** (bỏ MyBatis).
Giai đoạn này **chưa** tích hợp MQTT / WebSocket / UDP / Supabase Storage / Firebase — chỉ có API CRUD cơ bản +
đăng nhập/đăng ký (JWT). Các phần đó sẽ được thêm lại dần sau khi core ổn định.

## 1. Yêu cầu môi trường

- JDK 21
- Maven 3.9+
- PostgreSQL 14+ chạy local (hoặc Docker)

## 2. Tạo database local

```bash
psql -U postgres
CREATE DATABASE driver_management;
```

Hoặc bằng Docker:

```bash
docker run --name pg-driver -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=driver_management -p 5432:5432 -d postgres:16
```

## 3. Cấu hình kết nối

Sửa `src/main/resources/application.yml` nếu username/password/port khác:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/driver_management
    username: postgres
    password: postgres
```

`ddl-auto: update` sẽ tự tạo bảng theo entity khi chạy lần đầu — không cần chạy tay file `.sql`.

## 4. Chạy project

```bash
mvn clean install
mvn spring-boot:run
```

Server chạy ở `http://localhost:8080`. Swagger UI: `http://localhost:8080/swagger-ui.html`.

Khi khởi động lần đầu, hệ thống tự seed:
- 1 tài khoản admin: `username=admin` / `password=admin123` **(đổi ngay sau khi test xong)**
- Danh mục hạng bằng lái (B1, B2, C, D, E) và loại xe (BUS29, BUS45, SLEEPER)

## 5. Test nhanh bằng curl

```bash
# Đăng nhập lấy JWT
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Dùng token trả về để gọi API cần xác thực
curl http://localhost:8080/drivers \
  -H "Authorization: Bearer <token>"
```

## 6. Cấu trúc thư mục

```
entity/          22 entity JPA, khớp schema gốc (db.sql), bỏ Manager/PayRoll (đã comment trong bản gốc)
entity/enums/    Các enum tương ứng ENUM trong MySQL gốc (AccountStatus, VehicleStatus, TripStatus...)
repository/      Spring Data JPA repository (thay cho MyBatis mapper XML)
security/        JWT util, filter, UserDetailsService
config/          SecurityConfig (phân quyền theo role), DataSeeder, JwtAuthenticationEntryPoint
controller/      REST controller CRUD cho từng entity
service/         Hiện chỉ có AuthService (login/register). Các entity CRUD khác đang gọi
                 repository trực tiếp từ controller — nên thêm Service layer khi có business logic
                 phức tạp hơn (validate nghiệp vụ, tính toán, transaction nhiều bước...)
exception/       GlobalExceptionHandler
```

## 7. Những gì CHƯA có (cố tình bỏ để giữ core đơn giản)

- MQTT (HiveMQ) — nhận vị trí GPS, lệnh OTA firmware từ thiết bị
- WebSocket — đẩy camera stream/vị trí real-time lên web
- UDP receiver — nhận khung hình camera
- Tích hợp Supabase Storage (upload ảnh/firmware)
- Firebase Cloud Messaging (push notification)
- Thống kê/báo cáo (StatisticsController)
- Service layer đầy đủ + validate nghiệp vụ cho từng entity (hiện chỉ CRUD thuần)

## 8. Lưu ý quan trọng

- **Không commit `application.yml` chứa mật khẩu/secret thật lên Git** khi làm việc nhóm — dùng biến môi trường
  (`SPRING_DATASOURCE_PASSWORD`, `APP_JWT_SECRET`...) hoặc file `application-local.yml` thêm vào `.gitignore`.
- Đổi `app.jwt.secret` trong `application.yml` trước khi dùng thật — giá trị hiện tại chỉ là placeholder cho dev.
- File này được dựng lại dựa trên source + schema `db.sql` gốc bạn cung cấp; vì môi trường build không truy cập
  được Maven Central nên **chưa build/test thật được trong lúc tạo** — hãy chạy `mvn clean install` ở máy bạn
  trước, báo lại nếu gặp lỗi biên dịch để mình sửa tiếp.
