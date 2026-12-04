package com.basespringboot.dto;

import com.basespringboot.entity.CardAbility;

public record AbilityResponse(
        String type,
        String name,
        String text) {

    public static AbilityResponse from(CardAbility ability) {
        return new AbilityResponse(ability.getType(), ability.getName(), ability.getText());
    }
}
