package com.proyecto.Backend.models.Dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record PersonaConDatosRequestDTO(
    @NotNull @Valid PersonaRequestDTO persona,
    @NotNull Integer ci
) {
}
