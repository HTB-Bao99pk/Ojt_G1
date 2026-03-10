package com.group1.platform.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = request.getHeader(LoggingConstants.REQUEST_ID_HEADER);

        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }

        try {

            // add vào MDC để logging dùng
            MDC.put(LoggingConstants.MDC_REQUEST_ID_KEY, requestId);

            // add header cho response
            response.setHeader(LoggingConstants.REQUEST_ID_HEADER, requestId);

            filterChain.doFilter(request, response);

        } finally {

            MDC.remove(LoggingConstants.MDC_REQUEST_ID_KEY);

        }
    }
}
