package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NombreUpdateRequestDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;
}
