# 🔍 So Sánh: Try-Catch Trong Filter vs Global Handler

## 📊 Comparison Table

| Tiêu Chí | Try-Catch Trong Filter | Global Handler |
|---------|----------------------|-----------------|
| **Trách Nhiệm (SRP)** | ❌ 2 việc (auth + error) | ✅ 1 việc (error) |
| **Code Reusability (DRY)** | ❌ Duplicate logic | ✅ Single source |
| **Scope** | ❌ Chỉ Filter | ✅ Toàn ứng dụng |
| **Response Format** | ❌ Không nhất quán | ✅ Nhất quán |
| **Testability** | ❌ Khó test | ✅ Dễ test |
| **Maintainability** | ❌ Phải update nhiều nơi | ✅ Update 1 nơi |
| **Spring Convention** | ❌ Against best practice | ✅ Follow convention |
| **HTTP Status** | ⚠️ Phức tạp control | ✅ Dễ control |
| **Logging/Monitoring** | ❌ Scattered | ✅ Centralized |
| **Extension** | ❌ Add filter = duplicate | ✅ Just @ExceptionHandler |

---

## 💻 Code Comparison

### ❌ CÁCH 1: Try-Catch Trong Filter (SAI)

#### File: JwtAuthenticationFilter.java
```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final String SECRET_KEY = "secret";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, 
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            // ❌ PROBLEM: Try-catch tại đây
            try {
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();
                
                if (username != null) {
                    // Set authentication...
                }
                
            } catch (ExpiredJwtException ex) {
                // ❌ PROBLEM 1: Filter không phải nơi để handle response
                // ❌ PROBLEM 2: Phải write response thủ công
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                
                // ❌ PROBLEM 3: Manual JSON serialization - dễ lỗi
                String jsonResponse = "{\"error\":\"TOKEN_EXPIRED\",\"message\":\"Token expired\"}";
                response.getWriter().write(jsonResponse);
                response.getWriter().flush();
                return;  // ❌ PROBLEM 4: Phải return thủ công
                
            } catch (SignatureException ex) {
                // ❌ PROBLEM 5: Lặp lại code - DRY violation
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"INVALID_SIGNATURE\"}");
                response.getWriter().flush();
                return;
                
            } catch (MalformedJwtException ex) {
                // ❌ PROBLEM 6: Còn phải handle thêm cases
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"MALFORMED_TOKEN\"}");
                response.getWriter().flush();
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

#### File: OtherAuthFilter.java (Nếu có filter khác)
```java
public class OtherAuthFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(...) throws ServletException, IOException {
        try {
            // Validate something
            
        } catch (AuthException ex) {
            // ❌ PROBLEM 7: DUPLICATE CODE - Same logic as JwtAuthenticationFilter
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"AUTH_FAILED\"}");
            response.getWriter().flush();
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
```

**Problems:**
1. ❌ Filter xử lý 2 việc (auth + error handling)
2. ❌ Response writing code lặp lại nhiều lần
3. ❌ JSON format không nhất quán
4. ❌ Khó maintain khi cần thay đổi format
5. ❌ Phải update nhiều file khi thay đổi response format
6. ❌ Response format không thống nhất với Controller error responses
7. ❌ Logging scattered across multiple Filters

---

### ✅ CÁCH 2: Global Exception Handler (ĐÚNG)

#### File: JwtAuthenticationFilter.java
```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final String SECRET_KEY = "secret";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, 
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            // ✅ SOLUTION: Try-catch CHỈ để throw exception
            try {
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();
                
                if (username != null) {
                    // Set authentication...
                }
                
            } catch (ExpiredJwtException ex) {
                // ✅ Filter chỉ throw exception, không handle response
                throw new AuthenticationException(
                    "TOKEN_EXPIRED",
                    "JWT token has expired. Please login again.",
                    401
                );
                
            } catch (SignatureException ex) {
                // ✅ Minimal code - chỉ throw
                throw new AuthenticationException(
                    "INVALID_SIGNATURE",
                    "JWT signature does not match.",
                    401
                );
                
            } catch (MalformedJwtException ex) {
                // ✅ Same pattern - clean and consistent
                throw new AuthenticationException(
                    "MALFORMED_TOKEN",
                    "Invalid JWT token format.",
                    401
                );
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

#### File: GlobalExceptionHandler.java (TẬP TRUNG)
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    // ✅ SOLUTION 1: Handle tất cả AuthenticationException ở một nơi
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
            ex.getErrorCode(),
            ex.getMessage(),
            request.getRequestURI()
        );
        
