package com.innowise.demo.apigateway.common.util;

public class Constants {

    public static final String HEADER_CORRELATION_ID = "X-Correlation-ID";
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_AUTHORIZATION = "Authorization";

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final long DEFAULT_TIMEOUT_MS = 10000L;
    public static final long ROLLBACK_TIMEOUT_MS = 5000L;

    public static final String CACHE_USERS = "users";
    public static final long CACHE_TTL_MINUTES = 30L;

    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int USERNAME_MAX_LENGTH = 50;
    public static final int PASSWORD_MIN_LENGTH = 6;

    private Constants() {
    }
}
