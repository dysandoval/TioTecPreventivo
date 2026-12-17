package com.example.tiotec_backend.acceso;

public enum Rol {
    PARTICIPANTE, ASESOR, AUDITOR, ADMINISTRADOR;

    public boolean puedeCrear() { return this != AUDITOR; }

    public boolean puedeConsultarTodo() { return this != PARTICIPANTE; }

    public boolean puedeEditar(Long propietario, long cuentaId) {
        return this == ADMINISTRADOR || this == ASESOR
                || (this == PARTICIPANTE && Long.valueOf(cuentaId).equals(propietario));
    }

    public boolean puedeEliminar(Long propietario, long cuentaId) {
        return this == ADMINISTRADOR
                || (this == PARTICIPANTE && Long.valueOf(cuentaId).equals(propietario));
    }
}
