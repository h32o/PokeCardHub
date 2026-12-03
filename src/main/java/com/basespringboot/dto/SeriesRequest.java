package com.basespringboot.dto;

import com.basespringboot.entity.Series;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body to create or update a series.")
public record SeriesRequest(
        @Schema(description = "Unique series id.", example = "swsh", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String id,

        @Schema(description = "Comma-separated energy types available in the series.", example = "Water, Fire, Grass")
        String energies) {

    public Series toEntity() {
        Series series = new Series();
        series.setId(id);
        series.setEnergies(energies);
        return series;
    }
}
