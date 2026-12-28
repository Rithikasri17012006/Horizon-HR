package com.horizonhr.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Assigns a safe correlation ID to every incoming HTTP request, stores it in SLF4J MDC,
 * echoes it via the X-Correlation-ID response header, and logs request latency.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_HEADER = "X-Correlation-ID";
    public static final String MDC_CORRELATION_KEY = "correlationId";

    private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9_-]{1,64}$");
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String incoming = request.getHeader(CORRELATION_HEADER);
        String correlationId = isSafe(incoming) ? incoming : UUID.randomUUID().toString();
        boolean replacedUnsafe = incoming != null && !incoming.isBlank() && !correlationId.equals(incoming);

        MDC.put(MDC_CORRELATION_KEY, correlationId);
        response.setHeader(CORRELATION_HEADER, correlationId);

        long startNanos = System.nanoTime();
        String method = LogSanitizer.stripControlChars(request.getMethod());
        String path = LogSanitizer.stripControlChars(request.getRequestURI());

        try {
            if (replacedUnsafe) {
                log.warn("Incoming {} header failed format check and was replaced with generated correlationId",
                        CORRELATION_HEADER);
            }
            log.info("Incoming request: method={}, path={}", method, path);
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            log.info("Completed request: method={}, path={}, status={}, durationMs={}",
                    method, path, response.getStatus(), durationMs);
            // Always clear MDC to prevent correlation ID leaks across pooled servlet threads
            MDC.clear();
        }
    }

    private boolean isSafe(String value) {
        return value != null && SAFE_CORRELATION_ID.matcher(value).matches();
    }
}
