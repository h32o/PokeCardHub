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

import com.basespringboot.dto.CardSetResponse;
import com.basespringboot.dto.SeriesRequest;
import com.basespringboot.dto.SeriesResponse;
import com.basespringboot.service.CardSetService;
import com.basespringboot.service.SeriesService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Series", description = "Create, read, update and delete Pokemon TCG series.")
@RestController
@RequestMapping("/api/series")
@RequiredArgsConstructor
public class SeriesController {

    private final SeriesService seriesService;
    private final CardSetService cardSetService;

    @Operation(summary = "Create a series", description = "Creates a new series. Fails with 400 if the payload is invalid.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Series created",
                    content = @Content(schema = @Schema(implementation = SeriesResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload")
    })
    @PostMapping
    public ResponseEntity<SeriesResponse> create(@Valid @RequestBody SeriesRequest request) {
        SeriesResponse created = SeriesResponse.from(seriesService.create(request.toEntity()));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "List all series")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Series list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = SeriesResponse.class))))
    })
    @GetMapping
    public List<SeriesResponse> findAll() {
        return seriesService.findAll().stream().map(SeriesResponse::from).toList();
    }

    @Operation(summary = "Get a series by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Series found",
                    content = @Content(schema = @Schema(implementation = SeriesResponse.class))),
            @ApiResponse(responseCode = "404", description = "Series not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SeriesResponse> getById(@Parameter(description = "Series id", example = "swsh") @PathVariable String id) {
        return seriesService.getById(id)
                .map(series -> ResponseEntity.ok(SeriesResponse.from(series)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Nested route: all sets of one series (REST hierarchy, course Level 1)
    @Operation(summary = "List all sets of a series", description = "Returns every card set belonging to the given series.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sets list",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CardSetResponse.class)))),
            @ApiResponse(responseCode = "404", description = "Series not found")
    })
    @GetMapping("/{seriesId}/sets")
    public List<CardSetResponse> findSetsBySeries(@Parameter(description = "Series id", example = "swsh") @PathVariable String seriesId) {
        return cardSetService.findBySeries(seriesId).stream().map(CardSetResponse::from).toList();
    }

    @Operation(summary = "Update a series", description = "Replaces the series with the given id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Series updated",
                    content = @Content(schema = @Schema(implementation = SeriesResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payload"),
            @ApiResponse(responseCode = "404", description = "Series not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SeriesResponse> update(@Parameter(description = "Series id", example = "swsh") @PathVariable String id,
                                                 @Valid @RequestBody SeriesRequest request) {
        return seriesService.update(id, request.toEntity())
                .map(series -> ResponseEntity.ok(SeriesResponse.from(series)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a series")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Series deleted"),
            @ApiResponse(responseCode = "404", description = "Series not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Series id", example = "swsh") @PathVariable String id) {
        return seriesService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
