package edu.fra.uas.api_gateway.config;

/**
 * Note: API-Gateway is reactive (WebFlux) using Spring Cloud Gateway.
 * The RequestLoggingFilter is a GlobalFilter registered via @Component annotation.
 * No explicit bean registration needed - Spring auto-detects @Component.
 */
public class FilterRegistrationConfig {
    // No configuration needed - GlobalFilter is auto-discovered
}
