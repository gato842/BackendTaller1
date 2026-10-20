package com.proyecto.Backend.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder 
public class MenuDto {
    private int codm;
    private String nombre;    
}
