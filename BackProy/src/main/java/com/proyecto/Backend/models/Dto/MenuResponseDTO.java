package com.proyecto.Backend.models.Dto;

import java.util.List;

public record MenuResponseDTO(
    Integer codm,
    String nombre,
    Integer estado,
    List<ProcesoResponseDTO> procesos
) {
}
