package com.innowise.demo.apigateway.auth.controller;

import com.innowise.demo.apigateway.auth.dto.request.LoginRequest;
import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.auth.dto.response.LoginResponse;
import com.innowise.demo.apigateway.auth.dto.response.RegisterResponse;
import com.innowise.demo.apigateway.auth.orchestration.RegistrationOrchestrator;
import com.innowise.demo.apigateway.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegistrationOrchestrator registrationOrchestrator;

    @GetMapping("/register")
    public Mono<Map<String, String>> getRegisterInfo() {
        log.info("GET /api/auth/register called - returning info");
        return Mono.just(Map.of(
                "message", "Please use POST method to register new user",
                "endpoint", "POST /api/auth/register",
                "required_fields", "username, email, password, firstName, lastName",
                "example_request", "{\"username\": \"newuser\", \"email\": \"user@example.com\", \"password\": \"password123\", \"firstName\": \"John\", \"lastName\": \"Doe\"}"
        ));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Received registration request for user: {}", request.getUsername());
        return registrationOrchestrator.registerUser(request)
                .doOnSuccess(response -> {
                    if (response.isSuccess()) {
                        log.info("Registration successful for user: {}", request.getUsername());
                    } else {
                        log.warn("Registration failed for user: {} - {}",
                                request.getUsername(), response.getMessage());
                    }
                });
    }

    @GetMapping("/login")
    public Mono<Map<String, String>> getLoginInfo() {
        log.info("GET /api/auth/login called - returning info");
        return Mono.just(Map.of(
                "message", "Please use POST method to authenticate",
                "endpoint", "POST /api/auth/login",
                "example_request", "{\"username\": \"test\", \"password\": \"password\"}",
                "status", "API Gateway is working"
        ));
    }

    @PostMapping("/login")
    public Mono<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Received login request for user: {}", request.getUsername());
        return authService.login(request)
                .doOnSuccess(response -> {
                    if (response.isSuccess()) {
                        log.info("Login successful for user: {}", request.getUsername());
                    } else {
                        log.warn("Login failed for user: {} - {}",
                                request.getUsername(), response.getMessage());
                    }
                });
    }
}