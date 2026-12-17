package com.example.tiotec_backend.acceso;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolTest {
    @Test
    void participanteSoloPuedeModificarSusRegistros() {
        assertTrue(Rol.PARTICIPANTE.puedeCrear());
        assertFalse(Rol.PARTICIPANTE.puedeConsultarTodo());
        assertTrue(Rol.PARTICIPANTE.puedeEditar(7L, 7L));
        assertFalse(Rol.PARTICIPANTE.puedeEditar(8L, 7L));
        assertTrue(Rol.PARTICIPANTE.puedeEliminar(7L, 7L));
        assertFalse(Rol.PARTICIPANTE.puedeEliminar(null, 7L));
    }

    @Test
    void asesorPuedeEditarPeroNoEliminar() {
        assertTrue(Rol.ASESOR.puedeCrear());
        assertTrue(Rol.ASESOR.puedeConsultarTodo());
        assertTrue(Rol.ASESOR.puedeEditar(8L, 7L));
        assertFalse(Rol.ASESOR.puedeEliminar(7L, 7L));
    }

    @Test
    void auditorEsDeSoloLectura() {
        assertFalse(Rol.AUDITOR.puedeCrear());
        assertTrue(Rol.AUDITOR.puedeConsultarTodo());
        assertFalse(Rol.AUDITOR.puedeEditar(7L, 7L));
        assertFalse(Rol.AUDITOR.puedeEliminar(7L, 7L));
    }

    @Test
    void administradorTieneAccesoCompleto() {
        assertTrue(Rol.ADMINISTRADOR.puedeCrear());
        assertTrue(Rol.ADMINISTRADOR.puedeConsultarTodo());
        assertTrue(Rol.ADMINISTRADOR.puedeEditar(8L, 7L));
        assertTrue(Rol.ADMINISTRADOR.puedeEliminar(8L, 7L));
    }
}
