package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Datos propios de una persona. La cédula se recibe por separado en Datos. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PersonaRequestDTO {
    @NotBlank
    @Size(max = 60)
    String nombre;

    @Size(max = 40)
    String ap;

    @Size(max = 40)
    String am;

    @NotBlank
    @Pattern(regexp = "[FfMm]", message = "genero debe ser F o M")
    String genero;

    @NotBlank
    @Pattern(regexp = "[AaPp]", message = "tipoper debe ser A o P")
    String tipoper;
}
