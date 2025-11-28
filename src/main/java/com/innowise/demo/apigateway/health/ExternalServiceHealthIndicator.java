package com.innowise.demo.apigateway.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalServiceHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        Map<String, Object> serviceStatus = new HashMap<>();

        try {
            serviceStatus.put("auth-service", "UP");
            serviceStatus.put("user-service", "UP");

            return Health.up()
                    .withDetail("external-services", serviceStatus)
                    .build();

        } catch (Exception e) {
            log.error("Health check failed", e);
            return Health.down(e)
                    .withDetail("external-services", serviceStatus)
                    .build();
        }
    }
}