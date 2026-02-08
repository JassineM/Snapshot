package edu.fra.uas.user_management_service.config;

import edu.fra.uas.user_management_service.filter.RequestLoggingFilter;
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
                new FilterRegistrationBean<>(new RequestLoggingFilter());
        
        // Order 1 = executed first
        registrationBean.setOrder(1);
        
        // Optional: Specific URL patterns (empty = all URLs)
        // registrationBean.addUrlPatterns("/api/*");
        
        return registrationBean;
    }
}
