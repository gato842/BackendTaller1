package com.proyecto.Backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.Dto.SaludoDto;
import com.proyecto.Backend.models.Dto.numeroDTO;
import com.proyecto.Backend.services.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping ("/telefono")
public class TelefControl {
    
    @Autowired 
    private UsuarioService service;


    @GetMapping("/int")
    public numeroDTO get(@RequestParam String username) {
        numeroDTO numero = new numeroDTO();
        numero.setNumero(service.getTelefonoUsuario(username));


        return numero;
    }
    

}
