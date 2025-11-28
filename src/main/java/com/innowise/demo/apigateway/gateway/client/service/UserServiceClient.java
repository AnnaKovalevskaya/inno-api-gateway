package com.innowise.demo.apigateway.gateway.client.service;

import com.innowise.demo.apigateway.auth.dto.request.RegisterRequest;
import com.innowise.demo.apigateway.gateway.client.dto.UserServiceResponse;
import com.innowise.demo.apigateway.gateway.client.dto.UserServiceUserRequest;
import com.innowise.demo.apigateway.common.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final WebClient webClient;

    @Value("${services.user-service.url:http://user-service:8081}")
    private String userServiceUrl;

    public Mono<UserServiceResponse> createUserProfile(RegisterRequest request, String userId) {
        log.debug("Calling user service for profile creation: {}", request.getUsername());

        UserServiceUserRequest userRequest = UserServiceUserRequest.builder()
                .name(request.getFirstName())
                .surname(request.getLastName())
                .email(request.getEmail())
                .birthDate(parseBirthDate(request.getBirthDate()))
                .build();

        return webClient.post()
                .uri(userServiceUrl + "/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", userId)
                .bodyValue(userRequest)
                .retrieve()
                .onStatus(status -> status.isError(), response -> {
                    log.error("User service returned error status: {}", response.statusCode());
                    return response.bodyToMono(String.class)
                            .flatMap(errorBody -> {
                                log.error("User service error details: {}", errorBody);
                                return Mono.error(new ServiceUnavailableException("user-service"));
                            });
                })
                .bodyToMono(UserServiceResponse.class)
                .timeout(Duration.ofSeconds(10))
                .doOnSuccess(response -> log.debug("User service profile creation response received"))
                .doOnError(error -> log.error("User service profile creation call failed for user: {}",
                        request.getUsername(), error));
    }

    public Mono<Void> rollbackUserProfile(Long userId) {
        log.debug("Calling user service for rollback: {}", userId);

        return webClient.delete()
                .uri(userServiceUrl + "/api/users/{id}", userId)
                .retrieve()
                .onStatus(status -> status.isError(), response -> {
                    log.warn("User service rollback returned error status: {}", response.statusCode());
                    return Mono.empty();
                })
                .bodyToMono(Void.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(v -> log.info("User service rollback completed for user ID: {}", userId))
                .doOnError(error -> log.error("User service rollback call failed for user ID: {}",
                        userId, error))
                .onErrorResume(error -> Mono.empty());
    }

    private LocalDate parseBirthDate(String birthDate) {
        if (birthDate == null || birthDate.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(birthDate);
        } catch (Exception e) {
            log.warn("Invalid birth date format: {}", birthDate);
            return null;
        }
    }
}
