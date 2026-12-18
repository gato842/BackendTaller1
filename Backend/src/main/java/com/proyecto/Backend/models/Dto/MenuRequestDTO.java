package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MenuRequestDTO(
        @NotBlank @Size(max = 40) String nombre
) {
}
