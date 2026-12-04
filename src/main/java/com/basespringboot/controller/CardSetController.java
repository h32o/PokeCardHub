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

import com.basespringboot.dto.CardSetRequest;
import com.basespringboot.dto.CardSetResponse;
import com.basespringboot.service.CardSetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Sets", description = "Create, read, update and delete Pokemon TCG card sets.")
@RestController
@RequestMapping("/api/sets")
@RequiredArgsConstructor
public class CardSetController {

    private final CardSetService cardSetService;

    @Operation(summary = "Create a set", description = "Creates a set linked to an existing series. Fails with 404 if the seriesId is unknown, 400 if the payload is invalid.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Set created",
                    content = @Content(schema = @Schema(implementation = CardSetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload"),
            @ApiResponse(responseCode = "404", description = "Unknown seriesId")
    })
    @PostMapping
    public ResponseEntity<CardSetResponse> create(@Valid @RequestBody CardSetRequest request) {
        // empty Optional = unknown seriesId in the body -> 404 (bad payload would be caught by @Valid as 400)
        return cardSetService.create(request.toEntity(), request.seriesId())
                .map(set -> ResponseEntity.status(HttpStatus.CREATED).body(CardSetResponse.from(set)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "List all sets")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Set list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CardSetResponse.class))))
    })
    @GetMapping
    public List<CardSetResponse> findAll() {
        return cardSetService.findAll().stream().map(CardSetResponse::from).toList();
    }

    @Operation(summary = "Get a set by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Set found",
                    content = @Content(schema = @Schema(implementation = CardSetResponse.class))),
            @ApiResponse(responseCode = "404", description = "Set not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CardSetResponse> getById(@Parameter(description = "Set id", example = "swsh1") @PathVariable String id) {
        return cardSetService.getById(id)
                .map(set -> ResponseEntity.ok(CardSetResponse.from(set)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a set", description = "Replaces the set with the given id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Set updated",
                    content = @Content(schema = @Schema(implementation = CardSetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload"),
            @ApiResponse(responseCode = "404", description = "Set not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CardSetResponse> update(@Parameter(description = "Set id", example = "swsh1") @PathVariable String id,
                                                  @Valid @RequestBody CardSetRequest request) {
        return cardSetService.update(id, request.toEntity())
                .map(set -> ResponseEntity.ok(CardSetResponse.from(set)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a set")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Set deleted"),
            @ApiResponse(responseCode = "404", description = "Set not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Set id", example = "swsh1") @PathVariable String id) {
        return cardSetService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
