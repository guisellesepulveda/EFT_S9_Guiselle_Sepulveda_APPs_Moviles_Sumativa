# Evidencia de ejecución de pruebas — VeterinariaApp

**Alumna:** Guiselle Sepúlveda Bustos
**Fecha de ejecución:** 18-12-2026, 20:58 (hora de Chile)
**Comando:** `./gradlew testDebugUnitTest connectedDebugAndroidTest --continue --rerun-tasks`
**Resultado:** `BUILD SUCCESSFUL`: **78 pruebas ejecutadas, 0 fallidas, 0 omitidas** (32 unitarias + 23 instrumentadas en cada dispositivo)

| Dispositivo | AVD | Pantalla | Android |
|---|---|---|---|
| `emulator-5554` (teléfono) | Medium_Phone_API_37.0 | 1080 × 2400 px, 420 dpi (≈ 411 × 914 dp) | API 37 |
| `emulator-5556` (tablet) | Tablet_API_37 | 2560 × 1600 px, 320 dpi (1280 × 800 dp) | API 37 |

La suite instrumentada se ejecutó completa **en los dos dispositivos a la vez**.

## Resumen por clase

### Pruebas unitarias (JVM)

| Módulo | Clase | Pruebas | Fallidas |
|---|---|---|---|
| `:data` | `VeterinariaRepositoryTest` | 12 | 0 |
| `:data` | **`ReglasNotificacionTest`** (nueva) | 5 | 0 |
| `:ui` | `RegistroViewModelTest` | 7 | 0 |
| `:utils` | `ValidacionesUtilsTest` | 8 | 0 |
| | **Total** | **32** | **0** |

### Pruebas instrumentadas (emulador)

| Clase | Qué prueba | Teléfono | Tablet |
|---|---|---|---|
| `ComponentesAndroidTest` | Content Provider (query, update, delete, MIME, permisos), Service en primer plano, Broadcast Receiver y resolución de deep links | 11 / 11 ✅ | 11 / 11 ✅ |
| `NavegacionUiTest` | Pantalla principal, navegación con intents explícitos, menú hamburguesa y validación del formulario en tiempo real | 4 / 4 ✅ | 4 / 4 ✅ |
| `DeepLinkUiTest` | Abrir `veterinariaapp://confirmacion?id=102` muestra la atención correcta | 1 / 1 ✅ | 1 / 1 ✅ |
| **`DisenoAdaptableUiTest`** (nueva) | El diseño cambia según el ancho de pantalla | 3 / 3 ✅ | 3 / 3 ✅ |
| **`CompartirIntentTest`** (nueva) | Intents implícitos para compartir y enviar por correo | 2 / 2 ✅ | 2 / 2 ✅ |
| **`NotificacionCitasTest`** (nueva) | Aviso automático de cita próxima | 2 / 2 ✅ | 2 / 2 ✅ |
| | **Total** | **23 / 23** | **23 / 23** |

## Pruebas nuevas

### `DisenoAdaptableUiTest`: diseño en distintos anchos
Dibuja `PantallaPrincipal` con `DeviceConfigurationOverride.ForcedSize`, que fija el tamaño de pantalla dentro de la prueba. Por eso revisa el ancho de tablet aunque corra en el teléfono, y además se ejecutó en el emulador de tablet.

| Prueba | Ancho forzado | Qué verifica |
|---|---|---|
| `telefono_360dp_usaLayoutCompacto` | 360 dp | Se usa el layout de una columna (`layout_compacto`) y los atajos quedan **debajo** del logo. |
| `tablet_840dp_usaDosColumnas` | 840 dp | Se usa el layout de dos columnas (`layout_expandido`) y los atajos quedan **a la derecha** del logo, a la misma altura. |
| `tablet_1280dp_limitaAnchoContenido` | 1280 dp | El contenido no supera el ancho máximo de 840 dp (`AnchoMaximoContenido`) y queda centrado. |

### `CompartirIntentTest`: intent de compartir
Usa Espresso-Intents. Abre la ficha de la atención #102, pulsa el botón real y captura el intent sin abrir el selector del sistema.

| Prueba | Botón | Qué verifica |
|---|---|---|
| `compartir_lanzaChooserConActionSend` | "Compartir" | Se lanza `ACTION_CHOOSER` que contiene un `ACTION_SEND` de tipo `text/plain`, con asunto "#102" y un texto que incluye "Atención #102" y "Matias Soto". |
| `correo_lanzaSendToMailto` | "Enviar por correo" | Se lanza `ACTION_SENDTO` con `mailto:`, con asunto "#102" y el nombre del cliente en el texto. |

### Notificación automática de cita próxima
La condición predefinida está en `ReglasNotificacion` (módulo `data`): se avisa al cliente cuando su atención sigue *En espera* y la cita es dentro de los próximos 60 minutos, una sola vez por cita. `MonitorCitas` la aplica cada 30 segundos y cada vez que cambian las atenciones.

