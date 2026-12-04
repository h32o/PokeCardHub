package com.basespringboot.dto;

import java.util.List;

import com.basespringboot.entity.Card;

public record CardResponse(
        String id,
        String setId,
        String localId,
        String category,
        String rarity,
        Integer hp,
        String stage,
        String filePath,
        List<AttackResponse> attacks,
        List<AbilityResponse> abilities) {

    /**
     * Maps a card to its API representation. Must be called inside the transaction
     * that loaded the card: the attacks and abilities collections are lazy.
     */
    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                card.getCardSet().getId(), // PK access on the lazy proxy: no query triggered
                card.getLocalId(),
                card.getCategory(),
                card.getRarity(),
                card.getHp(),
                card.getStage(),
                card.getFilePath(),
                card.getAttacks().stream().map(AttackResponse::from).toList(),
                card.getAbilities().stream().map(AbilityResponse::from).toList());
    }
}
