# Thread Exercise (Spring Boot + Multithreading)

Project luyện tập đa luồng gồm 2 bài:
- Bài 1: Import Excel số lượng lớn (hỗ trợ 500,000 records) theo cơ chế batch + multi-thread.
- Bài 2: Mô phỏng chuyển tiền đồng thời giữa 100 tài khoản và đảm bảo tổng tiền không đổi.

## Tech Stack
- Java 17
- Spring Boot 3.5.14
- Spring Data JPA
- PostgreSQL
- Apache POI (đọc Excel)
- Swagger OpenAPI

## 1) Chạy PostgreSQL bằng Docker

```bash
docker rm -f pg-exercise 2>/dev/null

docker run --name pg-exercise \
  -e POSTGRES_DB=exercise \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:16
```

Kiểm tra DB đã sẵn sàng:

```bash
docker ps
docker logs pg-exercise --tail 50
```

Cần thấy port map `5432:5432` và log `database system is ready to accept connections`.

## 2) Cấu hình ứng dụng

File: `src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/exercise
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

## 3) Chạy project

```bash
./mvnw spring-boot:run
```

Swagger UI:
- [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

OpenAPI JSON:
- [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 4) Ba API chính

### API 1: Chạy mô phỏng giao dịch đa luồng
- Method: `POST`
- Path: `/api/payment/run`
- Query params:
  - `transactions` (default `1000`)
  - `threads` (default `20`)

Ví dụ request:
```bash
curl -X POST "http://localhost:8080/api/payment/run?transactions=1000&threads=20"
```

Ví dụ response:
```json
{
  "message": "done",
  "transactions": 1000,
  "threads": 20,
  "totalMoney": 1000000,
  "accountCount": 100
}
```

Ví dụ log khi chạy:
```text
[pool-3-thread-1] Transfer SUCCESS | FROM Account-15 | TO Account-32 | AMOUNT: 250
[pool-3-thread-7] Transfer FAILED  | FROM Account-5  | TO Account-92 | AMOUNT: 488
...
Total money after 1000 transactions: 1000000
```

### API 2: Lấy tổng tiền hiện tại trong hệ thống
- Method: `GET`
- Path: `/api/payment/total-money`

Ví dụ request:
```bash
curl "http://localhost:8080/api/payment/total-money"
```

Ví dụ response:
```json
{
  "totalMoney": 1000000
}
```

### API 3: Import nhân sự từ Excel (đa luồng)
- Method: `POST`
- Path: `/api/employees/import`
- Content-Type: `multipart/form-data`
- Form params:
  - `file` (bắt buộc)
  - `batchSize` (default `1000`)
  - `threads` (default `8`)

Template cột Excel (3 cột):
- `code`
- `fullName`
- `email`

Ví dụ request:
```bash
curl -X POST "http://localhost:8080/api/employees/import" \
  -F "file=@test-data/employees-random-500000.xlsx" \
  -F "batchSize=2000" \
  -F "threads=8"
```

Ví dụ response:
```json
{
  "message": "Import completed",
  "totalRows": 500000,
  "savedRows": 500000,
  "failedRows": 0,
  "batchSize": 2000,
  "threads": 8,
  "durationMs": 41235
}
```

Ví dụ log khi import:
```text
[pool-4-thread-3] Batch 10/250 saved 2000 rows
[pool-4-thread-8] Batch 11/250 saved 2000 rows
...
```

## 5) Test data mẫu

Đã có sẵn file test trong project:
- `test-data/employees-random-500000.xlsx`

## 6) Lưu ý quan trọng
- Nếu gặp lỗi `Connection to localhost:5432 refused`:
  - Kiểm tra container PostgreSQL đang chạy.
  - Kiểm tra đúng port mapping `5432:5432`.
- Nếu gặp lỗi upload `MaxUploadSizeExceededException`:
  - Tăng `spring.servlet.multipart.max-file-size` và `max-request-size`.
- Với import 500k records, nên tăng heap JVM nếu máy yếu:
  - Ví dụ: `MAVEN_OPTS="-Xms512m -Xmx2g"`.
