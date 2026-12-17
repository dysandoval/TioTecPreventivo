# TíoTec Preventivo

**DSY1105 · Equipo 8 · Pablo Diaz y Dylan Sandoval**

Aplicación Android para que personas con distintos niveles de experiencia digital evalúen sus hábitos y reciban recomendaciones concretas. El diagnóstico usa seis preguntas y entrega un checklist según las respuestas.

## Estado de esta revisión

El código fuente de la revisión 1.1 (versionCode 2) incorpora una ampliación de las tarjetas CISA y 12 nuevas pruebas JUnit para Spring Boot. El APK original y los reportes históricos se conservan como evidencia de la versión anterior; no contienen estas modificaciones. Para ubicar y modificar pantallas, botones o formularios, descarga la [Guía rápida de TíoTec](docs/Guia-Rapida-TioTecPreventivo.docx). Consulta [Cierre de entrega](docs/Cierre-de-entrega.md) antes de entregar. La compilación completa de la revisión y la prueba en un teléfono físico siguen pendientes.

## Funcionalidades

- Registro, inicio y cierre de sesión, recuperación mediante un código de un solo uso y edición del nombre visible de la cuenta.
- Perfiles de diagnóstico, dispositivos y evaluaciones con creación, consulta, edición y eliminación desde Android. El formulario de edición de evaluación reutiliza las seis preguntas.
- Historial de copias en Room con consulta, actualización del avance y eliminación.
- Foto opcional desde cámara o galería, recordatorios mediante WorkManager y notificaciones, y consulta del catálogo público de alertas CISA.
- Formularios con validación fuera de Compose, mensajes e iconos de error, estados de carga y transiciones de navegación.

| Rol | Consulta remota | Creación y edición | Eliminación |
| --- | --- | --- | --- |
| Participante | Registros propios | Registros propios | Registros propios |
| Asesor | Todos los registros | Sus perfiles y dispositivos/evaluaciones en perfiles accesibles. Puede editar perfiles de diagnóstico existentes. | — |
| Auditor | Todos los registros | — | — |
| Administrador | Todos los registros | Registros de cualquier perfil y perfiles propios nuevos | Registros de cualquier perfil |

El registro público crea un participante. Todos los roles pueden editar el nombre de su propia cuenta. Los cuatro usuarios de demostración se crean sólo si se configura una contraseña de demostración al iniciar el servicio Cuentas.

## Arquitectura

Compose usa Material 3 y Navigation Compose. Los ViewModels conservan el estado y validan formularios. Los repositorios llaman a Retrofit o al DAO de Room. Room guarda snapshots por cuenta en el dispositivo, incluidos los avances del checklist. El almacenamiento del servidor conserva relaciones entre los perfiles de diagnóstico, sus dispositivos y las evaluaciones.

El código de Spring Boot comparte un módulo y se ejecuta en dos procesos REST independientes, con puertos y bases H2 distintas. Cuentas administra identidad, sesión y recuperación. Preventivo consulta la identidad al servicio Cuentas antes de aplicar los permisos sobre sus propios datos. El código de recuperación se muestra al registrarse y se rota al usarlo. Cuentas guarda hashes PBKDF2 y mantiene sesiones de ocho horas en memoria, que caducan al reiniciar el proceso. El entorno de evaluación escucha en loopback y está pensado para datos ficticios.

- App Android en [app/src/main](app/src/main).
- Backend REST y repositorios JPA en [backend/tiotec-backend](backend/tiotec-backend).
- Pruebas de Android en [app/src/test](app/src/test) y [app/src/androidTest](app/src/androidTest).
- El launcher usa un escudo propio. Para la foto se solicita permiso de cámara y se entrega al lanzador un URI limitado por FileProvider. Galería usa Photo Picker con acceso a la imagen elegida. La foto se muestra en la UI y permanece en el dispositivo.

La migración de Room conserva las copias antiguas sin asociarlas a las cuentas nuevas. Las copias nuevas se consultan desde la cuenta que las guardó.

### Endpoints

