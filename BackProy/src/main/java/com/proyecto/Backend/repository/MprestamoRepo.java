package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

import com.proyecto.Backend.models.MprestamoModel;

public interface MprestamoRepo extends JpaRepository<MprestamoModel, Integer> {
    List<MprestamoModel> findByUsuario_Username(String username);
    Optional<MprestamoModel> findByCodpAndUsuario_Username(Integer codp, String username);
}
