package com.proyecto.Backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.Backend.models.MenuModel;
import com.proyecto.Backend.models.RolesModel;

public interface RolesRepo extends JpaRepository<RolesModel, Integer> {
    
    // Corregido a 'rol' y 'codr'
    @Query(value = "SELECT * FROM rol WHERE codr = :codr", nativeQuery = true)
    RolesModel findByIdrol(@Param("codr") Integer codr);
    // Corregido a 'rolmenu'
    @Query(value = "select m.* from rolmenu rm inner join menu m ON rm.codm = m.codm WHERE rm.codr = :codr", nativeQuery = true)
    List<MenuModel> getMenus(@Param("codr") Integer codr);
}