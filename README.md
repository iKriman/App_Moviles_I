# VetControl — Desarrollo de Aplicaciones Móviles I · Semana 6

**Actividad sumativa: "Avanzando hacia Android Studio".**

Continuación de la veterinaria de la semana 5. El objetivo de esta entrega es aplicar **Fade In/Out**, un **DropdownMenu con íconos y navegación real**, y un **indicador de progreso dinámico** vinculado a las operaciones de datos.

## Estructura y responsabilidades

| Módulo Gradle | Responsabilidad |
|---|---|
| `:app` | MainActivity, componentes Jetpack Compose, pantallas independientes y `ClinicaViewModel` |
| `:datos` | Modelos Cliente, Mascota, Producto, Pedido, resúmenes y repositorio local |
| `:utilidades` | Validación de correo/teléfono y formateo de pesos |

`app` depende de `datos` y `utilidades`. `datos` depende de `utilidades`. Los formularios de clientes, mascotas y consultas están en `app/.../ui/screens/`, separados de `MainActivity.kt`.

## Mejoras respecto de la semana 5

- `onCreate()` está **dentro de `MainActivity`**; hay una sola clase de entrada de Android.
- Gradle Wrapper **incluye una JAR de arranque** y los scripts `gradlew` / `gradlew.bat`. Esta JAR es una implementación de lanzamiento mínima (código fuente auditable en `tools/org/gradle/wrapper/GradleWrapperMain.java`), **no es la JAR oficial de Gradle**. Comprueba SHA-256 de la distribución antes de ejecutarla. Si cuentas con una instalación de Gradle, puedes sustituirla por la JAR oficial regenerando el wrapper (`gradle wrapper --gradle-version 8.11.1 --distribution-type bin`).
- El `MainActivity` y las pantallas están separados: `PantallaVeterinaria.kt` administra navegación/animación; cada formulario tiene su propia función Composable.
- El repositorio centraliza identificadores y valida registros; los datos solo se agregan tras pasar validación.
- `:app` usa Kotlin 2.1.20, Compose, Material 3, ViewModel, LiveData y Coroutines.

## Abrir y ejecutar en Android Studio (Windows)

1. **Descomprime completamente** el ZIP en una ruta local simple, por ejemplo `C:\AndroidProjects\VetControl_Semana6`. Evita abrir el ZIP directamente o colocarlo en carpetas sincronizadas de OneDrive.
2. Android Studio → **File → Open** → abre la carpeta `VetControl_Semana6`, la que contiene `settings.gradle.kts` (no abras solo `app`).
3. Configura **Gradle JDK 17** o 21 desde Settings → Build, Execution, Deployment → Build Tools → Gradle. Si no tienes el SDK 35, instálalo desde **Tools → SDK Manager**.
4. Pulsa **Sync Project with Gradle Files**. Al primer arranque se descargan Gradle 8.11.1 y las dependencias de Android. Se requiere conexión a Internet la primera vez.
5. En **Tools → Device Manager**, inicia un emulador API 31 o superior, selecciona la configuración `app` y presiona **Run**.
6. La pantalla inicial muestra `VetControl` y el resumen. Presiona **Generar resumen** para ver `CircularProgressIndicator` y el mensaje `Generando resumen...`.
7. Presiona el ícono ☰ de la barra superior y visita **Dueños, Mascotas, Consultas**. Cada navegación atenúa la pantalla anterior (Fade Out) y presenta la nueva (Fade In) con `AnimatedVisibility`.



## Demostración de requisitos

1. **Fade In al entrar:** inicia la app. La sección inicial aparece con `fadeIn(tween(400))`.
2. **Fade Out/entrada al navegar:** abre el DropdownMenu (ícono ☰), entra a Clientes y regresa a Resumen. `LaunchedEffect` espera a que termine el fade-out y luego cambia el contenido.
3. **Menú con íconos:** Resumen, Gestión de dueños, Gestión de mascotas y Consultas, usando Material Icons.
4. **Progreso con estado:** en Resumen pulsa **Generar resumen**. El `ClinicaViewModel` activa `cargando`, muestra `CircularProgressIndicator` y el mensaje, consulta `:datos` y después oculta el indicador.
5. **Integración real:** registra un nuevo dueño, una mascota y una consulta. Los contadores del resumen aumentan. No son valores fijos de la pantalla.


## Pruebas técnicas realizadas antes de empaquetar

- Compilación de los módulos de lógica pura `:datos` y `:utilidades` con `kotlinc` local: **OK**.
- Pruebas de registros, resumen, duplicados, validación de correo y teléfonos: **OK**.
- Prueba local del lanzador Java del wrapper contra una distribución ZIP sintética con checksum SHA-256: **OK**.
- **No fue posible compilar el APK ni ejecutar el emulador** en el entorno donde se generó este ZIP: no hay Android SDK, ni acceso a los repositorios Gradle desde allí. Esa verificación debe realizarse en Android Studio.

Para repetir las pruebas Kotlin puras, desde la raíz del proyecto (teniendo `kotlinc` instalado):

```sh
kotlinc utilidades/src/main/java/cl/duoc/vetcontrol/utilidades/Validaciones.kt datos/src/main/java/cl/duoc/vetcontrol/datos/Entidades.kt datos/src/main/java/cl/duoc/vetcontrol/datos/RepositorioVeterinaria.kt pruebas/PruebasLogica.kt -include-runtime -d pruebas.jar
java -jar pruebas.jar
```

