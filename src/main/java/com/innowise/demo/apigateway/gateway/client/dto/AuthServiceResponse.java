package com.innowise.demo.apigateway.gateway.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthServiceResponse {
    private String accessToken;
    private String refreshToken;
    private String userId;
    private String message;
    private boolean success;
}
