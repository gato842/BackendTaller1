package com.proyecto.Backend.models.Dto;

import java.util.List;

/** Respuesta de lectura segura para el frontend, sin entidades JPA anidadas. */
public record PersonaDetalleResponseDTO(
    PersonaResponseDTO persona,
    DatosResponseDTO datos,
    List<TelefonosResponseDTO> telefonos
) {
}
