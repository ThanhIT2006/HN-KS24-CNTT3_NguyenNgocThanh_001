# 📊 Visual Architecture - JWT Exception Handling

## 🔴 TRƯỚC (Có Vấn Đề)

```
┌─────────────────────────────────────────────────────────────────┐
│ Client Request: GET /api/orders                                 │
│ Header: Authorization: Bearer <expired_token>                   │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
        ┌────────────────────────────────┐
        │ JwtAuthenticationFilter        │
        │ ┌──────────────────────────┐   │
        │ │ Jwts.parser()            │   │
        │ │  .parseClaimsJws(token)  │   │
        │ │                          │   │ ❌ NO TRY-CATCH
        │ │ → ExpiredJwtException    │   │    Exception not handled
        │ └──────────────────────────┘   │
        └────────────────────────────────┘
                         │
                         ▼ (Exception bubble up)
                    
        ┌────────────────────────────────┐
        │ Spring Security Chain          │
        │ (Exception propagates)         │
        └────────────────────────────────┘
                         │
                         ▼ (Exception bubble up)
                    
        ┌────────────────────────────────┐
        │ DispatcherServlet              │
        │ (Exception propagates)         │
        └────────────────────────────────┘
                         │
                         ▼ (Exception bubble up)
                    
        ┌────────────────────────────────┐
        │ Spring Default Error Handler   │
        │ ┌──────────────────────────┐   │
        │ │ Catch Exception           │   │
        │ │ → HTTP 500 ❌             │   │
        │ │                          │   │
        │ │ Response:                │   │
        │ │ {                        │   │
        │ │   "timestamp": "...",   │   │
        │ │   "status": 500,        │   │
        │ │   "error":              │   │
        │ │   "Internal Server      │   │
        │ │    Error"               │   │
        │ │ }                        │   │
        │ └──────────────────────────┘   │
        └────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│ Client Response: HTTP 500 ❌                                     │
│ {"timestamp":"...","status":500,"error":"Internal Server..."}   │
│ CLIENT CONFUSED: "Token hết hạn sao lại 500???"                │
└─────────────────────────────────────────────────────────────────┘

PROBLEMS:
❌ HTTP 500 thay vì 401
❌ Response format không phù hợp
❌ Server crash experience
❌ Client không biết nguyên nhân
```

---

## 🟢 SAU (Giải Pháp)

```
┌─────────────────────────────────────────────────────────────────┐
│ Client Request: GET /api/orders                                 │
│ Header: Authorization: Bearer <expired_token>                   │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
        ┌────────────────────────────────┐
        │ JwtAuthenticationFilter        │
        │ ┌──────────────────────────┐   │
        │ │ try {                    │   │
        │ │   Jwts.parser()          │   │ ✅ TRY-CATCH
        │ │    .parseClaimsJws(t)    │   │ ✅ Throw exception
        │ │   → ExpiredJwt...        │   │
        │ │ } catch (Expired...) {   │   │
        │ │   throw new              │   │
        │ │   Authentication...      │   │
        │ │ }                        │   │
        │ └──────────────────────────┘   │
        └────────────────────────────────┘
                         │
                         ▼ throw AuthenticationException
                    
        ┌────────────────────────────────┐
        │ Spring Security Chain          │
        │ (Exception propagates UP)      │
        └────────────────────────────────┘
                         │
                         ▼ (Exception propagates UP)
                    
        ┌────────────────────────────────┐
        │ DispatcherServlet              │
        │ (Exception propagates UP)      │
        └────────────────────────────────┘
                         │
                         ▼ (Exception propagates UP)
                    
        ┌────────────────────────────────┐
        │ GlobalExceptionHandler         │ ✅ CENTRALIZED
        │ @ControllerAdvice              │
        │ ┌──────────────────────────┐   │
        │ │ @ExceptionHandler(       │   │
        │ │  ExpiredJwtException)    │   │
        │ │                          │   │
        │ │ → Create ErrorResponse   │   │
        │ │ → HTTP 401 ✅            │   │
        │ │                          │   │
        │ │ Response:                │   │
        │ │ {                        │   │
        │ │   "error":               │   │
        │ │   "TOKEN_EXPIRED",       │   │
        │ │   "message":             │   │
        │ │   "JWT token has        │   │
        │ │    expired...",          │   │
        │ │   "timestamp": "...",   │   │
        │ │   "path": "/api/orders" │   │
        │ │ }                        │   │
        │ └──────────────────────────┘   │
        └────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│ Client Response: HTTP 401 Unauthorized ✅                        │
│ {                                                                │
│   "error": "TOKEN_EXPIRED",                                     │
│   "message": "JWT token has expired. Please login again.",      │
│   "timestamp": 1719878400000,                                   │
│   "path": "/api/orders"                                         │
│ }                                                                │
│ CLIENT KNOWS: "Token expired, need to login"                   │
└─────────────────────────────────────────────────────────────────┘

BENEFITS:
✅ HTTP 401 (correct status code)
✅ JSON response format (consistent)
✅ Centralized handling
✅ Clear error message
```

