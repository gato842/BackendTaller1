package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutorUpdateRequestDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    private String ap;

    private String am;

    @NotBlank(message = "El género es obligatorio.")
    @Pattern(regexp = "[MmFf]", message = "El género debe ser M o F.")
    private String genero;
}
