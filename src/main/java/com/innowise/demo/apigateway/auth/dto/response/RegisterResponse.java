package com.innowise.demo.apigateway.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    private String token;
    private String message;
    private boolean success;
    private String userId;

    public static RegisterResponse success(String token, String message, String userId) {
        return RegisterResponse.builder()
                .token(token)
                .message(message)
                .success(true)
                .userId(userId)
                .build();
    }

    public static RegisterResponse error(String message) {
        return RegisterResponse.builder()
                .message(message)
                .success(false)
                .build();
    }
}
