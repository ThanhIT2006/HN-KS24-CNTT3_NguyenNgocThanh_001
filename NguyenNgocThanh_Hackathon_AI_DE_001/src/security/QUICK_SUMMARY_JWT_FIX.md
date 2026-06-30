# 🎯 JWT Exception Handling - Quick Summary

## 🔴 Vấn Đề Ban Đầu

```
❌ TRƯỚC:
- Token hết hạn → Exception không được catch
- Exception bubble up → HTTP 500 Internal Server Error
- Client nhận: {"timestamp":"...","status":500,"error":"Internal Server Error"}
- Server crash và khó debug
```

## 🟢 Giải Pháp

```
✅ SAU:
- Token hết hạn → Catch ở tầng cao nhất (GlobalExceptionHandler)
- Return HTTP 401 Unauthorized + JSON response
- Client nhận: {"error":"TOKEN_EXPIRED","message":"...","timestamp":"...","path":"..."}
- Server không crash, response format nhất quán
```

---

## 📦 Các Files Được Tạo

### 1. **AuthenticationException.java** ✅
Custom exception class với `errorCode` và `httpStatus`

```java
public class AuthenticationException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;
}
```

### 2. **ErrorResponse.java** ✅
Unified response DTO với format nhất quán

```java
{
    "error": "TOKEN_EXPIRED",
    "message": "JWT token has expired. Please login again.",
    "timestamp": 1719878400000,
    "path": "/api/v1/orders"
}
```

### 3. **GlobalExceptionHandler.java** ✅
Xử lý tất cả exception ở tầng cao nhất

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(...) { ... }
    
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ErrorResponse> handleSignature(...) { ... }
    
    // ... Thêm handlers cho exceptions khác
}
```

### 4. **JwtAuthenticationFilter.java** (Cập nhật) ✅
- Thêm try-catch để catch JWT exceptions
- Throw AuthenticationException thay vì để exception bubble up

```java
try {
    String username = Jwts.parser()...
} catch (ExpiredJwtException ex) {
    throw new AuthenticationException("TOKEN_EXPIRED", "...", 401);
} catch (SignatureException ex) {
    throw new AuthenticationException("INVALID_SIGNATURE", "...", 401);
}
```

### 5. **SecurityConfig.java** ✅
Spring configuration để scan GlobalExceptionHandler

### 6. **JwtAuthenticationExceptionHandlingTest.java** ✅
Unit tests chứng minh giải pháp hoạt động đúng

### 7. **SOLUTION_EXPLANATION.md** ✅
Giải thích chi tiết tại sao không dùng try-catch trong Filter

### 8. **COMPARISON_TRY_CATCH_VS_GLOBAL_HANDLER.md** ✅
So sánh visual giữa 2 cách tiếp cận

### 9. **README_JWT_EXCEPTION_HANDLING.md** ✅
Hướng dẫn cài đặt, sử dụng, test

---

## 🔑 Tại Sao Global Exception Handler Tốt Hơn Try-Catch Trong Filter?

### ❌ Try-Catch Trong Filter
```
PROBLEMS:
1. Violates SRP (Filter xử lý 2 việc)
2. Response writing ở Filter (wrong layer)
3. Code duplication nếu có nhiều filters
4. Khó maintain response format
5. Không bắt được exception từ Controller/Service
6. Logging scattered
7. Against Spring best practices
```

### ✅ Global Exception Handler
```
BENEFITS:
1. ✅ Follows SRP (Filter chỉ auth)
2. ✅ Response handling ở tầng cao nhất
3. ✅ Không duplicate code (DRY)
4. ✅ Dễ maintain (thay 1 nơi)
5. ✅ Catch exception từ mọi tầng
6. ✅ Logging tập trung
7. ✅ Follows Spring convention
```

---

## 🚀 Cách Sử Dụng

### Step 1: Copy các files vào project
```
src/security/
├── AuthenticationException.java
├── ErrorResponse.java
├── GlobalExceptionHandler.java
├── SecurityConfig.java
└── JwtAuthenticationFilter.java (replace)
```

### Step 2: Đảm bảo Spring Boot scan package
```java
@SpringBootApplication
@ComponentScan(basePackages = "com.rikkei")
public class Application { ... }
```

### Step 3: Test
```bash
# Unit test
mvn test -Dtest=JwtAuthenticationExceptionHandlingTest

# Manual test
curl -X GET http://localhost:8080/api/orders \
  -H "Authorization: Bearer <expired_token>"
  
# Expected: HTTP 401 + JSON response
```

---

## 📊 Exception Types Được Handle

| Exception | Error Code | Status |
|-----------|-----------|--------|
| ExpiredJwtException | TOKEN_EXPIRED | 401 |
| SignatureException | INVALID_SIGNATURE | 401 |
| MalformedJwtException | MALFORMED_TOKEN | 401 |
| AuthenticationException | AUTH_FAILED | 401 |
| Các exception khác | INTERNAL_ERROR | 500 |

---

## 🎯 Key Takeaways

1. **GlobalExceptionHandler** ở tầng cao nhất xử lý tất cả exception
2. **Filter chỉ throw exception**, không handle response
3. **Response format nhất quán** cho tất cả endpoints
4. **Follow SOLID principles** và Spring best practices
5. **Dễ maintain, test, extend**

---

## 📝 Architecture Flow

```
Client Request
    ↓
JwtAuthenticationFilter
    ├─ Parse JWT
    └─ Throw AuthenticationException if error ← Key!
    ↓
Spring Security Chain
    ↓
GlobalExceptionHandler ← Centralized Error Handling
    ├─ @ExceptionHandler(ExpiredJwtException.class)
    ├─ @ExceptionHandler(SignatureException.class)
    └─ @ExceptionHandler(AuthenticationException.class)
    ↓
Return: 401 Unauthorized + JSON response ✅
```

---

## ✅ Verification

✅ File JwtAuthenticationFilter.java cập nhật  
✅ File AuthenticationException.java tạo  
✅ File ErrorResponse.java tạo  
✅ File GlobalExceptionHandler.java tạo  
✅ File SecurityConfig.java tạo  
✅ File Test tạo  
✅ File Documentation tạo  

Giải pháp hoàn chỉnh và sẵn sàng sử dụng! 🚀

---

## 📚 Documentation Files

- **SOLUTION_EXPLANATION.md** - Giải thích chi tiết
- **COMPARISON_TRY_CATCH_VS_GLOBAL_HANDLER.md** - So sánh visual
- **README_JWT_EXCEPTION_HANDLING.md** - Hướng dẫn đầy đủ
- **JwtAuthenticationExceptionHandlingTest.java** - Test cases

---

**Bắt đầu sử dụng ngay! 🎉**