| Servicio | Método y ruta | Función |
| --- | --- | --- |
| Cuentas · 8081 | `POST /cuentas/registro` | Crea cuenta participante. Recibe `usuario`, `nombre`, `clave`. Devuelve sesión y código de recuperación. |
| Cuentas · 8081 | `POST /cuentas/sesion`, `DELETE /cuentas/sesion` | Inicia y cierra sesión. |
| Cuentas · 8081 | `POST /cuentas/recuperacion` | Recibe `usuario`, `codigo`, `clave` nueva. Rota el código y revoca sesiones anteriores. |
| Cuentas · 8081 | `GET /cuentas/me`, `PUT /cuentas/me` | Lee la identidad y modifica el nombre visible con el token. |
| Preventivo · 8080 | `GET /perfiles`, `POST /perfiles`, `GET/PUT/DELETE /perfiles/{id}` | CRUD de perfiles de diagnóstico. |
| Preventivo · 8080 | `GET /dispositivos/perfil/{perfilId}`, `POST /dispositivos`, `GET/PUT/DELETE /dispositivos/{id}` | CRUD de equipos enlazados a un perfil. |
| Preventivo · 8080 | `GET /evaluaciones/perfil/{perfilId}`, `POST /evaluaciones`, `GET/PUT/DELETE /evaluaciones/{id}` | CRUD de resultados enlazados al dispositivo y su perfil. El servidor calcula el riesgo a partir del puntaje. |
| CISA · HTTPS | `GET /sites/default/files/feeds/known_exploited_vulnerabilities.json` | Catálogo externo. Android muestra hasta 10 registros ordenados por fecha, con nombre, CVE, resumen, acciones y prioridad preventiva. KEV no proporciona severidad CVSS. |

