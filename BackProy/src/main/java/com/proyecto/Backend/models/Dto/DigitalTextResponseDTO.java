package com.proyecto.Backend.models.Dto;

import java.util.List;

public record DigitalTextResponseDTO(
        Integer codtx,
        Integer codt,
        Integer codtipo,
        String titulo,
        String tipo,
        String area,
        String editorial,
        List<String> autores,
        String contenidoUrl
) {
}
