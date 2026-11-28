package com.example.tiotec_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El perfil es obligatorio.")
    private Long perfilId;

    @NotNull(message = "El dispositivo es obligatorio.")
    private Long dispositivoId;

    @NotBlank(message = "El nivel de riesgo es obligatorio.")
    private String nivelRiesgo;

    @Min(value = 0, message = "Las respuestas seguras no pueden ser negativas.")
    private int respuestasSeguras;

    @Lob
    private String recomendaciones;

    public Evaluacion() {
    }

    public Evaluacion(
            Long perfilId,
            Long dispositivoId,
            String nivelRiesgo,
            int respuestasSeguras,
            String recomendaciones
    ) {
        this.perfilId = perfilId;
        this.dispositivoId = dispositivoId;
        this.nivelRiesgo = nivelRiesgo;
        this.respuestasSeguras = respuestasSeguras;
        this.recomendaciones = recomendaciones;
    }

    public Long getId() {
        return id;
    }

    public Long getPerfilId() {
        return perfilId;
    }

    public void setPerfilId(Long perfilId) {
        this.perfilId = perfilId;
    }

    public Long getDispositivoId() {
        return dispositivoId;
    }

    public void setDispositivoId(Long dispositivoId) {
        this.dispositivoId = dispositivoId;
    }

    public String getNivelRiesgo() {
        return nivelRiesgo;
    }

    public void setNivelRiesgo(String nivelRiesgo) {
        this.nivelRiesgo = nivelRiesgo;
    }

    public int getRespuestasSeguras() {
        return respuestasSeguras;
    }

    public void setRespuestasSeguras(int respuestasSeguras) {
        this.respuestasSeguras = respuestasSeguras;
    }

    public String getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }
}