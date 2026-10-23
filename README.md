# ESUCAR Repositorio Móvil Institucional

Prototipo académico nativo para Android Studio, desarrollado en Kotlin con Jetpack Compose para el caso DSY1105 de Duoc UC. La información de asignaturas, materiales, unidades y consultas es ficticia y está destinada a demostrar el flujo del MVP.

## Navegación principal

La barra inferior permanece visible y contiene exactamente cuatro secciones:

- **Inicio**: saludo de bienvenida, indicador circular de avance global, resumen y tarjetas de asignaturas con docente, código y progreso.
- **Asignaturas**: catálogo de cursos; detalle de asignatura y docente; unidades temáticas con estados **Completado**, **En progreso** y **Bloqueado**; listado de recursos dentro de cada unidad.
- **Mensajes**: bandeja de consultas agrupadas por asignatura y unidad, contadores total/sin responder/respondidas, contexto de recurso, fechas y respuestas. Las consultas sin responder se destacan en rojo y las respondidas en verde.
- **Perfil**: cambio entre rol estudiante y docente, prueba de modo sin conexión, y resumen de materiales revisados y descargados.

## Funciones del prototipo

- Recursos de tipo guía, lectura, presentación y enlace de video, ordenados por unidad.
- Progreso general, por asignatura y por unidad, recalculado al marcar materiales como estudiados.
- Los recursos ofrecen apertura, guardado local para uso sin conexión, acción **Marcar como Estudiado** y acceso directo a **Consultar al docente**.
- Al iniciar una consulta desde un recurso, se precargan y se muestran como solo lectura el docente receptor, asignatura, unidad y recurso; solo se escribe el asunto y la pregunta.
- En el modo docente se pueden publicar materiales en una unidad y responder consultas categorizadas.
- Los mensajes, la lectura, las descargas, el perfil y los materiales agregados se conservan localmente en el dispositivo.
- Hay una alerta visual en el icono de notificaciones cuando existen consultas sin responder. Las acciones de publicar material o registrar una respuesta generan notificaciones locales del sistema.
- La sincronización, publicación y envío/respuesta de consultas requieren conexión. El interruptor **Forzar modo sin conexión** en Perfil permite comprobar el bloqueo de esas acciones sin apagar la red del emulador.

## Abrir y ejecutar en Android Studio

1. Descomprime `RepositorioMovilESUCAR.zip` en una carpeta local.
2. En Android Studio, selecciona **File > Open**.
3. Abre la carpeta `RepositorioMovilESUCAR`, que contiene `settings.gradle.kts`.
4. Espera la sincronización de Gradle. Se necesita conexión a internet la primera vez para descargar Gradle y las dependencias.
5. En SDK Manager instala **Android SDK Platform 36**. Configura un JDK compatible con Gradle y el proyecto (JDK 17 recomendado).
6. Ejecuta la configuración `app` en un emulador o teléfono Android.

## Flujo de demostración sugerido

1. En **Inicio**, revisa el porcentaje de avance y abre una asignatura.
2. Dentro de **Asignaturas**, ingresa a la unidad en progreso y abre o descarga un material.
3. Presiona **Marcar como Estudiado** y vuelve a la lista de unidades. Cuando todos los materiales de una unidad estén revisados, su estado cambiará a **Completado** y podrá habilitar la siguiente.
4. Desde el recurso, selecciona **Consultar al docente**. Comprueba que docente, asignatura, unidad y recurso aparecen precargados y no se pueden editar; escribe la pregunta y envíala.
5. En **Perfil**, activa el modo docente. En **Mensajes**, escribe una respuesta y envíala. La consulta cambiará a **Respondida** y se emitirá una notificación local.
6. En Perfil, vuelve al rol estudiante y revisa la respuesta. Para probar acceso offline, guarda un recurso mientras tengas conexión y activa **Forzar modo sin conexión**.

## Alcance y limitaciones

- No hay conexión con bases de datos, cuentas ni servidores reales de ESUCAR. Los nombres de docentes, cursos, unidades, contenidos y consultas iniciales son **datos de demostración no oficiales**.
- El guardado offline conserva el texto de los materiales en el almacenamiento privado de la aplicación. Los enlaces de video son demostrativos.
- Las notificaciones son locales, no push remotas. Para producción se necesitarían autenticación, backend, almacenamiento institucional de documentos, sincronización real y mensajería push.
- El paquete de fuentes se ha actualizado, pero no fue posible ejecutar una compilación completa en el entorno de preparación porque no puede acceder a `services.gradle.org` para descargar Gradle. Android Studio debe realizar la sincronización y compilación en un equipo con conectividad.

## Estructura principal

```text
RepositorioMovilESUCAR/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/cl/esucar/repositorio/
│           ├── MainActivity.kt
│           └── data/
│               ├── Models.kt
│               ├── DemoData.kt
│               └── LocalStore.kt
├── gradle/wrapper/
├── gradle-wrapper-bootstrap/
├── gradlew
├── gradlew.bat
├── build.gradle.kts
└── settings.gradle.kts
```
