package com.sena.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.backend.model.Instructor;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    List<Instructor> findAllByOrderByIdAsc();

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Long id);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    @Query("SELECT i FROM Instructor i WHERE "
            + "LOWER(i.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(i.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(i.documento) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
            + "LOWER(i.especialidad) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY i.id ASC")
    List<Instructor> buscarPorTexto(@Param("texto") String texto);
}
