package com.proyecto.Backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.Dto.SaludoDto;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/saludo")
public class SaludoController {
    
    @GetMapping("/")
    public SaludoDto saludo() {
        SaludoDto saludo = new SaludoDto();
        saludo.setMensaje("Saludo Adecuado");

        return saludo;
    }
}
