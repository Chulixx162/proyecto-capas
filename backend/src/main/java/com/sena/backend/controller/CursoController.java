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

import com.sena.backend.model.Curso;
import com.sena.backend.model.Instructor;
import com.sena.backend.repository.CursoRepository;
import com.sena.backend.repository.InstructorRepository;
import com.sena.backend.repository.MatriculaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "Disponible", "En curso", "Finalizado", "Inactivo"
    );

    private final CursoRepository cursoRepository;
    private final InstructorRepository instructorRepository;
    private final MatriculaRepository matriculaRepository;

    public CursoController(
            CursoRepository cursoRepository,
            InstructorRepository instructorRepository,
            MatriculaRepository matriculaRepository) {
        this.cursoRepository = cursoRepository;
        this.instructorRepository = instructorRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Curso>> listar() {
        return ResponseEntity.ok(cursoRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Curso>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(cursoRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(cursoRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarCursoO404(id));
    }

    @PostMapping
    public ResponseEntity<Curso> crear(@Valid @RequestBody Curso curso) {
        normalizarCampos(curso);
        validarEstado(curso.getEstado());
        Instructor instructor = buscarInstructorValido(curso.getInstructorId());
        curso.setId(null);
        curso.setInstructor(instructor);
        Curso guardado = cursoRepository.save(curso);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> actualizar(@PathVariable Long id, @Valid @RequestBody Curso datos) {
        Curso existente = buscarCursoO404(id);
        normalizarCampos(datos);
        validarEstado(datos.getEstado());
        Instructor instructor = buscarInstructorValido(datos.getInstructorId());

        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setHoras(datos.getHoras());
        existente.setInstructor(instructor);
        existente.setEstado(datos.getEstado());

        return ResponseEntity.ok(cursoRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Curso> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Curso existente = buscarCursoO404(id);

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
        existente.setEstado(nuevoEstado);
        return ResponseEntity.ok(cursoRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Curso existente = buscarCursoO404(id);
        existente.setEstado("Inactivo");
        cursoRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Curso desactivado correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", "Inactivo");
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Curso buscarCursoO404(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Curso no encontrado con ID " + id
                ));
    }

    private Instructor buscarInstructorValido(Long instructorId) {
        return instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El instructor seleccionado no existe."
                ));
    }

    private void validarEstado(String estado) {
        if (!ESTADOS_VALIDOS.contains(estado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado debe ser 'Disponible', 'En curso', 'Finalizado' o 'Inactivo'"
            );
        }
    }

    private void normalizarCampos(Curso curso) {
        curso.setNombre(curso.getNombre().trim());
        curso.setDescripcion(curso.getDescripcion().trim());
        curso.setEstado(curso.getEstado().trim());
    }
}
