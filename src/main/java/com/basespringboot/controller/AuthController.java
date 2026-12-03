package com.basespringboot.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.basespringboot.dto.LoginResponse;
import com.basespringboot.dto.UserRequest;
import com.basespringboot.dto.UserResponse;
import com.basespringboot.service.JwtService;
import com.basespringboot.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody UserRequest request) {
        return userService.login(request.username(), request.password())
                .map(token -> ResponseEntity.ok(new LoginResponse(token, "Bearer", jwtService.getExpirationMs())))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    /**
     * Only reachable with a valid token: the JwtAuthFilter rejects
     * unauthenticated requests before this method is invoked. Creates a new
     * account that can then log in on its own.
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest request) {
        return userService.register(request.username(), request.password())
                .map(user -> ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }
}
