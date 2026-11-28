package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.model.Evaluacion;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.EvaluacionRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evaluaciones")
@CrossOrigin(origins = "*")
public class EvaluacionController {

    private final EvaluacionRepository evaluacionRepository;
    private final PerfilRepository perfilRepository;
    private final DispositivoRepository dispositivoRepository;

    public EvaluacionController(
            EvaluacionRepository evaluacionRepository,
            PerfilRepository perfilRepository,
            DispositivoRepository dispositivoRepository
    ) {
        this.evaluacionRepository = evaluacionRepository;
        this.perfilRepository = perfilRepository;
        this.dispositivoRepository = dispositivoRepository;
    }

    @GetMapping
    public List<Evaluacion> listarEvaluaciones() {
        return evaluacionRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Evaluacion> obtenerEvaluacion(
            @PathVariable Long id
    ) {
        return evaluacionRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/perfil/{perfilId}")
    public List<Evaluacion> listarPorPerfil(
            @PathVariable Long perfilId
    ) {
        return evaluacionRepository.findByPerfilId(perfilId);
    }

    @GetMapping("/dispositivo/{dispositivoId}")
    public List<Evaluacion> listarPorDispositivo(
            @PathVariable Long dispositivoId
    ) {
        return evaluacionRepository.findByDispositivoId(dispositivoId);
    }

    @PostMapping
    public ResponseEntity<?> crearEvaluacion(
            @Valid @RequestBody Evaluacion evaluacion
    ) {
        String error = validarRelaciones(evaluacion);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        Evaluacion guardada = evaluacionRepository.save(evaluacion);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEvaluacion(
            @PathVariable Long id,
            @Valid @RequestBody Evaluacion datos
    ) {
        String error = validarRelaciones(datos);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        return evaluacionRepository.findById(id)
                .map(evaluacion -> {
                    evaluacion.setPerfilId(datos.getPerfilId());
                    evaluacion.setDispositivoId(datos.getDispositivoId());
                    evaluacion.setNivelRiesgo(datos.getNivelRiesgo());
                    evaluacion.setRespuestasSeguras(
                            datos.getRespuestasSeguras()
                    );
                    evaluacion.setRecomendaciones(
                            datos.getRecomendaciones()
                    );

                    return ResponseEntity.ok(
                            evaluacionRepository.save(evaluacion)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEvaluacion(
            @PathVariable Long id
    ) {
        if (!evaluacionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        evaluacionRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private String validarRelaciones(Evaluacion evaluacion) {
        if (!perfilRepository.existsById(evaluacion.getPerfilId())) {
            return "El perfil indicado no existe.";
        }

        if (!dispositivoRepository.existsById(
                evaluacion.getDispositivoId()
        )) {
            return "El dispositivo indicado no existe.";
        }

        return null;
    }
}