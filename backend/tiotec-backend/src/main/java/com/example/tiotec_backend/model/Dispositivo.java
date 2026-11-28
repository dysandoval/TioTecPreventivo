package com.example.tiotec_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Dispositivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El perfil es obligatorio.")
    private Long perfilId;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres.")
    private String nombre;

    @NotBlank(message = "El tipo de dispositivo es obligatorio.")
    private String tipo;

    @NotBlank(message = "El sistema operativo es obligatorio.")
    private String sistemaOperativo;

    public Dispositivo() {
    }

    public Dispositivo(
            Long perfilId,
            String nombre,
            String tipo,
            String sistemaOperativo
    ) {
        this.perfilId = perfilId;
        this.nombre = nombre;
        this.tipo = tipo;
        this.sistemaOperativo = sistemaOperativo;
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        this.sistemaOperativo = sistemaOperativo;
    }
}
