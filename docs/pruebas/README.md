# Verificación Java sin dependencias

Esta comprobación adicional no sustituye JUnit ni las pruebas de Spring Boot. Usa las clases reales Rol y Secretos y revisa 18 condiciones. Desde la raíz, con JDK 21:

```powershell
New-Item -ItemType Directory -Force .release-local/java-check | Out-Null
javac -encoding UTF-8 -d .release-local/java-check backend/tiotec-backend/src/main/java/com/example/tiotec_backend/acceso/Rol.java backend/tiotec-backend/src/main/java/com/example/tiotec_backend/acceso/Secretos.java docs/pruebas/VerificarLogicaJava.java
java -cp .release-local/java-check com.example.tiotec_backend.acceso.VerificarLogicaJava
```

Evidencia de ejecución: [logica-java.txt](../../entrega/evidencia/revision-final/logica-java.txt).

## Verificación HTTP alternativa en Python

Con Python 3 y ambos procesos Spring Boot activos usando H2 en memoria, desde la raíz:

```powershell
python docs/pruebas/verificar_servicios.py --clave-demo DemoTiotec8
```

Ejecuta las mismas 35 comprobaciones que el script PowerShell. La evidencia nueva se encuentra en [validación backend](../../entrega/evidencia/revision-final/validacion-backend-20261217/README.md).