| Prueba | Tipo | Qué verifica |
|---|---|---|
| `ReglasNotificacionTest` (5 pruebas) | Unitaria | Se avisa con 0, 30 y 60 min de anticipación; no con 61 min, 24 h ni citas pasadas; solo atenciones *En espera*; no sin horario; no dos veces la misma cita. |
| `RegistroViewModelTest` (2 nuevas) | Unitaria | El horario elegido en el formulario define la fecha de la cita; por defecto queda para mañana. |
| `ValidacionesUtilsTest` (1 nueva) | Unitaria | Formato de fecha y hora de la cita (`dd-MM-yyyy HH:mm`). |
| `NotificacionCitasTest.citaEnLaProximaHora_generaAvisoUnaSolaVez` | Instrumentada | Una cita en 20 min publica la notificación "⏰ Cita próxima a realizarse" y una segunda revisión no la repite. |
| `NotificacionCitasTest.citaLejana_noGeneraAviso` | Instrumentada | Una cita en 5 horas no genera aviso. |

## Validación manual en el emulador
Además de la suite automatizada, se recorrió la app en el emulador de teléfono:

- Login: error con campos vacíos, error con clave incorrecta (el mensaje aparece y desaparece con fundido al escribir) e ingreso correcto.
- Registro de atención con horario "Hoy, en 30 min": validación en tiempo real de nombre y teléfono, atención #104 creada con su fecha y llegada inmediata de la notificación automática de cita próxima (captura 13).
- Filtro por estado en la lista, cambio de estado desde el seguimiento (con notificación al cliente), búsqueda de clientes y portal del cliente con la fecha de la cita.
- Sin cierres inesperados: el registro de errores (`logcat -b crash`) quedó vacío en los dos emuladores.

## Ajustes a pruebas existentes
Al correr la suite completa aparecieron tres fallas en pruebas que ya existían. Se corrigieron así:

- **`DeepLinkUiTest`**: buscaba el texto "Pedido #102", pero la pantalla ahora muestra "Atención #102". Se actualizó el texto esperado.
- **`NavegacionUiTest`** (2 pruebas): la lista se ordena de la atención más reciente a la más antigua, así que la de "Camila Rojas" (#101) queda al final, fuera de pantalla, y la `LazyColumn` no la dibuja. Ahora la prueba desplaza la lista hasta ese elemento antes de verificarlo.
- **`ComponentesAndroidTest`**: dos pruebas del provider modificaban la misma atención #101, así que el resultado dependía del orden de ejecución. Ahora `provider_eliminaPedidoPorId` crea y borra su propia atención, y `provider_actualizaEstado` restaura el estado original al terminar.

## Capturas

**Resumen de pruebas instrumentadas (46 = 23 por dispositivo)**
![Resumen instrumentadas](capturas/01_instrumentadas_resumen.png)

**Diseño adaptable: ancho de teléfono y de tablet**
![DisenoAdaptableUiTest](capturas/02_diseno_adaptable_tablet.png)

**Intent de compartir**
![CompartirIntentTest](capturas/03_compartir_intent.png)

**Componentes Android: Provider, Service, Receiver y deep link**
![ComponentesAndroidTest](capturas/04_componentes_android.png)

**Navegación y validación de formulario**
![NavegacionUiTest](capturas/05_navegacion_ui.png)

**Deep link**
![DeepLinkUiTest](capturas/06_deep_link.png)

**Notificación automática de cita próxima**
![NotificacionCitasTest](capturas/12_notificacion_citas.png)

**Pruebas unitarias**
![Unitarias data](capturas/07_unitarias_data.png)
![Unitarias ui](capturas/08_unitarias_ui.png)
![Unitarias utils](capturas/09_unitarias_utils.png)

**La app en los dos emuladores**: una columna en el teléfono y dos columnas en la tablet

<img src="capturas/10_app_telefono_principal.png" alt="Pantalla principal en teléfono" width="260"> <img src="capturas/11_app_tablet_principal.png" alt="Pantalla principal en tablet" width="560">

**Aviso automático al registrar una atención con cita en 30 minutos**

<img src="capturas/13_app_notificacion_cita_proxima.png" alt="Notificación de cita próxima" width="260">

## Archivos de esta carpeta

| Archivo | Contenido |
|---|---|
| `ejecucion_gradle.log` | Salida completa de la consola de Gradle, con los dispositivos conectados |
| `instrumentadas/html/index.html` | Reporte HTML de Gradle de las pruebas instrumentadas (pestaña *Devices* por dispositivo) |
| `instrumentadas/xml/` | Resultados JUnit XML, uno por dispositivo |
| `unitarias/{data,ui,utils}/index.html` | Reportes HTML de las pruebas unitarias por módulo |
| `capturas/` | Capturas PNG de los reportes y de la app |
