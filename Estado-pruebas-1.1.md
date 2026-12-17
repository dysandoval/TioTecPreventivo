# Estado de pruebas y revisión 1.1 — TíoTec Preventivo Equipo 8

17 de diciembre de 2026. Este informe distingue evidencia histórica de una comprobación nueva.

| Verificación | Resultado | Alcance |
| --- | --- | --- |
| Lógica Java de roles y contraseñas | 18/18 aprobadas | Reejecución de las clases reales Rol y Secretos de la revisión 1.1 con Java 21, sin dependencias Spring. |
| Pruebas unitarias Android | 20 aprobadas, evidencia anterior | Pendiente ejecutar en la revisión 1.1. |
| Cobertura de lógica Android | 556/585 líneas (95,04 %) | Informe JaCoCo anterior; no es una medición nueva. |
| Pruebas instrumentadas Android | 2 aprobadas, evidencia anterior | Pendiente ejecutar en la revisión 1.1. |
| HTTP (cuentas, roles y CRUD) | 35/35 comprobaciones aprobadas | Reejecutadas con ambas instancias y H2 en memoria. |
| JUnit backend | 13/13 pruebas aprobadas | Arranque y 12 casos nuevos; Maven clean verify finalizó BUILD SUCCESS con configuración local de compilador y agente Mockito. |
| APK | Firma v2 y SHA-256 del APK original documentados | APK 1.1 y prueba física pendientes. |

El equipo confirma que la aplicación actualizada y ambos servicios funcionan en su computador. Se dispone de informes automatizados nuevos del backend, ejecutados por separado. Todavía no se dispone de resultados nuevos de Android.

## Código y documentación

El paquete `TioTecPreventivo-Equipo8-Revision-1.1.zip` contiene una copia organizada del código actualizado, documentación, evidencias anteriores y la nueva comprobación Java. No contiene el APK original ni llaves privadas. El ZIP fue publicado como copia de revisión. Los archivos fuente se incorporan al árbol del repositorio en el commit que actualiza este informe.

El paquete contiene también un archivo `publicacion/Cambios-TioTecPreventivo.patch` y un README actualizado para integrar los cambios desde el historial original. El parche se conserva como referencia histórica; no es necesario aplicarlo nuevamente a esta rama si ya contiene el código actualizado. No fuerces el push.

## Validación restante

Para reproducir la validación, en `backend/tiotec-backend/`: `mvnw.cmd clean verify`. Desde la raíz Android: `gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica` y `gradlew.bat :app:connectedDebugAndroidTest` con dispositivo autorizado. El script `docs/verificar-servicios.ps1` valida ambas APIs. Para firmar, seguir `docs/generar-apk.ps1` con llave privada conservada por el equipo. Las issues solo se deben cerrar cuando su aceptación esté comprobada y el código correspondiente publicado.

## Evidencia nueva de backend

[Informe detallado y resultados](entrega/evidencia/revision-final/validacion-backend-20261217/README.md).
