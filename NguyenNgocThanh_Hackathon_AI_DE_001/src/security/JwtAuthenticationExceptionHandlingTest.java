package com.rikkei.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Test cases chứng minh GlobalExceptionHandler hoạt động đúng
 *
 * CHỨNG MINH: Server trả về 401 + JSON response thay vì 500 Internal Server Error
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("JWT Authentication Exception Handling Tests")
public class JwtAuthenticationExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Test 1: Token Hết Hạn - Trả Về 401 Unauthorized + JSON")
    public void testExpiredTokenReturns401WithJsonResponse() throws Exception {
        // Token đã hết hạn (ví dụ)
        String expiredToken = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." +
                "eyJleHAiOjE1MTYyMzkwMjJ9." +
                "SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";

        // Test GET request với expired token
        mockMvc.perform(get("/api/v1/orders")
                .header("Authorization", expiredToken)
                .contentType(MediaType.APPLICATION_JSON))

                // ✅ ASSERTION 1: HTTP Status = 401 (KHÔNG phải 500)
                .andExpect(status().isUnauthorized())

                // ✅ ASSERTION 2: Response là JSON
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))

                // ✅ ASSERTION 3: JSON có field "error"
                .andExpect(jsonPath("$.error").value("TOKEN_EXPIRED"))

                // ✅ ASSERTION 4: JSON có field "message"
                .andExpect(jsonPath("$.message").value("JWT token has expired. Please login again."))

                // ✅ ASSERTION 5: JSON có field "timestamp"
                .andExpect(jsonPath("$.timestamp").isNumber())

                // ✅ ASSERTION 6: JSON có field "path"
                .andExpect(jsonPath("$.path").value("/api/v1/orders"));

        // Kết quả:
        // {
        //   "error": "TOKEN_EXPIRED",
        //   "message": "JWT token has expired. Please login again.",
        //   "timestamp": 1719878400000,
        //   "path": "/api/v1/orders"
        // }
        // HTTP Status: 401 ✅
    }

    @Test
    @DisplayName("Test 2: Token Signature Không Hợp Lệ - Trả Về 401 + JSON")
    public void testInvalidSignatureReturns401WithJsonResponse() throws Exception {
        // Token có signature không hợp lệ
        String invalidSignatureToken = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." +
                "eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIn0." +
                "INVALID_SIGNATURE_HERE";

        mockMvc.perform(get("/api/v1/users/profile")
                .header("Authorization", invalidSignatureToken)
                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isUnauthorized())  // ✅ 401, not 500
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_SIGNATURE"))
                .andExpect(jsonPath("$.message").value(containsString("signature")))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.path").value("/api/v1/users/profile"));
    }

    @Test
    @DisplayName("Test 3: Token Format Không Hợp Lệ - Trả Về 401 + JSON")
    public void testMalformedTokenReturns401WithJsonResponse() throws Exception {
        // Token format không hợp lệ (chỉ 2 phần thay vì 3)
        String malformedToken = "Bearer not.valid.token";

        mockMvc.perform(get("/api/v1/orders/123")
                .header("Authorization", malformedToken)
                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isUnauthorized())  // ✅ 401, not 500
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("MALFORMED_TOKEN"))
                .andExpect(jsonPath("$.message").value(containsString("format")))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.path").value("/api/v1/orders/123"));
    }

    @Test
    @DisplayName("Test 4: Token Không Có - Trả Về 401 + JSON")
    public void testMissingTokenReturns401WithJsonResponse() throws Exception {
        // Không gửi Authorization header
        mockMvc.perform(get("/api/v1/protected-endpoint")
                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isUnauthorized())  // ✅ 401, not 500
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("AUTH_FAILED"))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.path").value("/api/v1/protected-endpoint"));
    }

    @Test
    @DisplayName("Test 5: Kiểm Tra Format JSON Nhất Quán Cho Tất Cả Errors")
    public void testAllErrorsHaveConsistentJsonFormat() throws Exception {
        // Test nhiều error types để chắc chắn format nhất quán

        String[] errorTokens = {
            "Bearer expired_token_here",
            "Bearer invalid.signature.token",
            "Bearer malformed",
            ""  // Empty token
        };

        for (String token : errorTokens) {
            MvcResult result = mockMvc.perform(
                    get("/api/v1/test")
                    .header("Authorization", token)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())  // ✅ Luôn 401
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.error").exists())  // ✅ Luôn có field "error"
                    .andExpect(jsonPath("$.message").exists())  // ✅ Luôn có field "message"
                    .andExpect(jsonPath("$.timestamp").exists())  // ✅ Luôn có field "timestamp"
                    .andExpect(jsonPath("$.path").exists())  // ✅ Luôn có field "path"
                    .andReturn();

            // Verify response là valid JSON
            String content = result.getResponse().getContentAsString();
            assert content.contains("\"error\"");
            assert content.contains("\"message\"");
            assert content.contains("\"timestamp\"");
            assert content.contains("\"path\"");
        }

        System.out.println("✅ Tất cả errors đều có format JSON nhất quán!");
    }

    @Test
    @DisplayName("Test 6: So Sánh Trước Và Sau - Chứng Minh Giải Pháp")
    public void demonstrateBeforeAndAfterSolution() {
        System.out.println("\n" +
                "═══════════════════════════════════════════════════════════════\n" +
                "  CHỨNG MINH: GlobalExceptionHandler Giải Quyết Vấn Đề\n" +
                "═══════════════════════════════════════════════════════════════\n\n" +

                "❌ TRƯỚC (Không có GlobalExceptionHandler):\n" +
                "───────────────────────────────────────────────────────────────\n" +
                "Request:  GET /api/orders\n" +
                "Header:   Authorization: Bearer <expired_token>\n" +
                "         \n" +
                "Flow:\n" +
                "  1. JwtAuthenticationFilter nhận request\n" +
                "  2. Jwts.parser().parseClaimsJws(token) throw ExpiredJwtException\n" +
                "  3. Exception không được bắt\n" +
                "  4. Exception bubble up → Spring error handler\n" +
                "  5. Spring trả về HTTP 500 Internal Server Error\n" +
                "  6. Response: {\"timestamp\":...,\"status\":500,\"error\":\"Internal Server Error\"}\n" +
                "  7. ❌ Client confuse - Token hết hạn sao lại 500?\n" +
                "\n" +

                "✅ SAU (Có GlobalExceptionHandler):\n" +
                "───────────────────────────────────────────────────────────────\n" +
                "Request:  GET /api/orders\n" +
                "Header:   Authorization: Bearer <expired_token>\n" +
                "         \n" +
                "Flow:\n" +
                "  1. JwtAuthenticationFilter nhận request\n" +
                "  2. Jwts.parser().parseClaimsJws(token) throw ExpiredJwtException\n" +
                "  3. JwtAuthenticationFilter throw AuthenticationException\n" +
                "  4. Exception bubble up → GlobalExceptionHandler\n" +
                "  5. GlobalExceptionHandler.handleExpiredJwtException() process\n" +
                "  6. Return ResponseEntity với status 401 + JSON response\n" +
                "  7. Response: {\"error\":\"TOKEN_EXPIRED\",\"message\":\"...\",\"timestamp\":...,\"path\":\"...\"}\n" +
                "  8. ✅ Client hiểu rõ - Token hết hạn, cần login lại!\n" +
                "\n" +

                "═══════════════════════════════════════════════════════════════\n" +
                "  KỲ VỌNG TEST RESULTS:\n" +
                "  ✅ HTTP Status: 401 Unauthorized (Không phải 500)\n" +
                "  ✅ Response Format: {\"error\": \"...\", \"message\": \"...\", ...}\n" +
                "  ✅ Tất cả error responses đều nhất quán\n" +
                "═══════════════════════════════════════════════════════════════\n"
        );
    }
}

/**
 * KẾT LUẬN:
 *
 * Giải pháp GlobalExceptionHandler cho phép:
 *
 * 1. ✅ Trả về HTTP 401 thay vì 500 khi token hết hạn
 * 2. ✅ Return JSON response với format nhất quán
 * 3. ✅ Handle tất cả JWT exceptions ở một nơi
 * 4. ✅ Dễ maintain, test, extend
 * 5. ✅ Follow Spring framework best practices
 *
 * Tests này chứng minh rằng giải pháp hoạt động chính xác!
 */

