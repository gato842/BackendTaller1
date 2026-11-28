package com.proyecto.Backend.models.Dto;

public record ProcesoResponseDTO(
    Integer codp,
    String nombre,
    String enlace,
    Integer estado
) {
}
