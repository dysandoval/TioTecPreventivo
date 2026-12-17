package com.example.tiotec_backend.acceso;

public class VerificarLogicaJava {
    private static int comprobaciones = 0;
    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        comprobaciones++;
        System.out.println("OK - " + mensaje);
    }
    public static void main(String[] args) {
        comprobar(Rol.PARTICIPANTE.puedeCrear(), "Participante crea");
        comprobar(!Rol.PARTICIPANTE.puedeConsultarTodo(), "Participante consulta solo propios");
        comprobar(Rol.PARTICIPANTE.puedeEditar(7L, 7L), "Participante edita propio");
        comprobar(!Rol.PARTICIPANTE.puedeEditar(8L, 7L), "Participante no edita ajeno");
        comprobar(Rol.PARTICIPANTE.puedeEliminar(7L, 7L), "Participante elimina propio");
        comprobar(!Rol.PARTICIPANTE.puedeEliminar(null, 7L), "Participante no elimina sin propietario");
        comprobar(Rol.ASESOR.puedeCrear() && Rol.ASESOR.puedeConsultarTodo(), "Asesor crea y consulta");
        comprobar(Rol.ASESOR.puedeEditar(8L, 7L), "Asesor edita ajeno");
        comprobar(!Rol.ASESOR.puedeEliminar(7L, 7L), "Asesor no elimina");
        comprobar(Rol.AUDITOR.puedeConsultarTodo() && !Rol.AUDITOR.puedeCrear(), "Auditor consulta sin crear");
        comprobar(!Rol.AUDITOR.puedeEditar(7L, 7L) && !Rol.AUDITOR.puedeEliminar(7L, 7L), "Auditor no modifica");
        comprobar(Rol.ADMINISTRADOR.puedeCrear() && Rol.ADMINISTRADOR.puedeConsultarTodo(), "Admin crea y consulta");
        comprobar(Rol.ADMINISTRADOR.puedeEditar(8L, 7L) && Rol.ADMINISTRADOR.puedeEliminar(8L, 7L), "Admin modifica");
        String primero = Secretos.clave("ClaveDePrueba-8");
        String segundo = Secretos.clave("ClaveDePrueba-8");
        comprobar(Secretos.coincide("ClaveDePrueba-8", primero), "PBKDF2 acepta clave correcta");
        comprobar(!Secretos.coincide("OtraClave", primero), "PBKDF2 rechaza clave incorrecta");
        comprobar(!primero.equals(segundo) && Secretos.coincide("ClaveDePrueba-8", segundo), "Sales distintas para misma clave");
        comprobar(!primero.contains("ClaveDePrueba-8"), "Hash no contiene clave en texto");
        String token = Secretos.aleatorio(32);
        comprobar(token.matches("[0-9a-f]{64}") && !token.equals(Secretos.aleatorio(32)), "Token formato y aleatoriedad");
        System.out.println("Comprobaciones Java independientes aprobadas: " + comprobaciones);
    }
}
