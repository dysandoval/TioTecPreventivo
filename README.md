# TíoTec Preventivo

## Descripción

TíoTec Preventivo es una aplicación Android orientada a promover hábitos de seguridad digital. Permite registrar un perfil ficticio y un dispositivo, responder una evaluación preventiva y recibir recomendaciones según el nivel de riesgo detectado.

La aplicación está pensada para personas que no necesariamente tienen conocimientos técnicos avanzados.

## Funcionalidades

- Creación de perfil ficticio.
- Validación de nombre y nivel de experiencia digital.
- Captura opcional de foto de perfil mediante la cámara.
- Registro y validación de dispositivo.
- Evaluación preventiva de seis preguntas.
- Cálculo de riesgo alto, medio o bajo.
- Recomendaciones según las respuestas inseguras.
- Checklist de acciones preventivas.
- Recordatorio mediante notificación local.
- Historial local de evaluaciones.
- Animación de progreso y transición entre preguntas.
- Tema visual basado en Material 3.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- ViewModel
- Navigation Compose
- Room
- WorkManager
- Coil
- JUnit

## Flujo de la aplicación

```text
Inicio
  ↓
Perfil ficticio + foto opcional
  ↓
Registro de dispositivo
  ↓
Evaluación preventiva
  ↓
Resultado de riesgo y recomendaciones
  ├─ Checklist preventivo + recordatorio
  └─ Historial local
```

## Validaciones

Validaciones
La aplicación valida los datos antes de permitir el avance:
- El nombre del perfil debe tener al menos tres caracteres.
- El nivel de experiencia digital es obligatorio.
- El nombre del dispositivo debe tener al menos tres caracteres.
- El tipo de dispositivo es obligatorio.
- El sistema operativo es obligatorio.
- Cada pregunta de la evaluación debe responderse antes de continuar.

## Recursos nativos utilizados

Recursos nativos utilizados
- Cámara: permite tomar una foto opcional para el perfil.
- Notificaciones: permite programar un recordatorio para revisar el checklist preventivo.
- Almacenamiento local: guarda el historial de evaluaciones mediante Room.

## Pruebas unitarias

Pruebas unitarias
Se implementaron pruebas unitarias para la lógica de los ViewModels:
- PerfilViewModelTest
  - Nombre inválido.
  - Nivel de experiencia vacío.
  - Formulario válido.
- DispositivoViewModelTest
  - Nombre de dispositivo inválido.
  - Tipo de dispositivo vacío.
  - Formulario válido.
- EvaluacionViewModelTest
  - No permite avanzar sin responder.
  - Cálculo de riesgo alto.
  - Cálculo de riesgo medio.
  - Cálculo de riesgo bajo.
Para ejecutar las pruebas desde Android Studio:
1. Abre la carpeta app/src/test.
2. Haz clic derecho sobre una clase de prueba.
3. Selecciona Run.

## Ejecución del proyecto

Ejecución del proyecto
1. Clona el repositorio:
git clone https://github.com/dysandoval/TioTecPreventivo.git
2. Abre el proyecto con Android Studio.
3. Espera a que Gradle sincronice las dependencias.
4. Conecta un teléfono Android o inicia un emulador.
5. Presiona el botón Run ▶.

## Permisos

Permisos
La aplicación solicita los siguientes permisos:
- CAMERA: para tomar la foto opcional del perfil.
- POST_NOTIFICATIONS: para enviar recordatorios del checklist.

## Trabajo futuro

Trabajo futuro
- Conectar la aplicación con microservicios desarrollados en Spring Boot.
- Consumir una API externa relacionada con seguridad digital.
- Generar un APK firmado en modo release.
- Agregar capturas de pantalla de las pantallas principales.

## Capturas de pantalla

### Inicio

![Pantalla de inicio](docs/images/inicio.png.png)

### Perfil

![Pantalla de perfil](docs/images/perfil.png.png)

### Dispositivo

![Pantalla de dispositivo](docs/images/dispositivo.png.png)

### Evaluación

![Pantalla de evaluación](docs/images/evaluacion.png.png)

### Resultado

![Pantalla de resultado](docs/images/resultado.png.png)

### Checklist preventivo

![Pantalla de checklist](docs/images/checklist.png.png)

### Historial

![Pantalla de historial](docs/images/historial.png.png)
