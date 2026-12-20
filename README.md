# VeterinariaApp - Clínica Veterinaria Integral

**Alumna:** Guiselle Sepúlveda Bustos  
**Evaluación:** Sumativa Exp3 S8 - Desarrollo de Aplicaciones Móviles

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2024%2B-green?logo=androidstudio)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-brightgreen)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-orange)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target%20%2F%20Compile%20SDK-37-blue)](https://developer.android.com/about/versions/15)

Aplicación móvil Android nativa desarrollada para la gestión integral de atenciones médicas, asignación de profesionales veterinarios, portal del cliente con historial y notificaciones automáticas de citas, recordatorios y promociones. El proyecto implementa una arquitectura multimódulo limpia con **Jetpack Compose (Material 3)**, patrón **MVVM**, control de acceso mediante **autenticación de personal**, y los cuatro componentes fundamentales del sistema operativo Android (**Activities**, **Services**, **Broadcast Receivers** y **Content Providers**).

---

## Tabla de Contenidos

- [Descripción General](#descripción-general)
- [Funcionalidades Principales](#funcionalidades-principales)
- [Notificaciones Automáticas a Clientes](#notificaciones-automáticas-a-clientes)
- [Portal del Cliente e Historial Médico](#portal-del-cliente-e-historial-médico)
- [Autenticación y Seguridad del Personal](#autenticación-y-seguridad-del-personal)
- [Gestión Completa de Clientes y Mascotas (CRUD)](#gestión-completa-de-clientes-y-mascotas-crud)
- [Asignación y Coordinación de Atenciones Médicas](#asignación-y-coordinación-de-atenciones-médicas)
- [Arquitectura Multimódulo](#arquitectura-multimódulo)
- [Componentes Fundamentales de Android](#componentes-fundamentales-de-android)
- [Intents y Deep Links](#intents-y-deep-links)
- [Permisos y Content Provider](#permisos-y-content-provider)
- [Estrategia de Pruebas](#estrategia-de-pruebas)
- [Ejecución y Comandos de Build](#ejecución-y-comandos-de-build)

---

## Descripción General

**VeterinariaApp** permite a médicos veterinarios, recepcionistas, personal autorizado y clientes:
1. **Autenticarse y recuperar contraseña** para garantizar el acceso seguro a los datos sensibles de clientes y atenciones.
2. **Acceso al Portal del Cliente:** Permite a los tutores consultar el estado en tiempo real de sus citas activas, el historial médico completo de sus mascotas, recordatorios de salud y promociones exclusivas.
3. **Recepción de notificaciones automáticas:** Avisos cuando la cita de la mascota está próxima a realizarse, recordatorios de controles periódicos o vacunas y promociones de la clínica.
4. **Gestionar integralmente a clientes (tutores) y mascotas (pacientes):** Agregar, actualizar (editar) y eliminar datos personales, direcciones de domicilio, teléfono, especie/raza y antecedentes clínicos relevantes.
5. **Asignar citas y atenciones médicas a médicos veterinarios** específicos del equipo profesional.
6. Registrar consultas o citas detallando motivo, **diagnóstico/tratamiento** e **indicaciones de cuidado**.
7. Monitorear en tiempo real el ciclo de vida de cada atención (`En espera` → `En atención` → `Finalizada` o `Cancelada`).
8. **Eliminar atenciones médicas** del historial cuando sea necesario (CRUD completo).
9. Monitorear repartos y atenciones a domicilio mediante un servicio en primer plano y notificaciones del sistema.
10. Sincronizar registros automáticamente al conectarse a una red Wi-Fi.
11. Compartir fichas de atenciones a través de SMS, correo o aplicaciones externas.
12. Exponer datos mediante un Content Provider seguro con permisos propios para integración externa.

---

## Funcionalidades Principales

- **Acceso Restringido y Recuperación (`LoginActivity` / `PantallaLogin`):** Inicio de sesión con credenciales de personal autorizado y diálogo reactivo para solicitud de recuperación de contraseña.
- **Portal del Cliente (`PortalClienteActivity` / `PantallaPortalCliente`):** Vista dedicada para tutores con 4 pestañas: *Atenciones en curso*, *Historial médico*, *Recordatorios de controles* y *Promociones especiales*.
- **Sistema de Notificaciones Automáticas (`Notificaciones.kt`):** Canales dedicados para avisos de estado de cita, alertas de citas próximas, recordatorios de vacunas/controles y promociones con códigos de descuento.
- **Dashboard Principal (`MainActivity`):** Muestra el usuario con sesión activa, resumen de atenciones por estado, estado de red Wi-Fi y acceso a módulos.
- **Directorio de Clientes y Mascotas CRUD (`ClientesActivity` / `PantallaClientes`):** Gestión completa de tutores y mascotas con diálogos modales para agregar, editar y eliminar.
- **Registro Detallado y Asignación (`FormularioPedidoActivity`):** Formulario con validación en tiempo real, selección de médico veterinario asignado, dirección, antecedentes clínicos, diagnóstico/tratamiento e indicaciones de cuidado.
- **Listado y Gestión CRUD (`PedidosActivity`):** Lista filtrable de atenciones con actualización de estado, profesional asignado, cancelación y opción de eliminación modal.
- **Seguimiento Detallado (`SeguimientoAtencionActivity`):** Ficha clínica detallada del paciente con línea de tiempo visual y recepción de Deep Links.
- **Horario de la cita:** Al registrar una atención se elige el horario (hoy en 30 min, hoy en 3 horas, mañana o en 7 días); la fecha y hora se muestran en la lista, el seguimiento y el portal del cliente.
- **Animaciones (`Animaciones.kt`):** Efectos de *fade in* / *fade out* con `AnimatedVisibility`, `Crossfade`, `AnimatedContent` y `animateItem`: mensajes de error que aparecen y desaparecen, tarjetas de las listas que entran y salen al filtrar o buscar, transición suave al abrir el seguimiento y cambio del aviso de Wi-Fi. Duran 300 ms y solo animan opacidad y alto.

---

## Notificaciones Automáticas a Clientes

El sistema incluye notificaciones automáticas locales agrupadas en canales específicos del sistema Android:
- **Citas Próximas (`CANAL_RECORDATORIOS`):** Aviso automático al tutor cuando su cita está próxima. `MonitorCitas` revisa las atenciones cada 30 segundos y cada vez que cambian (`ContentObserver`), y aplica la condición predefinida de `ReglasNotificacion`: atención *En espera* cuya cita es dentro de los próximos 60 minutos. Cada cita se avisa una sola vez. La revisión funciona mientras el proceso de la app está activo.
- **Cambios de Estado (`CANAL_PEDIDOS`):** Cada cambio de estado de una atención (en espera, en atención, finalizada o cancelada) se notifica al cliente; el servicio en primer plano avisa además "en camino" y "ha llegado" en las atenciones a domicilio.
- **Recordatorios de Controles y Vacunas (`CANAL_RECORDATORIOS`):** Avisos de vacunación, desparasitación o controles; en esta versión se envían desde el Portal del Cliente con el botón *Simular Alerta Automática*.
- **Promociones Especiales (`CANAL_PROMOCIONES`):** Informa a los clientes sobre ofertas especiales de alimentos premium o promociones 2x1 en desparasitación con código promocional exclusivo.

---

## Portal del Cliente e Historial Médico

Los tutores pueden acceder al portal de clientes para disfrutar de una experiencia optimizada:
- **Estado en Tiempo Real:** Seguimiento vivo del progreso de su mascota (*En espera*, *En atención*, *Finalizada*).
- **Historial Médico Completo:** Registro histórico de consultas, diagnósticos, tratamientos e indicaciones post-atención recibidas en la clínica.
- **Centro de Recordatorios y Promociones:** Consulta de alertas preventivas de salud y cupones de descuento vigentes para fomentar la lealtad.

---

## Autenticación y Seguridad del Personal

Para asegurar que solo el personal autorizado acceda a los datos sensibles de atenciones y clientes:
- **Control de Sesión:** `MainActivity` verifica activamente si existe una sesión válida de personal autorizada (`admin`, `carolina`, `recepcion`). En caso contrario, redirige automáticamente a `LoginActivity`.
- **Credenciales de Ejemplo:**
  - Usuario: `admin` | Clave: `admin123` (Dr. Roberto Gómez - Médico Veterinario Jefe)
  - Usuario: `carolina` | Clave: `vet2025` (Dra. Carolina Silva - Veterinaria Especialista)
  - Usuario: `recepcion` | Clave: `recep123` (Camila Sepúlveda - Recepcionista)
- **Recuperación de Contraseña:** Incluye la opción *"¿Olvidaste tu contraseña?"* que despliega un diálogo para ingresar el correo/usuario registrado y generar la instrucción de recuperación.

---

## Gestión Completa de Clientes y Mascotas (CRUD)

El sistema permite administrar de manera completa la información de los tutores y pacientes:
- **Clientes (Tutores):**
  - Nombre del dueño
  - Teléfono de contacto
  - Dirección de domicilio (para despacho o visitas médicas a domicilio)
  - Acciones: Agregar nuevo tutor, Editar información, Eliminar tutor (junto con sus mascotas asociadas)
- **Mascotas (Pacientes):**
  - Nombre de la mascota
  - Especie / Raza (ej. *Perro - Golden Retriever*, *Gato - Siames*)
  - Antecedentes clínicos relevantes / Preferencias de cuidado (alergias, cirugías previas, condición renal, dietas especiales)
  - Acciones: Agregar mascota al tutor, Editar ficha de la mascota, Eliminar paciente

---

## Asignación y Coordinación de Atenciones Médicas

Cada atención médica registrada en el sistema contiene:
- **Médico Veterinario Asignado:** Asignación explícita del profesional responsable de la consulta o procedimiento.
- **Cliente y Mascota:** Datos completos del tutor y paciente con dirección y antecedentes.
- **Servicio o Producto:** Selección del catálogo (Consulta general, vacunas, medicamentos, alimentos).
- **Motivo de consulta:** Razón de la cita médica o servicio solicitado.
- **Diagnóstico / Tratamiento:** Detalle clínico del diagnóstico realizado y tratamiento administrado.
- **Preferencias / Indicaciones de Cuidado:** Instrucciones post-atención (reposo, dietas, hidratación, etc.).
- **Estados de Atención:**
  - `PENDIENTE` → **En espera**
  - `EN_PROCESO` → **En atención**
  - `COMPLETADA` → **Finalizada**
  - `CANCELADA` → **Cancelada**

---

## Arquitectura Multimódulo

El proyecto sigue una arquitectura limpia dividida en 4 módulos de Gradle:

```
VeterinariaApp/
├── :app          # Capa de Aplicación: Activities, Login, Portal Cliente, Services, Receivers, Provider, Nav & Theme
├── :ui           # Capa de Presentación: Pantallas Compose, ViewModels (Auth, Main, Registro, Seguimiento, PortalCliente)
├── :data         # Capa de Datos/Dominio: Modelos (Usuario, Pedido, Cliente, Mascota, Promocion, Recordatorio), Repositorios con Mutex
└── :utils        # Capa de Utilidades: Validaciones de negocio, formateo CLP e helpers
```

---

## Componentes Fundamentales de Android

### 1. Activities (Vistas y Navegación)
- `LoginActivity`: Autenticación del personal y recuperación de clave.
- `MainActivity`: Pantalla de inicio y dashboard de métricas.
- `PortalClienteActivity`: Vista del cliente con atenciones, historial, recordatorios y promociones.
- `FormularioPedidoActivity`: Formulario de registro de consultas y asignación veterinaria.
- `PedidosActivity`: Listado interactivo de atenciones y gestión CRUD.
- `ClientesActivity`: Directorio y CRUD completo de clientes tutores y mascotas.
- `SeguimientoAtencionActivity`: Vista detallada y recepción de Deep Links.

### 2. Services (Foreground Service)
- **`NotificacionAtencionService`**: Servicio en primer plano (tipo `shortService`) que simula la atención/despacho a domicilio. Avanza el estado de `En espera` a `En atención` y finalmente a `Finalizada`, emitiendo notificaciones del sistema en cada etapa.

### 3. Broadcast Receivers
- **`RedWifiReceiver`**: Monitorea dinámicamente el estado de la red Wi-Fi.
- **`SincronizacionPedidosReceiver`**: Escucha la acción `com.example.veterinariaapp.ACTION_SINCRONIZAR_PEDIDOS`. Utiliza `goAsync()` para procesar la sincronización de atenciones en segundo plano.

### 4. Content Provider
- **`VeterinariaContentProvider`**: Expone las atenciones a través de `content://com.example.veterinariaapp.provider/pedidos`. Incluye columnas para teléfono, dirección, especie/raza, antecedentes y médico asignado. Permite consulta (`query`), actualización (`update`) y eliminación (`delete`) por ID. Utiliza `ContentObserver` para actualización reactiva en tiempo real.

---

## Intents y Deep Links

- **Intents Explícitos:** Navegación entre pantallas (`abrirLogin()`, `abrirPrincipal()`, `abrirPortalCliente()`, `abrirFormularioPedido()`, `abrirPedidos()`, `abrirClientes()`, `abrirSeguimiento()`).
- **Intents Implícitos (`ACTION_SEND`, `ACTION_SENDTO`):** Compartir ficha médica por SMS/WhatsApp o correo electrónico.
- **Deep Links (`SeguimientoAtencionActivity`):**
  - `veterinariaapp://confirmacion?id=102`
  - `https://veterinariaapp.example.com/confirmacion?id=102`

---

## Permisos y Content Provider

- **Permisos del Sistema:** `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `POST_NOTIFICATIONS` (solicitado dinámicamente en Android 13+).
- **Permisos Propios del Content Provider:**
  - Lectura: `com.example.veterinariaapp.permission.READ_PEDIDOS` (`dangerous`).
  - Escritura: `com.example.veterinariaapp.permission.WRITE_PEDIDOS` (`signature`).

---

## Estrategia de Pruebas

### 1. Pruebas Unitarias (`./gradlew test`)
- **`ReglasNotificacionTest` (`:data`):** Verifica la condición del aviso automático de cita próxima (anticipación de 60 minutos, solo atenciones en espera, una vez por cita).
- **`VeterinariaRepositoryTest` (`:data`):** Valida inicio de sesión, recuperación de contraseña, CRUD de clientes, CRUD de mascotas, asignación de médicos, promociones y eliminación de atenciones.
- **`RegistroViewModelTest` (`:ui`):** Verifica validaciones en tiempo real del formulario completo y que el horario elegido defina la fecha de la cita.
- **`ValidacionesUtilsTest` (`:utils`):** Evalúa validación de nombres, teléfonos, montos en CLP y el formato de fecha y hora de la cita.

### 2. Pruebas Instrumentadas de Android (`./gradlew connectedAndroidTest`)
- **`ComponentesAndroidTest` (`:app`):** Pruebas de `ContentProvider` (query, update, delete, tipos MIME, permisos), `NotificacionAtencionService`, `SincronizacionPedidosReceiver` y Deep Links.
- **`NavegacionUiTest` (`:app`):** Pruebas de interfaz en Compose para flujo de navegación y validaciones.
- **`DeepLinkUiTest` (`:app`):** Abrir `veterinariaapp://confirmacion?id=102` muestra la atención correcta.
- **`DisenoAdaptableUiTest` (`:app`):** Fuerza anchos de 360 dp (teléfono), 840 dp y 1280 dp (tablet) con `DeviceConfigurationOverride.ForcedSize` y verifica que la pantalla principal pase de una a dos columnas y limite el ancho del contenido.
- **`CompartirIntentTest` (`:app`):** Con Espresso-Intents verifica que "Compartir" lance un `ACTION_CHOOSER` con `ACTION_SEND` (`text/plain`) y que "Enviar por correo" lance `ACTION_SENDTO` con `mailto:`.
- **`NotificacionCitasTest` (`:app`):** Una cita en espera dentro de la próxima hora genera la notificación de cita próxima una sola vez; una cita lejana no.

### 3. Evidencia de ejecución
La suite completa (32 unitarias + 23 instrumentadas por dispositivo, 78 en total) se ejecutó en un emulador de teléfono y en uno de tablet (API 37), con 0 fallas. Los reportes HTML/XML, el log de Gradle y las capturas están en [`evidencias/pruebas/`](evidencias/pruebas/EVIDENCIA_PRUEBAS.md).

---

## Ejecución y Comandos de Build

```bash
# Compilar proyecto (Debug APK)
./gradlew assembleDebug

# Ejecutar pruebas unitarias
./gradlew test

# Ejecutar pruebas instrumentadas en emulador/dispositivo
# (corre en todos los dispositivos conectados; reporte en app/build/reports/androidTests/connected/debug/index.html)
./gradlew connectedAndroidTest

# Suite completa, como se usó para la evidencia
./gradlew testDebugUnitTest connectedDebugAndroidTest --continue
```

---

*Desarrollado por Guiselle Sepúlveda Bustos para la Evaluación Sumativa Exp3 S8.*
