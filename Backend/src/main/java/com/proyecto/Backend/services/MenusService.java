package com.proyecto.Backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.repository.MenuRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenusService {
    
    private final MenuRepo menurepo;

    public List<MenuModel> get(){
        return menurepo.findAll();
    }
    public MenuModel getById(int id){
        return menurepo.findById(id).orElse(null);
    }

    public List<ProcesosModel> getProcesos(int codm){
        return menurepo.getProc(codm);
    }
}
