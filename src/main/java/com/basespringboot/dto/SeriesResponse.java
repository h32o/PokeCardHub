package com.basespringboot.dto;

import com.basespringboot.entity.Series;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Series representation returned by the API.")
public record SeriesResponse(
        @Schema(description = "Series id.", example = "swsh")
        String id,

        @Schema(description = "Comma-separated energy types.", example = "Water, Fire, Grass")
        String energies) {

    public static SeriesResponse from(Series series) {
        return new SeriesResponse(series.getId(), series.getEnergies());
    }
}
