# Cierre de entrega — DSY1105 · Equipo 8

Pablo Díaz y Dylan Sandoval · TíoTec Preventivo

## Archivos y carpetas

- `app/`: Android (Kotlin, Compose, Room, Retrofit).
- `backend/tiotec-backend/`: Spring Boot (perfiles Cuentas y Preventivo, código y pruebas).
- `docs/`: guía de defensa, procedimientos de pruebas y esta lista de cierre.
- `entrega/evidencia/`: evidencia original de emulador, APK, cobertura y HTTP.
- `entrega/evidencia/revision-final/`: logs de la revisión y comprobaciones Java independientes.
- `entrega/TioTecPreventivo-Equipo8-APK-original.apk`: APK firmado recibido, **anterior a los cambios de esta revisión**; conservado fuera del repositorio.
- `entrega/TioTecPreventivo-Equipo8.apk`: nombre reservado para el APK nuevo, que se producirá mediante la compilación y firma del README.
- `entrega/firma-privada/`: ubicación local de la llave académica recuperada del ZIP privado (no publicar).

## Estado de las issues

| Issue | Trabajo realizado / verificación pendiente |
|---|---|
| #3 | Tarjetas CISA muestran nombre, CVE, proveedor, producto, fecha, resumen, acción, prioridad y contexto ransomware. CISA KEV no contiene CVSS, por lo que su severidad se indica como no informada en lugar de inventarla. El equipo confirmó que la aplicación actualizada funciona; falta comprobar la pantalla específica y, si se requiere CVSS numérico, se necesita una fuente adicional. |
| #4 | Se añadieron 12 casos JUnit (roles, hash, token, permisos, integridad y cálculo del riesgo). Las 18 comprobaciones Java independientes se ejecutan sin Spring; JUnit/Maven: 13 pruebas aprobadas, incluidos los 12 casos nuevos. [Evidencia](../entrega/evidencia/revision-final/validacion-backend-20261217/README.md). |
| #6 | El APK original está firmado y tiene evidencia de emulador. Pendiente regenerar el APK con el código nuevo, verificar firma e instalarlo en un teléfono físico. |
| #16 | Registro, sesión, recuperación y cuatro roles implementados; las comprobaciones HTTP de backend pasaron. |
| #17 | CRUD Android y Room implementados; las comprobaciones HTTP de CRUD pasaron. Falta repetir las pruebas instrumentadas de Android. |
| #18 | Evidencia previa: 95,04 % de cobertura de líneas de lógica, 20 pruebas unitarias y 2 instrumentadas. Reejecutar Gradle en la versión revisada. |
| #19 | README, guía de defensa, documentación de pruebas y cierre organizados. Enlace a [Tablero TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp) incorporado. Código y documentación incluidos en este commit; pendiente la entrega y evidencia de la recompilación. |

La publicación de la revisión incluye los archivos fuente y evidencia. Cerrar issues solamente después de la verificación indicada.

## Procedimiento en el PC antes de entregar

### 1. Backend (JDK 21)

En PowerShell, desde la raíz del proyecto:

```powershell
cd backend/tiotec-backend
.\mvnw.cmd clean verify
```

Comprueba que las pruebas JUnit terminan con cero fallos. Los resultados quedan en `target/surefire-reports/`. Abre dos terminales en esta misma carpeta:

Terminal 1:
```powershell
$env:TIOTEC_DEMO_PASSWORD = 'DemoTiotec8'
java -jar target/tiotec-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=cuentas
```

Terminal 2:
```powershell
java -jar target/tiotec-backend-0.0.1-SNAPSHOT.jar
```

### 2. Android (JDK 25, SDK 37)

Abre la raíz del proyecto en Android Studio; espera la sincronización. Desde la raíz:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica
adb devices -l
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
.\gradlew.bat :app:connectedDebugAndroidTest
pwsh -File docs/verificar-servicios.ps1 -ClaveDemo 'DemoTiotec8'
```

Verifica que Gradle termina en BUILD SUCCESSFUL, que los dos servicios responden y la cobertura de lógica alcanza al menos 80 %. Guarda los resultados nuevos en una carpeta de evidencia con fecha, sin sobrescribir reportes históricos.

### 3. Firma APK final

Extrae el ZIP privado de firma dentro de la raíz del proyecto. Sigue el apartado Firma e instalación de README.md para generar, verificar y copiar el APK. No confundas el APK original con el nuevo. Debe existir el archivo final y pasar la verificación de firma.

### 4. Validación real (por un integrante)

Conecta un teléfono Android con depuración USB autorizada. Si hay más de un dispositivo, usa `adb -s SERIAL` en todos los comandos. Mantén los dos servicios activos.

```powershell
adb devices -l
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
adb install -r entrega/TioTecPreventivo-Equipo8.apk
```

Si aparece conflicto de firma, usa un teléfono sin la instalación debug anterior; desinstalar borra sus datos locales. Abre TíoTec y registra el resultado de:

- [ ] Instalación y apertura sin excepciones.
- [ ] Registro, validación de campos e inicio/cierre de sesión.
- [ ] Crear, editar y eliminar un registro de prueba (evaluación antes que dispositivo; dispositivo antes que perfil).
- [ ] Cámara, galería y notificación programada; permisos correctos.
- [ ] Historial Room y avance del checklist.
- [ ] CISA: aparece nombre, CVE, fecha, prioridad, descripción y acción.
- [ ] Auditor: no puede editar ni eliminar datos remotos.
- [ ] Guarda capturas reales y fecha/modelo del teléfono (sin IMEI ni datos personales).

### 5. GitHub y AVA

Confirma que el plazo sigue habilitado. Copia el proyecto revisado en el clon Git real, preservando `.git` y el historial. Excluye `entrega/firma-privada/`, contraseñas, caches, builds y bases de datos locales. El enlace auténtico de [Tablero TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp) ya está incorporado en README. Revisa `git status` y el listado de lo que quedará publicado antes de confirmar. No alteres el historial ni inventes contribuciones. Publica el APK final verificado y cierra las issues confirmadas. Un integrante sube el proyecto grupal en AVA y cada uno completa su formulario individual.

No edites GitHub después del plazo: el encargo indica penalización de 1,0.
