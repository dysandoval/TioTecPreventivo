package com.example.tiotec_backend.acceso;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@Profile("!cuentas")
public class AccesoPreventivo implements WebMvcConfigurer, HandlerInterceptor {
    public static final String ACTOR = "actorTiotec";
    private final RestClient cuentas;

    public AccesoPreventivo(@Value("${tiotec.cuentas.url:http://127.0.0.1:8081}") String url) {
        var cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(Duration.ofSeconds(4));
        cuentas = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this).addPathPatterns(
                "/perfiles", "/perfiles/**", "/dispositivos", "/dispositivos/**",
                "/evaluaciones", "/evaluaciones/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest solicitud, HttpServletResponse respuesta, Object destino) {
        String encabezado = solicitud.getHeader(HttpHeaders.AUTHORIZATION);
        if (encabezado == null || !encabezado.matches("Bearer [0-9a-f]{64}")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión.");
        }
        try {
            Identidad actor = cuentas.get().uri("/cuentas/me")
                    .header(HttpHeaders.AUTHORIZATION, encabezado).retrieve().body(Identidad.class);
            if (actor == null || actor.rol() == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Servicio de cuentas no disponible.");
            }
            solicitud.setAttribute(ACTOR, actor);
            return true;
        } catch (RestClientResponseException error) {
            if (error.getStatusCode().value() == 401) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión ha caducado.");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Servicio de cuentas no disponible.");
        } catch (ResourceAccessException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Servicio de cuentas no disponible.");
        }
    }
}
