package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Matricula;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findAllByOrderByIdAsc();

    boolean existsByAprendizId(Long aprendizId);

    boolean existsByCursoId(Long cursoId);

    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM Matricula m "
            + "WHERE m.aprendiz.id = :aprendizId AND m.curso.id = :cursoId AND m.estado = :estado")
    boolean existsByAprendizIdAndCursoIdAndEstado(
            @Param("aprendizId") Long aprendizId,
            @Param("cursoId") Long cursoId,
            @Param("estado") String estado);

    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM Matricula m "
            + "WHERE m.aprendiz.id = :aprendizId AND m.curso.id = :cursoId AND m.estado = :estado AND m.id <> :id")
    boolean existsByAprendizIdAndCursoIdAndEstadoAndIdNot(
            @Param("aprendizId") Long aprendizId,
            @Param("cursoId") Long cursoId,
            @Param("estado") String estado,
            @Param("id") Long id);

    @Query("SELECT m FROM Matricula m WHERE "
            + "LOWER(m.aprendiz.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(m.aprendiz.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(m.aprendiz.documento) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(m.curso.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(m.estado) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY m.id ASC")
    List<Matricula> buscarPorTexto(@Param("texto") String texto);
}
