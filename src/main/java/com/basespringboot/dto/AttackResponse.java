package com.basespringboot.dto;

import java.util.List;

import com.basespringboot.entity.CardAttack;

public record AttackResponse(
        String name,
        Integer damage,
        List<String> cost,
        String text) {

    public static AttackResponse from(CardAttack attack) {
        List<String> cost = attack.getCostTypes() == null
                ? List.of()
                : List.copyOf(attack.getCostTypes());
        return new AttackResponse(attack.getName(), attack.getDamage(), cost, attack.getText());
    }
}