Preventivo exige `Authorization: Bearer <token>`. Los `DELETE` devuelven `204`. Para borrar un perfil, elimina primero sus evaluaciones y dispositivos. El catálogo se obtiene con un cliente Retrofit independiente y permanece disponible antes del inicio de sesión. [API pública CISA](https://www.cisa.gov/sites/default/files/feeds/known_exploited_vulnerabilities.json).

## Ejecutar en Windows

Instala Android Studio con el SDK 37.0 y usa JDK 25 para Gradle. Spring Boot usa JDK 21 y Maven Wrapper. El teléfono o emulador debe tener Android 7.0 (API 24) o posterior y estar autorizado por ADB. En la terminal de Maven, verifica que `JAVA_HOME` apunte al JDK 21.

Compila Spring Boot desde la carpeta `backend/tiotec-backend`.

```powershell
.\mvnw.cmd package
```

En una terminal, desde esa carpeta, inicia Cuentas. La variable es opcional y habilita los usuarios `participante`, `asesor`, `auditor` y `administrador`, todos con la contraseña de demostración indicada. Usa una base nueva si quieres volver a sembrar esas cuentas.

```powershell
$env:TIOTEC_DEMO_PASSWORD = 'DemoTiotec8'
java -jar target/tiotec-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=cuentas
```

En otra terminal, inicia Preventivo desde la misma carpeta.

```powershell
java -jar target/tiotec-backend-0.0.1-SNAPSHOT.jar
```

El backend escribe `data/cuentas.mv.db` y `data/tiotecdb.mv.db`. Para pruebas descartables, define `SPRING_DATASOURCE_URL=jdbc:h2:mem:tiotec-cuentas` en la primera terminal y `SPRING_DATASOURCE_URL=jdbc:h2:mem:tiotec-preventivo` en la segunda antes de iniciarlas.

Desde la raíz del proyecto, configura los túneles ADB. Abre esta raíz en Android Studio para sincronizar y ejecutar Android.

```powershell
adb devices -l
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
.\gradlew.bat :app:assembleDebug
```

La app apunta a `127.0.0.1:8080` y `127.0.0.1:8081`. Para compilar contra otro entorno usa `-PbackendBaseUrl=https://preventivo.example/` y `-PcuentasBaseUrl=https://cuentas.example/`. La instancia Preventivo lee `TIOTEC_CUENTAS_URL` si el servicio de cuentas se ejecuta en otra dirección.

## Pruebas y cobertura

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica
.\gradlew.bat :app:connectedDebugAndroidTest
pwsh -File docs/verificar-servicios.ps1 -ClaveDemo 'DemoTiotec8'
```

La tarea `verificarCoberturaLogica` mide las líneas ejecutables de los ViewModels, repositorios y reglas de rol y sesión con JaCoCo. Los reportes HTML y XML quedan en `app/build/reports/jacoco/coberturaLogica/`. Las pruebas unitarias usan dobles de los servicios REST y del DAO para controlar errores, reintentos y respuestas. La prueba de interfaz del flujo necesita ambos servicios y los túneles. La segunda usa Internet para CISA. El script HTTP usa las cuatro cuentas de demostración y se recomienda ejecutarlo contra bases H2 en memoria.

Evidencia de la versión anterior: 20 pruebas unitarias Android y 2 instrumentadas aprobadas, 95,04 % de cobertura de líneas de lógica y 35 comprobaciones HTTP. En la revisión 1.1 se completaron 13 pruebas JUnit de backend (incluidos los 12 casos nuevos), 35 comprobaciones HTTP y 18 comprobaciones Java independientes. [Evidencia de backend actualizada](entrega/evidencia/revision-final/validacion-backend-20261217/README.md). [Verificación y evidencias](docs/Verificacion.md).

## Firma e instalación

El APK original firmado (no incluido en Git) corresponde al código anterior a esta revisión. Para producir el APK de evaluación actualizado, sigue los comandos siguientes. La configuración está en [app/build.gradle.kts](app/build.gradle.kts). La llave académica se conserva en un ZIP privado separado; extrae ese ZIP en la raíz del proyecto para crear `entrega/firma-privada/`. No publiques ni entregues la llave o contraseña por un medio público. Si el profesor exige inspeccionarla, muestra la configuración y la ubicación de forma privada.

Para automatizar la firma desde PowerShell, ejecuta `powershell -ExecutionPolicy Bypass -File docs/generar-apk.ps1` desde la raíz (requiere la llave privada y el SDK). De forma alternativa, usa los comandos manuales de abajo.

La tarea Maven debe ejecutarse con JDK 21; las tareas Gradle con JDK 25 y Android SDK 37 disponibles. Antes de firmar, asegúrate de que ambas suites de pruebas pasan.

```powershell
$env:TIOTEC_KEYSTORE = (Resolve-Path 'entrega/firma-privada/tiotec-equipo8-academico.jks').Path
$env:TIOTEC_KEY_ALIAS = 'tiotec-equipo8'
$env:TIOTEC_STORE_PASSWORD = Read-Host 'Contraseña académica'
$env:TIOTEC_KEY_PASSWORD = $env:TIOTEC_STORE_PASSWORD
.\gradlew.bat :app:assembleRelease
if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de release' }
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
if ($LASTEXITCODE -ne 0) { throw 'Falló la verificación de firma' }
Copy-Item app/build/outputs/apk/release/app-release.apk entrega/TioTecPreventivo-Equipo8.apk -Force
adb install -r entrega/TioTecPreventivo-Equipo8.apk
```

`apksigner` se encuentra en `build-tools` del SDK Android. El APK original usa una llave académica distinta de la usada por Android Studio para debug. Reutiliza la misma llave académica al recompilar. Para evaluarlo, usa un emulador o teléfono sin una instalación anterior del mismo paquete firmada con otra llave.

## Colaboración

- Pablo Diaz figura como `Pablo Díaz` y `pvbloww` en el historial. Integró cámara, recordatorios y conexión de Android con Spring Boot. [Cámara](https://github.com/dysandoval/TioTecPreventivo/commit/6ebdb7c), [recordatorios](https://github.com/dysandoval/TioTecPreventivo/commit/4e85ebf), [integración y pruebas](https://github.com/dysandoval/TioTecPreventivo/commit/53a54ed).
- Dylan Sandoval figura como `dysandoval`. Implementó CRUD de dispositivos, evaluaciones validadas y la consulta CISA. [Dispositivos](https://github.com/dysandoval/TioTecPreventivo/commit/45f64b5), [evaluaciones](https://github.com/dysandoval/TioTecPreventivo/commit/22980f0), [CISA](https://github.com/dysandoval/TioTecPreventivo/commit/8de76f8).
- [Repositorio y actividad del proyecto](https://github.com/dysandoval/TioTecPreventivo). Planificación y seguimiento: [Tablero TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp).
- Ejemplos de tareas cerradas en GitHub. [Integración de evaluaciones](https://github.com/dysandoval/TioTecPreventivo/issues/15), [prueba del flujo completo](https://github.com/dysandoval/TioTecPreventivo/issues/8) y [configuración de la firma](https://github.com/dysandoval/TioTecPreventivo/issues/5).

## Estado de la revisión 1.1 publicada

El código fuente actualizado está integrado en las carpetas `app/` y `backend/`. La copia comprimida [revisión 1.1](TioTecPreventivo-Equipo8-Revision-1.1.zip) conserva el estado previo a la integración. Consulta las [comprobaciones Java reejecutadas](entrega/evidencia/revision-final/Verificacion-logica-Java.txt) y el [estado de pruebas](Estado-pruebas-1.1.md). Los informes históricos de Android no se atribuyen a esta revisión. Las nuevas pruebas de backend se encuentran en la carpeta indicada.
