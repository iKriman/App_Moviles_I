# VetControl

Aplicación Android para gestionar dueños, mascotas, servicios veterinarios, consultas y visitas a domicilio.


El proyecto contiene los módulos Gradle `:app`, `:datos` y `:utilidades`. La interfaz está desarrollada con Jetpack Compose y Material 3. El código de negocio permanece en el repositorio de datos y el estado de presentación se gestiona mediante ViewModels.

## Funciones disponibles

- Alta y consulta de dueños, mascotas y atenciones.
- Seguimiento de visitas veterinarias: pendiente, en camino, finalizada o cancelada.
- Notificaciones locales por cambio de estado, con permiso de notificaciones cuando corresponda.
- Pantalla de consultas disponibles que lee los datos mediante un proveedor de contenido de solo lectura.
- Compartir el resumen de consultas con el selector de aplicaciones Android.
- Revisión de información de la clínica mediante un receptor de eventos y avisos de conectividad y alimentación eléctrica.
- Apertura por enlace externo `vetcontrol://consulta/1`.


## Consideraciones

- El almacenamiento es local **en memoria**, por lo que los registros agregados se pierden si el proceso se reinicia. La app incluye algunos registros iniciales.
- Las notificaciones son **locales al dispositivo**; no se envían SMS, mensajes remotos ni correos.
- El proveedor expone únicamente información básica de consultas. El acceso externo está restringido por permiso de firma o por concesión temporal de lectura.
- El servicio de notificaciones es de corta duración y se inicia desde una acción del usuario mientras la app está visible. No es una tarea de sincronización continua.
- El proyecto conserva un lanzador de Gradle compatible con la distribución 8.11.1, validada por SHA-256, aunque su JAR no es el wrapper oficial distribuido por Gradle. Si tu equipo requiere el wrapper oficial, puede regenerarse mediante `gradle wrapper` en un entorno Gradle confiable.

