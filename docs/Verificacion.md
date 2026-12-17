# Verificación de la versión anterior · Equipo 8

Estos resultados pertenecen al paquete recibido antes de la ampliación de tarjetas CISA y pruebas JUnit del backend. Consulta [Cierre de entrega](Cierre-de-entrega.md) para el estado actual. No se atribuyen estas evidencias a un APK recompilado.

| Criterio del encargo | Resultado y evidencia |
| --- | --- |
| IE 1.3.1 · Programación orientada a objetos | ViewModels derivados de AndroidX, servicios Retrofit definidos por interfaces y repositorios que reciben implementaciones reales o dobles de prueba. Las clases colaboran en el flujo de diagnóstico. |
| IE 2.3.1 · Modularidad y datos locales | Compose presenta los datos de los ViewModels. Room separa entidad, DAO y repositorio. Las copias locales admiten inserción, consulta, actualización de avance y eliminación. |
| IE 2.3.2 · Colaboración | El README recoge commits de ambos integrantes y ejemplos de issues cerrados del repositorio original. Enlace de Trello incorporado en la revisión actual: [Tablero TioTecAPP](https://trello.com/b/4SN8mhkh/tiotecapp). |
| IE 2.4.1 · Recursos nativos | Cámara con permiso y FileProvider, galería con Photo Picker, y recordatorios con WorkManager y permiso de notificaciones en Android 13 o superior. |
| IE 3.1.1 · Pantallas y flujos | Registro, sesión, recuperación, edición de cuenta, diagnóstico, CRUD remoto, historial Room y alertas. La UI refleja campo inválido, carga, guardado y error. La prueba instrumentada completó el diagnóstico, actualizó el avance de Room y editó un dispositivo en remoto. [Pruebas en Android 17](../entrega/evidencia/pruebas-emulador.txt). |
| IE 3.1.2 · Servicios y bases activas | Cuentas y Preventivo arrancaron en Spring Boot 4.2.0 con bases H2 independientes. La prueba de arranque pasó y el script completó **35 comprobaciones HTTP** de cuentas, permisos, relaciones y CRUD. [Registro HTTP](../entrega/evidencia/verificacion-http.txt). |
| IE 3.1.3 · API externa | La prueba instrumentada confirmó que Alertas muestra información en vivo del catálogo CISA KEV por HTTPS. |
| IE 3.2.1 · Pruebas unitarias | **20 pruebas aprobadas.** JaCoCo registró **556 de 585 líneas ejecutadas (95,04 %)** en ViewModels, repositorios y lógica de roles y sesión. [Informe HTML](../entrega/evidencia/cobertura/index.html) · [Informe XML](../entrega/evidencia/cobertura-logica.xml). |
| IE 3.3.1 · APK firmado | La firma APK Signature Scheme v2 se verificó con apksigner. El APK se instaló en un emulador Android 17. La llave JKS académica y su configuración se conservan en un ZIP privado separado. [Verificación de firma y SHA-256](../entrega/evidencia/firma-apk.txt). |

La defensa se evalúa presencialmente. El [recorrido de ensayo](Ensayo-defensa.md) cubre la demostración de excepciones, Room, recursos nativos, estructura visual y backend, modificación y formulario en vivo, ejecución de pruebas, firma y aportes individuales.

## Capturas del emulador

[Inicio de sesión del APK release](../entrega/evidencia/capturas/inicio-sesion.png) · [Resultado sincronizado](../entrega/evidencia/capturas/resultado-sincronizado.png) · [Registros del servidor](../entrega/evidencia/capturas/registros-servidor.png) · [Alertas CISA](../entrega/evidencia/capturas/alertas-cisa.png)

## Pendientes de la entrega

- Enlace a Trello incorporado en README.
- Verificar la última versión publicada, realizar la subida del proyecto y el formulario individual en AVA según la pauta.

## Validación adicional de la revisión 1.1

El 17 de diciembre se ejecutaron 13 pruebas JUnit y 35 comprobaciones HTTP con éxito: [evidencia nueva de backend](../entrega/evidencia/revision-final/validacion-backend-20261217/README.md). Las pruebas Android y el APK de la revisión permanecen pendientes.
