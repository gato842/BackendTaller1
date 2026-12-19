package com.proyecto.Backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

import com.proyecto.Backend.models.Dprestamo;

public interface DprestamoRepo extends JpaRepository<Dprestamo, Integer> {
    Optional<Dprestamo> findByMprestamo_CodpAndEjemplar_CodinvAndEstado(
            Integer codp, Integer codinv, Integer estado);
    List<Dprestamo> findByMprestamo_Codp(Integer codp);
    List<Dprestamo> findByMprestamo_CodpAndEstado(Integer codp, Integer estado);
}
