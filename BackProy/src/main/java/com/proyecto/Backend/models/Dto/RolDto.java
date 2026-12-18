package com.proyecto.Backend.models.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder 
public class RolDto {
    private Integer codr;

    @NotBlank
    @Size(max = 40)
    private String nombre;
    private Integer estado;
}