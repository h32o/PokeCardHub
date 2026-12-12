package com.basespringboot.exception;

/** Thrown when login credentials are wrong : mapped to HTTP 401. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}