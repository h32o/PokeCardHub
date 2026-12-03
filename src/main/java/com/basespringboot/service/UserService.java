package com.basespringboot.service;

import java.util.Optional;

import com.basespringboot.entity.User;

public interface UserService {

    /** Checks the credentials and returns a signed JWT for that user. */
    Optional<String> login(String username, String password);

    /** Creates a new user; empty if the username is already taken. */
    Optional<User> register(String username, String password);

    boolean hasUsers();
}
