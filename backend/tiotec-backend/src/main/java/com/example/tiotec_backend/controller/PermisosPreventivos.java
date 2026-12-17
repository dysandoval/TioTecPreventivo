package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.acceso.Identidad;
import com.example.tiotec_backend.model.Perfil;
import com.example.tiotec_backend.repository.PerfilRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class PermisosPreventivos {
    private PermisosPreventivos() {}

    static boolean visible(Identidad actor, Perfil perfil) {
        return actor.rol().puedeConsultarTodo() || Long.valueOf(actor.id()).equals(perfil.getCuentaId());
    }

    static Perfil leer(Identidad actor, PerfilRepository perfiles, Long id) {
        return perfiles.findById(id).filter(perfil -> visible(actor, perfil))
                .orElseThrow(PermisosPreventivos::ausente);
    }

    static Perfil bloquear(Identidad actor, PerfilRepository perfiles, Long id) {
        return perfiles.bloquear(id).filter(perfil -> visible(actor, perfil))
                .orElseThrow(PermisosPreventivos::ausente);
    }

    static Perfil editar(Identidad actor, PerfilRepository perfiles, Long id) {
        Perfil perfil = bloquear(actor, perfiles, id);
        exigir(actor.rol().puedeEditar(perfil.getCuentaId(), actor.id()));
        return perfil;
    }

    static void eliminar(Identidad actor, Perfil perfil) {
        exigir(actor.rol().puedeEliminar(perfil.getCuentaId(), actor.id()));
    }

    static void exigir(boolean permitido) {
        if (!permitido) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu rol no permite esta operación.");
    }

    static ResponseStatusException ausente() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "El registro no está disponible.");
    }
}
