package edu.fra.uas.google_auth_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.Map;

public class JwtUtils {
    public static Map<String, Object> parseAndVerifyClaims(String token, RSAPublicKey publicKey) throws Exception {
        if (token == null) throw new IllegalArgumentException("token is null");
        String[] parts = token.split("\\.");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid JWT format");

        String headerAndPayload = parts[0] + "." + parts[1];

        byte[] signature = Base64.getUrlDecoder().decode(parts[2]);

        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(publicKey);
        sig.update(headerAndPayload.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        boolean verified = sig.verify(signature);
        if (!verified) throw new SecurityException("JWT signature verification failed");

        byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
        ObjectMapper om = new ObjectMapper();
        @SuppressWarnings("unchecked")
        Map<String, Object> claims = om.readValue(payloadBytes, Map.class);
        return claims;
    }
}
