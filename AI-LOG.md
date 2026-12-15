# AI-LOG

Registro de cómo se usó IA en este proyecto: qué se le pidió, qué se aceptó,
qué se corrigió a mano y por qué.

Herramienta: Claude Code (Claude Opus 5.5).

## 2026-12-14 · Repositorio y proyecto base

- **Pedido:** crear el repositorio público con `gh` y un proyecto Android vacío
  con las versiones estables al día.
- **Qué hizo la IA:** creó el repo, consultó las últimas versiones estables en
  Google Maven, Maven Central y Gradle, y escribió el esqueleto (version catalog,
  AGP 9 con Kotlin integrado, Compose + Material 3, tema claro/oscuro, ícono
  adaptativo, `.gitignore`).
- **Revisión humana:** pendiente.

## 2026-12-14 · Arquitectura

- **Pedido:** tomar como base la arquitectura por features de un proyecto KMP
  propio (Intent → ViewModel → Presenter → State, use cases, router por
  feature, un módulo de DI por feature), analizarla y corregir sus debilidades
  antes de escribir funcionalidad.
- **Análisis de la IA, aceptado:**
  - Los use cases y los modelos vivían en la capa de datos, y el repositorio
    devolvía DTOs. Ahora hay un paquete `core/domain` sin dependencias de Android.
  - El estado era un `MutableState` de Compose expuesto en público. Ahora es un
    `StateFlow` de sólo lectura con `update {}` atómico.
  - Flags sueltos (`isLoading`, `isError`…) permitían estados imposibles. Ahora
    hay un `ContentState` sellado.
  - El ViewModel guardaba un router con el `NavController`, que se rompe al
    recrearse la Activity. Ahora el ViewModel emite efectos y el router vive en
    la UI.
  - Las fallas no tenían tipo. Ahora hay un `AppError` y `FlowUseCase` para lo
    que se observa.
- **Qué hizo la IA:** el esqueleto por paquetes, las bases (`UseCase`,
  `FlowUseCase`, `StateHolder`, `BasePresenter`, `MviViewModel`,
  `StateContent`), el cliente de red, las dos features vacías, la navegación
  type-safe y los tests de las bases.
- **Corrección humana:** la IA había armado el esqueleto como multi-módulo
  (`:core:*`, `:feature:*`) con convention plugins en `build-logic/`. Lo
  descarté por sobreingeniería para una app de dos pantallas, y quedó un solo
  módulo separado por paquetes. Las fronteras entre capas se mantienen por
  convención (ver `docs/ARCHITECTURE.md`).
- **Revisión humana:** pendiente.

## 2026-12-14 · Feature de ejemplo: listado del catálogo

- **Pedido:** implementar una feature de ejemplo con la arquitectura.
- **Qué hizo la IA:** el recorrido completo del listado: `ProductRepositoryImpl`
  con su mapper, `GetProductsUseCase`, el ViewModel conectado (con
  cancelación de la carga anterior al reintentar), `ProductList` y
  `ProductItem` con Coil, y el formato de precios en pesos (`PriceFormatter`).
  También los tests del repositorio, del ViewModel y del formato.
- **Decisiones:**
  - El precio usa un patrón fijo y no `NumberFormat.getCurrencyInstance`, para
    que el resultado no dependa de la versión de Android.
  - Un monto entero se muestra sin decimales y uno con centavos siempre con
    dos (`$ 22,30`).
  - El repositorio falso de los tests simula latencia: sin ella, el
    `StateFlow` puede fusionar `Loading` con el resultado.
- **Revisión humana:** pendiente.

## 2026-12-14 · Vuelta al proyecto base

- **Decisión humana:** borrar todo el código (arquitectura, listado y tests) y
  volver a un proyecto vacío con una pantalla de prueba, para avanzar por
  partes y revisar cada etapa antes de seguir.
- **Qué hizo la IA:** dejó sólo `MainActivity` con la pantalla de prueba y el
  tema, redujo las dependencias a las de Compose, y pasó `compileSdk` a 37.2
  porque Compose 1.13 (BOM 2026.12) pide la API 37.1 o posterior. Compiló
  `assembleDebug`.

## 2026-12-14 · Dependencias

- **Pedido:** qué dependencias hacen falta para la consigna, y agregarlas.
- **Propuesta de la IA, aceptada:** Coroutines, Retrofit + OkHttp con
  kotlinx.serialization, Navigation Compose, Koin, lifecycle-compose, Coil y
  Room con KSP. Para tests: coroutines-test, Turbine y MockWebServer.
- **Decisiones:**
  - Room y no DataStore para el carrito: es una tabla de renglones, Room la
    expone como `Flow` y la misma base sirve para la caché offline.
  - Sin `material-icons-extended`: los pocos íconos van como vector drawables.
  - Room con su plugin de Gradle, para exportar el esquema en `app/schemas`.
- **Verificación:** `assembleDebug` compila sin warnings, y KSP funciona con el
  Kotlin integrado de AGP 9.
