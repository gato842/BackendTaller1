package com.proyecto.Backend.models.Dto;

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
    private int codr;
    private String nombre;
    private Integer estado;
}