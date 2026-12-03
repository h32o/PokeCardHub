package com.basespringboot.dto;

import com.basespringboot.entity.CardSet;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body to create or update a card set.")
public record CardSetRequest(
        @Schema(description = "Unique set id.", example = "swsh1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String id,

        @Schema(description = "Id of the series this set belongs to.", example = "swsh", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String seriesId,

        @Schema(description = "TCG Online code.", example = "swsh1")
        String tcgOnline,

        @Schema(description = "Official total number of cards in the set.", example = "216")
        Integer cardCountOfficial,

        @Schema(description = "Release date (YYYY-MM-DD).", example = "2019-11-15")
        String releaseDate) {

    public CardSet toEntity() {
        CardSet set = new CardSet();
        set.setId(id);
        set.setTcgOnline(tcgOnline);
        set.setCardCountOfficial(cardCountOfficial);
        set.setReleaseDate(releaseDate);
        return set;
    }
}
