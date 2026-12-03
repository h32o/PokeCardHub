package com.basespringboot.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Request body to create or update a card.")
public record CardRequest(
        @Schema(description = "Unique card id.", example = "swsh1-1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String id,

        @Schema(description = "Id of the set this card belongs to.", example = "swsh1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String setId,

        @Schema(description = "Id of the card within its set.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String localId,

        @Schema(description = "Card category.", example = "POKEMON",
                allowableValues = {"POKEMON", "TRAINER", "ENERGY"}, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "POKEMON|TRAINER|ENERGY",
                message = "category must be POKEMON, TRAINER or ENERGY") String category,

        @Schema(description = "Card HP (only meaningful for POKEMON).", example = "60")
        @Min(0) Integer hp,

        @Schema(description = "Rarity.", example = "Common")
        String rarity,

        @Schema(description = "Evolution stage.", example = "Basic")
        String stage,

        @Schema(description = "Path to the card image.", example = "/cards/swsh1/1.png", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String filePath) {
}
