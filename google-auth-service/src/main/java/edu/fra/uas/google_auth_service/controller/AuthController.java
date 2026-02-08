package edu.fra.uas.google_auth_service.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import edu.fra.uas.google_auth_service.dto.PKCEData;
import edu.fra.uas.google_auth_service.dto.TokenRequest;
import edu.fra.uas.google_auth_service.dto.RefreshRequest;
import edu.fra.uas.google_auth_service.dto.ValidateRequest;

//import java.security.Key;
import edu.fra.uas.google_auth_service.config.JwtUtils;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    @Autowired
    private RSAPrivateKey rsaPrivateKey;

    @Autowired
    private RSAPublicKey rsaPublicKey;

    @Autowired
    private String jwtKeyId;

    @Value("${auth.jwt.expiration:3600}")
    private long jwtExpiration;

    @Value("${auth.redirect-uri:http://localhost:8081/callback}") // Renamed for clarity
    private String defaultRedirectUri;

    private static final String GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String GOOGLE_USER_INFO_URL = "https://openidconnect.googleapis.com/v1/userinfo";
    /*
    // Example usage:
    Map<String, Object> userInfo = restTemplate.getForObject(
    GOOGLE_USER_INFO_URL + "?access_token=" + accessToken,
    Map.class
    ); 
    */


    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, String> stateMap = new HashMap<>();
    private final Map<String, PKCEData> pkceMap = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Step 1: Generate authorization URL with PKCE
     * curl http://localhost:8082/auth/login
     */
    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam(name = "redirect_uri", required = false) String redirectUriParam) {
        String state = generateState();
        PKCEData pkceData = generatePKCE();

        stateMap.put(state, state);
        pkceMap.put(state, pkceData);

        // Use the redirect_uri from the request parameter, or fall back to the configured default.
        // This allows the client (webX) to specify where Google should redirect to.
        String redirectUriForGoogle = (redirectUriParam != null && !redirectUriParam.isBlank()) ? redirectUriParam : defaultRedirectUri;

        String scope = "openid email profile";
        String authUrl = String.format(
            "%s?client_id=%s&redirect_uri=%s&response_type=code&scope=%s&state=%s&code_challenge=%s&code_challenge_method=S256",
            GOOGLE_AUTH_URL,
            clientId,
            redirectUriForGoogle, // FIXED
            scope,
            state,
            pkceData.codeChallenge
        );

        return ResponseEntity.ok(Map.of(
            "authorizationUrl", authUrl,
            "state", state,
            "codeVerifier", pkceData.codeVerifier
        ));
    }

    /**
     * Step 2: Exchange authorization code for JWT token
     * curl -X POST http://localhost:8082/auth/token -H "Content-Type: application/json" 
     *      -d '{"code": "CODE", "state": "STATE", "codeVerifier": "VERIFIER"}'
     */
    @PostMapping("/token")
    public ResponseEntity<?> token(@RequestBody TokenRequest tokenRequest) {
        // Validate state
        if (!stateMap.containsKey(tokenRequest.getState())) {
            throw new IllegalArgumentException("Invalid state parameter. Your session may have expired or the state is incorrect.");
        }

        // Get PKCE data
        PKCEData pkceData = pkceMap.get(tokenRequest.getState());
        if (pkceData == null) {
            throw new IllegalStateException("PKCE data not found for the given state. Please try the login process again.");
        }
        // Clean up state and PKCE data to prevent reuse
        pkceMap.remove(tokenRequest.getState());
        stateMap.remove(tokenRequest.getState());

        // Determine the redirect URI to use for the token exchange.
        // It MUST match the URI used in the initial authorization request.
        String redirectUriForTokenExchange = (tokenRequest.getRedirectUri() != null && !tokenRequest.getRedirectUri().isBlank())
                                              ? tokenRequest.getRedirectUri()
                                              : defaultRedirectUri;

        // Exchange code for Google tokens using the correct redirect URI
        Map<String, String> googleTokenResponse = exchangeCodeForToken(
            tokenRequest.getCode(),
            tokenRequest.getCodeVerifier(),
            redirectUriForTokenExchange // FIXED
        );

        String idToken = googleTokenResponse.get("id_token");
        if (idToken == null || idToken.isBlank()) {
            throw new RuntimeException("Token exchange failed: Google did not return an ID token.");
        }
        Map<String, Object> userInfo = extractUserInfoFromToken(idToken);

        // Generate our internal JWT
        String jwtToken = generateJWT(userInfo);

        return ResponseEntity.ok(Map.of(
            "accessToken", jwtToken,
            "expiresIn", jwtExpiration,
            "tokenType", "Bearer"
        ));
    }

    /**
     * Step 3: Get authenticated user info
     * curl -H "Authorization: Bearer JWT_TOKEN" http://localhost:8082/auth/user
     */
    @GetMapping("/user")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> user(Authentication authentication) {
        // The JWT filter chain ensures that the Authentication object is present and valid
        // for all authenticated endpoints. A null check here is redundant.
        Map<String, Object> userInfo = (Map<String, Object>) authentication.getPrincipal();
        return ResponseEntity.ok(userInfo);
    }

    /**
     * Logout endpoint
     * curl -X POST http://localhost:8082/auth/logout -H "Authorization: Bearer JWT_TOKEN"
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    /**
     * Endpoint 1: Refresh expired JWT token with a new one
     * curl -X POST http://localhost:8082/auth/refresh -H "Content-Type: application/json" 
     *      -d '{"refreshToken": "REFRESH_TOKEN"}'
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest refreshRequest) throws Exception {
        // Exceptions during parsing will be caught by the GlobalExceptionHandler
        // and result in a 400 Bad Request with a proper ApiError body.
        java.util.Map<String, Object> claims = JwtUtils.parseAndVerifyClaims(refreshRequest.refreshToken, rsaPublicKey);

        Map<String, Object> claimsMap = new HashMap<>(claims);

        String newJwtToken = generateJWT(claimsMap);
        return ResponseEntity.ok(Map.of(
            "accessToken", newJwtToken,
            "expiresIn", jwtExpiration,
            "tokenType", "Bearer"
        ));
    }

    /**
     * Endpoint 2: Validate JWT token and return its claims and validity status
     * curl -X POST http://localhost:8082/auth/validate -H "Content-Type: application/json" 
     *      -d '{"token": "JWT_TOKEN"}'
     */
    @PostMapping("/validate")
    public ResponseEntity<?> validate(@RequestBody ValidateRequest validateRequest) {
        try {
            java.util.Map<String, Object> claims = JwtUtils.parseAndVerifyClaims(validateRequest.token, rsaPublicKey);

            return ResponseEntity.ok(Map.of(
                "valid", true,
                "claims", new HashMap<>(claims)
            ));
        } catch (Exception e) {
            // For a validation endpoint, it's better to return a 200 OK with valid: false
            // than to throw a 4xx/5xx error.
            return ResponseEntity.ok(Map.of(
                "valid", false,
                "error", "Token validation failed: " + e.getMessage()
            ));
        }
    }

    private io.jsonwebtoken.Claims parseClaimsSafely(String token) throws Exception {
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
            // Fall back to legacy API via reflection to avoid compile-time linkage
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
                throw modernEx;
            }
        }
    }

    /**
     * Endpoint 3: Revoke/logout token (clear security context and log the revocation)
     * curl -X POST http://localhost:8082/auth/revoke -H "Authorization: Bearer JWT_TOKEN"
     */
    @PostMapping("/revoke")
    public ResponseEntity<?> revoke(Authentication authentication) {
        // The JWT filter chain handles authentication checks.
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of(
            "message", "Token revoked successfully",
            "revokedAt", Instant.now().toString()
        ));
    }

    /**
     * Endpoint 6: Public OAuth2 configuration for client setup
     * curl http://localhost:8082/auth/config
     */
    @GetMapping("/config")
    public ResponseEntity<?> config() {
        return ResponseEntity.ok(Map.of(
            "clientId", clientId,
            "redirectUri", defaultRedirectUri,
            "authorizationUrl", GOOGLE_AUTH_URL,
            "tokenUrl", GOOGLE_TOKEN_URL,
            "userInfoUrl", GOOGLE_USER_INFO_URL,
            "scopes", List.of("openid", "email", "profile"),
            "tokenExpiration", jwtExpiration
        ));
    }

    /**
     * Endpoint 7: Service health check endpoint
     * curl http://localhost:8082/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "google-auth-service",
            "timestamp", Instant.now().toString(),
            "version", "1.0.0"
        ));
    }

    /**
     * Endpoint 8: Get current authenticated user info (alternative to /user endpoint)
     * curl -H "Authorization: Bearer JWT_TOKEN" http://localhost:8082/auth/me
     */
    @GetMapping("/me")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> me(Authentication authentication) {
        // The JWT filter chain handles authentication checks.
        Map<String, Object> userInfo = (Map<String, Object>) authentication.getPrincipal();
        return ResponseEntity.ok(Map.of(
            "user", userInfo,
            "authenticatedAt", Instant.now().toString()
        ));
    }

    // ============ Helper Methods ============

    private String generateState() {
        return UUID.randomUUID().toString();
    }

    private PKCEData generatePKCE() {
        try {
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            String codeVerifier = Base64.encodeBase64URLSafeString(bytes).replaceAll("=+$", "");
            
            // SHA256 hash of code verifier
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(codeVerifier.getBytes());
            String codeChallenge = Base64.encodeBase64URLSafeString(digest).replaceAll("=+$", "");
            
            return new PKCEData(codeVerifier, codeChallenge);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PKCE: " + e.getMessage(), e);
        }
    }

    private Map<String, String> exchangeCodeForToken(String code, String codeVerifier, String redirectUri) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("client_id", clientId);
            body.put("client_secret", clientSecret);
            body.put("code", code);
            body.put("grant_type", "authorization_code");
            body.put("redirect_uri", redirectUri);
            body.put("code_verifier", codeVerifier);

            Map response = restTemplate.postForObject(GOOGLE_TOKEN_URL, body, Map.class);
            return response != null ? (Map<String, String>) response : Map.of();
        } catch (Exception e) {
            throw new RuntimeException("Failed to exchange code for token: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> extractUserInfoFromToken(String idToken) {
        try {
            // Decode JWT (Google's id_token is a JWT)
            String[] parts = idToken.split("\\.");
            if (parts.length < 2) { // We only need the payload part
                throw new IllegalArgumentException("Invalid ID token format");
            }
            
            // Decode payload (second part)
            String payloadJson = new String(Base64.decodeBase64(parts[1]));

            // Use ObjectMapper to parse the JSON payload into a Map
            Map<String, Object> googleClaims = objectMapper.readValue(payloadJson, new TypeReference<>() {});

            // Create a new map with only the claims we want in our internal JWT
            Map<String, Object> internalClaims = new HashMap<>();
            internalClaims.put("sub", googleClaims.get("sub"));
            internalClaims.put("email", googleClaims.get("email"));
            internalClaims.put("name", googleClaims.get("name"));
            // You could add more claims here if needed, e.g., "picture", "given_name"

            return internalClaims;
        } catch (Exception e) {
            // Wrap parsing exceptions in a RuntimeException to be caught by the GlobalExceptionHandler
            throw new RuntimeException("Failed to decode or parse user info from Google's ID token: " + e.getMessage(), e);
        }
    }

    private String generateJWT(Map<String, Object> userInfo) {
        return Jwts.builder()
            .setClaims(userInfo)
            .setIssuedAt(Date.from(Instant.now()))
            .setExpiration(Date.from(Instant.now().plusSeconds(jwtExpiration)))
            .setHeaderParam("kid", jwtKeyId)
            .signWith(rsaPrivateKey)
            .compact();
    }

    @GetMapping("/jwks")
    public ResponseEntity<?> jwks() {
        // Build a minimal JWK set with RSA public key
        try {
            java.math.BigInteger modulus = rsaPublicKey.getModulus();
            java.math.BigInteger exponent = rsaPublicKey.getPublicExponent();

            String n = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(unsigned(modulus));
            String e = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(unsigned(exponent));

            Map<String, Object> jwk = new HashMap<>();
            jwk.put("kty", "RSA");
            jwk.put("use", "sig");
            jwk.put("alg", "RS256");
            jwk.put("kid", jwtKeyId);
            jwk.put("n", n);
            jwk.put("e", e);

            return ResponseEntity.ok(Map.of("keys", List.of(jwk)));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

    private byte[] unsigned(java.math.BigInteger value) {
        byte[] bytes = value.toByteArray();
        if (bytes.length > 0 && bytes[0] == 0) {
            byte[] tmp = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, tmp, 0, tmp.length);
            return tmp;
        }
        return bytes;
    }
}
