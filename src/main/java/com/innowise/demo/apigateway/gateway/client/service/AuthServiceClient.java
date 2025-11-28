package com.innowise.demo.apigateway.gateway.client.service;

import com.innowise.demo.apigateway.auth.dto.request.LoginRequest;
import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.gateway.client.dto.AuthServiceResponse;
import com.innowise.demo.apigateway.gateway.client.dto.AuthServiceUserRequest;
import com.innowise.demo.apigateway.common.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthServiceClient {

    private final WebClient webClient;

    @Value("${services.auth-service.url:http://auth-service:8080}")
    private String authServiceUrl;

    public Mono<AuthServiceResponse> register(RegisterRequest request) {
        log.debug("Calling auth service for user registration: {}", request.getUsername());

        AuthServiceUserRequest authRequest = AuthServiceUserRequest.builder()
                .login(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .roles(request.getRoles())
                .build();

        return webClient.post()
                .uri(authServiceUrl + "/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(authRequest)
                .retrieve()
                .onStatus(status -> status.isError(), response -> {
                    log.error("Auth service returned error status: {}", response.statusCode());
                    return response.bodyToMono(String.class)
                            .flatMap(errorBody -> {
                                log.error("Auth service error details: {}", errorBody);
                                return Mono.error(new ServiceUnavailableException("auth-service"));
                            });
                })
                .bodyToMono(AuthServiceResponse.class)
                .timeout(Duration.ofSeconds(10))
                .doOnSuccess(response -> log.debug("Auth service registration response received"))
                .doOnError(error -> log.error("Auth service registration call failed for user: {}",
                        request.getUsername(), error));
    }

    public Mono<AuthServiceResponse> login(LoginRequest request) {
        log.debug("Calling auth service for user login: {}", request.getUsername());

        return webClient.post()
                .uri(authServiceUrl + "/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.isError(), response -> {
                    log.warn("Auth service login returned error status: {}", response.statusCode());
                    return response.bodyToMono(String.class)
                            .flatMap(errorBody -> Mono.error(new RuntimeException("Login failed: " + errorBody)));
                })
                .bodyToMono(AuthServiceResponse.class)
                .timeout(Duration.ofSeconds(10))
                .doOnSuccess(response -> log.debug("Auth service login response received"))
                .doOnError(error -> log.error("Auth service login call failed for user: {}",
                        request.getUsername(), error));
    }

    public Mono<Void> rollbackRegistration(String username) {
        log.debug("Calling auth service for rollback: {}", username);

        return webClient.delete()
                .uri(authServiceUrl + "/auth/users/{username}", username)
                .retrieve()
                .onStatus(status -> status.isError(), response -> {
                    log.warn("Auth service rollback returned error status: {}", response.statusCode());
                    return Mono.empty();
                })
                .bodyToMono(Void.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(v -> log.info("Auth service rollback completed for user: {}", username))
                .doOnError(error -> log.error("Auth service rollback call failed for user: {}",
                        username, error))
                .onErrorResume(error -> Mono.empty());
    }


}