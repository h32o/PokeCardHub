package com.basespringboot.auth;

import com.basespringboot.auth.dto.AuthResponse;
import com.basespringboot.auth.dto.LoginRequest;
import com.basespringboot.auth.dto.RegisterRequest;
import com.basespringboot.repository.CardRepository;
import com.basespringboot.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityPolicyTests {

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @Autowired
    private CommandLineRunner seedRunner;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CardRepository cardRepository;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    private String login(String email, String password) {
        return client.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest(email, password))
                .exchange()
                .expectStatus().isOk()
                .expectBody(AuthResponse.class)
                .returnResult().getResponseBody().token();
    }

    @Test
    void getCards_isPublic_andReturnsSeededCards() {
        client.get().uri("/api/cards")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(6);
    }

    @Test
    void postCards_withoutToken_returns401() {
        client.post().uri("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"id": "swsh1-99", "setId": "swsh1", "localId": "99",
                         "category": "POKEMON", "hp": 60, "stage": "Basic",
                         "filePath": "/cards/swsh1/99.png"}
                        """)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void postCards_withAdminToken_isAllowed() {
        String token = login("admin@pokehub.dev", "admin123");
        client.post().uri("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"id": "swsh1-99", "setId": "swsh1", "localId": "99",
                         "category": "POKEMON", "hp": 60, "stage": "Basic",
                         "filePath": "/cards/swsh1/99.png"}
                        """)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void postCards_withNonAdminToken_returns403() {
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("misty-rbac", "misty-rbac@pokehub.dev", "Starmie!123"))
                .exchange()
                .expectStatus().isCreated();
        String token = login("misty-rbac@pokehub.dev", "Starmie!123");

        client.post().uri("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .body("""
                        {"id": "swsh1-98", "setId": "swsh1", "localId": "98",
                         "category": "POKEMON", "hp": 60, "stage": "Basic",
                         "filePath": "/cards/swsh1/98.png"}
                        """)
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void me_withToken_returns200() {
        String token = login("admin@pokehub.dev", "admin123");
        client.get().uri("/api/auth/me")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void seeder_isIdempotent() throws Exception {
        long users = userRepository.count();
        long cards = cardRepository.count();
        seedRunner.run();
        seedRunner.run();
        assertThat(userRepository.count()).isEqualTo(users);
        assertThat(cardRepository.count()).isEqualTo(cards);
    }
}
