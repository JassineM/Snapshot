package edu.fra.uas.google_auth_service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private RSAPublicKey rsaPublicKey; // public key for JWT verification

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        
        // Extract Bearer token from Authorization header
        String bearerToken = extractBearerToken(request);

        // If token is present, validate and set authentication in SecurityContext
        if (bearerToken != null) {
            try {
                java.util.Map<String, Object> claims = JwtUtils.parseAndVerifyClaims(bearerToken, rsaPublicKey); // Verify JWT and extract claims

                // Use the full claims map as the principal so controllers can access user info
                Object principal = claims;
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, new ArrayList<>());
                
                // Set authentication in SecurityContext, signifying successful authentication
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // Invalid token or parsing error, continue without authentication
                e.printStackTrace();
            }
        }
        // Continue the filter chain
        filterChain.doFilter(request, response);
    }

    // CHECK IF FOLLOWING METHOD IS NEEDED ANYMORE

    private io.jsonwebtoken.Claims parseClaimsSafely(String token) throws Exception {
        // Try modern JJWT API via reflection to avoid compile-time dependency issues.
        try {
            Class<?> jwtsClass = io.jsonwebtoken.Jwts.class;
            java.lang.reflect.Method parserBuilderMethod = jwtsClass.getMethod("parserBuilder");
            Object builder = parserBuilderMethod.invoke(null);

            java.lang.reflect.Method setSigningKey = builder.getClass().getMethod("setSigningKey", Object.class);
            setSigningKey.invoke(builder, rsaPublicKey);

            java.lang.reflect.Method build = builder.getClass().getMethod("build");
            Object parser = build.invoke(builder);

            java.lang.reflect.Method parseClaimsJws = parser.getClass().getMethod("parseClaimsJws", String.class);
            Object jws = parseClaimsJws.invoke(parser, token);

            java.lang.reflect.Method getBody = jws.getClass().getMethod("getBody");
            return (io.jsonwebtoken.Claims) getBody.invoke(jws);
        } catch (Exception modernEx) {
            // If modern approach fails, attempt legacy API via reflection
            try {
                Class<?> jwtsClass = io.jsonwebtoken.Jwts.class;
                java.lang.reflect.Method parserMethod = jwtsClass.getMethod("parser");
                Object parserInstance = parserMethod.invoke(null);

                java.lang.reflect.Method setSigningKeyLegacy = parserInstance.getClass().getMethod("setSigningKey", Object.class);
                Object parserWithKey = setSigningKeyLegacy.invoke(parserInstance, rsaPublicKey);

                java.lang.reflect.Method parseClaimsJwsLegacy = parserWithKey.getClass().getMethod("parseClaimsJws", String.class);
                Object jwsLegacy = parseClaimsJwsLegacy.invoke(parserWithKey, token);

                java.lang.reflect.Method getBodyLegacy = jwsLegacy.getClass().getMethod("getBody");
                return (io.jsonwebtoken.Claims) getBodyLegacy.invoke(jwsLegacy);
            } catch (Exception legacyEx) {
                // If both approaches fail, rethrow the original modern exception for clarity
                throw modernEx;
            }
        }
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
