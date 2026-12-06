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

import com.sena.backend.model.Programa;
import com.sena.backend.repository.ProgramaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/programas")
public class ProgramaController {

    private final ProgramaRepository programaRepository;

    public ProgramaController(ProgramaRepository programaRepository) {
        this.programaRepository = programaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Programa>> listar() {
        return ResponseEntity.ok(programaRepository.findAllByOrderByIdAsc());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Programa>> buscar(
            @RequestParam(name = "texto", required = false, defaultValue = "") String texto) {
        String filtro = texto.trim();
        if (filtro.isEmpty()) {
            return ResponseEntity.ok(programaRepository.findAllByOrderByIdAsc());
        }
        return ResponseEntity.ok(programaRepository.buscarPorTexto(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Programa> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarProgramaO404(id));
    }

    @PostMapping
    public ResponseEntity<Programa> crear(@Valid @RequestBody Programa programa) {
        normalizarCampos(programa);
        if (programaRepository.existsByCodigo(programa.getCodigo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un programa registrado con el código " + programa.getCodigo()
            );
        }
        programa.setId(null);
        Programa guardado = programaRepository.save(programa);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Programa> actualizar(@PathVariable Long id, @Valid @RequestBody Programa datos) {
        Programa existente = buscarProgramaO404(id);
        normalizarCampos(datos);

        if (programaRepository.existsByCodigoAndIdNot(datos.getCodigo(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro programa con el código " + datos.getCodigo()
            );
        }

        existente.setNombre(datos.getNombre());
        existente.setCodigo(datos.getCodigo());
        existente.setNivel(datos.getNivel());
        existente.setDuracion(datos.getDuracion());
        existente.setEstado(datos.getEstado());

        return ResponseEntity.ok(programaRepository.save(existente));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Programa> actualizarParcial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> cambios) {
        Programa existente = buscarProgramaO404(id);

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
        return ResponseEntity.ok(programaRepository.save(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
        Programa existente = buscarProgramaO404(id);
        existente.setEstado(false);
        programaRepository.save(existente);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("message", "Programa desactivado correctamente (Soft Delete)");
        respuesta.put("id", id);
        respuesta.put("estado", false);
        respuesta.put("softDelete", true);
        return ResponseEntity.ok(respuesta);
    }

    private Programa buscarProgramaO404(Long id) {
        return programaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Programa no encontrado con ID " + id
                ));
    }

    private void normalizarCampos(Programa programa) {
        programa.setNombre(programa.getNombre().trim());
        programa.setCodigo(programa.getCodigo().trim());
        programa.setNivel(programa.getNivel().trim());
    }
}
