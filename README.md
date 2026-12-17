# TíoTec Preventivo

## Revisión 1.1 — Entrega EFT

- [Código actualizado y documentación (ZIP)](TioTecPreventivo-Equipo8-Revision-1.1.zip)
- [Estado de las pruebas](Estado-pruebas-1.1.md)
- [18 comprobaciones Java aprobadas](Verificacion-logica-Java.txt)

La revisión 1.1 incluye cuentas, roles, CRUD y dos instancias Spring Boot. Para ejecutar esa revisión, descarga y descomprime el ZIP y sigue su README. Las carpetas de código de la rama principal y las instrucciones que siguen corresponden a la versión anterior hasta integrar el parche incluido en el paquete. La firma del APK 1.1 y la ejecución final de las suites automatizadas quedan pendientes.


Aplicación Android en Kotlin y Jetpack Compose para evaluar hábitos de seguridad digital. El flujo registra un perfil ficticio y un dispositivo, plantea seis preguntas, calcula el nivel de riesgo y muestra recomendaciones y un checklist. La foto de perfil es opcional y permanece en el dispositivo.

## Arquitectura

```text
Jetpack Compose y Navigation Compose
  ├─ ViewModels → Retrofit y Gson → API REST Spring Boot → Spring Data JPA → H2
  ├─ AlertasViewModel → Retrofit y Gson → catálogo público CISA KEV por HTTPS
  └─ Historial local → repositorio → Room

Checklist → WorkManager → notificación local
```

El proyecto incluye una aplicación Spring Boot con tres recursos REST. Android usa los identificadores devueltos por el servidor para asociar cada dispositivo con su perfil y cada evaluación con ambos. El resultado confirma el guardado remoto. La pantalla **Consultar registros** carga los perfiles y, al elegir uno, sus dispositivos y evaluaciones. Los formularios conservan los datos ante un error de conexión para permitir reintentar.

El resultado permite guardar una copia en Room con el avance del checklist. El riesgo es alto con 0–2 respuestas seguras, medio con 3–4 y bajo con 5–6. Cada respuesta insegura agrega su recomendación correspondiente.

## Endpoints que usa Android

| Método y ruta | Datos |
| --- | --- |
| `POST /perfiles` | `nombre`, `nivelExperiencia`. Devuelve el perfil con `id`. |
| `GET /perfiles` | Lista de perfiles. |
| `POST /dispositivos` | `perfilId`, `nombre`, `tipo`, `sistemaOperativo`. Devuelve el dispositivo con `id`. |
| `GET /dispositivos/perfil/{perfilId}` | Dispositivos asociados al perfil. |
| `POST /evaluaciones` | `perfilId`, `dispositivoId`, `nivelRiesgo`, `respuestasSeguras`, `recomendaciones`. Devuelve la evaluación con `id`. |
| `GET /evaluaciones/perfil/{perfilId}` | Evaluaciones asociadas al perfil. |

Los `POST` reciben JSON y devuelven `201 Created`. La app usa creación y consulta. Los controladores Spring Boot también exponen operaciones `GET`, `PUT` y `DELETE` por identificador.

### API externa

