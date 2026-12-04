package com.basespringboot.controller;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.basespringboot.auth.dto.AuthResponse;
import com.basespringboot.auth.dto.RegisterRequest;
import com.basespringboot.dto.AbilityRequest;
import com.basespringboot.dto.AbilityResponse;
import com.basespringboot.dto.AttackRequest;
import com.basespringboot.dto.AttackResponse;
import com.basespringboot.dto.CardRequest;
import com.basespringboot.dto.CardResponse;
import com.basespringboot.entity.Card;
import com.basespringboot.entity.CardAbility;
import com.basespringboot.entity.CardAttack;
import com.basespringboot.entity.CardSet;
import com.basespringboot.entity.Series;
import com.basespringboot.repository.CardRepository;
import com.basespringboot.repository.CardSetRepository;
import com.basespringboot.repository.SeriesRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AttackAbilitySearchTests {

    private static final String SET_ID = "set-search-tests";
    private static long counter = 0;

    @LocalServerPort
    private int port;

    @Autowired
    private SeriesRepository seriesRepository;
    @Autowired
    private CardSetRepository cardSetRepository;
    @Autowired
    private CardRepository cardRepository;

    private RestTestClient client;
    private CardSet seedSet;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        cardRepository.deleteAll();

        Series series = new Series();
        series.setId("series-search-tests");
        seriesRepository.save(series);

        seedSet = new CardSet();
        seedSet.setId(SET_ID);
        seedSet.setSeries(series);
        seedSet.setCardCountOfficial(0);
        cardSetRepository.save(seedSet);

        // Pikachu-like: two attacks (one multi-cost) and one ability.
        cardRepository.save(card("c-pika", "1", 60, "Basic",
                ability("Ability", "Static", "Flip a coin."),
                attack("Thunder Shock", 60, List.of("Lightning", "Colorless")),
                attack("Quick Attack", 30, List.of("Colorless"))));

        // Charmander-like: one expensive three-energy attack, no ability.
        cardRepository.save(card("c-char", "2", 70, "Basic",
                null,
                attack("Flamethrower", 90, List.of("Fire", "Fire", "Colorless"))));

        // Bulbasaur-like: one cheap attack, one ability.
        cardRepository.save(card("c-venu", "3", 80, "Stage 1",
                ability("Ability", "Blaze", "Once during your turn..."),
                attack("Tackle", 30, List.of("Colorless"))));

        // Blastoise-like: one strong attack, one Poke-Power ability.
        cardRepository.save(card("c-blas", "4", 100, "Stage 2",
                ability("Poke-Power", "Rain Dish", "You may use this power once..."),
                attack("Rain Splash", 120, List.of("Water"))));

        // Trainer: no attack, no ability. Must never match an attack or ability filter.
        cardRepository.save(card("c-trainer", "5", null, null, null));
    }

    @Test
    void noFilters_returnsAllCards() {
        assertThat(searchIds("")).containsExactlyInAnyOrder(
                "c-pika", "c-char", "c-venu", "c-blas", "c-trainer");
    }

    @Test
    void damageMin_returnsCardsWithStrongEnoughAttack() {
        assertThat(searchIds("?damageMin=60")).containsExactlyInAnyOrder("c-pika", "c-char", "c-blas");
    }

    @Test
    void damageMax_returnsCardsWithWeakEnoughAttack() {
        assertThat(searchIds("?damageMax=40")).containsExactlyInAnyOrder("c-pika", "c-venu");
    }

    @Test
    void damageRange_combinesMinAndMax() {
        assertThat(searchIds("?damageMin=50&damageMax=100")).containsExactlyInAnyOrder("c-pika", "c-char");
    }

    @Test
    void costType_returnsCardsWhoseAttackCostsTheType() {
        assertThat(searchIds("?cost=Lightning")).containsExactly("c-pika");
        assertThat(searchIds("?cost=Water")).containsExactly("c-blas");
    }

    @Test
    void costTypes_allMustBeCostedByTheSameAttack() {
        assertThat(searchIds("?cost=Fire&cost=Colorless")).containsExactly("c-char");
    }

    @Test
    void costCount_returnsCardsWithAnAttackOfThatEnergyCount() {
        assertThat(searchIds("?costCount=2")).containsExactly("c-pika");
        assertThat(searchIds("?costCount=3")).containsExactly("c-char");
    }

    @Test
    void costAndCount_mustHoldOnTheSameAttack() {
        // Thunder Shock costs Lightning and 2 energies -> matches.
        assertThat(searchIds("?cost=Lightning&costCount=2")).containsExactly("c-pika");
        // Flamethrower costs Fire but 3 energies: no attack satisfies both -> empty.
        assertThat(searchIds("?cost=Fire&costCount=2")).isEmpty();
    }

    @Test
    void abilityName_matchesCaseInsensitiveContains() {
        assertThat(searchIds("?abilityName=static")).containsExactly("c-pika");
        assertThat(searchIds("?abilityName=AZE")).containsExactly("c-venu");
    }

    @Test
    void abilityType_matchesCaseInsensitiveExact() {
        assertThat(searchIds("?abilityType=ability")).containsExactlyInAnyOrder("c-pika", "c-venu");
        assertThat(searchIds("?abilityType=poke-power")).containsExactly("c-blas");
    }

    @Test
    void abilityNameAndType_mustHoldOnTheSameAbility() {
        assertThat(searchIds("?abilityName=static&abilityType=ability")).containsExactly("c-pika");
        assertThat(searchIds("?abilityName=static&abilityType=poke-power")).isEmpty();
    }

    @Test
    void attackAndAbilityFilters_combine() {
        assertThat(searchIds("?damageMin=100&cost=Water&abilityType=poke-power"))
                .containsExactly("c-blas");
    }

    @Test
    void unknownCostType_returnsEmpty() {
        assertThat(searchIds("?cost=Grass")).isEmpty();
    }

    @Test
    void search_withoutToken_returns401() {
        client.get().uri("/api/cards?damageMin=50").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void create_withAttacksAndAbilities_echoesThemAndIsSearchable() {
        CardRequest request = new CardRequest("c-created", SET_ID, "9", "POKEMON", 90, "Rare",
                "Stage 1", "/cards/x/9.png",
                List.of(new AttackRequest("Bite", 40, List.of("Colorless"), "Flip a coin.")),
                List.of(new AbilityRequest("Ability", "Intimidate", "Once during your turn...")));

        AtomicReference<CardResponse> created = new AtomicReference<>();
        client.post().uri("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken())
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CardResponse.class)
                .value(body -> created.set(body));

        CardResponse body = created.get();
        assertThat(body.attacks()).containsExactly(
                new AttackResponse("Bite", 40, List.of("Colorless"), "Flip a coin."));
        assertThat(body.abilities()).containsExactly(
                new AbilityResponse("Ability", "Intimidate", "Once during your turn..."));

        assertThat(searchIds("?abilityName=intimidate&damageMin=35")).containsExactly("c-created");
    }

    @Test
    void create_nonPokemonWithAttack_isRejected() {
        CardRequest request = new CardRequest("c-bad", SET_ID, "10", "TRAINER", null, "Rare",
                null, "/cards/x/10.png",
                List.of(new AttackRequest("Bite", 40, List.of("Colorless"), null)),
                null);

        client.post().uri("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken())
                .body(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    private List<String> searchIds(String query) {
        AtomicReference<List<CardResponse>> results = new AtomicReference<>();
        client.get().uri("/api/cards" + query)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken())
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<CardResponse>>() {})
                .value(cards -> results.set(cards));
        return results.get().stream().map(CardResponse::id).toList();
    }

    private String newToken() {
        AtomicReference<String> token = new AtomicReference<>();
        client.post().uri("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest("searcher",
                        "search-" + Instant.now().toEpochMilli() + "-" + counter++
                                + "@pokecardhub.test", "Password!123"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AuthResponse.class)
                .value(body -> token.set(body.token()));
        return token.get();
    }

    private Card card(String id, String localId, Integer hp, String stage,
            CardAbility ability, CardAttack... attacks) {
        Card card = new Card();
        card.setId(id);
        card.setCardSet(seedSet);
        card.setLocalId(localId);
        card.setCategory(hp == null ? "TRAINER" : "POKEMON");
        card.setHp(hp);
        card.setStage(stage);
        card.setRarity("Common");
        card.setFilePath("/cards/" + id + ".png");
        for (CardAttack attack : attacks) {
            card.addAttack(attack);
        }
        if (ability != null) {
            card.addAbility(ability);
        }
        return card;
    }

    private static CardAttack attack(String name, Integer damage, List<String> cost) {
        CardAttack attack = new CardAttack();
        attack.setName(name);
        attack.setDamage(damage);
        attack.setConvertedCost(cost.size());
        attack.setCostTypes(new LinkedHashSet<>(cost));
        return attack;
    }

    private static CardAbility ability(String type, String name, String text) {
        CardAbility ability = new CardAbility();
        ability.setType(type);
        ability.setName(name);
        ability.setText(text);
        return ability;
    }
}
