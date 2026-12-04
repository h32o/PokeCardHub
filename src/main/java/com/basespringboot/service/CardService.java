package com.basespringboot.service;

import java.util.List;
import java.util.Optional;

import com.basespringboot.dto.AttackAbilityCriteria;
import com.basespringboot.dto.CardRequest;
import com.basespringboot.dto.CardResponse;

public interface CardService {

    Optional<CardResponse> create(CardRequest request);

    Optional<CardResponse> getById(String id);

    List<CardResponse> findAll(AttackAbilityCriteria criteria);

    Optional<CardResponse> update(String id, CardRequest request);

    boolean delete(String id);

    /**
     * Business rules for a card payload.
     * @param selfId the card id being updated, or null on create.
     */
    boolean isValid(CardRequest request, String selfId);
}
