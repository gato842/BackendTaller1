package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstadoUpdateRequestDTO {

    @NotNull(message = "El estado es obligatorio.")
    @Min(value = 0, message = "El estado debe ser 0 o 1.")
    @Max(value = 1, message = "El estado debe ser 0 o 1.")
    private Integer estado;
}
