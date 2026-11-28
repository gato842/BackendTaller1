package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TipoDigitalUpdateRequestDTO {

    @NotNull(message = "El indicador digital es obligatorio.")
    @Min(value = 0, message = "El indicador digital debe ser 0 o 1.")
    @Max(value = 1, message = "El indicador digital debe ser 0 o 1.")
    private Integer sw;
}
