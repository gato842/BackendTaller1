package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;

public record TelefonosRequestDTO(
    @NotNull Integer numero,
    @NotNull Integer codper
) {
}
