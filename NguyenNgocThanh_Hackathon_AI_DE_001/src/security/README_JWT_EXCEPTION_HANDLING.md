# 🔐 JWT Authentication Exception Handling - Giải Pháp Hoàn Chỉnh

## 📌 Tóm Tắt

Giải pháp này xử lý vấn đề server crash khi token JWT hết hạn. Thay vì trả về HTTP 500, hệ thống sẽ trả về HTTP 401 với JSON response nhất quán.

## 🐛 Vấn Đề Gốc Rễ

```
❌ TRƯỚC:
Token hết hạn → ExpiredJwtException → Bubble up → HTTP 500 ❌
Response: {"timestamp":"...","status":500,"error":"Internal Server Error"}

✅ SAU:
Token hết hạn → AuthenticationException → GlobalExceptionHandler → HTTP 401 ✅
Response: {"error":"TOKEN_EXPIRED","message":"...","timestamp":"...","path":"..."}
```

## 📂 Cấu Trúc File

```
src/security/
├── JwtAuthenticationFilter.java       ✅ Cập nhật - Throw exceptions
├── AuthenticationException.java       ✅ Mới - Custom exception
├── ErrorResponse.java                 ✅ Mới - DTO cho response
├── GlobalExceptionHandler.java        ✅ Mới - Xử lý tập trung
├── SecurityConfig.java                ✅ Mới - Spring configuration
├── JwtAuthenticationExceptionHandlingTest.java  ✅ Mới - Test cases
└── SOLUTION_EXPLANATION.md            ✅ Mới - Giải thích chi tiết
```

## 🔧 Các Thành Phần

### 1️⃣ **AuthenticationException.java**
Custom exception với `errorCode` và `httpStatus`

```java
public class AuthenticationException extends RuntimeException {
    private final String errorCode;      // "TOKEN_EXPIRED", "INVALID_SIGNATURE", etc.
    private final int httpStatus;        // 401, 403, etc.
}
```

### 2️⃣ **ErrorResponse.java**
Unified response format - Tất cả error responses đều có format này

```java
public class ErrorResponse {
    @JsonProperty("error")      // Loại lỗi
    private String error;
    
    @JsonProperty("message")    // Mô tả chi tiết
    private String message;
    
    @JsonProperty("timestamp")  // Thời điểm lỗi xảy ra
    private Long timestamp;
    
    @JsonProperty("path")       // Endpoint bị lỗi
    private String path;
}
```

**Ví dụ Response:**
```json
{
    "error": "TOKEN_EXPIRED",
    "message": "JWT token has expired. Please login again.",
    "timestamp": 1719878400000,
    "path": "/api/v1/orders"
}
```

### 3️⃣ **GlobalExceptionHandler.java**
Xử lý exception tập trung ở tầng cao nhất của ứng dụng

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(...) {
        // Xử lý AuthenticationException → HTTP 401
    }
    
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwtException(...) {
        // Xử lý ExpiredJwtException → HTTP 401
    }
    
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ErrorResponse> handleSignatureException(...) {
        // Xử lý SignatureException → HTTP 401
    }
    
    // ... Thêm handler cho các exception khác
}
```

### 4️⃣ **JwtAuthenticationFilter.java** (Cập nhật)
- **Trước:** Không bắt exception, khiến server crash
- **Sau:** Throw AuthenticationException, để GlobalExceptionHandler xử lý

```java
protected void doFilterInternal(...) throws ServletException, IOException {
    String token = authHeader.substring(7);
    try {
        String username = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)  // Có thể throw exception
                .getBody()
                .getSubject();
        // ... Set authentication
    } catch (ExpiredJwtException ex) {
        throw new AuthenticationException("TOKEN_EXPIRED", "...", 401);
    } catch (SignatureException ex) {
        throw new AuthenticationException("INVALID_SIGNATURE", "...", 401);
    }
}
```

## 🚀 Cách Hoạt Động

### Flow Khi Token Hết Hạn:

```
1. Client gửi request với expired token
   GET /api/orders
   Header: Authorization: Bearer <expired_token>

2. JwtAuthenticationFilter xử lý
   → Jwts.parser().parseClaimsJws(token)
   → ExpiredJwtException được throw

3. JwtAuthenticationFilter catch exception
   → Throw AuthenticationException("TOKEN_EXPIRED", "...", 401)

4. Exception bubble up qua Spring Security Chain

5. GlobalExceptionHandler bắt exception
   → handleExpiredJwtException() được gọi

6. GlobalExceptionHandler tạo response
   → ErrorResponse object
   → Set HTTP status = 401
   → Serialize to JSON

7. Client nhận response
   HTTP Status: 401 Unauthorized ✅
   Body: {
     "error": "TOKEN_EXPIRED",
     "message": "JWT token has expired. Please login again.",
     "timestamp": 1719878400000,
     "path": "/api/orders"
   }
