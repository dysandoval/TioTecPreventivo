# Validación de backend — 17 de diciembre de 2026

Se compilaron los 19 archivos de producción y los cuatro archivos de pruebas con Java 21 y Spring Boot 4.2.0. Maven 3.10.2 completó la fase verify con 13 pruebas aprobadas, cero fallos y cero errores. Se ejecutaron la prueba de arranque y los 12 casos nuevos.

El entorno solo tenía el runtime de Java y su módulo compilador, no una distribución JDK completa. Por ello se utilizó la equivalencia de compilación source/target 21 en vez de release 21 y el agente de Mockito al inicio de la JVM, sin modificar pom.xml:

```text
mvn -B -ntp -Dmaven.compiler.release= -Dmaven.compiler.source=21 -Dmaven.compiler.target=21 "-DargLine=-javaagent:RUTA/mockito-core-5.24.0.jar" clean verify
```

En un computador con JDK 21 completo se recomienda el Maven Wrapper normal del proyecto. Los TXT de Surefire conservan sus resultados originales; las copias XML omiten propiedades y salidas de consola para no revelar configuración del entorno. La salida Maven anonimiza rutas locales.

Se inició el JAR generado en ambos perfiles (8081 y 8080), con dos H2 en memoria y cuentas ficticias. Se ejecutó la alternativa Python de docs/verificar-servicios.ps1 y pasaron 35 solicitudes HTTP con los códigos y resultados esperados. Los servicios se detuvieron al terminar.

- [Maven](maven.txt)
- [JUnit](surefire-reports/)
- [HTTP](http.txt)
- [Arranque](arranque-servicios.txt)

No es evidencia de pruebas Android ni de la firma del APK final.
