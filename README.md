# 🍕 PizzeriaApp — Aplicación Móvil Android en Kotlin (MVVM + SOLID + KISS)

> **Experiencia 3 — Semana 7 (Actividad Formativa)**  
> **Asignatura:** Desarrollo de Aplicaciones Móviles I (`PMY2201`)  
> **Institución:** Duoc UC  
> **Actividad:** *"Utilizando patrones en Aplicaciones Móviles"*  
> **Autor:** Abdul Saroukhan (`Abdulksr`)  

---

## 📋 Descripción del Proyecto

**PizzeriaApp** es una aplicación móvil Android desarrollada en **Kotlin** con **Android Studio** y **Jetpack Compose (Material Design 3)**, reestructurada bajo el patrón arquitectónico **MVVM (Model–View–ViewModel)** y los principios de diseño **SOLID** y **KISS**. Mantiene su arquitectura multimódulo en Gradle (`:app → :ui → :data → :utils`), gestión reactiva con **LiveData**, corrutinas seguras con **Kotlin Coroutines**, animaciones **Fade In/Out (`AnimatedVisibility`)**, menú **`DropdownMenu`** con íconos y notificaciones **`CircularProgressIndicator`**.

---

## 🏗️ Arquitectura MVVM + Multimódulo (Gradle Kotlin DSL)

```text
:app  ──▶  :ui (View + ViewModel)  ──▶  :data (Model + Repository)  ──▶  :utils
```

```text
PizzeriaApp/
├── utils/                                          <- Módulo de Utilidades (com.pizzeriaapp.utils)
│   └── src/main/java/com/pizzeriaapp/utils/
│       ├── annotation/Promocionable.kt             <- Anotación personalizada @Promocionable
│       ├── ReflectionUtil.kt                       <- Inspección dinámica
│       └── Validacion.kt                           <- Validaciones puras Android (Regex correo, teléfono, rango 1..100)
├── data/                                           <- Capa MODEL (com.pizzeriaapp.data)
│   └── src/main/java/com/pizzeriaapp/data/
│       ├── model/                                  <- Usuario, Cliente, Repartidor, Producto, Pedido, Promociones
│       ├── repository/
│       │   ├── PizzeriaRepository.kt               <- Interfaz de repositorio (Principio DIP - SOLID)
│       │   └── PizzeriaRepositoryImpl.kt           <- Implementación única en memoria con LiveData compartido
│       └── service/
│           └── PizzeriaService.kt                  <- Inventario encapsulado (private) y validación cantidad > 0
├── ui/                                             <- Capas VIEWMODEL y VIEW (com.pizzeriaapp.ui)
│   └── src/main/java/com/pizzeriaapp/ui/
│       ├── viewmodel/
│       │   ├── MainViewModel.kt                    <- Estado de inicio (Resumen), navegación y carga segura
│       │   ├── RegistroViewModel.kt                <- Lógica de formulario, validaciones y guardado asíncrono
│       │   └── ConsultaViewModel.kt                <- Consulta de catálogo de productos (con filtro) y clientes
│       └── view/
│           ├── PizzeriaAppScreen.kt                <- Contenedor: TopAppBar, DropdownMenu, ProgressIndicator y AnimatedVisibility
│           ├── ResumenScreen.kt                    <- Vista KISS de Resumen General y Pedidos Registrados
│           ├── ClientesScreen.kt                   <- Vista KISS de Gestión de Clientes
│           ├── ProductosScreen.kt                  <- Vista KISS de Catálogo de Productos con buscador
│           └── RegistroPedidoScreen.kt             <- Vista KISS de Formulario con selector de producto
└── app/                                            <- Módulo Principal Android (com.pizzeriaapp)
    └── src/main/java/com/pizzeriaapp/
        ├── MainActivity.kt                         <- Conecta los 3 ViewModels con PizzeriaAppScreen
        └── ui/theme/                               <- Tema visual Material Design 3
```

---

## 💎 Principios SOLID y KISS Aplicados

- **Single Responsibility Principle (SRP):** Cada clase cumple una única responsabilidad (`Cliente` y `PizzeriaService` sin lógica de consola; cada pantalla en su propio archivo; cada ViewModel dedicado a su pantalla).
- **Dependency Inversion Principle (DIP):** `MainViewModel`, `RegistroViewModel` y `ConsultaViewModel` dependen de la interfaz `PizzeriaRepository`, desacoplando los ViewModels de la fuente concreta de datos.
- **KISS (Keep It Simple, Stupid):** Los Composables en `ui/view/` contienen únicamente código de presentación y delegan toda la lógica y validaciones a los ViewModels.
- **Corrutinas Seguras:** Control de operaciones concurrentes (`if (_cargando.value == true) return`), manejo explícito de `CancellationException` y limpieza garantizada en bloque `finally`.

---

## ▶️ Cómo Ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Abdulksr/Sistema-Pedidos-Mobile.git
   ```
2. Abrir en **Android Studio** y esperar a que termine **Gradle Sync**.
3. Ejecutar en un **AVD (API 31+)** o dispositivo físico presionando **Run (▶)**.

---

*Proyecto desarrollado con fines exclusivamente académicos y formativos para Duoc UC.*
