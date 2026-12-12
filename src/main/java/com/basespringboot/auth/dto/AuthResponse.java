package com.basespringboot.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}