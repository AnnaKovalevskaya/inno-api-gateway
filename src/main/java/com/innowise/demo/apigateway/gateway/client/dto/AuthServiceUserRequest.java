package com.innowise.demo.apigateway.gateway.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthServiceUserRequest {
    private String login;
    private String password;
    private String email;
    private Set<String> roles;
}