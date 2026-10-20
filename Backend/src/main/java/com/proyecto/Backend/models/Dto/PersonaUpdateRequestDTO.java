package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Campos editables de una persona. El estado se cambia mediante sus acciones propias. */
public record PersonaUpdateRequestDTO(
    @NotBlank @Size(max = 60) String nombre,
    @Size(max = 40) String ap,
    @Size(max = 40) String am,
    @NotBlank @Pattern(regexp = "[FfMm]", message = "genero debe ser F o M") String genero,
    @NotBlank @Pattern(regexp = "[AaPp]", message = "tipoper debe ser A o P") String tipoper
) {
}
