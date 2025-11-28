package com.innowise.demo.apigateway.mock;

import com.innowise.demo.apigateway.auth.dto.request.LoginRequest;
import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.gateway.client.dto.AuthServiceResponse;
import com.innowise.demo.apigateway.gateway.client.service.AuthServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Primary
@Component
public class MockAuthServiceWrapper extends AuthServiceClient {

    public MockAuthServiceWrapper(WebClient webClient) {
        super(webClient);
    }

    @Override
    public Mono<AuthServiceResponse> register(RegisterRequest request) {
        log.info("MOCK: Registering user {} in auth service", request.getUsername());

        String mockToken = "mock-jwt-" + UUID.randomUUID().toString().substring(0, 8);

        return Mono.just(AuthServiceResponse.builder()
                        .success(true)
                        .userId(UUID.randomUUID().toString())
                        .accessToken(mockToken)
                        .refreshToken("mock-refresh-" + UUID.randomUUID().toString().substring(0, 8))
                        .message("User registered successfully in auth service")
                        .build())
                .doOnSuccess(response -> log.info("MOCK: Auth service registration successful for user: {}", request.getUsername()));
    }

    @Override
    public Mono<AuthServiceResponse> login(LoginRequest request) {
        log.info("MOCK: Logging in user {} in auth service", request.getUsername());

        if (!isValidCredentials(request.getUsername(), request.getPassword())) {
            return Mono.just(AuthServiceResponse.builder()
                    .success(false)
                    .message("Invalid username or password")
                    .build());
        }

        String mockToken = "mock-jwt-" + UUID.randomUUID().toString().substring(0, 8);

        return Mono.just(AuthServiceResponse.builder()
                        .success(true)
                        .userId("user-" + request.getUsername().hashCode())
                        .accessToken(mockToken)
                        .refreshToken("mock-refresh-" + UUID.randomUUID().toString().substring(0, 8))
                        .message("Login successful")
                        .build())
                .doOnSuccess(response -> log.info("MOCK: Auth service login successful for user: {}", request.getUsername()));
    }

    @Override
    public Mono<Void> rollbackRegistration(String username) {
        log.info("MOCK: Rolling back registration for user {} in auth service", username);
        return Mono.empty()
                .doOnSuccess(v -> log.info("MOCK: Auth service rollback completed for user: {}", username))
                .then();
    }

    private boolean isValidCredentials(String username, String password) {
        return username != null && !username.trim().isEmpty() &&
                password != null && password.length() >= 3;
    }
}