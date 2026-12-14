# VetControl

Aplicación Android para gestionar dueños, mascotas, servicios veterinarios, consultas y visitas a domicilio.

## Abrir el proyecto

1. Descomprime la carpeta `VetControl` en una ruta local, por ejemplo `C:\AndroidProjects\VetControl`.
2. Abre la carpeta raíz desde **Android Studio → File → Open** (contiene `settings.gradle.kts`).
3. Configura **JDK 17** y **Android SDK 35**; sincroniza Gradle.
4. Ejecuta **Build → Make Project** y verifica que termine sin errores.
5. Enciende un emulador Android y ejecuta la configuración `app`.

El proyecto contiene los módulos Gradle `:app`, `:datos` y `:utilidades`. La interfaz está desarrollada con Jetpack Compose y Material 3. El código de negocio permanece en el repositorio de datos y el estado de presentación se gestiona mediante ViewModels.

## Funciones disponibles

- Alta y consulta de dueños, mascotas y atenciones.
- Seguimiento de visitas veterinarias: pendiente, en camino, finalizada o cancelada.
- Notificaciones locales por cambio de estado, con permiso de notificaciones cuando corresponda.
- Pantalla de consultas disponibles que lee los datos mediante un proveedor de contenido de solo lectura.
- Compartir el resumen de consultas con el selector de aplicaciones Android.
- Revisión de información de la clínica mediante un receptor de eventos y avisos de conectividad y alimentación eléctrica.
- Apertura por enlace externo `vetcontrol://consulta/1`.

## Verificación funcional

1. Registra un dueño, una mascota y una consulta.
2. Comprueba que el resumen y las listas reflejen los cambios.
3. Cambia la consulta a *Veterinario en camino* y comprueba el aviso local (autoriza notificaciones si Android lo solicita).
4. Cambia el estado a *Finalizada* o cancela una consulta aún activa.
5. En Inicio, selecciona *Ver consultas disponibles*: la lista procede de `ConsultasProvider`.
6. Usa *Actualizar información*: se mostrará el número actual de dueños y consultas.
7. Usa *Compartir consultas*: aparecerá el selector del sistema.
8. Prueba el enlace externo y el comportamiento en pantalla de diferentes tamaños.
9. Verifica los avisos al conectar el dispositivo a Wi-Fi o a la corriente mientras la aplicación está en primer plano.

## Consideraciones

- El almacenamiento es local **en memoria**, por lo que los registros agregados se pierden si el proceso se reinicia. La app incluye algunos registros iniciales.
- Las notificaciones son **locales al dispositivo**; no se envían SMS, mensajes remotos ni correos.
- El proveedor expone únicamente información básica de consultas. El acceso externo está restringido por permiso de firma o por concesión temporal de lectura.
- El servicio de notificaciones es de corta duración y se inicia desde una acción del usuario mientras la app está visible. No es una tarea de sincronización continua.
- El proyecto conserva un lanzador de Gradle compatible con la distribución 8.11.1, validada por SHA-256, aunque su JAR no es el wrapper oficial distribuido por Gradle. Si tu equipo requiere el wrapper oficial, puede regenerarse mediante `gradle wrapper` en un entorno Gradle confiable.

## Estado de las pruebas

Se comprobó el modelo y los casos de uso con las herramientas Kotlin disponibles. **La compilación Android completa y la ejecución en emulador deben verificarse en Android Studio antes de entregar**. Guarda capturas reales en `evidencias/`.
