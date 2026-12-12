package com.basespringboot.config;

import com.basespringboot.auth.JwtAuthFilter;
import com.basespringboot.auth.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtService jwtService) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Let the container's /error dispatch through so 401/403 statuses reach the client
                        .requestMatchers("/error").permitAll()
                        // Anonymous read access to the catalog
                        .requestMatchers(HttpMethod.GET, "/api/cards/**", "/api/sets/**", "/api/series/**")
                        .permitAll()
                        // Writes on the catalog require the ADMIN role
                        .requestMatchers(HttpMethod.POST, "/api/cards/**", "/api/sets/**", "/api/series/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/cards/**", "/api/sets/**", "/api/series/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/cards/**", "/api/sets/**", "/api/series/**")
                        .hasRole("ADMIN")
                        // Login and register are public
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        // 401 when there is no (valid) token
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        // 403 when a valid token lacks the required role
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpStatus.FORBIDDEN.value())))
                .addFilterBefore(new JwtAuthFilter(jwtService),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}