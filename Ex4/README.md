# Bài tập 4 (SS05): Hậu xử lý với Post-Filter (Add Header)

## Nội dung chính
Thêm header `X-System-Name: Api-Gateway-System` vào mọi response đi qua API Gateway bằng cả **2 cách**:

### Cách 1: Cấu hình trong `application.properties`
```properties
spring.cloud.gateway.routes[0].filters[0]=AddResponseHeader=X-System-Name, Api-Gateway-System
```
*(Hoặc dùng `spring.cloud.gateway.default-filters[0]=AddResponseHeader=X-System-Name, Api-Gateway-System` để áp dụng cho mọi route.)*

### Cách 2: Viết Custom Global Post-Filter bằng Java
- Class `AddSystemHeaderFilter` đánh dấu `@Component`, triển khai `GlobalFilter` và `Ordered`.
- Sử dụng `exchange.getResponse().beforeCommit(...)` kết hợp `headers.set("X-System-Name", "Api-Gateway-System")` để đảm bảo header được gắn trước khi response gửi về Client và không bị lặp giá trị khi cả 2 cách cùng bật.

## Cách chạy và kiểm tra
1. Khởi động Eureka Server (`SS04\Ex1\discovery-server`) và `customer-service` (`SS04\Ex2\customer-service`).
2. Khởi động `api-gateway`:
   ```bash
   cd api-gateway
   mvn spring-boot:run
   ```
3. Gọi `GET http://localhost:8080/api/v1/customers/1` bằng Postman hoặc `curl -i http://localhost:8080/api/v1/customers/1`, kiểm tra tab **Headers** của response có chứa:
   ```text
   X-System-Name: Api-Gateway-System
   ```
