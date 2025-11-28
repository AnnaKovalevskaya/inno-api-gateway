package com.innowise.demo.apigateway.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;
    private String message;
    private boolean success;

    public static LoginResponse success(String accessToken, String refreshToken, Long expiresIn) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .message("Login successful")
                .success(true)
                .build();
    }

    public static LoginResponse error(String message) {
        return LoginResponse.builder()
                .message(message)
                .success(false)
                .build();
    }
}
