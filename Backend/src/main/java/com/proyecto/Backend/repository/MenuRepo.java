package com.proyecto.Backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.ProcesosModel;

public interface MenuRepo extends JpaRepository<MenuModel, Integer> {

    @Query("SELECT DISTINCT m FROM MenuModel m LEFT JOIN FETCH m.procesos")
    List<MenuModel> findAllWithProcesos();

    @Query("SELECT DISTINCT m FROM MenuModel m LEFT JOIN FETCH m.procesos WHERE m.codm = :codm")
    Optional<MenuModel> findByIdWithProcesos(@Param("codm") Integer codm);
    
    @Query("SELECT DISTINCT p FROM MenuModel m JOIN m.procesos p WHERE m.codm = :codm")
    List<ProcesosModel> getProc(@Param("codm") Integer codm);

    

}
