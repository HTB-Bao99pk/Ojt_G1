package com.group1.franchiseservice.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter đọc các header X-User-Id và X-User-Role được inject bởi API Gateway,
 * sau đó tạo Authentication và set vào SecurityContext.
 *
 * Ưu tiên chạy TRƯỚC JwtAuthFilter. Nếu SecurityContext đã có authentication
 * (tức là request đến trực tiếp kèm JWT hợp lệ) thì filter này bỏ qua.
 */
@Slf4j
@Component
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID   = "X-User-Id";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Nếu đã có authentication rồi (ví dụ từ JwtAuthFilter chạy trước) → bỏ qua
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = request.getHeader(HEADER_USER_ID);
        String role   = request.getHeader(HEADER_USER_ROLE);

        if (userId == null || userId.isBlank() || role == null || role.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Spring Security dùng "ROLE_" prefix cho hasRole() → thêm vào đây
        String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        List.of(new SimpleGrantedAuthority(authority))
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        log.debug("HeaderAuthenticationFilter: set auth for userId={}, authority={}", userId, authority);

        filterChain.doFilter(request, response);
    }
}
