package com.example.tiotec_backend.acceso;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Profile("cuentas")
class CuentaService {
    private record Sesion(long cuentaId, Instant vence) {}

    record Acceso(String token, Identidad cuenta, String codigoRecuperacion) {}

    record Recuperacion(String codigoRecuperacion) {}

    private final CuentaRepository cuentas;
    private final ConcurrentMap<String, Sesion> sesiones = new ConcurrentHashMap<>();
    private final String hashSimulado = Secretos.clave(Secretos.aleatorio(32));

    CuentaService(CuentaRepository cuentas) {
        this.cuentas = cuentas;
    }

    Acceso registrar(String usuario, String nombre, String clave) {
        String codigo = Secretos.aleatorio(16);
        return abrir(crear(usuario, nombre, clave, Rol.PARTICIPANTE, codigo), codigo);
    }

    void prepararDemo(String clave) {
        for (Rol rol : Rol.values()) {
            String usuario = rol.name().toLowerCase(Locale.ROOT);
            if (cuentas.findByUsuario(usuario).isEmpty()) {
                crear(usuario, rol.name(), clave, rol, Secretos.aleatorio(16));
            }
        }
    }

    private Cuenta crear(String usuario, String nombre, String clave, Rol rol, String codigo) {
        Cuenta cuenta = new Cuenta();
        cuenta.usuario = normalizar(usuario);
        cuenta.nombre = nombre.trim();
        cuenta.rol = rol;
        cuenta.claveHash = Secretos.clave(clave);
        cuenta.recuperacionHash = Secretos.clave(codigo);
        try {
            return cuentas.saveAndFlush(cuenta);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe.");
        }
    }

    @Transactional
    Acceso entrar(String usuario, String clave) {
        Cuenta cuenta = cuentas.buscarParaActualizar(normalizar(usuario)).orElse(null);
        if (!Secretos.coincide(clave, cuenta == null ? hashSimulado : cuenta.claveHash) || cuenta == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos.");
        }
        return abrir(cuenta, null);
    }

    @Transactional
    Recuperacion recuperar(String usuario, String codigo, String clave) {
        Cuenta cuenta = cuentas.buscarParaActualizar(normalizar(usuario)).orElse(null);
        if (!Secretos.coincide(normalizar(codigo), cuenta == null ? hashSimulado : cuenta.recuperacionHash)
                || cuenta == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o código incorrectos.");
        }
        String nuevo = Secretos.aleatorio(16);
        cuenta.recuperacionHash = Secretos.clave(nuevo);
        cuenta.claveHash = Secretos.clave(clave);
        cuentas.saveAndFlush(cuenta);
        sesiones.entrySet().removeIf(entrada -> entrada.getValue().cuentaId() == cuenta.id);
        return new Recuperacion(nuevo);
    }

    @Transactional
    Identidad editar(String autorizacion, String nombre) {
        Cuenta cuenta = autenticar(autorizacion);
        cuenta.nombre = nombre.trim();
        return cuenta.identidad();
    }

    Cuenta autenticar(String autorizacion) {
        String token = token(autorizacion);
        Sesion sesion = sesiones.get(token);
        if (sesion == null || !sesion.vence().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión ha caducado.");
        }
        return cuentas.findById(sesion.cuentaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    void salir(String autorizacion) {
        sesiones.remove(token(autorizacion));
    }

    private Acceso abrir(Cuenta cuenta, String codigo) {
        Instant ahora = Instant.now();
        sesiones.entrySet().removeIf(entrada -> !entrada.getValue().vence().isAfter(ahora));
        String token = Secretos.aleatorio(32);
        sesiones.put(token, new Sesion(cuenta.id, ahora.plusSeconds(8 * 60 * 60)));
        return new Acceso(token, cuenta.identidad(), codigo);
    }

    private String token(String autorizacion) {
        if (autorizacion == null || !autorizacion.matches("Bearer [0-9a-f]{64}")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión.");
        }
        return autorizacion.substring(7);
    }

    private static String normalizar(String valor) {
        return valor.trim().toLowerCase(Locale.ROOT);
    }
}
