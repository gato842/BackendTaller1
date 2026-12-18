package com.proyecto.Backend.models.Dto;

public record PersonaResponseDTO(
    Integer codper,
    String nombre,
    String ap,
    String am,
    String genero,
    Integer estado,
    String tipoper,
    String foto,
    String username
) {
}
