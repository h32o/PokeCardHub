package com.basespringboot.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.basespringboot.dto.AttackAbilityCriteria;
import com.basespringboot.entity.Card;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

/**
 * Builds the JPA specification for the attack &amp; ability search.
 *
 * <p>All attack filters must hold on the same attack of a card (single join), all
 * ability filters on the same ability. Cards matching through several attacks or
 * abilities are de-duplicated with {@code distinct}.
 */
public final class AttackAbilitySpecification {

    private AttackAbilitySpecification() {
    }

    public static Specification<Card> matching(AttackAbilityCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (hasAttackFilter(criteria)) {
                var attack = root.join("attacks", JoinType.INNER);
                if (criteria.damageMin() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(
                            attack.<Integer>get("damage"), criteria.damageMin()));
                }
                if (criteria.damageMax() != null) {
                    predicates.add(cb.lessThanOrEqualTo(
                            attack.<Integer>get("damage"), criteria.damageMax()));
                }
                if (criteria.costCount() != null) {
                    predicates.add(cb.equal(attack.get("convertedCost"), criteria.costCount()));
                }
                if (criteria.costTypes() != null && !criteria.costTypes().isEmpty()) {
                    for (String type : criteria.costTypes()) {
                        predicates.add(cb.isMember(type, attack.get("costTypes")));
                    }
                }
            }

            if (criteria.abilityName() != null || criteria.abilityType() != null) {
                var ability = root.join("abilities", JoinType.INNER);
                if (criteria.abilityName() != null) {
                    predicates.add(cb.like(cb.lower(ability.get("name")),
                            "%" + criteria.abilityName().toLowerCase() + "%"));
                }
                if (criteria.abilityType() != null) {
                    predicates.add(cb.equal(cb.lower(ability.get("type")),
                            criteria.abilityType().toLowerCase()));
                }
            }

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasAttackFilter(AttackAbilityCriteria criteria) {
        return criteria.damageMin() != null
                || criteria.damageMax() != null
                || criteria.costCount() != null
                || (criteria.costTypes() != null && !criteria.costTypes().isEmpty());
    }
}
