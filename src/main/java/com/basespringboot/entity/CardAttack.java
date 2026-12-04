package com.basespringboot.entity;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "card_attacks")
@Getter
@Setter
public class CardAttack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Attack (N) -> (1) Card
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(name = "name", nullable = false)
    private String name;

    // Damage of the attack; null for attacks that do no direct damage.
    @Column(name = "damage")
    private Integer damage;

    @Column(name = "text")
    private String text;

    // Total number of energy cards the attack requires.
    @Column(name = "converted_cost", nullable = false)
    private int convertedCost;

    // Energy types the attack requires, e.g. {Fire, Colorless}.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "card_attack_costs", joinColumns = @JoinColumn(name = "attack_id"))
    @Column(name = "energy_type", nullable = false)
    private Set<String> costTypes = new LinkedHashSet<>();
}
