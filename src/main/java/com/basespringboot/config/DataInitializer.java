package com.basespringboot.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.basespringboot.entity.Card;
import com.basespringboot.entity.CardSet;
import com.basespringboot.entity.Series;
import com.basespringboot.repository.CardRepository;
import com.basespringboot.repository.CardSetRepository;
import com.basespringboot.repository.SeriesRepository;
import com.basespringboot.user.Role;
import com.basespringboot.user.User;
import com.basespringboot.user.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Seeds the database on startup, but only when the tables are empty, so that
 * restarts never duplicate data (ddl-auto is "update", data survives restarts).
 *
 * - one default admin account (admin / admin123, BCrypt-hashed, ADMIN role)
 *   so that a fresh deployment can log in and get a first token;
 * - a small demo Pokémon catalog: 1 series, 2 sets and 6 cards (POKEMON with
 *   hp/stage, TRAINER and ENERGY), respecting the card validation rules
 *   (unique localId per set, hp/stage only on POKEMON).
 */
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_EMAIL = "admin@pokehub.dev";
    private static final String ADMIN_PASSWORD = "admin123";

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   SeriesRepository seriesRepository,
                                   CardSetRepository cardSetRepository,
                                   CardRepository cardRepository) {
        return args -> {
            seedAdmin(userRepository, passwordEncoder);
            seedDemoCatalog(seriesRepository, cardSetRepository, cardRepository);
        };
    }

    private void seedAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = User.builder()
                .username(ADMIN_USERNAME)
                .email(ADMIN_EMAIL)
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);
        System.out.println("No user found: created default admin account '" + ADMIN_USERNAME + "'");
    }

    private void seedDemoCatalog(SeriesRepository seriesRepository,
                                 CardSetRepository cardSetRepository,
                                 CardRepository cardRepository) {
        if (cardRepository.count() > 0) {
            return;
        }

        Series swsh = new Series();
        swsh.setId("swsh");
        swsh.setEnergies("Darkness,Dragon,Fighting,Fire,Grass,Lightning,Metal,Psychic,Water");
        seriesRepository.save(swsh);

        CardSet swsh1 = new CardSet();
        swsh1.setId("swsh1");
        swsh1.setSeries(swsh);
        swsh1.setTcgOnline("BST");
        swsh1.setCardCountOfficial(202);
        swsh1.setReleaseDate("2020-02-07");

        CardSet swsh4 = new CardSet();
        swsh4.setId("swsh4");
        swsh4.setSeries(swsh);
        swsh4.setTcgOnline("SSH");
        swsh4.setCardCountOfficial(192);
        swsh4.setReleaseDate("2020-06-19");

        cardSetRepository.saveAll(List.of(swsh1, swsh4));

        cardRepository.saveAll(List.of(
                pokemon("swsh1-1", swsh1, "1", 60, "Basic", "Common", 25),
                pokemon("swsh1-2", swsh1, "2", 60, "Basic", "Common", 4),
                pokemon("swsh1-3", swsh1, "3", 130, "Stage 1", "Rare", 6),
                trainer("swsh1-4", swsh1, "4", "Supporter", "Uncommon"),
                pokemon("swsh4-1", swsh4, "1", 70, "Basic", "Common", 152),
                energy("swsh4-2", swsh4, "2", "Grass")
        ));
        System.out.println("No card found: seeded demo catalog (series 'swsh', sets swsh1/swsh4, 6 cards)");
    }

    private Card pokemon(String id, CardSet set, String localId, int hp, String stage,
                         String rarity, Integer dexId) {
        Card card = base(id, set, localId, "POKEMON", rarity);
        card.setHp(hp);
        card.setStage(stage);
        card.setDexId(dexId);
        return card;
    }

    private Card trainer(String id, CardSet set, String localId, String trainerType, String rarity) {
        Card card = base(id, set, localId, "TRAINER", rarity);
        card.setTrainerType(trainerType);
        return card;
    }

    private Card energy(String id, CardSet set, String localId, String energyType) {
        Card card = base(id, set, localId, "ENERGY", null);
        card.setEnergyType(energyType);
        return card;
    }

    private Card base(String id, CardSet set, String localId, String category, String rarity) {
        Card card = new Card();
        card.setId(id);
        card.setCardSet(set);
        card.setLocalId(localId);
        card.setCategory(category);
        card.setRarity(rarity);
        card.setFilePath("/cards/" + set.getId() + "/" + localId + ".png");
        return card;
    }
}
