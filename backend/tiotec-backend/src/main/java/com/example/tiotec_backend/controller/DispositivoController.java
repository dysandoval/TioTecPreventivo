package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.model.Dispositivo;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dispositivos")
@CrossOrigin(origins = "*")
public class DispositivoController {

    private final DispositivoRepository dispositivoRepository;
    private final PerfilRepository perfilRepository;

    public DispositivoController(
            DispositivoRepository dispositivoRepository,
            PerfilRepository perfilRepository
    ) {
        this.dispositivoRepository = dispositivoRepository;
        this.perfilRepository = perfilRepository;
    }

    @GetMapping
    public List<Dispositivo> listarDispositivos() {
        return dispositivoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dispositivo> obtenerDispositivo(
            @PathVariable Long id
    ) {
        return dispositivoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/perfil/{perfilId}")
    public List<Dispositivo> listarPorPerfil(
            @PathVariable Long perfilId
    ) {
        return dispositivoRepository.findByPerfilId(perfilId);
    }

    @PostMapping
    public ResponseEntity<?> crearDispositivo(
            @Valid @RequestBody Dispositivo dispositivo
    ) {
        if (!perfilRepository.existsById(dispositivo.getPerfilId())) {
            return ResponseEntity.badRequest()
                    .body("El perfil indicado no existe.");
        }

        Dispositivo guardado = dispositivoRepository.save(dispositivo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarDispositivo(
            @PathVariable Long id,
            @Valid @RequestBody Dispositivo datos
    ) {
        if (!perfilRepository.existsById(datos.getPerfilId())) {
            return ResponseEntity.badRequest()
                    .body("El perfil indicado no existe.");
        }

        return dispositivoRepository.findById(id)
                .map(dispositivo -> {
                    dispositivo.setPerfilId(datos.getPerfilId());
                    dispositivo.setNombre(datos.getNombre());
                    dispositivo.setTipo(datos.getTipo());
                    dispositivo.setSistemaOperativo(
                            datos.getSistemaOperativo()
                    );

                    return ResponseEntity.ok(
                            dispositivoRepository.save(dispositivo)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDispositivo(
            @PathVariable Long id
    ) {
        if (!dispositivoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        dispositivoRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}