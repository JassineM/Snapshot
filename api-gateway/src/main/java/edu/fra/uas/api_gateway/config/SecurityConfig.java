package edu.fra.uas.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchanges -> exchanges
                // Login und Token-Austausch müssen ohne Token erreichbar sein
                .pathMatchers("/api/auth/**").permitAll()
                // Callback für OAuth2 Flow muss öffentlich sein, damit Google redirecten kann
                .pathMatchers("/callback").permitAll()
                // Health endpoints
                .pathMatchers("/actuator/**").permitAll()
                // Alle anderen Anfragen (z.B. an User-Service) erfordern ein valides JWT
                .anyExchange().authenticated()
            )
            // Aktiviert die JWT-Validierung direkt im Gateway
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        
        return http.build();
    }
}