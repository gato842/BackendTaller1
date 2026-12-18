package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;

public record TextoTipoRequestDTO(
        @NotNull Integer codtipo
) {
}
