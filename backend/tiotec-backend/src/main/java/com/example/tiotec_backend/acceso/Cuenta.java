package com.example.tiotec_backend.acceso;

import jakarta.persistence.*;

@Entity
@Table(name = "cuentas")
public class Cuenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String usuario;

    @Column(nullable = false, unique = true)
    String espacioLocal = java.util.UUID.randomUUID().toString();

    @Column(nullable = false)
    String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Rol rol;

    @Column(nullable = false)
    String claveHash;

    @Column(nullable = false)
    String recuperacionHash;

    protected Cuenta() {}

    Identidad identidad() {
        return new Identidad(id, nombre, usuario, rol, espacioLocal);
    }
}
