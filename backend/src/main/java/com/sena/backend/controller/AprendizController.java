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

import com.sena.backend.model.Aprendiz;
import com.sena.backend.repository.AprendizRepository;
import com.sena.backend.repository.MatriculaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aprendices")
public class AprendizController {

    private final AprendizRepository aprendizRepository;
    private final MatriculaRepository matriculaRepository;

    public AprendizController(
            AprendizRepository aprendizRepository,
            MatriculaRepository matriculaRepository) {
        this.aprendizRepository = aprendizRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Aprendiz>> listar() {
        return ResponseEntity.ok(aprendizRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Aprendiz>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(aprendizRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(aprendizRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aprendiz> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarAprendizO404(id));
    }

    @PostMapping
    public ResponseEntity<Aprendiz> crear(@Valid @RequestBody Aprendiz aprendiz) {
        normalizarCampos(aprendiz);
        if (aprendizRepository.existsByDocumento(aprendiz.getDocumento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un aprendiz registrado con el documento " + aprendiz.getDocumento()
            );
        }
        aprendiz.setId(null);
        Aprendiz guardado = aprendizRepository.save(aprendiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aprendiz> actualizar(@PathVariable Long id, @Valid @RequestBody Aprendiz datos) {
        Aprendiz existente = buscarAprendizO404(id);
        normalizarCampos(datos);

        if (aprendizRepository.existsByDocumentoAndIdNot(datos.getDocumento(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro aprendiz con el documento " + datos.getDocumento()
            );
        }

        existente.setDocumento(datos.getDocumento());
        existente.setNombres(datos.getNombres());
        existente.setApellidos(datos.getApellidos());
        existente.setCorreo(datos.getCorreo());
        existente.setTelefono(datos.getTelefono());
        existente.setFechaNacimiento(datos.getFechaNacimiento());
        existente.setCiudad(datos.getCiudad());
        existente.setEstado(datos.getEstado());

        return ResponseEntity.ok(aprendizRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Aprendiz> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Aprendiz existente = buscarAprendizO404(id);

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
                    "El estado debe ser una cadena de texto ('Activo' o 'Inactivo')"
            );
        }

        String nuevoEstado = estadoStr.trim();
        if (!"Activo".equals(nuevoEstado) && !"Inactivo".equals(nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado debe ser 'Activo' o 'Inactivo'"
            );
        }

        existente.setEstado(nuevoEstado);
        return ResponseEntity.ok(aprendizRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Aprendiz existente = buscarAprendizO404(id);
        existente.setEstado("Inactivo");
        aprendizRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Aprendiz desactivado correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", "Inactivo");
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Aprendiz buscarAprendizO404(Long id) {
        return aprendizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Aprendiz no encontrado con ID " + id
                ));
    }

    private void normalizarCampos(Aprendiz aprendiz) {
        aprendiz.setDocumento(aprendiz.getDocumento().trim());
        aprendiz.setNombres(aprendiz.getNombres().trim());
        aprendiz.setApellidos(aprendiz.getApellidos().trim());
        aprendiz.setCorreo(aprendiz.getCorreo().trim());
        aprendiz.setTelefono(aprendiz.getTelefono().trim());
        aprendiz.setCiudad(aprendiz.getCiudad().trim());
        aprendiz.setEstado(aprendiz.getEstado().trim());
    }
}