---

## 🏗️ Architecture Diagram

### Class Relationships

```
┌──────────────────────────────────────────────────────────┐
│                   Spring Application                     │
└──────────────────────────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
        ▼                ▼                ▼
    
┌─────────────────┐ ┌──────────────┐ ┌─────────────────┐
│  Filters        │ │ Controllers  │ │  Services       │
│  ───────────    │ │ ────────────  │ │  ───────────    │
│ JWT Filter      │ │ OrderCtrl    │ │ OrderService    │
│ OAuth Filter    │ │ UserCtrl     │ │ UserService     │
│ API Key Filter  │ │              │ │                 │
└────────┬────────┘ └──────┬───────┘ └────────┬────────┘
         │                 │                  │
         │    throw        │    throw         │    throw
         │    AuthEx...    │    Exception     │    Exception
         │                 │                  │
         └─────────────────┼──────────────────┘
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │  GlobalExceptionHandler              │
        │  @ControllerAdvice                   │
        │  ───────────────────────────────────  │
        │  @ExceptionHandler(...)  ← Catches   │
        │  @ExceptionHandler(...)     ALL      │
        │  @ExceptionHandler(...)     Exception│
        │  ...                        from     │
        │                             anywhere │
        └──────────────────────────────────────┘
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │  Unified Error Response (JSON)       │
        │  {                                   │
        │    "error": "...",                   │
        │    "message": "...",                 │
        │    "timestamp": ...,                 │
        │    "path": "..."                     │
        │  }                                   │
        └──────────────────────────────────────┘
```

---

## 🔄 Exception Flow Comparison

### ❌ WITHOUT GlobalExceptionHandler

```
Filter
  │
  └─→ Exception thrown
       │
       └─→ (NOT CAUGHT) ❌
            │
            └─→ Spring Default Handler
                 │
                 └─→ HTTP 500 ❌
```

### ✅ WITH GlobalExceptionHandler

```
Filter
  │
  └─→ Exception thrown
       │
       └─→ (CAUGHT by GlobalExceptionHandler) ✅
            │
            └─→ Create ErrorResponse
                 │
                 └─→ HTTP 401 + JSON ✅
```

---

## 📈 Scaling: Adding New Filters

### ❌ WITHOUT Global Handler

```
Filter 1          Filter 2          Filter 3
  │ catch           │ catch           │ catch
  ├─→ write res    ├─→ write res    ├─→ write res
  ├─→ DRY ❌        ├─→ DRY ❌        ├─→ DRY ❌
  └─→ format X     └─→ format X     └─→ format X

Update response format:
  └─→ Must update 3 filters! ❌
```

### ✅ WITH Global Handler

```
Filter 1          Filter 2          Filter 3
  │ throw           │ throw           │ throw
  └─→ exception    └─→ exception    └─→ exception
         │                │                │
         └────────────────┼────────────────┘
                          │
                          ▼
              GlobalExceptionHandler
              (Handle ALL exceptions)
              
Update response format:
  └─→ Just update 1 handler! ✅
```

