# 🍕 PizzeriaApp — Evaluación Final Transversal (EFT — Semana 9)

> **Evaluación Final Transversal (EFT)**  
> **Asignatura:** Desarrollo de Aplicaciones Móviles I (`PMY2201`)  
> **Institución:** Duoc UC  
> **Autor:** Abdul Saroukhan (`Abdulksr`)  

---

## 📋 Descripción del Proyecto

**PizzeriaApp** es una aplicación móvil nativa para Android desarrollada en **Kotlin** con **Android Studio** y **Jetpack Compose (Material Design 3)** bajo arquitectura **MVVM + Multimódulo Gradle (`:app → :ui → :data → :utils`)** y principios **SOLID / KISS**. Digitaliza la operación diaria de una pizzería integrando autenticación con recuperación de contraseña, CRUD completo de clientes y pedidos, filtros avanzados y ordenamiento, historial de eventos en tiempo real, coordinación de repartidores, notificaciones automáticas en segundo plano, ContentProvider, BroadcastReceiver, Intents y animaciones Fade In/Out.

---

## 🚀 Funcionalidades Completas de la EFT

1. **🔐 Autenticación y Recuperación de Contraseña (`LoginActivity` + `AuthViewModel` + `AuthRepository`):**
   - Inicio de sesión con validación de correo y contraseña contra lista en memoria (`admin@pizzeria.cl` / `123456`, `abdul@duocuc.cl` / `123456`).
   - Manejo claro de intentos fallidos y flujo completo de restablecimiento de contraseña con transición `AnimatedVisibility`.
   - Opción de **Cerrar Sesión** desde el menú desplegable.
2. **📝 CRUD Completo + Filtros Avanzados y Ordenamiento:**
   - **Clientes (`ClientesScreen` + `ConsultaViewModel`):** Crear, Listar, Buscar, Editar (nombre, dirección, teléfono, correo y preferencias) y Eliminar clientes mediante `AlertDialog`, con botones de acción de alto contraste.
   - **Pedidos (`PedidosActivity` + `RegistroPedidoScreen`):** Crear pedidos seleccionando un **cliente existente** o registrando uno nuevo, con **selector de producto**, **tamaño** (`Mediana`, `Familiar`, `XL`), **cantidad (1–100)** y **preferencia de entrega**; listar en `LazyColumn` con **filtros responsivos (`FlowRow`) por estado** (`Todos`, `En preparación`, `En camino`, `Entregado`), **ordenamiento** (`Recientes` / `Mayor Total`), tarjetas diferenciadas por color de estado, actualización de estado, cancelación y compartir por Intent implícito (`ACTION_SEND`).
3. **📜 Historial de Actividades / Eventos (`HistorialScreen` + `PizzeriaRepository`):**
   - Registro automático con hora exacta de cada operación del sistema (creación/actualización/cancelación de pedidos, CRUD de clientes, sincronización Wi-Fi y alertas de promoción).
4. **🔔 Notificaciones Automáticas (`NotificacionPedidoService`):**
   - Notificaciones nativas con `NotificationChannel` y bloque seguro `try / finally` al avanzar pedidos a *En camino* / *Entregado* y al enviar **alertas de promociones especiales**.
5. **📱 Componentes Android + Arquitectura MVVM / SOLID / KISS:**
   - 4 Activities (`LoginActivity`, `MainActivity`, `PedidosActivity`, `RepartidoresActivity`), `NotificacionPedidoService`, `PedidosContentProvider` (`setNotificationUri` + permiso `READ_PEDIDOS`) y `ConexionWifiReceiver`.
   - `PizzeriaViewModelFactory` (DIP estricto), programación defensiva (`firstOrNull()`), corrutinas seguras (`CancellationException`) y animaciones `AnimatedVisibility` (Fade In/Out).

---

## 📦 Entregables Incluidos

- **Código fuente completo** organizado en 4 módulos Gradle (`:app`, `:ui`, `:data`, `:utils`).
- **Presentación en video (Kaltura, 5–10 min)** demostrando todo el flujo de la aplicación.

---

*Proyecto desarrollado con fines exclusivamente académicos y formativos para Duoc UC.*
