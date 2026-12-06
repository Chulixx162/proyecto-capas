package com.sena.backend.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

import com.sena.backend.model.Calificacion;
import com.sena.backend.model.Matricula;
import com.sena.backend.repository.CalificacionRepository;
import com.sena.backend.repository.MatriculaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/calificaciones")
public class CalificacionController {

    private final CalificacionRepository calificacionRepository;
    private final MatriculaRepository matriculaRepository;

    public CalificacionController(
            CalificacionRepository calificacionRepository,
            MatriculaRepository matriculaRepository) {
        this.calificacionRepository = calificacionRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Calificacion>> listar() {
        return ResponseEntity.ok(calificacionRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Calificacion>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(calificacionRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(calificacionRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Calificacion> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarCalificacionO404(id));
    }

    @PostMapping
    public ResponseEntity<Calificacion> crear(@Valid @RequestBody Calificacion calificacion) {
        Matricula matricula = buscarMatriculaValida(calificacion.getMatriculaId());
        calificacion.setId(null);
        calificacion.setMatricula(matricula);
        calificacion.setNota(redondearNota(calificacion.getNota()));
        calificacion.setObservacion(calificacion.getObservacion().trim());

        Calificacion guardada = calificacionRepository.save(calificacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Calificacion> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Calificacion datos) {
        Calificacion existente = buscarCalificacionO404(id);
        Matricula matricula = buscarMatriculaValida(datos.getMatriculaId());

        existente.setMatricula(matricula);
        existente.setNota(redondearNota(datos.getNota()));
        existente.setObservacion(datos.getObservacion().trim());
        existente.setFecha(datos.getFecha());
        if (datos.getEstado() != null) {
            existente.setEstado(datos.getEstado());
        }

        return ResponseEntity.ok(calificacionRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Calificacion> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Calificacion existente = buscarCalificacionO404(id);

        if (!cambios.containsKey("estado")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar el campo 'estado' para la actualización parcial"
            );
        }

        Object rawEstado = cambios.get("estado");
        if (!(rawEstado instanceof Boolean nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El campo 'estado' debe ser booleano (true o false)"
            );
        }

        existente.setEstado(nuevoEstado);
        return ResponseEntity.ok(calificacionRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Calificacion existente = buscarCalificacionO404(id);
        existente.setEstado(false);
        calificacionRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Calificación desactivada correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", false);
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Calificacion buscarCalificacionO404(Long id) {
        return calificacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Calificación no encontrada con ID " + id
                ));
    }

    private Matricula buscarMatriculaValida(Long matriculaId) {
        return matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La matrícula seleccionada no existe."
                ));
    }

    private Double redondearNota(Double nota) {
        return Math.round(nota * 100.0) / 100.0;
    }
}