---

## 🎯 Exception Handler Map

```
┌────────────────────────────────────────────────────┐
│           Exception Type                           │
├────────────────────────────────────────────────────┤
│ ExpiredJwtException                                │
│  → @ExceptionHandler(ExpiredJwtException.class)    │
│  → ErrorCode: TOKEN_EXPIRED                        │
│  → HTTP Status: 401                                │
├────────────────────────────────────────────────────┤
│ SignatureException                                 │
│  → @ExceptionHandler(SignatureException.class)     │
│  → ErrorCode: INVALID_SIGNATURE                    │
│  → HTTP Status: 401                                │
├────────────────────────────────────────────────────┤
│ MalformedJwtException                              │
│  → @ExceptionHandler(MalformedJwtException.class)  │
│  → ErrorCode: MALFORMED_TOKEN                      │
│  → HTTP Status: 401                                │
├────────────────────────────────────────────────────┤
│ AuthenticationException (custom)                   │
│  → @ExceptionHandler(AuthenticationException.class)│
│  → ErrorCode: AUTH_FAILED (or custom)              │
│  → HTTP Status: 401 (or custom)                    │
├────────────────────────────────────────────────────┤
│ Other Exception                                    │
│  → @ExceptionHandler(Exception.class)              │
│  → ErrorCode: INTERNAL_ERROR                       │
│  → HTTP Status: 500                                │
└────────────────────────────────────────────────────┘
```

---

## ⚙️ How GlobalExceptionHandler Works

```
1. Request comes in
   ↓
2. Processed by Filters, Controllers, Services
   ↓
3. Exception thrown somewhere
   ↓
4. Spring looks for @ExceptionHandler matching the exception type
   ↓
5. Found! GlobalExceptionHandler.handleXxx() called
   ↓
6. Handler creates ErrorResponse
   ↓
7. Handler returns ResponseEntity<ErrorResponse>
   ↓
8. Spring automatically:
   - Sets HTTP status code
   - Serializes object to JSON
   - Sets Content-Type: application/json
   - Sends response to client
   ↓
9. Client receives JSON response with correct status
```

---

## 📝 Response Format Examples

### Example 1: Token Expired
```
HTTP Status: 401 Unauthorized

{
    "error": "TOKEN_EXPIRED",
    "message": "JWT token has expired. Please login again.",
    "timestamp": 1719878400123,
    "path": "/api/v1/orders/123"
}
```

### Example 2: Invalid Signature
```
HTTP Status: 401 Unauthorized

{
    "error": "INVALID_SIGNATURE",
    "message": "JWT signature does not match locally computed signature.",
    "timestamp": 1719878400456,
    "path": "/api/v1/users/profile"
}
```

### Example 3: Malformed Token
```
HTTP Status: 401 Unauthorized

{
    "error": "MALFORMED_TOKEN",
    "message": "Invalid JWT token format.",
    "timestamp": 1719878400789,
    "path": "/api/v1/products"
}
```

### Example 4: Generic Error (from Service)
```
HTTP Status: 500 Internal Server Error

{
    "error": "INTERNAL_ERROR",
    "message": "An unexpected error occurred. Please try again later.",
    "timestamp": 1719878401000,
    "path": "/api/v1/checkout"
}
```

---

## ✅ Checklist: Solution Verification

- ✅ AuthenticationException class created
- ✅ ErrorResponse DTO created
- ✅ GlobalExceptionHandler created with @ControllerAdvice
- ✅ JwtAuthenticationFilter updated with try-catch
- ✅ JwtAuthenticationFilter throws AuthenticationException
- ✅ GlobalExceptionHandler handles all JWT exceptions
- ✅ Response format is consistent (JSON)
- ✅ HTTP 401 returned for auth errors (not 500)
- ✅ Centralized error handling (single source of truth)
- ✅ Test cases created

---

**Solution is complete and ready to use! 🚀**

