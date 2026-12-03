package com.basespringboot.dto;

import com.basespringboot.entity.CardSet;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Card set representation returned by the API.")
public record CardSetResponse(
        @Schema(description = "Set id.", example = "swsh1")
        String id,

        @Schema(description = "Id of the series this set belongs to.", example = "swsh")
        String seriesId,

        @Schema(description = "TCG Online code.", example = "swsh1")
        String tcgOnline,

        @Schema(description = "Official total number of cards.", example = "216")
        Integer cardCountOfficial,

        @Schema(description = "Release date (YYYY-MM-DD).", example = "2019-11-15")
        String releaseDate) {

    public static CardSetResponse from(CardSet set) {
        return new CardSetResponse(
                set.getId(),
                set.getSeries().getId(),
                set.getTcgOnline(),
                set.getCardCountOfficial(),
                set.getReleaseDate());
    }
}
