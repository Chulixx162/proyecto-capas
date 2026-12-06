package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findAllByOrderByIdAsc();

    boolean existsByInstructorId(Long instructorId);

    @Query("SELECT c FROM Curso c WHERE "
            + "LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.estado) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.instructor.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(c.instructor.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY c.id ASC")
    List<Curso> buscarPorTexto(@Param("texto") String texto);
}
