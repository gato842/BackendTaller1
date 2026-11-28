package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import com.proyecto.Backend.models.Ddevol;

public interface DdevolRepo extends JpaRepository<Ddevol, Integer> {
    List<Ddevol> findByMdevol_Codd(Integer codd);
}
