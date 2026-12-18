package com.proyecto.Backend.models.Dto;

import java.util.Date;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DevolucionRequestDTO {
    private Integer codp;
    private Date fecha;
    private String login;
    private List<Integer> codigosInventario;
}
