package com.basespringboot.dto;

import com.basespringboot.entity.Card;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Card representation returned by the API.")
public record CardResponse(
        @Schema(description = "Card id.", example = "swsh1-1")
        String id,

        @Schema(description = "Id of the set this card belongs to.", example = "swsh1")
        String setId,

        @Schema(description = "Id within the set.", example = "1")
        String localId,

        @Schema(description = "Category.", example = "POKEMON")
        String category,

        @Schema(description = "Rarity.", example = "Common")
        String rarity,

        @Schema(description = "HP.", example = "60")
        Integer hp,

        @Schema(description = "Stage.", example = "Basic")
        String stage,

        @Schema(description = "Image path.", example = "/cards/swsh1/1.png")
        String filePath) {

    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                card.getCardSet().getId(),
                card.getLocalId(),
                card.getCategory(),
                card.getRarity(),
                card.getHp(),
                card.getStage(),
                card.getFilePath());
    }
}
