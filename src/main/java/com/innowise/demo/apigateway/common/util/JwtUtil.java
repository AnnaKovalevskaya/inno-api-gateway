package com.innowise.demo.apigateway.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Slf4j
@Component
public class JwtUtil {

    private static final Pattern MOCK_TOKEN_PATTERN = Pattern.compile("^mock-jwt-[a-f0-9-]+$");

    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            log.warn("Token is null or empty");
            return false;
        }

        if (token.startsWith("mock-jwt-")) {
            boolean isValid = MOCK_TOKEN_PATTERN.matcher(token).matches();
            if (!isValid) {
                log.warn("Invalid mock token format: {}", token);
            }
            return isValid;
        }

        log.debug("Validating real JWT token");
        return validateRealJwtToken(token);
    }

    public String extractUsername(String token) {
        if (token.startsWith("mock-jwt-")) {
            return "user-" + token.hashCode();
        }

        return extractUsernameFromRealJwt(token);
    }

    private boolean validateRealJwtToken(String token) {
        log.warn("Real JWT validation not implemented, rejecting token: {}", token);
        return false;
    }

    private String extractUsernameFromRealJwt(String token) {
        return "unknown";
    }
}