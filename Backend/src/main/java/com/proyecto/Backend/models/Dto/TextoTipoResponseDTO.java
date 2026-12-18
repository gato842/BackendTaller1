package com.proyecto.Backend.models.Dto;

public record TextoTipoResponseDTO(
        Integer codtx,
        Integer codtipo,
        String nombre,
        Integer estado,
        Integer sw,
        boolean documentoDisponible
) {
}
