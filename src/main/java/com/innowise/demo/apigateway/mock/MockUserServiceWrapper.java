package com.innowise.demo.apigateway.mock;


import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.gateway.client.dto.UserServiceResponse;
import com.innowise.demo.apigateway.gateway.client.service.UserServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Primary
@Component
public class MockUserServiceWrapper extends UserServiceClient {

    public MockUserServiceWrapper(WebClient webClient) {
        super(webClient);
    }

    @Override
    public Mono<UserServiceResponse> createUserProfile(RegisterRequest request, String userId) {
        log.info("MOCK: Creating user profile for {} with ID {} in user service", request.getUsername(), userId);

        return Mono.just(UserServiceResponse.builder()
                        .success(true)
                        .id(System.currentTimeMillis())
                        .message("User profile created successfully in user service")
                        .build())
                .doOnSuccess(response -> log.info("MOCK: User service profile creation successful for user: {}", request.getUsername()));
    }

    @Override
    public Mono<Void> rollbackUserProfile(Long userId) {
        log.info("MOCK: Rolling back user profile for ID {} in user service", userId);
        return Mono.empty()
                .doOnSuccess(v -> log.info("MOCK: User service rollback completed for user ID: {}", userId))
                .then();
    }
}