package com.basespringboot.dto;

import jakarta.validation.constraints.NotBlank;

public record AbilityRequest(
        @NotBlank String type,
        @NotBlank String name,
        String text) {
}
