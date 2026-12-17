# Verificación Java sin dependencias

Esta comprobación adicional no sustituye JUnit ni las pruebas de Spring Boot. Usa las clases reales Rol y Secretos y revisa 18 condiciones. Desde la raíz, con JDK 21:

```powershell
New-Item -ItemType Directory -Force .release-local/java-check | Out-Null
javac -encoding UTF-8 -d .release-local/java-check backend/tiotec-backend/src/main/java/com/example/tiotec_backend/acceso/Rol.java backend/tiotec-backend/src/main/java/com/example/tiotec_backend/acceso/Secretos.java docs/pruebas/VerificarLogicaJava.java
java -cp .release-local/java-check com.example.tiotec_backend.acceso.VerificarLogicaJava
```

Evidencia de ejecución: [logica-java.txt](../../entrega/evidencia/revision-final/logica-java.txt).
