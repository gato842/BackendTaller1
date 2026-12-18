package com.proyecto.Backend.models.Dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record TelefonosLoteRequestDTO(
    @NotNull Integer codper,
    @NotEmpty List<@NotNull Integer> numeros
) {
}
