package com.basespringboot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.basespringboot.service.UserService;

/**
 * With ddl-auto: create-drop the users table starts empty, and registering
 * requires already holding a token. A default account is therefore created
 * when the table is empty so that someone can log in and get the first token.
 * Its credentials can be overridden with the admin.username / admin.password
 * properties (ADMIN_USERNAME / ADMIN_PASSWORD environment variables).
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner defaultUserRunner(UserService userService,
            @Value("${admin.username:admin}") String username,
            @Value("${admin.password:admin123}") String password) {
        return args -> {
            if (!userService.hasUsers()) {
                userService.register(username, password);
                System.out.println("No user found: created default account '" + username + "'");
            }
        };
    }
}
