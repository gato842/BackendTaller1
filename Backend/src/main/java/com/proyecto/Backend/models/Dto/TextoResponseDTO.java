package com.proyecto.Backend.models.Dto;

import java.util.Date;
import java.util.List;

import com.proyecto.Backend.models.AreaModel;
import com.proyecto.Backend.models.AutoresModel;
import com.proyecto.Backend.models.EditorialModel;

public record TextoResponseDTO(
        Integer codt,
        String titulo,
        String resumen,
        String isbn,
        Integer edicion,
        Date fechapub,
        Integer estado,
        List<AutoresModel> autores,
        AreaModel areas,
        EditorialModel editorial,
        List<TextoTipoResponseDTO> tipoTexes
) {
}
