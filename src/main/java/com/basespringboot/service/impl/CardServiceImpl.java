package com.basespringboot.service.impl;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.dto.AbilityRequest;
import com.basespringboot.dto.AttackAbilityCriteria;
import com.basespringboot.dto.AttackRequest;
import com.basespringboot.dto.CardRequest;
import com.basespringboot.dto.CardResponse;
import com.basespringboot.entity.Card;
import com.basespringboot.entity.CardAbility;
import com.basespringboot.entity.CardAttack;
import com.basespringboot.entity.CardSet;
import com.basespringboot.repository.AttackAbilitySpecification;
import com.basespringboot.repository.CardRepository;
import com.basespringboot.service.CardService;
import com.basespringboot.service.CardSetService;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import org.springframework.data.jpa.domain.Specification;

@Service
@Transactional
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final CardSetService cardSetService;

    @Override
    public Optional<CardResponse> create(CardRequest request) {
        if (!isValid(request, null)) {
            return Optional.empty();
        }
        return cardSetService.getById(request.setId())
                .map(set -> CardResponse.from(cardRepository.save(toCard(request, set))));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CardResponse> getById(String id) {
        return cardRepository.findById(id).map(CardResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CardResponse> findAll(AttackAbilityCriteria criteria) {
        return cardRepository.findAll(AttackAbilitySpecification.matching(criteria))
                .stream()
                .map(CardResponse::from)
                .toList();
    }

    @Override
    public Optional<CardResponse> update(String id, CardRequest request) {
        if (!isValid(request, id)) {
            return Optional.empty();
        }
        return cardRepository.findById(id)
                .map(card -> {
                    card.setCategory(request.category());
                    card.setHp(request.hp());
                    card.setRarity(request.rarity());
                    card.setStage(request.stage());
                    return CardResponse.from(card);
                });
    }

    @Override
    public boolean delete(String id) {
        if (cardRepository.existsById(id)) {
            cardRepository.deleteById(id);
            return true;
        }
        return false;
    }


    @Override
    public boolean isValid(CardRequest request, String selfId) {
        if (cardSetService.getById(request.setId()).isEmpty()) {
            return false;
        }

        boolean duplicate = (selfId == null)
                ? cardRepository.existsByCardSet_IdAndLocalId(request.setId(), request.localId())
                : cardRepository.existsByCardSet_IdAndLocalIdAndIdNot(request.setId(), request.localId(), selfId);
        if (duplicate) {
            return false;
        }

        if (!"POKEMON".equals(request.category())) {
            if (request.hp() != null || request.stage() != null) {
                return false;
            }
            if (request.attacks() != null && !request.attacks().isEmpty()) {
                return false;
            }
            if (request.abilities() != null && !request.abilities().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private Card toCard(CardRequest request, CardSet set) {
        Card card = new Card();
        card.setId(request.id());
        card.setCardSet(set);
        card.setLocalId(request.localId());
        card.setCategory(request.category());
        card.setHp(request.hp());
        card.setRarity(request.rarity());
        card.setStage(request.stage());
        card.setFilePath(request.filePath());

        if (request.attacks() != null) {
            for (AttackRequest attackRequest : request.attacks()) {
                card.addAttack(toAttack(attackRequest));
            }
        }
        if (request.abilities() != null) {
            for (AbilityRequest abilityRequest : request.abilities()) {
                card.addAbility(toAbility(abilityRequest));
            }
        }
        return card;
    }

    private CardAttack toAttack(AttackRequest request) {
        CardAttack attack = new CardAttack();
        attack.setName(request.name());
        attack.setDamage(request.damage());
        attack.setText(request.text());
        List<String> cost = request.cost() == null ? List.of() : request.cost();
        attack.setConvertedCost(cost.size());
        attack.setCostTypes(new LinkedHashSet<>(cost));
        return attack;
    }

    private CardAbility toAbility(AbilityRequest request) {
        CardAbility ability = new CardAbility();
        ability.setType(request.type());
        ability.setName(request.name());
        ability.setText(request.text());
        return ability;
    }
}
