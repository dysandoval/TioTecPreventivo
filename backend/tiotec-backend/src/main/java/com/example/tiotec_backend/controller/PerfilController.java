package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.acceso.Identidad;
import com.example.tiotec_backend.model.Perfil;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.EvaluacionRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.example.tiotec_backend.acceso.AccesoPreventivo.ACTOR;

@RestController
@RequestMapping("/perfiles")
@Profile("!cuentas")
public class PerfilController {
    record Datos(@NotBlank @Size(min = 3, max = 80) String nombre,
                 @NotBlank @Size(max = 80) String nivelExperiencia) {}

    private final PerfilRepository perfiles;
    private final DispositivoRepository dispositivos;
    private final EvaluacionRepository evaluaciones;

    public PerfilController(PerfilRepository perfiles, DispositivoRepository dispositivos,
                            EvaluacionRepository evaluaciones) {
        this.perfiles = perfiles;
        this.dispositivos = dispositivos;
        this.evaluaciones = evaluaciones;
    }

    @GetMapping
    public List<Perfil> listar(@RequestAttribute(ACTOR) Identidad actor) {
        return actor.rol().puedeConsultarTodo() ? perfiles.findAll() : perfiles.findByCuentaId(actor.id());
    }

    @GetMapping("/{id}")
    public Perfil obtener(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        return PermisosPreventivos.leer(actor, perfiles, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Perfil crear(@RequestAttribute(ACTOR) Identidad actor, @Valid @RequestBody Datos datos) {
        PermisosPreventivos.exigir(actor.rol().puedeCrear());
        Perfil perfil = new Perfil(datos.nombre().trim(), datos.nivelExperiencia().trim());
        perfil.setCuentaId(actor.id());
        return perfiles.save(perfil);
    }

    @PutMapping("/{id}")
    @Transactional
    public Perfil actualizar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id,
                             @Valid @RequestBody Datos datos) {
        Perfil perfil = PermisosPreventivos.editar(actor, perfiles, id);
        perfil.setNombre(datos.nombre().trim());
        perfil.setNivelExperiencia(datos.nivelExperiencia().trim());
        return perfil;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@RequestAttribute(ACTOR) Identidad actor, @PathVariable Long id) {
        Perfil perfil = PermisosPreventivos.bloquear(actor, perfiles, id);
        PermisosPreventivos.eliminar(actor, perfil);
        if (dispositivos.existsByPerfilId(id) || evaluaciones.existsByPerfilId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Elimina primero las evaluaciones y dispositivos del perfil.");
        }
        perfiles.delete(perfil);
    }
}
