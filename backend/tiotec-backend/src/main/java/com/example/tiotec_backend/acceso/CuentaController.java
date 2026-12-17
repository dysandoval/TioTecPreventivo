package com.example.tiotec_backend.acceso;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cuentas")
@Profile("cuentas")
class CuentaController {
    private static final String USUARIO = "[A-Za-z0-9._-]{3,30}";
    private static final String NOMBRE = "(?s)\\s*\\S.{1,78}\\S\\s*";

    record Registro(@NotNull @Pattern(regexp = USUARIO) String usuario,
                    @NotNull @Pattern(regexp = NOMBRE) String nombre,
                    @NotNull @Size(min = 8, max = 72) String clave) {}

    record Entrada(@NotNull @Pattern(regexp = USUARIO) String usuario,
                   @NotNull @Size(min = 8, max = 72) String clave) {}

    record Restablecer(@NotNull @Pattern(regexp = USUARIO) String usuario,
                       @NotNull @Pattern(regexp = "[0-9A-Fa-f]{32}") String codigo,
                       @NotNull @Size(min = 8, max = 72) String clave) {}

    record Edicion(@NotNull @Pattern(regexp = NOMBRE) String nombre) {}

    private final CuentaService servicio;

    CuentaController(CuentaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    CuentaService.Acceso registrar(@Valid @RequestBody Registro datos) {
        return servicio.registrar(datos.usuario(), datos.nombre(), datos.clave());
    }

    @PostMapping("/sesion")
    CuentaService.Acceso entrar(@Valid @RequestBody Entrada datos) {
        return servicio.entrar(datos.usuario(), datos.clave());
    }

    @DeleteMapping("/sesion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void salir(@RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacion) {
        servicio.salir(autorizacion);
    }

    @PostMapping("/recuperacion")
    CuentaService.Recuperacion recuperar(@Valid @RequestBody Restablecer datos) {
        return servicio.recuperar(datos.usuario(), datos.codigo(), datos.clave());
    }

    @GetMapping("/me")
    Identidad consultar(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorizacion) {
        return servicio.autenticar(autorizacion).identidad();
    }

    @PutMapping("/me")
    Identidad editar(@RequestHeader(HttpHeaders.AUTHORIZATION) String autorizacion,
                     @Valid @RequestBody Edicion datos) {
        return servicio.editar(autorizacion, datos.nombre());
    }

    @Bean
    ApplicationRunner cuentasDemo(Environment entorno) {
        return argumentos -> {
            String clave = entorno.getProperty("tiotec.demo.password");
            if (clave != null && clave.length() >= 8 && clave.length() <= 72) servicio.prepararDemo(clave);
        };
    }
}
