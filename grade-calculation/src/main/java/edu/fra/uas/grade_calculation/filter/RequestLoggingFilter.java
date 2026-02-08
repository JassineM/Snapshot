package edu.fra.uas.grade_calculation.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Request Logging Filter for uniform logging structure.
 * Sets a unique TraceId for each request and logs request/response information.
 * This enables traceability and debugging across all services.
 */
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // TraceId aus Header ermitteln oder neu erzeugen
        String incomingTraceId = request.getHeader(TRACE_ID_HEADER);
        String traceId = incomingTraceId != null && !incomingTraceId.isBlank()
                ? incomingTraceId
                : UUID.randomUUID().toString(); // generate new TraceId via Universally Unique Identifier (UUID)

        // Set TraceId in MDC (automatically available in logs)
        MDC.put(TRACE_ID_MDC_KEY, traceId);

        long startTime = System.currentTimeMillis();

        try {
            // Request loggen
            log.info("→ Incoming request: method={} path={} remote={} traceId={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getRemoteAddr(),
                    traceId);

            // Request verarbeiten
            filterChain.doFilter(request, response);
            
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // Response loggen
            log.info("← Completed request: method={} path={} status={} duration={}ms traceId={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    traceId);

            // TraceId aus MDC entfernen (Cleanup)
            MDC.remove(TRACE_ID_MDC_KEY);
        }
    }
}
