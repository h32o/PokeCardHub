package com.basespringboot.controller;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.basespringboot.auth.dto.AuthResponse;
import com.basespringboot.auth.dto.RegisterRequest;
import com.basespringboot.entity.Card;
import com.basespringboot.entity.CardSet;
import com.basespringboot.entity.Series;
import com.basespringboot.repository.CardRepository;
import com.basespringboot.repository.CardSetRepository;
import com.basespringboot.repository.SeriesRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CardSearchTests {

    @LocalServerPort
    private int port;

    @Autowired
    private SeriesRepository seriesRepository;

    @Autowired
    private CardSetRepository cardSetRepository;

    @Autowired
    private CardRepository cardRepository;

    private RestTestClient client;
    private String token;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private record CardDto(String id, String setId, String localId, String category,
                           String rarity, Integer hp, String stage, String filePath) {
    }

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        cardRepository.deleteAll();
        cardSetRepository.deleteAll();
        seriesRepository.deleteAll();

        Series swsh = new Series();
        swsh.setId("swsh");
        seriesRepository.save(swsh);

        CardSet swsh1 = new CardSet();
        swsh1.setId("swsh1");
        swsh1.setSeries(swsh);
        cardSetRepository.save(swsh1);

        CardSet swsh2 = new CardSet();
        swsh2.setId("swsh2");
        swsh2.setSeries(swsh);
        cardSetRepository.save(swsh2);

        cardRepository.save(card("c1", swsh1, "1", "POKEMON", "Rare", 120, "Basic", 1, 25, "G"));
        cardRepository.save(card("c2", swsh1, "2", "POKEMON", "Common", 60, "Stage 1", 2, 6, "G"));
        cardRepository.save(card("c3", swsh2, "1", "TRAINER", "Uncommon", null, null, null, null, null));

        // unique email per setup: the H2 database survives across test methods
        String email = "card-search-" + UUID.randomUUID() + "@pokecardhub.com";
        AtomicReference<AuthResponse> auth = new AtomicReference<>();
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("cardsearch", email, "Pikachu!123"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AuthResponse.class)
                .value(auth::set);
        token = auth.get().token();
    }

    @Test
    void noFilters_returnsAllCards() {
        assertThat(search("")).extracting(CardDto::id).containsExactlyInAnyOrder("c1", "c2", "c3");
    }

    @Test
    void filtersBySet() {
        assertThat(search("?set=swsh1")).extracting(CardDto::id).containsExactlyInAnyOrder("c1", "c2");
    }

    @Test
    void filtersBySeries() {
        assertThat(search("?series=swsh")).extracting(CardDto::id).containsExactlyInAnyOrder("c1", "c2", "c3");
    }

    @Test
    void filtersByCategoryAndRarity() {
        assertThat(search("?category=POKEMON&rarity=Common")).extracting(CardDto::id).containsExactly("c2");
    }

    @Test
    void filtersByHpRange() {
        assertThat(search("?hpMin=50&hpMax=100")).extracting(CardDto::id).containsExactly("c2");
    }

    @Test
    void filtersByStageRetreatDexIdAndRegulationMark() {
        assertThat(search("?stage=Basic")).extracting(CardDto::id).containsExactly("c1");
        assertThat(search("?retreat=2")).extracting(CardDto::id).containsExactly("c2");
        assertThat(search("?dex_id=25")).extracting(CardDto::id).containsExactly("c1");
        assertThat(search("?regulation_mark=G")).extracting(CardDto::id).containsExactlyInAnyOrder("c1", "c2");
    }

    @Test
    void combinedFilters_useAndLogic() {
        assertThat(search("?set=swsh1&category=POKEMON&hpMin=100"))
                .extracting(CardDto::id).containsExactly("c1");
        assertThat(search("?set=swsh1&rarity=Common&stage=Stage 1"))
                .extracting(CardDto::id).containsExactly("c2");
    }

    private List<CardDto> search(String query) {
        AtomicReference<String> body = new AtomicReference<>();
        client.get().uri("/api/cards" + query)
                .headers(headers -> headers.setBearerAuth(token))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body::set);
        try {
            List<CardDto> cards = objectMapper.readValue(body.get(), new TypeReference<List<CardDto>>() {});
            cards.sort(Comparator.comparing(CardDto::id));
            return cards;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not parse card search response", e);
        }
    }

    private Card card(String id, CardSet set, String localId, String category, String rarity,
                      Integer hp, String stage, Integer retreat, Integer dexId, String regulationMark) {
        Card card = new Card();
        card.setId(id);
        card.setCardSet(set);
        card.setLocalId(localId);
        card.setCategory(category);
        card.setRarity(rarity);
        card.setHp(hp);
        card.setStage(stage);
        card.setRetreat(retreat);
        card.setDexId(dexId);
        card.setRegulationMark(regulationMark);
        card.setFilePath(id + ".png");
        return card;
    }
}
