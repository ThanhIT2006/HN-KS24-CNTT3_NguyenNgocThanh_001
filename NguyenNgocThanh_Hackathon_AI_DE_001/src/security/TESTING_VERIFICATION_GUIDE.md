# 🧪 Testing & Verification Guide

## 🎯 Cách Xác Minh Giải Pháp Hoạt Động

### Test 1: Unit Test (Recommended)

```bash
# Run test class
mvn test -Dtest=JwtAuthenticationExceptionHandlingTest

# Output expected:
# ✅ testExpiredTokenReturns401WithJsonResponse
# ✅ testInvalidSignatureReturns401WithJsonResponse
# ✅ testMalformedTokenReturns401WithJsonResponse
# ✅ testMissingTokenReturns401WithJsonResponse
# ✅ testAllErrorsHaveConsistentJsonFormat
```

### Test 2: Manual Test với cURL

#### 2.1 Test Token Hết Hạn (Expired Token)

```bash
# Request
curl -X GET http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHAiOjE1MTYyMzkwMjJ9.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Expected Response
# Status: 401
# Content-Type: application/json
# Body:
# {
#     "error": "TOKEN_EXPIRED",
#     "message": "JWT token has expired. Please login again.",
#     "timestamp": 1719878400000,
#     "path": "/api/v1/orders"
# }

# VERIFY: ✅ Status is 401 (not 500)
# VERIFY: ✅ Response is JSON
# VERIFY: ✅ error field exists
# VERIFY: ✅ message field is descriptive
```

#### 2.2 Test Invalid Signature

```bash
# Request with invalid signature
curl -X GET http://localhost:8080/api/v1/users/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.INVALID_SIGNATURE_HERE" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Expected Response
# Status: 401
# {
#     "error": "INVALID_SIGNATURE",
#     "message": "JWT signature does not match locally computed signature.",
#     "timestamp": 1719878400123,
#     "path": "/api/v1/users/profile"
# }

# VERIFY: ✅ Status is 401 (not 500)
```

#### 2.3 Test Malformed Token

```bash
# Request with malformed token (missing part)
curl -X GET http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer malformed.token.here" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Expected Response
# Status: 401
# {
#     "error": "MALFORMED_TOKEN",
#     "message": "Invalid JWT token format.",
#     "timestamp": 1719878400456,
#     "path": "/api/v1/products"
# }

# VERIFY: ✅ Status is 401 (not 500)
```

#### 2.4 Test Missing Authorization Header

```bash
# Request without Authorization header
curl -X GET http://localhost:8080/api/v1/protected \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

# Expected Response
# Status: 401
# {
#     "error": "AUTH_FAILED",
#     "message": "Authentication failed: ...",
#     "timestamp": 1719878400789,
#     "path": "/api/v1/protected"
# }

# VERIFY: ✅ Status is 401
```

#### 2.5 Test Using Postman

```
1. Open Postman
2. Create new request
3. Method: GET
4. URL: http://localhost:8080/api/v1/orders
5. Headers:
   - Authorization: Bearer <expired_token>
   - Content-Type: application/json
6. Send

Expected:
- Status: 401 Unauthorized
- Body: JSON format with error, message, timestamp, path
```

### Test 3: Integration Test với Spring Boot Test

```java
@SpringBootTest
@AutoConfigureMockMvc
public class JwtExceptionIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testExpiredTokenResponse() throws Exception {
        String expiredToken = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
        
        mockMvc.perform(get("/api/v1/orders")
                .header("Authorization", expiredToken))
                .andExpect(status().isUnauthorized())  // ✅ 401 not 500
                .andExpect(jsonPath("$.error").value("TOKEN_EXPIRED"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.path").value("/api/v1/orders"));
    }
}
```

---

## 📊 Test Results Verification

### Before Solution ❌

```
Request: GET /api/orders (with expired token)
Response:
    HTTP 500 Internal Server Error ❌
    {
        "timestamp": "2024-07-02T10:30:00.000Z",
        "status": 500,
        "error": "Internal Server Error",
        "message": "No message available",
        "path": "/api/orders"
    }

Logs:
    ERROR: io.jsonwebtoken.ExpiredJwtException: JWT expired at 2024-06-01T10:00:00Z
    FATAL: Exception in servlet request processing
    CRITICAL: Server crash / restart needed
```

### After Solution ✅

```
Request: GET /api/orders (with expired token)
Response:
    HTTP 401 Unauthorized ✅
    {
        "error": "TOKEN_EXPIRED",
        "message": "JWT token has expired. Please login again.",
        "timestamp": 1719878400000,
        "path": "/api/orders"
    }

Logs:
    WARN: Token expired for request /api/orders
    INFO: Handled ExpiredJwtException in GlobalExceptionHandler
    (Server continues running smoothly)
```

---

## 🔍 What to Check in Tests

