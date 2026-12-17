package com.example.tiotec_backend.acceso;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecretosTest {
    @Test
    void claveCorrectaCoincideYClaveIncorrectaSeRechaza() {
        String clave = "ClaveDePrueba-8";
        String hash = Secretos.clave(clave);
        assertTrue(Secretos.coincide(clave, hash));
        assertFalse(Secretos.coincide("OtraClave", hash));
        assertFalse(hash.contains(clave));
    }

    @Test
    void unaMismaClaveRecibeSalesDistintas() {
        String primero = Secretos.clave("ClaveDePrueba-8");
        String segundo = Secretos.clave("ClaveDePrueba-8");
        assertNotEquals(primero, segundo);
        assertTrue(Secretos.coincide("ClaveDePrueba-8", primero));
        assertTrue(Secretos.coincide("ClaveDePrueba-8", segundo));
    }

    @Test
    void tokenTieneLongitudYFormatoEsperado() {
        String primero = Secretos.aleatorio(32);
        String segundo = Secretos.aleatorio(32);
        assertTrue(primero.matches("[0-9a-f]{64}"));
        assertNotEquals(primero, segundo);
    }
}
