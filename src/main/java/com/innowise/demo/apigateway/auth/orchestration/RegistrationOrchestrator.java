package com.innowise.demo.apigateway.auth.orchestration;

import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.auth.dto.response.RegisterResponse;
import com.innowise.demo.apigateway.gateway.client.service.AuthServiceClient;
import com.innowise.demo.apigateway.gateway.client.service.UserServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationOrchestrator {

    private final AuthServiceClient authServiceClient;
    private final UserServiceClient userServiceClient;

    public Mono<RegisterResponse> registerUser(RegisterRequest request) {
        log.info("Starting registration orchestration for user: {}", request.getUsername());

        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            request.setRoles(Set.of("USER"));
        }

        return authServiceClient.register(request)
                .flatMap(authResponse -> {
                    if (authResponse.isSuccess()) {
                        log.info("Successfully registered in auth service for user: {}", request.getUsername());

                        return userServiceClient.createUserProfile(request, authResponse.getUserId())
                                .flatMap(userResponse -> {
                                    if (userResponse.isSuccess()) {
                                        log.info("Successfully created user profile for: {}", request.getUsername());
                                        return Mono.just(RegisterResponse.success(
                                                authResponse.getAccessToken(),
                                                "User registered successfully",
                                                authResponse.getUserId()
                                        ));
                                    } else {
                                        log.error("Failed to create user profile for: {}, rolling back auth service",
                                                request.getUsername());
                                        return rollbackAuthRegistration(request.getUsername())
                                                .then(Mono.just(RegisterResponse.error(
                                                        "User profile creation failed: " + userResponse.getMessage()
                                                )));
                                    }
                                })
                                .onErrorResume(error -> {
                                    log.error("Error during user service registration for: {}, initiating rollback",
                                            request.getUsername(), error);
                                    return rollbackAuthRegistration(request.getUsername())
                                            .then(Mono.just(RegisterResponse.error(
                                                    "User service unavailable: " + error.getMessage()
                                            )));
                                });
                    } else {
                        log.error("Auth service registration failed for: {}", request.getUsername());
                        return Mono.just(RegisterResponse.error(
                                "Auth service registration failed: " + authResponse.getMessage()
                        ));
                    }
                })
                .onErrorResume(error -> {
                    log.error("Unexpected error during registration orchestration for user: {}",
                            request.getUsername(), error);
                    return rollbackAuthRegistration(request.getUsername())
                            .then(Mono.just(RegisterResponse.error(
                                    "Registration failed due to unexpected error: " + error.getMessage()
                            )));
                });
    }

    private Mono<Boolean> rollbackAuthRegistration(String username) {
        log.warn("Executing rollback for auth registration: {}", username);
        return authServiceClient.rollbackRegistration(username)
                .thenReturn(true)
                .onErrorResume(error -> {
                    log.error("Rollback failed for user: {}", username, error);
                    return Mono.just(false);
                })
                .doOnSuccess(success -> {
                    if (success) {
                        log.info("Rollback completed for user: {}", username);
                    } else {
                        log.warn("Rollback may have failed for user: {}", username);
                    }
                });
    }
}
