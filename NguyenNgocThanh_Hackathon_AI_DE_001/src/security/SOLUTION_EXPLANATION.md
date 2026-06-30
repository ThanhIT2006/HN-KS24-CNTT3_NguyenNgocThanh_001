# 🎯 Giải Pháp: Global Exception Handler vs Try-Catch Trong Filter

## 📋 Tóm Tắt Vấn Đề

**Trước:** JwtAuthenticationFilter không có try-catch
```
Token hết hạn → ExpiredJwtException thrown → Bubble up → HTTP 500 ❌
```

**Sau:** GlobalExceptionHandler bắt exception ở tầng cao nhất
```
Token hết hạn → ExpiredJwtException thrown → GlobalExceptionHandler → HTTP 401 ✅
```

---

## ❌ Tại Sao KHÔNG Nên Dùng Try-Catch Trong Filter

### 1. **Violation of Single Responsibility Principle (SRP)**

```java
// ❌ SAI - Filter xử lý cả authentication AND error handling
@Override
protected void doFilterInternal(...) throws ServletException, IOException {
    try {
        // Authentication logic
        String username = Jwts.parser()...
        // Error handling logic
    } catch (ExpiredJwtException ex) {
        // Phải handle response ở đây - không đúng trách nhiệm
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"TOKEN_EXPIRED\"}");
    }
}

// ✅ ĐÚNG - Filter chỉ focus vào authentication
@Override
protected void doFilterInternal(...) throws ServletException, IOException {
    String username = Jwts.parser()...  // Chỉ parse, throw exception nếu lỗi
    // GlobalExceptionHandler sẽ xử lý error
}
```

### 2. **Violates Open/Closed Principle - Khó Mở Rộng**

```java
// ❌ SAI - Nếu thêm một Filter khác, phải duplicate code
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    protected void doFilterInternal(...) {
        try {
            // parse JWT
        } catch (ExpiredJwtException ex) {
            response.setStatus(401);
            response.getWriter().write("{\"error\":\"TOKEN_EXPIRED\"}");
        }
    }
}

@Component
public class ApiKeyFilter extends OncePerRequestFilter {
    protected void doFilterInternal(...) {
        try {
            // validate API key
        } catch (InvalidApiKeyException ex) {
            response.setStatus(401);
            response.getWriter().write("{\"error\":\"INVALID_API_KEY\"}");  // Duplicate!
        }
    }
}

// ✅ ĐÚNG - Xử lý tập trung ở một nơi
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(...) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("TOKEN_EXPIRED", "..."));
    }
    
    @ExceptionHandler(InvalidApiKeyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidApiKey(...) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("INVALID_API_KEY", "..."));
    }
}
```

### 3. **Filter Không Thể Bắt Tất Cả Exception**

```java
// ❌ SAI - Chỉ exception trong Filter mới được catch
@RestController
public class OrderController {
    @GetMapping("/orders")
    public Order getOrder() {
        // Nếu AuthenticationException xảy ra ở đây, 
        // JwtAuthenticationFilter không thể catch được!
        return orderService.getOrder();
    }
}

// ✅ ĐÚNG - GlobalExceptionHandler bắt exception từ bất kỳ đâu
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handle(AuthenticationException ex) {
        // Catch exception từ Filter, Controller, Service, Repository, etc.
        return ResponseEntity.status(401).body(...);
    }
}
```

### 4. **Khó Maintain - Response Format Không Nhất Quán**

```java
// ❌ SAI - Mỗi Filter format response khác nhau
// JwtAuthenticationFilter
catch (ExpiredJwtException ex) {
    response.getWriter().write("{\"error\":\"TOKEN_EXPIRED\"}");
}

// OAuth2Filter
catch (InvalidTokenException ex) {
    response.getWriter().write("{\"errorCode\":\"INVALID_TOKEN\",\"msg\":\"...\"}");
}

// ClientId

Filter
catch (MissingClientIdException ex) {
    response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"...\"}");
}

// Client không biết format nào
Response 1: {"error":"TOKEN_EXPIRED"}
Response 2: {"errorCode":"INVALID_TOKEN","msg":"..."}
Response 3: {"status":"ERROR","message":"..."}

// ✅ ĐÚNG - GlobalExceptionHandler đảm bảo format nhất quán
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handle(...) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("TOKEN_EXPIRED", "...", path));
    }
    
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handle(...) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("INVALID_TOKEN", "...", path));
    }
    
    @ExceptionHandler(MissingClientIdException.class)
    public ResponseEntity<ErrorResponse> handle(...) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("MISSING_CLIENT_ID", "...", path));
    }
}

// Client luôn nhận được format nhất quán
{
    "error": "TOKEN_EXPIRED",
    "message": "...",
    "timestamp": 1719878400000,
    "path": "/api/orders"
}
```

### 5. **Khó Kiểm Soát HTTP Status Code**

```java
// ❌ SAI - Filter không có quyền truy cập ServletResponse status đầy đủ
protected void doFilterInternal(HttpServletRequest request,
                                HttpServletResponse response, ...) {
    try {
        // parse JWT
    } catch (ExpiredJwtException ex) {
        // Phải write response thủ công - khó kiểm soát
        response.setStatus(401);
        response.setContentType("application/json");
        PrintWriter writer = response.getWriter();
        writer.write("{...}");
        writer.flush();  // Phải flush thủ công
    }
}

// ✅ ĐÚNG - Spring tự động xử lý response
@ExceptionHandler(ExpiredJwtException.class)
public ResponseEntity<ErrorResponse> handle(...) {
    // Spring tự động set status, content-type, serialize JSON, flush, etc.
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new ErrorResponse(...));
}
```

