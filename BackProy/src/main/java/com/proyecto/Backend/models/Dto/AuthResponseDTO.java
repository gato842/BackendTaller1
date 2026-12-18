package com.proyecto.Backend.models.Dto;

import java.util.List;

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
public class AuthResponseDTO {
    private String username;
    private String message;
    private Integer cedula;
    private String user;
    private String token;
    private String fecha;
    private List rolDto;
    private boolean status;
}