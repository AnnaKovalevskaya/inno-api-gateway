package com.innowise.demo.apigateway.auth.service;

import com.innowise.demo.apigateway.auth.dto.request.LoginRequest;
import com.innowise.demo.apigateway.auth.dto.response.LoginResponse;

import com.innowise.demo.apigateway.gateway.client.service.AuthServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthServiceClient authServiceClient;

    public Mono<LoginResponse> login(LoginRequest request) {
        log.debug("Processing login for user: {}", request.getUsername());
        return authServiceClient.login(request)
                .map(authResponse -> LoginResponse.success(
                        authResponse.getAccessToken(),
                        authResponse.getRefreshToken(),
                        3600L
                ))
                .onErrorResume(error -> {
                    log.error("Login service error for user: {}", request.getUsername(), error);
                    return Mono.just(LoginResponse.error("Login failed: " + error.getMessage()));
                });
    }
}
