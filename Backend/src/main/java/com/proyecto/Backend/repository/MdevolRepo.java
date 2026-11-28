package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

import com.proyecto.Backend.models.MdevolModel;

public interface MdevolRepo extends JpaRepository<MdevolModel, Integer> {
    List<MdevolModel> findByUsuario_Username(String username);
    List<MdevolModel> findByUsuario_UsernameAndEstado(String username, Integer estado);
    Optional<MdevolModel> findByCoddAndUsuario_Username(Integer codd, String username);
}
