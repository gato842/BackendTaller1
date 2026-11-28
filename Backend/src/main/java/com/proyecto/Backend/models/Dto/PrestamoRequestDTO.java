package com.proyecto.Backend.models.Dto;

import java.util.Date;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrestamoRequestDTO {
    private Date fecha;
    private Date fini;
    private Date ffin;
    private Integer tipopres;
    private String login;
    private Integer ci;
    private List<Integer> codigosInventario;
}
