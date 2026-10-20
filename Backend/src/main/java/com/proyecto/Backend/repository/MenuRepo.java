package com.proyecto.Backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.ProcesosModel;

public interface MenuRepo extends JpaRepository<MenuModel, Integer> {
    
    @Query (value = "select m.* from menu m, procesos p where m.codm = :codm and p.codp = m.codp", nativeQuery = true)
    List<ProcesosModel> getProc(int codm);

    

}
