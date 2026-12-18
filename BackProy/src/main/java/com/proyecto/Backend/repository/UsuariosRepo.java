package com.proyecto.Backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;

import com.proyecto.Backend.models.Usuario;

public interface UsuariosRepo extends JpaRepository<Usuario, String> {

    /**
     * El filtro JWT necesita las autoridades después de que termina esta
     * consulta. Por eso los roles deben cargarse junto con el usuario y no
     * quedar como una colección lazy sin sesión de Hibernate.
     */
    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByPersona_Codper(Integer codper);

    @Query(value = "SELECT r.codr, r.nombre, r.estado FROM rol r INNER JOIN rolusu ru ON r.codr = ru.codr WHERE ru.login = :username", nativeQuery = true)
    List findByUsernameNative(@Param("username") String username);
    

    
}
