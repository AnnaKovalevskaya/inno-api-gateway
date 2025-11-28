package com.innowise.demo.apigateway.common.exception;

import org.springframework.http.HttpStatus;

public class ServiceUnavailableException extends ApiException {
    public ServiceUnavailableException(String serviceName) {
        super("Service unavailable: " + serviceName, HttpStatus.SERVICE_UNAVAILABLE);
    }

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super("Service unavailable: " + serviceName, HttpStatus.SERVICE_UNAVAILABLE, cause);
    }
}
