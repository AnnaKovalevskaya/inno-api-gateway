package com.innowise.demo.apigateway.gateway.filter;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class LoggingFilter extends AbstractGatewayFilterFactory<LoggingFilter.Config> {

    public LoggingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String requestId = UUID.randomUUID().toString();
            String path = exchange.getRequest().getURI().getPath();
            String method = exchange.getRequest().getMethod().name();

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(builder -> builder.header("X-Correlation-ID", requestId))
                    .build();

            long startTime = System.currentTimeMillis();

            log.info("INCOMING REQUEST - ID: {}, Method: {}, Path: {}", requestId, method, path);

            return chain.filter(mutatedExchange)
                    .doOnSuccess(result -> {
                        long duration = System.currentTimeMillis() - startTime;
                        log.info("REQUEST COMPLETE - ID: {}, Method: {}, Path: {}, Duration: {}ms",
                                requestId, method, path, duration);
                    })
                    .doOnError(throwable -> {
                        long duration = System.currentTimeMillis() - startTime;
                        log.error("REQUEST ERROR - ID: {}, Method: {}, Path: {}, Duration: {}ms, Error: {}",
                                requestId, method, path, duration, throwable.getMessage());
                    });
        };
    }

    @Data
    public static class Config {
        private boolean logHeaders = false;
        private boolean logResponse = true;
    }
}