### ✅ HTTP Status Code
```
Test that response status is:
- 401 for authentication errors ✅
- NOT 500 for token-related errors ❌
```

### ✅ Response Format
```
Test that response contains:
- "error" field (error code) ✅
- "message" field (human readable) ✅
- "timestamp" field (when error occurred) ✅
- "path" field (which endpoint) ✅
```

### ✅ Response Content-Type
```
Test that:
- Content-Type: application/json ✅
- NOT Content-Type: text/html (Spring default error page) ❌
```

### ✅ Exception Handling
```
Test that:
- No server crash/restart needed ✅
- Exception is caught and handled ✅
- Response is returned normally ✅
```

### ✅ Consistency
```
Test multiple error types:
- All return 401 status ✅
- All have same JSON format ✅
- All have descriptive messages ✅
```

---

## 🐛 Debugging: If Tests Fail

### Issue 1: Getting HTTP 500 Instead of 401

**Cause:** GlobalExceptionHandler not being scanned

**Solution:**
```java
// In Application class
@SpringBootApplication
@ComponentScan(basePackages = "com.rikkei")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### Issue 2: Getting Default Error Page Instead of JSON

**Cause:** GlobalExceptionHandler not recognized

**Solution:**
```java
// Make sure GlobalExceptionHandler has @ControllerAdvice
@ControllerAdvice  // ← This is REQUIRED
public class GlobalExceptionHandler {
    // ... handlers
}
```

### Issue 3: Response is HTML/XML Instead of JSON

**Cause:** Spring is using default error page

**Solution:**
```java
// Ensure @ExceptionHandler returns ResponseEntity<ErrorResponse>
@ExceptionHandler(ExpiredJwtException.class)
public ResponseEntity<ErrorResponse> handleExpiredJwt(...) {  // ← Important
    return ResponseEntity.status(401).body(new ErrorResponse(...));
}
```

### Issue 4: Message is Missing or Wrong

**Cause:** ErrorResponse not initialized properly

**Solution:**
```java
// Make sure ErrorResponse constructor sets all fields
public ErrorResponse(String error, String message, String path) {
    this.error = error;
    this.message = message;
    this.path = path;
    this.timestamp = System.currentTimeMillis();  // Auto-set timestamp
}
```

### Issue 5: Stack Trace in Response

**Cause:** Exception message contains stack trace

**Solution:**
```java
// Use custom message, not ex.toString()
throw new AuthenticationException(
    "TOKEN_EXPIRED",
    "JWT token has expired. Please login again.",  // ← Custom message
    401
);
```

---

## 📝 Test Checklist

- [ ] Test 1: Token hết hạn → HTTP 401 + JSON
- [ ] Test 2: Invalid signature → HTTP 401 + JSON
- [ ] Test 3: Malformed token → HTTP 401 + JSON
- [ ] Test 4: Missing token → Handled properly
- [ ] Test 5: Response format consistent (all tests)
- [ ] Test 6: All JSON fields present (error, message, timestamp, path)
- [ ] Test 7: No HTML/XML error pages
- [ ] Test 8: No server crash
- [ ] Test 9: Logs show proper handling
- [ ] Test 10: Multiple sequential requests work

---

## 🚀 Performance Test

### Load Test (Multiple Requests)

```bash
# Using Apache Bench
ab -n 1000 -c 10 \
  -H "Authorization: Bearer <expired_token>" \
  http://localhost:8080/api/v1/orders

# Expected:
# Requests per second should be normal (not degraded)
# No connection errors
# All responses should be 401 with JSON
```

### Stress Test (Concurrent Requests)

```bash
# Using wrk
wrk -t4 -c100 -d30s \
  -H "Authorization: Bearer <expired_token>" \
  http://localhost:8080/api/v1/orders

# Expected:
# Server should handle concurrent requests
# All responses should be consistent
# No crashes or errors
```

---

## 📊 Test Results Summary

| Test Case | Before | After | Status |
|-----------|--------|-------|--------|
| Token Expired | HTTP 500 ❌ | HTTP 401 ✅ | ✅ PASS |
| Invalid Signature | HTTP 500 ❌ | HTTP 401 ✅ | ✅ PASS |
| Malformed Token | HTTP 500 ❌ | HTTP 401 ✅ | ✅ PASS |
| Response Format | HTML ❌ | JSON ✅ | ✅ PASS |
| Error Message | Default ❌ | Custom ✅ | ✅ PASS |
| Server Crash | Yes ❌ | No ✅ | ✅ PASS |
| Consistency | No ❌ | Yes ✅ | ✅ PASS |

---

## ✅ Verification Complete!

When all tests pass:
- ✅ HTTP status codes are correct
- ✅ Response format is JSON and consistent
- ✅ Error messages are descriptive
- ✅ No server crashes
- ✅ GlobalExceptionHandler is working
- ✅ Solution is production-ready

**Your JWT exception handling is now fixed! 🎉**

