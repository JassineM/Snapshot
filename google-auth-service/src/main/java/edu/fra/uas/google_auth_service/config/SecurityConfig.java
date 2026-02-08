package edu.fra.uas.google_auth_service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*
# 1. Get auth URL (always uses http://localhost:8082/login/oauth2/code/google)
curl http://localhost:8082/auth/login

# Response:
{
  "authorizationUrl": "https://accounts.google.com/o/oauth2/v2/auth?...&redirect_uri=http%3A%2F%2Flocalhost%3A8082%2Flogin%2Foauth2%2Fcode%2Fgoogle&...",
  "state": "...",
  "codeVerifier": "..."
}

# 2. Open authorizationUrl in browser → Google redirects to http://localhost:8082/login/oauth2/code/google?code=XXX&state=YYY

# 3. Copy the authorization code and state from the redirect, then exchange:
curl -X POST http://localhost:8082/auth/token \
  -H "Content-Type: application/json" \
  -d '{"code": "CODE_FROM_GOOGLE", "state": "STATE_FROM_LOGIN", "codeVerifier": "VERIFIER_FROM_LOGIN"}'

# Response:
{
  "accessToken": "JWT_TOKEN",
  "expiresIn": 3600,
  "tokenType": "Bearer"
}

# 4. Use JWT to call protected endpoints
curl -H "Authorization: Bearer JWT_TOKEN" http://localhost:8082/auth/user
*/

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(
                    "/",
                    "/callback",
                    "/index.html",
                    "/webjars/**",
                    "/auth/login",
                    "/auth/token",
                    "/auth/jwks",
                    "/auth/config",
                    "/auth/health",
                    "/auth/refresh",
                    "/auth/validate"
                ).permitAll()
                .requestMatchers(
                    "/auth/user",
                    "/auth/logout",
                    "/auth/revoke",
                    "/auth/me"
                ).authenticated()
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> basic.disable())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
