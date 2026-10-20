package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;
import com.proyecto.Backend.repository.RolesRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class RolesService {

    private final RolesRepo rolrepo;

    public List<RolesModel> get(){
        return rolrepo.findAll() ;
    }

    public RolesModel getById(int id){
        return rolrepo.findById(id).orElse(null);
    } 
    public List<MenuModel> getMenusRol(int idrol){
        return rolrepo.getMenus(idrol);
    }

    public List getMenus(int idrol){
        RolesModel rol = rolrepo.findById(idrol).orElse(null);
        if (rol == null|| rol.getMenus() == null) {
            return List.of(); // o lanzar una excepción, según tu preferencia
        }

        
        return rol.getMenus().stream()
                .map(MenuModel::getNombre)
                .toList();
    }
}
