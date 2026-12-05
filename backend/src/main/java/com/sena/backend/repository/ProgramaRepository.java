package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Programa;

public interface ProgramaRepository extends JpaRepository<Programa, Long> {

    List<Programa> findAllByOrderByIdAsc();

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    @Query("SELECT p FROM Programa p WHERE "
            + "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(p.nivel) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY p.id ASC")
    List<Programa> buscarPorTexto(@Param("texto") String texto);
}
