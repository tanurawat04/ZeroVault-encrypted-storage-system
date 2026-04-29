package com.zerovault.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {

    private static final long TOKEN_VALIDITY_SECONDS = 24 * 60 * 60;

    private final String secret;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${zerovault.jwt-secret}") String secret, ObjectMapper objectMapper) {
        this.secret = secret;
        this.objectMapper = objectMapper;
    }

    public String generateToken(String email) {
        try {
            String header = base64Url(objectMapper.writeValueAsBytes(Map.of(
                "alg", "HS256",
                "typ", "JWT"
            )));

            String payload = base64Url(objectMapper.writeValueAsBytes(Map.of(
                "sub", email,
                "exp", Instant.now().plusSeconds(TOKEN_VALIDITY_SECONDS).getEpochSecond()
            )));

            String unsignedToken = header + "." + payload;
            return unsignedToken + "." + sign(unsignedToken);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not generate token", ex);
        }
    }

    public boolean isValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }

            String expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!constantTimeEquals(expectedSignature, parts[2])) {
                return false;
            }

            Map<String, Object> payload = readPayload(parts[1]);
            Number exp = (Number) payload.get("exp");
            return exp != null && Instant.now().getEpochSecond() < exp.longValue();
        } catch (Exception ex) {
            return false;
        }
    }

    public String getEmail(String token) {
        try {
            Map<String, Object> payload = readPayload(token.split("\\.")[1]);
            return (String) payload.get("sub");
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid token");
        }
    }

    private Map<String, Object> readPayload(String payloadPart) throws Exception {
        byte[] json = Base64.getUrlDecoder().decode(payloadPart);
        return objectMapper.readValue(json, new TypeReference<>() {
        });
    }

    private String sign(String unsignedToken) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return base64Url(mac.doFinal(unsignedToken.getBytes(StandardCharsets.UTF_8)));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(String first, String second) {
        if (first.length() != second.length()) {
            return false;
        }

        int result = 0;
        for (int i = 0; i < first.length(); i++) {
            result |= first.charAt(i) ^ second.charAt(i);
        }
        return result == 0;
    }
}
