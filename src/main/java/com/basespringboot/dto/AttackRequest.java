package com.basespringboot.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AttackRequest(
        @NotBlank String name,
        @Min(0) Integer damage,
        List<String> cost,
        String text) {
}
