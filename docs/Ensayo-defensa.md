# Ensayo de defensa individual · DSY1105

**TíoTec Preventivo · Equipo 8 · Pablo Diaz y Dylan Sandoval**

Guía para practicar antes de la defensa. La pauta pide una demostración individual de hasta 15 minutos y la ejecución en vivo de los cambios que indique el docente. Durante la defensa usa el proyecto y el entorno del laboratorio conforme a la pauta.

## Preparar antes de cronometrar

La revisión añade nombre y resumen CISA, prioridad preventiva alta por explotación conocida y la indicación de que KEV no informa severidad CVSS. Antes de demostrar estos cambios, recompila y firma el APK actualizado según el README. Los resultados históricos no certifican esa recompilación.


Arranca Cuentas en 8081 y Preventivo en 8080. Aplica ambos túneles ADB, abre el proyecto en Android Studio y haz una compilación inicial. Ten una cuenta participante, una cuenta de auditor y un diagnóstico ficticio con respuestas inseguras. Comprueba que el emulador tiene cámara y acceso a internet. Conserva una copia del proyecto para practicar cambios. Deja una terminal con el comando de prueba listo para ejecutarse.

## Recorrido de práctica

| Tiempo | Demostración | Indicadores |
| --- | --- | --- |
| 0:00–1:00 | Ejecuta desde Android Studio y muestra las consolas de ambos servicios. Explica los puertos, los túneles ADB, el SDK y las dependencias principales. | Inicio y entorno |
| 1:00–2:30 | Abre `AppNavigation.kt`, `RegistrosViewModel.kt`, el repositorio y un servicio Retrofit. Explica el flujo de estado hacia Compose y la separación de pantalla, lógica y datos. Muestra los commits y tareas propios. | IE 2.3.2, IE 3.3.2 |
| 2:30–4:00 | Intenta continuar con campos vacíos. Corrige un campo y observa que desaparece su error. Interrumpe sólo el túnel 8080 en el emulador de ensayo, intenta guardar, restablécelo y reintenta. Explica qué capturan `IOException` y `HttpException`. | IE 1.3.1, IE 3.1.1 |
| 4:00–6:15 | Toma una foto y verifica la vista previa redonda. Elige otra con Photo Picker. Muestra el permiso de notificaciones desde el checklist. Guarda una evaluación en Room, marca una acción completada y vuelve al historial para comprobar el dato actualizado. | IE 2.3.1, IE 2.4.1, IE 2.4.2 |
| 6:15–7:45 | Muestra las entidades, controladores, parámetros y rutas de ambos servicios. Desde la app edita un dispositivo y actualiza la lista. Abre CISA y explica el cliente Retrofit externo. | IE 3.1.2 |
| 7:45–12:00 | Implementa el cambio que indique el docente. Practica previamente el ejercicio de formulario y el de integración descritos más abajo. Compila y prueba primero un valor inválido y luego uno válido. | IE 3.1.3, IE 3.1.4 |
| 12:00–13:45 | Ejecuta la prueba unitaria seleccionada. Explica preparación, doble de prueba, operación y aserciones. Enseña el resultado de Gradle. | IE 3.2.1, IE 3.2.2 |
| 13:45–15:00 | Identifica el APK release y los parámetros de firma. Muestra la verificación y explica cómo la misma llave permite actualizar una instalación. | IE 3.3.1 |

## Archivos para localizar durante el ensayo

- **Room**. `HistorialEvaluacionEntity.kt` representa la copia. `HistorialEvaluacionDao.kt` tiene INSERT, SELECT con Flow, UPDATE acotado al rango de acciones y DELETE. `HistorialRepository.kt` fija el espacio de la cuenta. `HistorialViewModel.kt` publica el resultado a la pantalla y muestra errores de SQLite.
- **Recursos nativos**. `PerfilScreen.kt` usa `TakePicture` con un URI temporal de FileProvider, y Photo Picker para obtener acceso sólo a la imagen seleccionada. La vista previa usa recorte circular para mantener proporciones. `ChecklistScreen.kt` solicita permiso desde Android 13 y programa `RecordatorioWorker`. Para ensayar la recepción en tiempo real, cambia temporalmente la espera de una hora a diez segundos y vuelve a programar.
- **Diseño y estado**. Material 3 define tipografía, contraste y componentes. El formulario informa errores con icono, color y texto. El indicador animado aparece durante la consulta y el NavHost aplica transiciones al cambiar de pantalla.
- **Backend**. `CuentaController.java` maneja registro, sesión, recuperación y edición de cuenta. `AccesoPreventivo.java` valida el token consultando Cuentas. `PerfilController.java`, `DispositivoController.java` y `EvaluacionController.java` verifican el ámbito, llaman a repositorios JPA y conservan las relaciones. Usa el ID de un perfil para mostrar el `GET` de sus dispositivos y evaluaciones.

## Ejercicios de modificación en vivo

1. **Formulario integrado**. Practica creando un diálogo de alias desde el inicio. Reutiliza `CampoValidado` para el nombre visible y `CuentaViewModel` para cambiarlo. El campo vacío debe mostrar su icono y mensaje. Guarda un alias válido y comprueba que la cabecera del inicio se actualiza. Para un flujo de diagnóstico, puedes crear un diálogo de edición de nivel desde Registros usando la validación existente y `PUT /perfiles/{id}`.
2. **Cambio que llega al servidor y la base de datos**. Practica reducir de 80 a 20 caracteres el límite del tipo de dispositivo. Actualiza `DispositivoViewModel.validarFormulario`, `erroresRegistro` y la anotación del campo `tipo` en `DispositivoController.Datos`. Si quieres aislar la modificación de un solo formulario, usa el editor de Registros para la demo. Recompila frontend y backend. Muestra que un tipo largo queda rechazado y que uno válido se guarda con `PUT`, se devuelve mediante `GET` y permanece al recargar. Usa el cambio que indique el docente el día de la evaluación.
3. **Cambio en Room**. Añade una acción que reinicie el avance de una copia. Agrega el `UPDATE` al DAO con filtro por ID y cuenta, delega en el repositorio y llama desde el ViewModel. Guarda una copia, incrementa el avance, reinícialo y comprueba la nueva lectura de `Flow`.

## Prueba unitaria para mostrar

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests '*FlujosViewModelTest.perfil_valida_antes_de_enviar_y_reintenta_sin_perder_campos'
```

`PerfilFalso` sustituye a Retrofit. Primero verifica que un formulario vacío active errores individuales. Simula después una desconexión y un HTTP 403 sin perder los campos. Restablece el servicio y valida que los datos se normalizan y un segundo intento reutiliza el ID en vez de volver a crear. La prueba protege la consistencia de la navegación y comprueba un fallo controlado sin depender de la red.

## Evidencia personal

Cada integrante debe poder mostrar su commit, explicar qué cambió y relacionarlo con una tarea real de Trello. La sección de colaboración del README enlaza los commits históricos de ambos integrantes. El enlace de Trello está incluido: [Tablero TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp). La subida grupal y el formulario individual del equipo 8 se realizan en AVA según la pauta.
