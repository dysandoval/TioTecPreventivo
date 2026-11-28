package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.model.Perfil;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/perfiles")
@CrossOrigin(origins = "*")
public class PerfilController {

    private final PerfilRepository perfilRepository;

    public PerfilController(PerfilRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    @GetMapping
    public List<Perfil> listarPerfiles() {
        return perfilRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Perfil> obtenerPerfil(@PathVariable Long id) {
        return perfilRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Perfil> crearPerfil(
            @Valid @RequestBody Perfil perfil
    ) {
        Perfil perfilGuardado = perfilRepository.save(perfil);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(perfilGuardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Perfil> actualizarPerfil(
            @PathVariable Long id,
            @Valid @RequestBody Perfil datos
    ) {
        return perfilRepository.findById(id)
                .map(perfil -> {
                    perfil.setNombre(datos.getNombre());
                    perfil.setNivelExperiencia(datos.getNivelExperiencia());

                    Perfil actualizado = perfilRepository.save(perfil);
                    return ResponseEntity.ok(actualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPerfil(@PathVariable Long id) {
        if (!perfilRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        perfilRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}