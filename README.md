# 🍕 PizzeriaApp — Aplicación Móvil Android Completa (Sumativa 3 — Semana 8)

> **Evaluación Sumativa 3 — Experiencia 3 (Semana 8)**  
> **Asignatura:** Desarrollo de Aplicaciones Móviles I (`PMY2201`)  
> **Institución:** Duoc UC  
> **Actividad:** *"Aplicando Android UI"*  
> **Autor:** Abdul Saroukhan (`Abdulksr`)  

---

## 📋 Descripción del Proyecto

**PizzeriaApp** es una aplicación móvil Android desarrollada en **Kotlin** con **Android Studio** y **Jetpack Compose (Material Design 3)** bajo arquitectura **MVVM + Multimódulo Gradle (`:app → :ui → :data → :utils`)** y principios **SOLID / KISS**. Integra los **4 componentes fundamentales de Android** (`Activity`, `Service`, `ContentProvider` y `BroadcastReceiver`) junto con **Intents explícitos, implícitos e Intent Filter**.

---

## 🏗️ Componentes Fundamentales de Android Implementados

### 1. 📱 Múltiples `Activity` e Intents Explícitos
- **`MainActivity`:** Pantalla principal con logotipo vectorial (`ic_pizza_logo.xml`), resumen reactivo de clientes/pedidos, navegación mediante **Intents explícitos** hacia `PedidosActivity` y `RepartidoresActivity`, solicitud de permiso `POST_NOTIFICATIONS` (Android 13+) y registro en vivo del `BroadcastReceiver`.
- **`PedidosActivity`:** Gestión completa de pedidos en 2 pestañas: **Listado (`LazyColumn`)** con botones para **Avanzar estado** (*En preparación → En camino → Entregado*), **Cancelar pedido** y **Compartir**; y **Nuevo Pedido** con validaciones en tiempo real y selector defensivo (`firstOrNull()`).
- **`RepartidoresActivity`:** Seguimiento de repartidores disponibles/en reparto y consulta directa al `PedidosContentProvider` mediante `contentResolver.query(...)`.

### 2. 🔔 `Service` en Segundo Plano (`NotificacionPedidoService`)
- Se inicia mediante `startService(Intent(...))` cada vez que un pedido cambia a *"En camino"* o *"Entregado"*.
- Crea el `NotificationChannel` (Android 8+) y envía una notificación nativa (`NotificationCompat.Builder`) ejecutada en corrutina de segundo plano (`Dispatchers.IO`), funcionando incluso si la aplicación pasa a segundo plano.

### 3. 📦 `ContentProvider` con Permisos (`PedidosContentProvider`)
- Expone los pedidos registrados en `content://com.pizzeriaapp.provider/pedidos` mediante `UriMatcher` y `MatrixCursor` (`_id`, `cliente`, `estado`, `total`, `cantidad_pizzas`).
- Protegido en `AndroidManifest.xml` con el permiso personalizado `com.pizzeriaapp.permission.READ_PEDIDOS`.

### 4. 📶 `BroadcastReceiver` con `IntentFilter` (`ConexionWifiReceiver`)
- Escucha eventos de conectividad Wi-Fi (`ConnectivityManager.CONNECTIVITY_ACTION`) y la acción de sincronización `com.pizzeriaapp.ACTION_SYNC_PEDIDOS`.
- Verifica transporte Wi-Fi (`NetworkCapabilities.TRANSPORT_WIFI`) y notifica al usuario mediante `Toast` y actualización en pantalla.

### 5. 🔗 Intents Implícitos e `IntentFilter` (Deep Link)
- **Intent Implícito (`Intent.ACTION_SEND`):** Permite compartir el resumen formateado de cualquier pedido por correo, mensajería u otra app externa usando `Intent.createChooser(...)`.
- **Intent Filter (`ACTION_VIEW`):** Configurado en `PedidosActivity` para abrir la app desde enlaces externos `pizzeriaapp://pedido/confirmar`.

---

## 💎 Arquitectura MVVM, SOLID y KISS

- **DIP estricto con `PizzeriaViewModelFactory`:** `MainViewModel`, `RegistroViewModel` y `ConsultaViewModel` dependen únicamente de la interfaz `PizzeriaRepository`.
- **Programación Defensiva y Vistas KISS:** `catalogo.firstOrNull()` en `RegistroPedidoScreen`, cálculo de totales delegado a `MainViewModel.calcularTotalPedido()`, y validaciones en tiempo real (`isError`) en `OutlinedTextField`.

---

## ▶️ Cómo Ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Abdulksr/Sistema-Pedidos-Mobile.git
   ```
2. Abrir en **Android Studio** y esperar **Gradle Sync**.
3. Ejecutar sobre un **AVD (API 31+)** o dispositivo físico presionando **Run (▶)** y conceder el permiso de notificaciones al iniciar.

---

*Proyecto desarrollado con fines exclusivamente académicos y formativos para Duoc UC.*