        // ✅ Spring tự động:
        // - Set HTTP status
        // - Serialize to JSON
        // - Set content-type
        // - Return response
        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(errorResponse);
    }
    
    // ✅ SOLUTION 2: Handle ExpiredJwtException ở một nơi
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwtException(
            ExpiredJwtException ex,
            HttpServletRequest request) {
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(
                    "TOKEN_EXPIRED",
                    "JWT token has expired. Please login again.",
                    request.getRequestURI()
                ));
    }
    
    // ✅ SOLUTION 3: Handle SignatureException ở một nơi
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ErrorResponse> handleSignatureException(
            SignatureException ex,
            HttpServletRequest request) {
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(
                    "INVALID_SIGNATURE",
                    "JWT signature does not match locally computed signature.",
                    request.getRequestURI()
                ));
    }
    
    // ✅ SOLUTION 4: Handle MalformedJwtException ở một nơi
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJwtException(
            MalformedJwtException ex,
            HttpServletRequest request) {
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(
                    "MALFORMED_TOKEN",
                    "Invalid JWT token format.",
                    request.getRequestURI()
                ));
    }
}
```

#### File: OtherAuthFilter.java (Không cần duplicate code!)
```java
public class OtherAuthFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(...) throws ServletException, IOException {
        try {
            // Validate something
            
        } catch (InvalidApiKeyException ex) {
            // ✅ SOLUTION 5: Throw exception, GlobalExceptionHandler sẽ handle
            throw new AuthenticationException(
                "INVALID_API_KEY",
                "API key is invalid.",
                401
            );
        }
        
        filterChain.doFilter(request, response);
    }
}

// ✅ SOLUTION 6: Thêm handler vào GlobalExceptionHandler
// @ExceptionHandler(InvalidApiKeyException.class)
// public ResponseEntity<ErrorResponse> handleInvalidApiKey(...) { ... }
// Chỉ cần thêm 1 method, không cần duplicate code!
```

**Benefits:**
1. ✅ Filter chỉ xử lý 1 việc (authentication)
2. ✅ Không có response writing code trong Filter
3. ✅ JSON format nhất quán cho tất cả endpoints
4. ✅ Dễ maintain - thay đổi format ở 1 nơi
5. ✅ Tất cả Filters share cùng error handling logic
6. ✅ Error responses format nhất quán với Controller
7. ✅ Logging tập trung ở GlobalExceptionHandler

---

## 🔄 Flow Comparison

### ❌ FLOW 1: Try-Catch Trong Filter

```
Client Request
     │
     ▼
JwtAuthenticationFilter.doFilterInternal()
     │
     ├─→ Jwts.parser().parseClaimsJws(token)
     │        │
     │        ▼
     │   ExpiredJwtException thrown
     │        │
     │   catch (ExpiredJwtException ex)
     │        │
     │   ├─→ response.setStatus(401)          ❌ Response write in Filter
     │   ├─→ response.setContentType(...)     ❌ Response write in Filter
     │   ├─→ response.getWriter().write()     ❌ Response write in Filter
     │   ├─→ response.getWriter().flush()     ❌ Response write in Filter
     │   └─→ return;                          ❌ Early return
     │
     ▼
Client Response ← Response written by Filter (Not ideal!)

Problems:
- Response written in Filter (wrong layer)
- Code duplication across filters
- Hard to maintain response format
- Violates SRP
```

### ✅ FLOW 2: Global Exception Handler

```
Client Request
     │
     ▼
JwtAuthenticationFilter.doFilterInternal()
     │
     ├─→ Jwts.parser().parseClaimsJws(token)
     │        │
     │        ▼
     │   ExpiredJwtException thrown
     │        │
     │   catch (ExpiredJwtException ex)
     │        │
     │        ▼
     │   throw AuthenticationException ✅ Exception propagated
     │        │
     │        ▼
     │   Spring Security Chain
     │   (Exception propagates up)
     │        │
     │        ▼
     │   DispatcherServlet
     │   (Exception propagates up)
     │        │
     │        ▼
GlobalExceptionHandler
     │
     ├─→ @ExceptionHandler(AuthenticationException.class)
     │        │
     │        ▼
     │   Catch exception
     │        │
     │        ├─→ Create ErrorResponse
     │        ├─→ Set HTTP status (Spring handles)
     │        ├─→ Serialize to JSON (Spring handles)
     │        └─→ Set Content-Type (Spring handles)
     │
     ▼
