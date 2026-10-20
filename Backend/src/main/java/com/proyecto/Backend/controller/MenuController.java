package com.proyecto.Backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.ProcesosModel;
import com.proyecto.Backend.services.MenusService;




@RestController
@RequestMapping("/menu")
public class MenuController {
    
    @Autowired
    private MenusService menusService;

    @GetMapping("/")
    public List<MenuModel> getMenus() {
        return menusService.get();
    }
    
    @GetMapping("/{id}")
    public MenuModel getMenu(@PathVariable Integer id) {
        return menusService.getById(id);
    }
    @GetMapping("/{param}")
    public List<ProcesosModel> getMepro(@PathVariable Integer param) {
        return menusService.getProcesos(param);
    }
    
    

}
