package com.basespringboot.auth;

import com.basespringboot.auth.dto.AuthResponse;
import com.basespringboot.auth.dto.LoginRequest;
import com.basespringboot.auth.dto.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerTests {

    @LocalServerPort
    private int port;

    private RestTestClient client;

    private record ApiError(int status, String error, String message, Map<String, String> fieldErrors) {
    }

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void register_returns201AndToken() {
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("ashketchum", "ash-register@pokecardhub.com", "Pikachu!123"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AuthResponse.class)
                .value(body -> {
                    assertThat(body.token()).isNotBlank();
                    assertThat(body.tokenType()).isEqualTo("Bearer");
                });
    }

    @Test
    void register_duplicateEmail_returns409() {
        RegisterRequest request =
                new RegisterRequest("misty", "misty-duplicate@pokecardhub.com", "Starmie!123");

        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).body(request)
                .exchange().expectStatus().isCreated();

        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).body(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody(ApiError.class)
                .value(body -> assertThat(body.status()).isEqualTo(409));
    }

    @Test
    void login_wrongPassword_returns401() {
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("brook", "brook-wrong@pokecardhub.com", "Pikachu!123"))
                .exchange().expectStatus().isCreated();

        client.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest("brook-wrong@pokecardhub.com", "WrongPass999"))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(ApiError.class)
                .value(body -> assertThat(body.status()).isEqualTo(401));
    }

    @Test
    void login_validCredentials_returns200AndToken() {
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("dawn", "dawn-login@pokecardhub.com", "Piplup!1234"))
                .exchange().expectStatus().isCreated();

        client.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest("dawn-login@pokecardhub.com", "Piplup!1234"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(AuthResponse.class)
                .value(body -> assertThat(body.token()).isNotBlank());
    }

    @Test
    void me_withoutToken_returns401() {
        client.get().uri("/api/auth/me").exchange().expectStatus().isUnauthorized();
    }

}