package com.basespringboot.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.basespringboot.dto.AttackAbilityCriteria;
import com.basespringboot.dto.CardRequest;
import com.basespringboot.dto.CardResponse;
import com.basespringboot.dto.CardSearchCriteria;
import com.basespringboot.service.CardService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping
    public ResponseEntity<CardResponse> create(@Valid @RequestBody CardRequest request) {
        // empty Optional = a business rule failed (unknown set, duplicate localId, hp on a
        // non-POKEMON card). Without an error-handling layer we cannot tell which one:
        // the API answers 400. (@Valid already covers malformed payloads with a default 400.)
        return cardService.create(request)
                .map(card -> ResponseEntity.status(HttpStatus.CREATED).body(card))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping
    public List<CardResponse> findAll(
            @RequestParam(required = false) Integer damageMin,
            @RequestParam(required = false) Integer damageMax,
            @RequestParam(required = false) List<String> cost,
            @RequestParam(required = false) Integer costCount,
            @RequestParam(required = false) String abilityName,
            @RequestParam(required = false) String abilityType) {
        AttackAbilityCriteria criteria = new AttackAbilityCriteria(
                damageMin,
                damageMax,
                cost == null || cost.isEmpty() ? null : cost.stream().filter(s -> !s.isBlank()).toList(),
                costCount,
                blankToNull(abilityName),
                blankToNull(abilityType));
        return cardService.findAll(criteria);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getById(@PathVariable String id) {
        return cardService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CardResponse> update(@PathVariable String id,
                                               @Valid @RequestBody CardRequest request) {
        return cardService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return cardService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