```

## 📋 Các Exception Được Xử Lý

| Exception | Error Code | Message | HTTP Status |
|-----------|-----------|---------|------------|
| ExpiredJwtException | `TOKEN_EXPIRED` | JWT token has expired | 401 |
| SignatureException | `INVALID_SIGNATURE` | JWT signature does not match | 401 |
| MalformedJwtException | `MALFORMED_TOKEN` | Invalid JWT token format | 401 |
| AuthenticationException | `AUTH_FAILED` | Authentication failed | 401 |
| Các exception khác | `INTERNAL_ERROR` | An unexpected error occurred | 500 |

## ✅ Lợi Ích Của Giải Pháp

1. **Centralized Error Handling** - Tất cả exception được xử lý ở một nơi
2. **Consistent Response Format** - Mọi error response có cùng format JSON
3. **Proper HTTP Status Codes** - 401 cho auth error, 500 cho server error
4. **Easy Maintenance** - Thay đổi response format chỉ cần sửa một nơi
5. **Better Logging** - Tập trung logging/monitoring ở GlobalExceptionHandler
6. **Follows SOLID Principles**
   - SRP: Filter chỉ authenticate, Handler chỉ handle error
   - OCP: Dễ thêm handler mới mà không modify code cũ
7. **Spring Best Practices** - Sử dụng @ControllerAdvice theo convention

## 🧪 Cách Test

### 1. Unit Test (JwtAuthenticationExceptionHandlingTest.java)
```bash
mvn test -Dtest=JwtAuthenticationExceptionHandlingTest
```

### 2. Manual Test Với cURL

**Test Token Hết Hạn:**
```bash
curl -X GET http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer <expired_token>" \
  -H "Content-Type: application/json"

# Response: HTTP 401
# {
#   "error": "TOKEN_EXPIRED",
#   "message": "JWT token has expired. Please login again.",
#   "timestamp": 1719878400000,
#   "path": "/api/v1/orders"
# }
```

**Test Invalid Signature:**
```bash
curl -X GET http://localhost:8080/api/v1/users/profile \
  -H "Authorization: Bearer <invalid_signature_token>" \
  -H "Content-Type: application/json"

# Response: HTTP 401
# {
#   "error": "INVALID_SIGNATURE",
#   "message": "JWT signature does not match locally computed signature.",
#   "timestamp": 1719878400001,
#   "path": "/api/v1/users/profile"
# }
```

**Test Missing Token:**
```bash
curl -X GET http://localhost:8080/api/v1/protected \
  -H "Content-Type: application/json"

# Response: HTTP 401 (vì không có Authorization header)
```

## 📝 Dependencies Cần Có

Đảm bảo `pom.xml` (hoặc `build.gradle`) có:

```xml
<!-- Spring Boot Web (tự động có @ControllerAdvice support) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- JJWT (JWT parsing) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt</artifactId>
    <version>0.11.5</version>
</dependency>

<!-- Jackson (JSON serialization) -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>

<!-- Spring Boot Test (cho test cases) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

Hoặc với `build.gradle`:
```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'io.jsonwebtoken:jjwt:0.11.5'
    
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

## 🔍 Debugging

Nếu GlobalExceptionHandler không hoạt động:

1. **Kiểm tra @ComponentScan**
   ```java
   @ComponentScan(basePackages = "com.rikkei")
   ```

2. **Kiểm tra @ControllerAdvice**
   ```java
   @ControllerAdvice  // Đảm bảo annotation này có
   public class GlobalExceptionHandler { ... }
   ```

3. **Kiểm tra package structure**
   - GlobalExceptionHandler phải ở trong scanned package

4. **Enable debug logging**
   ```properties
   # application.properties
   logging.level.org.springframework.web=DEBUG
   logging.level.org.springframework.security=DEBUG
   ```

5. **Kiểm tra Spring Boot version**
   - Cần Spring Boot 2.3+ hoặc Spring 5.0+ để @ControllerAdvice hoạt động đúng

## 📚 Tài Liệu Tham Khảo

- [Spring @ControllerAdvice Documentation](https://spring.io/blog/2013/11/01/exception-handling-in-spring-mvc)
- [JWT (io.jsonwebtoken) Documentation](https://github.com/jwtk/jjwt)
- [Spring Security Architecture](https://spring.io/guides/topicals/spring-security-architecture)
- [SOLID Principles - SRP & OCP](https://en.wikipedia.org/wiki/SOLID)

## ❓ FAQ

### Q1: Tại sao cần throw exception thay vì handle trong Filter?
**A:** GlobalExceptionHandler ở tầng cao nhất, có thể bắt exception từ mọi tầng (Filter, Controller, Service). Ngoài ra, nó tuân theo SOLID principles và dễ maintain hơn.

### Q2: Có thể thêm custom exception handler khác không?
**A:** Có! Chỉ cần thêm method mới với @ExceptionHandler annotation:
```java
@ExceptionHandler(CustomException.class)
public ResponseEntity<ErrorResponse> handleCustomException(...) {
    // Your code here
}
```

### Q3: Làm sao để thêm logging/monitoring?
**A:** Thêm code trong GlobalExceptionHandler:
```java
@ExceptionHandler(ExpiredJwtException.class)
public ResponseEntity<ErrorResponse> handle(...) {
    logger.warn("Token expired: {}", request.getRequestURI());
    metrics.incrementCounter("auth.expired");
    return ResponseEntity.status(401).body(...);
}
```

### Q4: Response format có thể customize được không?
**A:** Có! Chỉ cần modify ErrorResponse class:
```java
public class ErrorResponse {
    @JsonProperty("status")       // Thay "error"
    private String status;
    
    @JsonProperty("detail")       // Thay "message"
    private String detail;
    
    // ... Thêm fields khác
}
```

## 🎯 Conclusion

Giải pháp này đảm bảo:
- ✅ Server không crash (HTTP 500) khi token hết hạn
- ✅ Client luôn nhận được HTTP 401 + JSON response
- ✅ Format response nhất quán cho tất cả error
- ✅ Code dễ maintain, test, extend
- ✅ Follow Spring framework best practices

---

**Bắt đầu sử dụng giải pháp ngay hôm nay! 🚀**

