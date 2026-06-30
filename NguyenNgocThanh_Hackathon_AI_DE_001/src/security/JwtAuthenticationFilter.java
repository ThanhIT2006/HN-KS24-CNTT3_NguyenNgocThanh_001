package com.rikkei.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * JWT Authentication Filter - Không xử lý exception tại đây
 *
 * TẠI SAO KHÔNG NÊN DÙNG TRY-CATCH TRONG FILTER:
 *
 * 1. **Cross-cutting concerns**: Exception handling là một cross-cutting concern
 *    và nên được quản lý ở tầng cao nhất (Global Exception Handler) chứ không phải
 *    ở từng Filter riêng lẻ.
 *
 * 2. **Violation of Single Responsibility Principle**: Filter chỉ nên focus vào
 *    authentication logic, không phải error handling.
 *
 * 3. **Difficult to maintain**: Nếu có nhiều Filter, mỗi Filter lại có try-catch
 *    riêng, sẽ khó maintain khi cần thay đổi response format.
 *
 * 4. **Inconsistent error responses**: Try-catch trong Filter sẽ return response
 *    khác nhau tùy thuộc vào cách handle trong mỗi Filter.
 *
 * 5. **Cannot intercept all exceptions**: Có những exception xảy ra ở các tầng
 *    khác (Controller, Service) không thể được Filter catch được.
 *
 * GIẢI PHÁP: Throw exception và để GlobalExceptionHandler xử lý ở tầng cao nhất.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final String SECRET_KEY =
            "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                // Parse JWT token - có thể throw ExpiredJwtException, SignatureException, etc.
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (ExpiredJwtException ex) {
                // Throw custom exception - GlobalExceptionHandler sẽ xử lý
                throw new AuthenticationException(
                    "TOKEN_EXPIRED",
                    "JWT token has expired. Please login again.",
                    401
                );
            } catch (SignatureException ex) {
                throw new AuthenticationException(
                    "INVALID_SIGNATURE",
                    "JWT signature does not match locally computed signature.",
                    401
                );
            } catch (MalformedJwtException ex) {
                throw new AuthenticationException(
                    "MALFORMED_TOKEN",
                    "Invalid JWT token format.",
                    401
                );
            } catch (Exception ex) {
                throw new AuthenticationException(
                    "AUTH_FAILED",
                    "Authentication failed: " + ex.getMessage(),
                    401
                );
            }
        }
        filterChain.doFilter(request, response);
    }
}