package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/** Datos propios de una persona. La cédula se recibe por separado en Datos. */
@Getter 
@Setter 
@AllArgsConstructor 
@Builder
public class PersonaRequestDTO {
    @NotNull
    int codper;

    @NotBlank
    @Size(max = 60)
    String nombre;

    @Size(max = 40)
    String ap;

    @Size(max = 40)
    String am;

    String genero;
    String tipope;
}
