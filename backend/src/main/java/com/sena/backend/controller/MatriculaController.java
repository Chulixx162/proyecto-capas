package com.sena.backend.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sena.backend.model.Aprendiz;
import com.sena.backend.model.Curso;
import com.sena.backend.model.Matricula;
import com.sena.backend.repository.AprendizRepository;
import com.sena.backend.repository.CalificacionRepository;
import com.sena.backend.repository.CursoRepository;
import com.sena.backend.repository.MatriculaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "Matriculado", "Retirado", "Finalizado", "Inactivo"
    );

    private final MatriculaRepository matriculaRepository;
    private final AprendizRepository aprendizRepository;
    private final CursoRepository cursoRepository;
    private final CalificacionRepository calificacionRepository;

    public MatriculaController(
            MatriculaRepository matriculaRepository,
            AprendizRepository aprendizRepository,
            CursoRepository cursoRepository,
            CalificacionRepository calificacionRepository) {
        this.matriculaRepository = matriculaRepository;
        this.aprendizRepository = aprendizRepository;
        this.cursoRepository = cursoRepository;
        this.calificacionRepository = calificacionRepository;
    }

    @GetMapping
    public ResponseEntity<List<Matricula>> listar() {
        return ResponseEntity.ok(matriculaRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Matricula>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(matriculaRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(matriculaRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Matricula> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarMatriculaO404(id));
    }

    @PostMapping
    public ResponseEntity<Matricula> crear(@Valid @RequestBody Matricula matricula) {
        matricula.setEstado(matricula.getEstado().trim());
        validarEstado(matricula.getEstado());

        Aprendiz aprendiz = buscarAprendizValido(matricula.getAprendizId());
        Curso curso = buscarCursoValido(matricula.getCursoId());

        if ("Matriculado".equals(matricula.getEstado())
                && matriculaRepository.existsByAprendizIdAndCursoIdAndEstado(
                        aprendiz.getId(), curso.getId(), "Matriculado")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El aprendiz ya tiene una matrícula activa en este curso."
            );
        }

        matricula.setId(null);
        matricula.setAprendiz(aprendiz);
        matricula.setCurso(curso);
        Matricula guardada = matriculaRepository.save(matricula);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Matricula> actualizar(@PathVariable Long id, @Valid @RequestBody Matricula datos) {
        Matricula existente = buscarMatriculaO404(id);
        datos.setEstado(datos.getEstado().trim());
        validarEstado(datos.getEstado());

        Aprendiz aprendiz = buscarAprendizValido(datos.getAprendizId());
        Curso curso = buscarCursoValido(datos.getCursoId());

        if ("Matriculado".equals(datos.getEstado())
                && matriculaRepository.existsByAprendizIdAndCursoIdAndEstadoAndIdNot(
                        aprendiz.getId(), curso.getId(), "Matriculado", id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El aprendiz ya tiene una matrícula activa en este curso."
            );
        }

        existente.setAprendiz(aprendiz);
        existente.setCurso(curso);
        existente.setFechaMatricula(datos.getFechaMatricula());
        existente.setEstado(datos.getEstado());

        return ResponseEntity.ok(matriculaRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Matricula> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Matricula existente = buscarMatriculaO404(id);

        if (!cambios.containsKey("estado")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar el campo 'estado' para la actualización parcial"
            );
        }

        Object rawEstado = cambios.get("estado");
        if (!(rawEstado instanceof String estadoStr)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El campo 'estado' debe ser una cadena de texto"
            );
        }

        String nuevoEstado = estadoStr.trim();
        validarEstado(nuevoEstado);

        if ("Matriculado".equals(nuevoEstado)
                && matriculaRepository.existsByAprendizIdAndCursoIdAndEstadoAndIdNot(
                        existente.getAprendizId(), existente.getCursoId(), "Matriculado", id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El aprendiz ya tiene una matrícula activa en este curso."
            );
        }

        existente.setEstado(nuevoEstado);
        return ResponseEntity.ok(matriculaRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Matricula existente = buscarMatriculaO404(id);
        existente.setEstado("Inactivo");
        matriculaRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Matrícula desactivada correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", "Inactivo");
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Matricula buscarMatriculaO404(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Matrícula no encontrada con ID " + id
                ));
    }

    private Aprendiz buscarAprendizValido(Long aprendizId) {
        return aprendizRepository.findById(aprendizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El aprendiz seleccionado no existe."
                ));
    }

    private Curso buscarCursoValido(Long cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El curso seleccionado no existe."
                ));
    }

    private void validarEstado(String estado) {
        if (!ESTADOS_VALIDOS.contains(estado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado debe ser 'Matriculado', 'Retirado', 'Finalizado' o 'Inactivo'"
            );
        }
    }
}
