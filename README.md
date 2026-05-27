# Thread Exercise (Spring Boot + Multithreading)

Project luy?n t?p da lu?ng g?m 2 bài:
- Bài 1: Import Excel s? lu?ng l?n (h? tr? 500,000 records) theo co ch? batch + multi-thread.
- Bài 2: Mô ph?ng chuy?n ti?n d?ng th?i gi?a 100 tài kho?n và d?m b?o t?ng ti?n không d?i.

## Tech Stack
- Java 17
- Spring Boot 3.5.14
- Spring Data JPA
- PostgreSQL
- Apache POI (d?c Excel)
- Swagger OpenAPI

## 1) Clone và ch?y PostgreSQL b?ng Docker

```bash
docker rm -f pg-exercise 2>/dev/null

docker run --name pg-exercise \
  -e POSTGRES_DB=exercise \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:16
```

Ki?m tra DB dã s?n sàng:

```bash
docker ps
docker logs pg-exercise --tail 50
```

Yêu c?u ph?i th?y port map `5432:5432` và log `database system is ready to accept connections`.

## 2) C?u hình ?ng d?ng

File c?u hình: `src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/exercise
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

## 3) Ch?y project

```bash
./mvnw spring-boot:run
```

Swagger UI:
- [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

OpenAPI JSON:
- [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 4) Ba API chính

### API 1: Ch?y mô ph?ng giao d?ch da lu?ng
- Method: `POST`
- Path: `/api/payment/run`
- Query params:
  - `transactions` (default `1000`)
  - `threads` (default `20`)

Ví d? request:
```bash
curl -X POST "http://localhost:8080/api/payment/run?transactions=1000&threads=20"
```

Ví d? response:
```json
{
  "message": "done",
  "transactions": 1000,
  "threads": 20,
  "totalMoney": 1000000,
  "accountCount": 100
}
```

Ví d? log khi ch?y:
```text
[pool-3-thread-1] Transfer SUCCESS | FROM Account-15 | TO Account-32 | AMOUNT: 250
[pool-3-thread-7] Transfer FAILED  | FROM Account-5  | TO Account-92 | AMOUNT: 488
...
Total money after 1000 transactions: 1000000
```

### API 2: L?y t?ng ti?n hi?n t?i trong h? th?ng
- Method: `GET`
- Path: `/api/payment/total-money`

Ví d? request:
```bash
curl "http://localhost:8080/api/payment/total-money"
```

Ví d? response:
```json
{
  "totalMoney": 1000000
}
```

Log liên quan:
```text
(no per-request log b?t bu?c, t?ng ti?n dã du?c xác nh?n khi ch?y /api/payment/run)
```

### API 3: Import nhân s? t? Excel (da lu?ng)
- Method: `POST`
- Path: `/api/employees/import`
- Content-Type: `multipart/form-data`
- Form params:
  - `file` (b?t bu?c)
  - `batchSize` (default `1000`)
  - `threads` (default `8`)

Template c?t Excel (3 c?t):
- `code`
- `fullName`
- `email`

Ví d? request:
```bash
curl -X POST "http://localhost:8080/api/employees/import" \
  -F "file=@test-data/employees-random-500000.xlsx" \
  -F "batchSize=2000" \
  -F "threads=8"
```

Ví d? response:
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

Ví d? log khi import:
```text
[pool-4-thread-3] Batch 10/250 saved 2000 rows
[pool-4-thread-8] Batch 11/250 saved 2000 rows
...
```

## 5) Test data m?u

Ðã có s?n file test trong project:
- `test-data/employees-random-1000.xlsx`
- `test-data/employees-random-500000.xlsx`

## 6) Luu ý quan tr?ng
- N?u g?p l?i `Connection to localhost:5432 refused`:
  - Ki?m tra container PostgreSQL dang ch?y.
  - Ki?m tra dúng port mapping `5432:5432`.
- N?u g?p l?i upload `MaxUploadSizeExceededException`:
  - Tang `spring.servlet.multipart.max-file-size` và `max-request-size`.
- V?i import 500k records, nên tang heap JVM n?u máy y?u:
  - Ví d?: `MAVEN_OPTS="-Xms512m -Xmx2g"`.

