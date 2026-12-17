package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.acceso.Identidad;
import com.example.tiotec_backend.model.Dispositivo;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.EvaluacionRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/dispositivos")
@Profile("!cuentas")
public class DispositivoController {
    record Datos(@NotNull Long perfilId,
                 @NotBlank @Size(min = 3, max = 80) String nombre,
                 @NotBlank @Size(max = 80) String tipo,
                 @NotBlank @Size(max = 80) String sistemaOperativo) {}

    private final DispositivoRepository dispositivos;
    private final PerfilRepository perfiles;
    private final EvaluacionRepository evaluaciones;

    public DispositivoController(DispositivoRepository dispositivos, PerfilRepository perfiles,
                                 EvaluacionRepository evaluaciones) {
        this.dispositivos = dispositivos;
        this.perfiles = perfiles;
        this.evaluaciones = evaluaciones;
    }

    @GetMapping
    public List<Dispositivo> listarTodos(@RequestAttribute(ACTOR) Identidad actor) {
        if (actor.rol().puedeConsultarTodo()) return dispositivos.findAll();
        List<Long> ids = perfiles.findByCuentaId(actor.id()).stream().map(perfil -> perfil.getId()).toList();
        return ids.isEmpty() ? List.of() : dispositivos.findByPerfilIdIn(ids);
    }

    @GetMapping("/{id}")
    public Dispositivo obtener(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        Dispositivo equipo = buscar(id);
        PermisosPreventivos.leer(actor, perfiles, equipo.getPerfilId());
        return equipo;
    }

    @GetMapping("/perfil/{perfilId}")
    public List<Dispositivo> listar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long perfilId) {
        PermisosPreventivos.leer(actor, perfiles, perfilId);
        return dispositivos.findByPerfilId(perfilId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Dispositivo crear(@RequestAttribute(ACTOR) Identidad actor, @Valid @RequestBody Datos datos) {
        PermisosPreventivos.editar(actor, perfiles, datos.perfilId());
        return dispositivos.save(new Dispositivo(datos.perfilId(), datos.nombre().trim(),
                datos.tipo().trim(), datos.sistemaOperativo().trim()));
    }

    @PutMapping("/{id}")
    @Transactional
    public Dispositivo actualizar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id,
                                  @Valid @RequestBody Datos datos) {
        PermisosPreventivos.editar(actor, perfiles, datos.perfilId());
        Dispositivo equipo = buscar(id);
        if (!equipo.getPerfilId().equals(datos.perfilId())) throw PermisosPreventivos.ausente();
        equipo.setNombre(datos.nombre().trim());
        equipo.setTipo(datos.tipo().trim());
        equipo.setSistemaOperativo(datos.sistemaOperativo().trim());
        return equipo;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        Long perfilId = buscar(id).getPerfilId();
        PermisosPreventivos.eliminar(actor, PermisosPreventivos.bloquear(actor, perfiles, perfilId));
        if (evaluaciones.existsByDispositivoId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Elimina primero las evaluaciones del dispositivo.");
        }
        dispositivos.deleteById(id);
    }

    private Dispositivo buscar(Long id) {
        return dispositivos.findById(id).orElseThrow(PermisosPreventivos::ausente);
    }
}
