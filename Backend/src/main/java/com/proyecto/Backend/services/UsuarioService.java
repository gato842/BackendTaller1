package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.proyecto.Backend.models.Dto.RolDto;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

@Service
public class UsuarioService {

    @Autowired
    private UsuariosRepo usuarioRepo;

    @Autowired 
    private PersonaRepo personaRepo;

    public List getRolesPorUsuario(String username) {
        Usuario usuario = usuarioRepo.findById(username).orElse(null);
        if (usuario == null || usuario.getRoles() == null) {
            return List.of();
        }

        return usuario.getRoles().stream()
                .map(rol -> new RolDto(rol.getCodr(), rol.getNombre(), rol.getEstado()))
                .toList();
    }

    public String getNombreUsuario(String username) {
        Usuario usuario = usuarioRepo.findById(username).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return "Sin Asignar";
        }
        return usuario.getPersona().getNombre()+" "+usuario.getPersona().getAp()+" "+usuario.getPersona().getAm();
    }
    
    public Integer getCiUsuario(String username) {
        Usuario usuario = usuarioRepo.findById(username).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return null; // o 0 si prefieres número
        }

        PersonaModel persona = personaRepo.findById(usuario.getPersona().getCodper()).orElse(null);
        if (persona == null || persona.getDatos() == null) {
            return null;
        }

        return persona.getDatos().getCi();
    }
}