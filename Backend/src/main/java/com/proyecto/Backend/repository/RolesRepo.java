package com.proyecto.Backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;

public interface RolesRepo extends JpaRepository<RolesModel, Integer> {
    List<RolesModel> findByEstado(Integer estado);
    
    // Corregido a 'rol' y 'codr'
    @Query(value = "SELECT * FROM rol WHERE codr = :codr", nativeQuery = true)
    RolesModel findByIdrol(@Param("codr") Integer codr);
    @Query("SELECT DISTINCT m FROM MenuModel m JOIN m.roles r LEFT JOIN FETCH m.procesos WHERE r.codr = :codr")
    List<MenuModel> getMenus(@Param("codr") Integer codr);
}