package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.acceso.Identidad;
import com.example.tiotec_backend.model.Evaluacion;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.EvaluacionRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.example.tiotec_backend.acceso.AccesoPreventivo.ACTOR;

@RestController
@RequestMapping("/evaluaciones")
@Profile("!cuentas")
public class EvaluacionController {
    record Datos(@NotNull Long perfilId, @NotNull Long dispositivoId,
                 @NotNull @Min(0) @Max(6) Integer respuestasSeguras,
                 @NotNull @Size(max = 6000) String recomendaciones) {}

    private final EvaluacionRepository evaluaciones;
    private final PerfilRepository perfiles;
    private final DispositivoRepository dispositivos;

    public EvaluacionController(EvaluacionRepository evaluaciones, PerfilRepository perfiles,
                                DispositivoRepository dispositivos) {
        this.evaluaciones = evaluaciones;
        this.perfiles = perfiles;
        this.dispositivos = dispositivos;
    }

    @GetMapping
    public List<Evaluacion> listarTodos(@RequestAttribute(ACTOR) Identidad actor) {
        if (actor.rol().puedeConsultarTodo()) return evaluaciones.findAll();
        List<Long> ids = perfiles.findByCuentaId(actor.id()).stream().map(perfil -> perfil.getId()).toList();
        return ids.isEmpty() ? List.of() : evaluaciones.findByPerfilIdIn(ids);
    }

    @GetMapping("/dispositivo/{dispositivoId}")
    public List<Evaluacion> listarPorDispositivo(@RequestAttribute(ACTOR) Identidad actor,
                                                 @PathVariable Long dispositivoId) {
        var equipo = dispositivos.findById(dispositivoId).orElseThrow(PermisosPreventivos::ausente);
        PermisosPreventivos.leer(actor, perfiles, equipo.getPerfilId());
        return evaluaciones.findByDispositivoId(dispositivoId);
    }

    @GetMapping("/{id}")
    public Evaluacion obtener(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        Evaluacion resultado = buscar(id);
        PermisosPreventivos.leer(actor, perfiles, resultado.getPerfilId());
        return resultado;
    }

    @GetMapping("/perfil/{perfilId}")
    public List<Evaluacion> listar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long perfilId) {
        PermisosPreventivos.leer(actor, perfiles, perfilId);
        return evaluaciones.findByPerfilId(perfilId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Evaluacion crear(@RequestAttribute(ACTOR) Identidad actor, @Valid @RequestBody Datos datos) {
        validar(actor, datos);
        Evaluacion resultado = new Evaluacion(datos.perfilId(), datos.dispositivoId(),
                riesgo(datos.respuestasSeguras()), datos.respuestasSeguras(), datos.recomendaciones());
        return evaluaciones.save(resultado);
    }

    @PutMapping("/{id}")
    @Transactional
    public Evaluacion actualizar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id,
                                 @Valid @RequestBody Datos datos) {
        validar(actor, datos);
        Evaluacion resultado = buscar(id);
        if (!resultado.getPerfilId().equals(datos.perfilId())
                || !resultado.getDispositivoId().equals(datos.dispositivoId())) throw PermisosPreventivos.ausente();
        resultado.setRespuestasSeguras(datos.respuestasSeguras());
        resultado.setNivelRiesgo(riesgo(datos.respuestasSeguras()));
        resultado.setRecomendaciones(datos.recomendaciones());
        return resultado;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        Long perfilId = buscar(id).getPerfilId();
        PermisosPreventivos.eliminar(actor, PermisosPreventivos.bloquear(actor, perfiles, perfilId));
        evaluaciones.deleteById(id);
    }

    private Evaluacion buscar(Long id) {
        return evaluaciones.findById(id).orElseThrow(PermisosPreventivos::ausente);
    }

    private void validar(Identidad actor, Datos datos) {
        PermisosPreventivos.editar(actor, perfiles, datos.perfilId());
        if (!dispositivos.existsByIdAndPerfilId(datos.dispositivoId(), datos.perfilId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El dispositivo no pertenece al perfil.");
        }
    }

    private String riesgo(int seguras) {
        if (seguras <= 2) return "Riesgo alto";
        if (seguras <= 4) return "Riesgo medio";
        return "Riesgo bajo";
    }
}
