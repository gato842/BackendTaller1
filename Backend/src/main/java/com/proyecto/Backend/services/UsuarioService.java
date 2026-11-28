package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.Backend.models.Dto.RolDto;
import com.proyecto.Backend.models.PersonaModel;
import com.proyecto.Backend.models.Usuario;
import com.proyecto.Backend.repository.PersonaRepo;
import com.proyecto.Backend.repository.TelefonosRepo;
import com.proyecto.Backend.repository.UsuariosRepo;

@Service
public class UsuarioService {

    @Autowired
    private UsuariosRepo usuarioRepo;

    @Autowired 
    private PersonaRepo personaRepo;

    @Autowired
    private TelefonosRepo telefonosRepo;

    @Transactional(readOnly = true)
    public List<RolDto> getRolesPorUsuario(String username) {
        Usuario usuario = usuarioRepo.findById(username).orElse(null);
        if (usuario == null || usuario.getRoles() == null) {
            return List.of();
        }

        return usuario.getRoles().stream()
                .filter(rol -> rol.getEstado() != null && rol.getEstado() == 1)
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
            return null; 
        }

        PersonaModel persona = personaRepo.findById(usuario.getPersona().getCodper()).orElse(null);
        if (persona == null || persona.getDatos() == null) {
            return null;
        }

        return persona.getDatos().getCi();
    }
    public Integer getTelefonoUsuario(String username) {
        Usuario usuario = usuarioRepo.findById(username).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return null;
        }

        var telefono = telefonosRepo
                .findFirstByPersona_CodperOrderByNumeroAsc(usuario.getPersona().getCodper());
        return telefono != null ? telefono.getNumero() : null;
    }
}