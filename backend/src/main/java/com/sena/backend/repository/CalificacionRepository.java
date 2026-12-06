package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Calificacion;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    List<Calificacion> findAllByOrderByIdAsc();

    boolean existsByMatriculaId(Long matriculaId);

    @Query("SELECT c FROM Calificacion c WHERE "
            + "LOWER(c.matricula.aprendiz.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.matricula.aprendiz.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.matricula.curso.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.observacion) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY c.id ASC")
    List<Calificacion> buscarPorTexto(@Param("texto") String texto);
}
