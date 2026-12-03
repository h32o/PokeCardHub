package com.basespringboot.dto;

/**
 * @param token      signed JWT to send as "Authorization: Bearer <token>"
 * @param tokenType  always "Bearer"
 * @param expiresInMs token lifetime in milliseconds
 */
public record LoginResponse(String token, String tokenType, long expiresInMs) {
}
