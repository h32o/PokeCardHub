package com.basespringboot.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.basespringboot.dto.CardRequest;
import com.basespringboot.dto.CardResponse;
import com.basespringboot.service.CardService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Cards", description = "Create, read, update and delete Pokemon cards.")
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @Operation(summary = "Create a card", description = "Creates a card linked to an existing set. "
            + "Returns 400 if the setId is unknown, the localId already exists in the set, or hp is set on a non-POKEMON card.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Card created",
                    content = @Content(schema = @Schema(implementation = CardResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload or business rule violation")
    })
    @PostMapping
    public ResponseEntity<CardResponse> create(@Valid @RequestBody CardRequest request) {
        return cardService.create(request)
                .map(card -> ResponseEntity.status(HttpStatus.CREATED).body(CardResponse.from(card)))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @Operation(summary = "List all cards")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CardResponse.class))))
    })
    @GetMapping
    public List<CardResponse> findAll() {
        return cardService.findAll().stream().map(CardResponse::from).toList();
    }

    @Operation(summary = "Get a card by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card found",
                    content = @Content(schema = @Schema(implementation = CardResponse.class))),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getById(@Parameter(description = "Card id", example = "swsh1-1") @PathVariable String id) {
        return cardService.getById(id)
                .map(card -> ResponseEntity.ok(CardResponse.from(card)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a card", description = "Replaces the card with the given id. "
            + "Returns 400 on an unknown id or a business rule violation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Card updated",
                    content = @Content(schema = @Schema(implementation = CardResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload or business rule violation")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CardResponse> update(@Parameter(description = "Card id", example = "swsh1-1") @PathVariable String id,
                                               @Valid @RequestBody CardRequest request) {
        return cardService.update(id, request)
                .map(card -> ResponseEntity.ok(CardResponse.from(card)))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @Operation(summary = "Delete a card")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Card deleted"),
            @ApiResponse(responseCode = "404", description = "Card not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Card id", example = "swsh1-1") @PathVariable String id) {
        return cardService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
