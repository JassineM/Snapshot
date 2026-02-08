package edu.fra.uas.api_gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Request Logging Filter for uniform logging structure.
 * Sets a unique TraceId for each request and logs request/response information.
 * This enables traceability and debugging across all services.
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();

        // TraceId aus Header ermitteln oder neu erzeugen
        String incomingTraceId = request.getHeaders().getFirst(TRACE_ID_HEADER);
        String traceId = incomingTraceId != null && !incomingTraceId.isBlank()
                ? incomingTraceId
                : UUID.randomUUID().toString(); // generate new TraceId via Universally Unique Identifier (UUID)

        // Set TraceId in MDC (automatically available in logs)
        MDC.put(TRACE_ID_MDC_KEY, traceId);

        // Request loggen
        log.info("→ Incoming request: method={} path={} remote={} traceId={}",
                request.getMethod(),
                request.getURI().getPath(),
                request.getRemoteAddress(),
                traceId);

        // Add TraceId to request header for downstream services
        exchange.getRequest().mutate().header(TRACE_ID_HEADER, traceId).build();

        return chain.filter(exchange).doFinally(signalType -> {
            long duration = System.currentTimeMillis() - startTime;
            // Response loggen
            log.info("← Completed request: method={} path={} status={} duration={}ms traceId={}",
                    request.getMethod(),
                    request.getURI().getPath(),
                    exchange.getResponse().getStatusCode(),
                    duration,
                    traceId);
            // TraceId aus MDC entfernen (Cleanup)
            MDC.remove(TRACE_ID_MDC_KEY);
        });
    }

    @Override
    public int getOrder() {
        return -1; // Execute this filter early in the chain
    }
}
