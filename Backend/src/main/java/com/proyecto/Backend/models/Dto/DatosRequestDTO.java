package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;

public record DatosRequestDTO(
    @NotNull Integer ci,
    @NotNull Integer codper
) {
}
