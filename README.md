# VetControl — DUOC Semana 5

## Qué se entrega
Proyecto Android Studio con tres módulos Gradle: `:app` (UI Jetpack Compose), `:datos` (entidades y repositorio), `:utilidades` (validaciones y formato). El módulo app depende de datos y utilidades; datos depende de utilidades.

## Coherencia con las instrucciones
Las instrucciones de Semana 5 describen una **veterinaria**, pero también solicitan contar **Clientes**, **Pedidos** y **último Cliente**, y muestran **mascotas, dueños y consultas**. Este proyecto resuelve ambos vocabularios: **Cliente = dueño**, **Producto = servicio veterinario**, **Pedido = consulta**. La UI muestra todo explícitamente.

## Dependencias configuradas
- AGP 8.9.2 / Gradle 8.11.1 / Kotlin 2.1.20 / Compose Compiler Plugin 2.1.20.
- Compose BOM 2024.12.01, Material 3, Activity Compose, ViewModel, LiveData y Coroutines.
- compileSdk 35 y minSdk 23. Recomendado JDK 17 y Android SDK 35.
- No necesita permisos ni conexión a Internet durante la ejecución. Las dependencias de Gradle sí necesitan conexión la primera vez.

## Cómo abrirlo
1. Descomprime en una ruta corta, por ejemplo `C:\AndroidProjects\VetControl_Semana5` (evita carpetas de OneDrive o ZIP sin extraer).
2. Android Studio → File → Open → selecciona **VetControl_Semana5** (raíz con `settings.gradle.kts`). NO abras `app` sola.
3. Revisa `File > Settings > Build, Execution, Deployment > Build Tools > Gradle`: Gradle JDK 17 (Embedded JDK si es 17 o compatible).
4. Instala Android SDK Platform 35 en Tools → SDK Manager. Sincroniza Gradle y ejecuta `app` en un AVD API 31+.
5. Si Android Studio dice que falta `gradle-wrapper.jar`, copia **solo** `gradle/wrapper/gradle-wrapper.jar` desde un proyecto Empty Activity generado por tu Android Studio (los scripts `gradlew` y `gradlew.bat` ya están incluidos); después conserva nuestra `gradle-wrapper.properties`. En este ZIP está la configuración del wrapper, pero no la JAR binaria. Otra alternativa es generar wrapper desde una instalación local de Gradle 8.11.1 (`gradle wrapper --gradle-version 8.11.1`).

## Qué probar
- Al abrir: 1 cliente, 1 mascota y 1 consulta de ejemplo.
- Registrar dueño: nombre, correo y teléfono chileno (`944782590`, `+56944782590`, `+56 9 4478 2590`). Se actualizan Total clientes y Último cliente.
- Registrar mascota vinculada al dueño elegido. Aparece en la sección Mascotas.
- Registrar consulta de una mascota para el servicio seleccionado. Aumenta Total pedidos.
- Repetir un correo o ingresar correo/telefono inválidos: aparece mensaje de error, sin incrementar contadores.
- Girar pantalla: ViewModel mantiene la información en memoria durante la recreación de Activity.

## Evidencias exigidas (guardar en captures/)
1. `01_modulos.png`: módulos separados y archivos Gradle visibles.
2. `02_resumen_inicial.png`: mensaje inicial en AVD.
3. `03_resumen_actualizado.png`: datos dinámicos de mascotas, dueños, consultas y contadores tras nuevos registros.

## Prueba local de la lógica, sin Android Studio
Desde la raíz, si tienes `kotlinc`:
```
kotlinc utilidades/src/main/java/cl/duoc/vetcontrol/utilidades/*.kt datos/src/main/java/cl/duoc/vetcontrol/datos/*.kt pruebas/PruebasLogica.kt -include-runtime -d pruebas.jar
java -jar pruebas.jar
```

## Limitación del entorno
Los archivos Kotlin puros se comprueban por compilación y pruebas locales. No se pudo instalar el SDK Android ni ejecutar el emulador en el entorno de creación, por lo que la compilación completa del APK se debe verificar en Android Studio antes de entregar.

## Recomendaciones para la entrega
Comprime el proyecto con sus módulos, `build.gradle.kts`, `settings.gradle.kts`, `README.md` y evidencias. No incluyas `.gradle/`, `build/`, `local.properties` ni carpetas temporales. Si utilizas Git, respeta `.gitignore`.
