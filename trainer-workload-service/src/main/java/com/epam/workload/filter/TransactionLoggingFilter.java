package com.epam.workload.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Two-level logging:
 *  - Transaction level: a transactionId is generated (or propagated from the
 *    caller via the X-Transaction-Id header) so a single business operation
 *    can be traced across both microservices.
 *  - Operation level: which endpoint was called, what was received, and what
 *    the service responded (status code / error message).
 */
@Slf4j
@Order(1)
@Component
public class TransactionLoggingFilter extends OncePerRequestFilter {

    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";
    private static final String TRANSACTION_ID_MDC_KEY = "transactionId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Reuse the caller's transactionId if present, otherwise start a new one
        String transactionId = request.getHeader(TRANSACTION_ID_HEADER);
        if (transactionId == null || transactionId.isBlank()) {
            transactionId = UUID.randomUUID().toString();
        }

        MDC.put(TRANSACTION_ID_MDC_KEY, transactionId);
        response.setHeader(TRANSACTION_ID_HEADER, transactionId);

        String method = request.getMethod();
        String uri = request.getRequestURI();

        log.info("[{}] --> {} {}", transactionId, method, uri);

        try {
            filterChain.doFilter(request, response);
            log.info("[{}] <-- {} {} responded {}", transactionId, method, uri, response.getStatus());
        } finally {
            MDC.clear();
        }
    }
}
