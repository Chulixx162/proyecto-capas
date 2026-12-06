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

import com.sena.backend.model.Instructor;
import com.sena.backend.repository.CursoRepository;
import com.sena.backend.repository.InstructorRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/instructores")
public class InstructorController {

    private final InstructorRepository instructorRepository;
    private final CursoRepository cursoRepository;

    public InstructorController(
            InstructorRepository instructorRepository,
            CursoRepository cursoRepository) {
        this.instructorRepository = instructorRepository;
        this.cursoRepository = cursoRepository;
    }

    @GetMapping
    public ResponseEntity<List<Instructor>> listar() {
        return ResponseEntity.ok(instructorRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Instructor>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(instructorRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(instructorRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Instructor> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarInstructorO404(id));
    }

    @PostMapping
    public ResponseEntity<Instructor> crear(@Valid @RequestBody Instructor instructor) {
        normalizarCampos(instructor);
        if (instructorRepository.existsByDocumento(instructor.getDocumento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un instructor con el documento " + instructor.getDocumento()
            );
        }
        if (instructorRepository.existsByCorreoIgnoreCase(instructor.getCorreo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un instructor con el correo " + instructor.getCorreo()
            );
        }
        instructor.setId(null);
        Instructor guardado = instructorRepository.save(instructor);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Instructor> actualizar(@PathVariable Long id, @Valid @RequestBody Instructor datos) {
        Instructor existente = buscarInstructorO404(id);
        normalizarCampos(datos);

        if (instructorRepository.existsByDocumentoAndIdNot(datos.getDocumento(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro instructor con el documento " + datos.getDocumento()
            );
        }
        if (instructorRepository.existsByCorreoIgnoreCaseAndIdNot(datos.getCorreo(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro instructor con el correo " + datos.getCorreo()
            );
        }

        existente.setDocumento(datos.getDocumento());
        existente.setNombres(datos.getNombres());
        existente.setApellidos(datos.getApellidos());
        existente.setCorreo(datos.getCorreo());
        existente.setEspecialidad(datos.getEspecialidad());
        existente.setEstado(datos.getEstado());

        return ResponseEntity.ok(instructorRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Instructor> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Instructor existente = buscarInstructorO404(id);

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
        return ResponseEntity.ok(instructorRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Instructor existente = buscarInstructorO404(id);
        existente.setEstado(false);
        instructorRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Instructor desactivado correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", false);
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Instructor buscarInstructorO404(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Instructor no encontrado con ID " + id
                ));
    }

    private void normalizarCampos(Instructor instructor) {
        instructor.setDocumento(instructor.getDocumento().trim());
        instructor.setNombres(instructor.getNombres().trim());
        instructor.setApellidos(instructor.getApellidos().trim());
        instructor.setCorreo(instructor.getCorreo().trim().toLowerCase());
        instructor.setEspecialidad(instructor.getEspecialidad().trim());
    }
}
