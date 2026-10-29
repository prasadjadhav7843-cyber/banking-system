package com.banking.authenticationservice.dto;

public record AuthResponse(
        String accessToken,
        String tokenType
) {
}