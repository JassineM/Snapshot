package edu.fra.uas.google_auth_service.config;

import edu.fra.uas.google_auth_service.filter.RequestLoggingFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for registering the RequestLoggingFilter.
 * The filter is registered and activated for all HTTP requests.
 */
@Configuration
public class FilterRegistrationConfig {

    /**
     * Registers the RequestLoggingFilter as a Bean.
     * The filter is applied to EVERY HTTP request (Order = 1 = highest priority).
     */
    @Bean
    public FilterRegistrationBean<RequestLoggingFilter> requestLoggingFilter() {
        FilterRegistrationBean<RequestLoggingFilter> registrationBean =
                new FilterRegistrationBean<>();

        registrationBean.setFilter(new RequestLoggingFilter());
        registrationBean.addUrlPatterns("/*"); // Apply to all URLs
        registrationBean.setOrder(1); // Ensure it runs before other filters

        return registrationBean;
    }
}
