package com.example.tiotec_backend.controller;

import com.example.tiotec_backend.acceso.Identidad;
import com.example.tiotec_backend.acceso.Rol;
import com.example.tiotec_backend.model.Evaluacion;
import com.example.tiotec_backend.model.Perfil;
import com.example.tiotec_backend.repository.DispositivoRepository;
import com.example.tiotec_backend.repository.EvaluacionRepository;
import com.example.tiotec_backend.repository.PerfilRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ControladoresPreventivosTest {
    private PerfilRepository perfiles;
    private DispositivoRepository dispositivos;
    private EvaluacionRepository evaluaciones;
    private PerfilController perfilController;
    private EvaluacionController evaluacionController;

    @BeforeEach
    void preparar() {
        perfiles = mock(PerfilRepository.class);
        dispositivos = mock(DispositivoRepository.class);
        evaluaciones = mock(EvaluacionRepository.class);
        perfilController = new PerfilController(perfiles, dispositivos, evaluaciones);
        evaluacionController = new EvaluacionController(evaluaciones, perfiles, dispositivos);
        Perfil perfil = new Perfil("Perfil de prueba", "Inicial");
        perfil.setCuentaId(7L);
        when(perfiles.findById(1L)).thenReturn(Optional.of(perfil));
        when(perfiles.bloquear(1L)).thenReturn(Optional.of(perfil));
    }

    private Identidad actor(long id, Rol rol) {
        return new Identidad(id, "Prueba", "prueba", rol, "espacio-prueba");
    }

    @Test
    void auditorNoPuedeCrearPerfil() {
        var error = assertThrows(ResponseStatusException.class, () ->
                perfilController.crear(actor(7L, Rol.AUDITOR),
                        new PerfilController.Datos("Nombre", "Inicial")));
        assertEquals(403, error.getStatusCode().value());
        verify(perfiles, never()).save(any(Perfil.class));
    }

    @Test
    void participanteNoPuedeLeerPerfilAjeno() {
        var error = assertThrows(ResponseStatusException.class, () ->
                perfilController.obtener(actor(8L, Rol.PARTICIPANTE), 1L));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void noSeEliminaPerfilConDispositivosVinculados() {
        when(dispositivos.existsByPerfilId(1L)).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () ->
                perfilController.eliminar(actor(7L, Rol.PARTICIPANTE), 1L));
        assertEquals(409, error.getStatusCode().value());
        verify(perfiles, never()).delete(any(Perfil.class));
    }

    @Test
    void evaluacionRechazaUnDispositivoDeOtroPerfil() {
        when(dispositivos.existsByIdAndPerfilId(3L, 1L)).thenReturn(false);
        var error = assertThrows(ResponseStatusException.class, () ->
                evaluacionController.crear(actor(7L, Rol.PARTICIPANTE),
                        new EvaluacionController.Datos(1L, 3L, 3, "Recomendación")));
        assertEquals(400, error.getStatusCode().value());
        verify(evaluaciones, never()).save(any(Evaluacion.class));
    }

    @Test
    void servidorCalculaRiesgoEnLosLimitesDelPuntaje() {
        when(dispositivos.existsByIdAndPerfilId(3L, 1L)).thenReturn(true);
        when(evaluaciones.save(any(Evaluacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        String[] esperado = {"Riesgo alto", "Riesgo alto", "Riesgo alto",
                "Riesgo medio", "Riesgo medio", "Riesgo bajo", "Riesgo bajo"};
        for (int puntaje = 0; puntaje <= 6; puntaje++) {
            Evaluacion resultado = evaluacionController.crear(actor(7L, Rol.PARTICIPANTE),
                    new EvaluacionController.Datos(1L, 3L, puntaje, "Recomendación"));
            assertEquals(esperado[puntaje], resultado.getNivelRiesgo());
            assertEquals(puntaje, resultado.getRespuestasSeguras());
        }
    }
}
