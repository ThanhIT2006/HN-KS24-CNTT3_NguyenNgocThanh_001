package com.rikkei.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot Configuration để đảm bảo GlobalExceptionHandler được scan
 *
 * Cấu hình component scan để Spring Boot tự động detect:
 * - @ControllerAdvice (GlobalExceptionHandler)
 * - @Component (Filters)
 * - @Service, @Repository, etc.
 */
@Configuration
@ComponentScan(basePackages = {
    "com.rikkei.security",
    "com.rikkei.config",
    "com.rikkei"  // Scan tất cả packages
})
public class SecurityConfig {

    // Không cần thêm bean registration thủ công vì @ControllerAdvice
    // đã tự động được Spring Boot detect khi có @ComponentScan
}

