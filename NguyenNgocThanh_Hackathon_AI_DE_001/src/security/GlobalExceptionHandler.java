package com.rikkei.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Global Exception Handler tại tầng cao nhất của ứng dụng
 * Đảm bảo mọi exception liên quan đến authentication đều trả về format JSON đồng nhất
 *
 * LỢI ÍCH so với try-catch trong Filter:
 * 1. Centralized error handling - tất cả lỗi xử lý ở một nơi
 * 2. Consistent response format - mọi error response đều có cùng format
 * 3. Easier maintenance - thay đổi response format chỉ cần sửa một nơi
 * 4. Better separation of concerns - Filter chỉ focus vào authentication logic
 * 5. Exception re-throwing - Filter có thể throw exception, không cần handle trong Filter
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý AuthenticationException (custom exception từ Filter)
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
            ex.getErrorCode(),
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(errorResponse);
    }

    /**
     * Xử lý ExpiredJwtException (token hết hạn)
     * Trả về 401 Unauthorized thay vì 500 Internal Server Error
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwtException(
            ExpiredJwtException ex,
            HttpServletRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
            "TOKEN_EXPIRED",
            "JWT token has expired. Please login again.",
            request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Xử lý SignatureException (token signature không hợp lệ)
     */
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ErrorResponse> handleSignatureException(
            SignatureException ex,
            HttpServletRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
            "INVALID_SIGNATURE",
            "JWT signature does not match locally computed signature.",
            request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Xử lý MalformedJwtException (token format không hợp lệ)
     */
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJwtException(
            MalformedJwtException ex,
            HttpServletRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
            "MALFORMED_TOKEN",
            "Invalid JWT token format.",
            request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Fallback handler cho tất cả các exception khác
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        ErrorResponse errorResponse = new ErrorResponse(
            "INTERNAL_ERROR",
            "An unexpected error occurred. Please try again later.",
            request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}

