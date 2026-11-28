package com.proyecto.Backend.models.Dto;

import java.util.List;

public record PersonaConDatosResponseDTO(
    PersonaResponseDTO persona,
    DatosResponseDTO datos,
    List<TelefonosResponseDTO> telefonos
) {
}
