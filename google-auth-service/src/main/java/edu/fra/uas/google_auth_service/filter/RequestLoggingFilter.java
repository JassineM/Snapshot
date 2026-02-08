package edu.fra.uas.google_auth_service.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Request Logging Filter for uniform logging structure.
 * Sets a unique TraceId for each request and logs request/response information.
 * This enables traceability and debugging across all services.
 */
@Slf4j
public class RequestLoggingFilter implements Filter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Get traceId from header or generate a new one
        String traceId = Optional.ofNullable(httpRequest.getHeader(TRACE_ID_HEADER))
                                 .filter(s -> !s.isBlank())
                                 .orElse(UUID.randomUUID().toString());

        MDC.put(TRACE_ID_MDC_KEY, traceId); // Set traceId in MDC(Mapped Diagnostic Context) for logging
        long startTime = System.currentTimeMillis();

        try {
            log.info("→ Incoming request: method={} path={} remote={}",
                    httpRequest.getMethod(),
                    httpRequest.getRequestURI(),
                    request.getRemoteAddr());

            chain.doFilter(request, response); // Continue filter chain
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.info("← Completed request: method={} path={} duration={}ms",
                    httpRequest.getMethod(), httpRequest.getRequestURI(), duration);
            MDC.remove(TRACE_ID_MDC_KEY); // Clean up MDC so it doesn't leak to other requests
        }
    }
}