### 6. **Khó Logging và Monitoring**

```java
// ❌ SAI - Logging scattered across multiple Filters
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(...);
    
    protected void doFilterInternal(...) {
        try {
            // parse JWT
        } catch (ExpiredJwtException ex) {
            log.warn("JWT expired: {}", ex.getMessage());
            // ... handle response
        }
    }
}

@Component
public class ApiKeyFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(...);
    
    protected void doFilterInternal(...) {
        try {
            // validate API key
        } catch (InvalidApiKeyException ex) {
            log.warn("Invalid API key: {}", ex.getMessage());  // Duplicate!
            // ... handle response
        }
    }
}

// ✅ ĐÚNG - Logging tập trung ở một nơi
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(...);
    
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handle(ExpiredJwtException ex, HttpServletRequest request) {
        log.warn("Authentication failed at {}: {}", request.getRequestURI(), ex.getMessage());
        // Metrics, monitoring, etc.
        return ResponseEntity.status(401).body(...);
    }
}
```

---

## ✅ Giải Pháp: Architecture Của Hệ Thống

```
┌─────────────────────────────────────────────────────────┐
│                   Client Request                        │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│         JwtAuthenticationFilter (Cấp 1)                 │
│  - Parse JWT token                                      │
│  - Throw AuthenticationException nếu lỗi               │
│  - Không handle response                                │
└──────────────────┬──────────────────────────────────────┘
                   │ (Exception propagates)
                   ▼
┌─────────────────────────────────────────────────────────┐
│              Spring Security Chain                       │
│  - Other Filters                                        │
│  - DispatcherServlet                                    │
└──────────────────┬──────────────────────────────────────┘
                   │ (Exception propagates)
                   ▼
┌─────────────────────────────────────────────────────────┐
│          Controller Handler (Cấp 2)                     │
│  - Business logic (có thể throw exception)              │
└──────────────────┬──────────────────────────────────────┘
                   │ (Exception propagates)
                   ▼
┌─────────────────────────────────────────────────────────┐
│    GlobalExceptionHandler (Cấp Cao Nhất - Tập Trung)    │
│  ✅ Bắt tất cả Exception từ mọi tầng                   │
│  ✅ Return uniform JSON response                        │
│  ✅ Set HTTP status code (200, 401, 500, etc.)          │
│  ✅ Logging, monitoring, metrics                        │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│  {"error": "TOKEN_EXPIRED", "message": "...", ...}     │
│  HTTP Status: 401 Unauthorized                          │
└─────────────────────────────────────────────────────────┘
```

---

## 📊 So Sánh Try-Catch Trong Filter vs Global Handler

| Tiêu Chí | Try-Catch Trong Filter | Global Handler |
|----------|------------------------|-----------------|
| **SRP** | ❌ Violate (Filter xử lý 2 việc) | ✅ Follow (Filter chỉ auth, Handler chỉ error) |
| **DRY** | ❌ Code duplication | ✅ Single source of truth |
| **Maintainability** | ❌ Khó update format | ✅ Dễ thay đổi format ở một nơi |
| **Scope** | ❌ Chỉ bắt lỗi trong Filter | ✅ Bắt lỗi toàn ứng dụng |
| **Consistency** | ❌ Response không nhất quán | ✅ Response nhất quán |
| **Logging** | ❌ Scattered code | ✅ Tập trung monitoring |
| **Testability** | ❌ Khó test Filter | ✅ Dễ test Handler riêng |
| **Spring Convention** | ❌ Against best practices | ✅ Follow Spring framework |

---

## 🔧 Kết Luận

**GlobalExceptionHandler là giải pháp tối ưu vì:**

1. ✅ Tuân theo **SOLID principles** (SRP, OCP)
2. ✅ Tập trung **error handling** ở một nơi
3. ✅ Đảm bảo **format response nhất quán**
4. ✅ Bắt exception từ **bất kỳ tầng nào**
5. ✅ Dễ **maintain, test, extend**
6. ✅ Follow **Spring framework best practices**
7. ✅ Hỗ trợ **logging, monitoring, metrics** tốt hơn

---

## 📝 Ví Dụ Response Thực Tế

### Token Hết Hạn
```json
{
    "error": "TOKEN_EXPIRED",
    "message": "JWT token has expired. Please login again.",
    "timestamp": 1719878400000,
    "path": "/api/v1/orders/123"
}
```
HTTP Status: **401 Unauthorized** ✅ (Thay vì 500)

### Signature Không Hợp Lệ
```json
{
    "error": "INVALID_SIGNATURE",
    "message": "JWT signature does not match locally computed signature.",
    "timestamp": 1719878401000,
    "path": "/api/v1/users/profile"
}
```
HTTP Status: **401 Unauthorized** ✅

### Token Format Không Hợp Lệ
```json
{
    "error": "MALFORMED_TOKEN",
    "message": "Invalid JWT token format.",
    "timestamp": 1719878402000,
    "path": "/api/v1/orders"
}
```
HTTP Status: **401 Unauthorized** ✅

---

**Kết quả: Server không bị crash (500), thay vào đó trả về 401 với message chuẩn mực!**

