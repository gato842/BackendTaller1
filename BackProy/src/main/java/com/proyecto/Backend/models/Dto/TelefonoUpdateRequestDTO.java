package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;

public record TelefonoUpdateRequestDTO(@NotNull Integer numero) {
}