**Alertas de seguridad** consulta el [catálogo público CISA KEV](https://www.cisa.gov/known-exploited-vulnerabilities-catalog) con un `GET` al [feed JSON oficial](https://www.cisa.gov/sites/default/files/feeds/known_exploited_vulnerabilities.json). Presenta hasta diez incorporaciones ordenadas por fecha, con identificador CVE, proveedor, producto y acción recomendada. La consulta es independiente del backend propio y tiene estados de carga, catálogo vacío y error con reintento. Requiere internet y no envía datos del perfil a CISA.

## Ejecutar en Windows

Requisitos: Android Studio con SDK 37.0 y el Gradle Wrapper del proyecto (JDK 25 para el daemon). Spring Boot usa JDK 21 y Maven Wrapper. Para instalar, se necesita un dispositivo con Android 7.0 (API 24) o superior.

En una terminal, desde la raíz del proyecto:

```powershell
Set-Location backend/tiotec-backend
$env:SERVER_ADDRESS = '127.0.0.1'
.\mvnw.cmd spring-boot:run
```

Spring Boot escucha en el puerto 8080 y guarda los datos en `backend/tiotec-backend/data/` por defecto. Para una sesión descartable, define `$env:SPRING_DATASOURCE_URL = 'jdbc:h2:mem:tiotec-pruebas'` antes de iniciar el servicio. La API local está destinada a datos ficticios y carece de autenticación.

En otra terminal, desde la raíz, con Android SDK configurado:

```powershell
adb reverse tcp:8080 tcp:8080
.\gradlew.bat :app:assembleDebug
```

Debug y release usan `http://127.0.0.1:8080/` en el dispositivo. `adb reverse` conecta ese puerto al computador, tanto en el emulador como en el teléfono por USB. Al compilar puedes cambiar la URL con `-PbackendBaseUrl=https://servidor.example/`. Android permite HTTP cuando la URL de compilación usa `http://`.

## Pruebas

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

- `DispositivoViewModelTest` verifica nombre, tipo y sistema operativo obligatorios, corrección de errores e invalidación tras editar.
- `EvaluacionViewModelTest` verifica respuestas obligatorias en las seis preguntas, los siete puntajes, recomendaciones, checklist y reinicio.
- `FlujoPreventivoTest` usa Spring Boot real. Completa los formularios, comprueba la validación de respuesta, revisa el resultado y el checklist, guarda en el historial Room y recupera los datos del servidor desde la interfaz. Una segunda prueba abre el catálogo CISA y comprueba que aparecen alertas.

La ejecución de entrega pasó 11 pruebas unitarias de Android, 2 pruebas instrumentadas en emulador Android 17 y la prueba de arranque de Spring Boot 4.2.0 con H2. Para las pruebas de interfaz se utilizó el mismo código de backend sobre Spring Boot 4.0.5 con H2 en memoria.

Las pruebas instrumentadas necesitan un dispositivo autorizado por ADB, `adb reverse tcp:8080 tcp:8080`, Spring Boot en el puerto 8080 e internet para CISA. El flujo crea registros ficticios, por lo que conviene iniciar Spring Boot con H2 en memoria.

## Firma e instalación del APK release

La variante release se compila con la optimización parcial de R8 desactivada para evitar el error de inicialización de WorkManager observado en el emulador Android 17.

`app/build.gradle.kts` lee `TIOTEC_KEYSTORE`, `TIOTEC_STORE_PASSWORD`, `TIOTEC_KEY_ALIAS` y `TIOTEC_KEY_PASSWORD` del entorno. Configura las cuatro variables con los valores de tu JKS. Con la llave académica de esta entrega, el alias es `tiotec-academico`. La llave y la contraseña local quedan excluidas de Git. Conserva la misma llave para instalar actualizaciones firmadas. En el usuario de Windows que generó la llave académica se pueden preparar las variables con estos comandos:

```powershell
$env:TIOTEC_KEYSTORE = (Resolve-Path '.release-local/tiotec-academico.jks').Path
$credencial = [pscredential]::new('tiotec', (Import-Clixml '.release-local/password.clixml'))
$env:TIOTEC_STORE_PASSWORD = $credencial.GetNetworkCredential().Password
$env:TIOTEC_KEY_PASSWORD = $env:TIOTEC_STORE_PASSWORD
$env:TIOTEC_KEY_ALIAS = 'tiotec-academico'
```

```powershell
.\gradlew.bat :app:assembleRelease
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
adb devices -l
adb reverse tcp:8080 tcp:8080
adb install -r app/build/outputs/apk/release/app-release.apk
```

El APK generado superó la verificación de APK Signature Scheme v2. Se instaló y abrió en el emulador Android 17, donde se consultaron perfiles, dispositivos y evaluaciones de Spring Boot 4.2.0. También se verificó el mensaje de error al desconectar el túnel ADB y la recuperación de la consulta al restablecerlo y pulsar **Reintentar**. La prueba en un teléfono físico queda pendiente. Su SHA-256 es `025135A01B25F9EA35EFB7B75F407E75A50CD62D36F6B7A2CB91809A061E3C7D`.

Usa `apksigner` desde `build-tools` y `adb` desde `platform-tools` del SDK. Para instalar en un teléfono, habilita la depuración USB y autoriza el computador. Si hay varios dispositivos, especifica `adb -s <serial>`.

## Capturas

Estas tres capturas se obtuvieron en el emulador durante el flujo y la consulta del catálogo en vivo.

| Resultado sincronizado | Consulta de registros | Alertas de CISA |
| --- | --- | --- |
| ![Resultado sincronizado](docs/images/resultado-sincronizado.png) | ![Registros del servidor](docs/images/registros-servidor.png) | ![Alertas de seguridad](docs/images/alertas-cisa.png) |

| Inicio | Perfil | Dispositivo |
| --- | --- | --- |
| ![Inicio](docs/images/inicio.png.png) | ![Perfil](docs/images/perfil.png.png) | ![Dispositivo](docs/images/dispositivo.png.png) |

| Evaluación | Resultado | Checklist | Historial |
| --- | --- | --- | --- |
| ![Evaluación](docs/images/evaluacion.png.png) | ![Resultado](docs/images/resultado.png.png) | ![Checklist](docs/images/checklist.png.png) | ![Historial](docs/images/historial.png.png) |


## Organización del trabajo

- [Tablero Trello TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp): planificación, asignación y seguimiento de tareas del equipo.
- [Issues de GitHub](https://github.com/dysandoval/TioTecPreventivo/issues): seguimiento de requisitos y verificaciones pendientes.
- [Historial de commits](https://github.com/dysandoval/TioTecPreventivo/commits/main/): registro de los cambios publicados.
