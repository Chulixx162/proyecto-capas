package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Aprendiz;

public interface AprendizRepository extends JpaRepository<Aprendiz, Long> {

    List<Aprendiz> findAllByOrderByIdAsc();

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Long id);

    @Query("SELECT a FROM Aprendiz a WHERE "
            + "LOWER(a.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(a.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(a.documento) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY a.id ASC")
    List<Aprendiz> buscarPorTexto(@Param("texto") String texto);
}
