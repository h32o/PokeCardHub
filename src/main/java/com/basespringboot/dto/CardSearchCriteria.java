package com.basespringboot.dto;

/**
 * Search criteria for cards. All fields are optional (null = no filter);
 * provided filters are combined with AND logic.
 */
public record CardSearchCriteria(
        String setId,
        String seriesId,
        String category,
        String rarity,
        Integer hpMin,
        Integer hpMax,
        String stage,
        Integer retreat,
        Integer dexId,
        String regulationMark) {
}
