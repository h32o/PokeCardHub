package com.basespringboot.dto;

import java.util.List;

/**
 * Search criteria for attacks and abilities. All fields are optional (null = no filter).
 *
 * <p>Attack filters (damageMin, damageMax, costTypes, costCount) are combined with AND
 * logic and must all hold on the <b>same</b> attack of a card. Ability filters
 * (abilityName, abilityType) must both hold on the same ability.
 */
public record AttackAbilityCriteria(
        Integer damageMin,
        Integer damageMax,
        List<String> costTypes,
        Integer costCount,
        String abilityName,
        String abilityType) {
}
