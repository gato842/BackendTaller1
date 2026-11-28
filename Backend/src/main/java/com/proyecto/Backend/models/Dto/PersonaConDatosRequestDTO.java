package com.proyecto.Backend.models.Dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Persona + CI + lista opcional de teléfonos en una sola petición. */
public record PersonaConDatosRequestDTO(
    @NotNull @Valid PersonaRequestDTO persona,
    @NotNull Integer ci,
    List<@NotNull Integer> telefonos
) {
}