Client Response ← Unified response format (Best practice!)

Benefits:
- Response handled by Spring (correct layer)
- No code duplication
- Easy to maintain response format
- Follows SRP and OCP
```

---

## 🎯 Tại Sao Global Exception Handler Tốt Hơn?

### 1️⃣ **Single Responsibility Principle**

```java
// ❌ SAI - Filter có 2 trách nhiệm
class JwtAuthenticationFilter {
    void doFilterInternal() {
        // Trách nhiệm 1: Xác thực JWT ✅
        // Trách nhiệm 2: Handle error response ❌ (sai)
    }
}

// ✅ ĐÚNG - Mỗi class có 1 trách nhiệm
class JwtAuthenticationFilter {
    void doFilterInternal() {
        // Trách nhiệm: Xác thực JWT ✅
    }
}

class GlobalExceptionHandler {
    // Trách nhiệm: Handle error response ✅
}
```

### 2️⃣ **Open/Closed Principle**

```java
// ❌ SAI - Phải modify Filter để thêm exception type
class JwtAuthenticationFilter {
    void doFilterInternal() {
        try {
            // ...
        } catch (ExpiredJwtException ex) {
            // Handle...
        }
        // Phải thêm mới nếu có exception type mới
        catch (NewExceptionType ex) {
            // ...
        }
    }
}

// ✅ ĐÚNG - Chỉ thêm @ExceptionHandler, không modify Filter
class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException.class)
    ResponseEntity handle() { ... }
    
    @ExceptionHandler(NewExceptionType.class)  // Chỉ thêm mới
    ResponseEntity handle() { ... }
}
```

### 3️⃣ **Don't Repeat Yourself (DRY)**

```java
// ❌ SAI - Lặp lại code
class JwtAuthenticationFilter {
    void doFilterInternal() {
        catch (ExpiredJwtException ex) {
            response.setStatus(401);
            response.setContentType("application/json");
            response.getWriter().write(...);  // ❌ Repeat
        }
    }
}

class OtherFilter {
    void doFilterInternal() {
        catch (OtherException ex) {
            response.setStatus(401);
            response.setContentType("application/json");
            response.getWriter().write(...);  // ❌ Repeat
        }
    }
}

// ✅ ĐÚNG - Một nơi để quản lý tất cả
class GlobalExceptionHandler {
    @ExceptionHandler(ExpiredJwtException.class)
    ResponseEntity handle() { ... }
    
    @ExceptionHandler(OtherException.class)
    ResponseEntity handle() { ... }
}
```

---

## 📈 Scalability Comparison

### ❌ SCENARIO: Thêm 3 Filter mới

```
TRY-CATCH TRONG FILTER:
- JwtAuthenticationFilter: ~30 lines catch code
- OAuthFilter: ~30 lines catch code (duplicate)
- ApiKeyFilter: ~30 lines catch code (duplicate)
- ClientIdFilter: ~30 lines catch code (duplicate)
────────────────────────
Total: ~120 lines catch code (DUPLICATE!)

Khi thay đổi response format:
- Phải update 4 files
- Dễ quên, dễ sai

GLOBAL HANDLER:
- GlobalExceptionHandler: ~100 lines handle code (tất cả)
────────────────────────
Total: ~100 lines handle code (CENTRALIZED!)

Khi thay đổi response format:
- Chỉ update 1 file
- Áp dụng cho tất cả filters
```

---

## 🚀 Conclusion

**Global Exception Handler là giải pháp tối ưu vì:**

| Lý Do | Giải Thích |
|------|-----------|
| 📋 **Separation of Concerns** | Filter xử lý auth, Handler xử lý error |
| 🔄 **DRY Principle** | Không duplicate code |
| 🎯 **Single Responsibility** | Mỗi class có 1 trách nhiệm |
| 📝 **Easy to Maintain** | Thay đổi 1 nơi, áp dụng everywhere |
| 🧪 **Easy to Test** | Handler có thể test riêng |
| 🌍 **Scope Coverage** | Catch exception từ bất kỳ tầng nào |
| 📊 **Consistency** | Tất cả error responses format nhất quán |
| ⚙️ **Follows Convention** | Spring best practices |

**Do not use try-catch in Filters for response handling!**

