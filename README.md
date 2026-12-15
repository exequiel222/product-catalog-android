# Product Catalog (Android)

App Android de catálogo de productos con carrito de compras, sobre la
[FakeStore API](https://fakestoreapi.com/).

> 🚧 **En construcción.** Ya están el catálogo y el carrito; faltan la CI y
> algunos extras (ver [Estado](#estado)).

## Funcionalidades

- Listado de productos: foto, título, precio en pesos argentinos (máx. 2 decimales) y controles para sumar/quitar del carrito.
  FakeStore da los precios en dólares: se convierten a pesos con la cotización del
  dólar oficial (precio de venta) de [DolarApi](https://dolarapi.com). La app la
  baja al arrancar y la guarda en Room; el catálogo usa la guardada al instante
  y la actualiza en segundo plano cada 15 minutos. Si la API falla, sigue con la
  última conocida.
- Filtro por categoría y búsqueda dentro del listado.
- Carrito: sumar, restar y eliminar desde el listado, el detalle o su pantalla, que
  muestra el total de unidades y el importe total. Se puede vaciar, con
  confirmación.
- Persistencia local del carrito con Room. Se guarda qué producto y cuántas
  unidades; precio, título y foto salen del catálogo, así el carrito siempre
  muestra los mismos precios que el listado.
- Estados de pantalla: carga, error con reintento y lista vacía.

- Presentación al abrir la app con el logo de Conexa, en modo claro y oscuro:
  el splash del sistema muestra el isotipo y sigue una pantalla con el logo
  completo, el challenge y el autor, con los mismos colores.

## Stack

| Tema | Elección |
|---|---|
| Lenguaje | Kotlin 2.5 |
| UI | Jetpack Compose (Material 3, BOM 2026.12) |
| Asincronismo | Coroutines + Flow |
| Red | Retrofit 3 + OkHttp 5 + kotlinx.serialization (FakeStore API y DolarApi) |
| Navegación | Navigation Compose 2.10 (rutas type-safe) |
| DI | Koin 4.2 |
| Persistencia | Room 2.8 (KSP) |
| Imágenes | Coil 3 |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, MockWebServer, koin-test |
| Build | Gradle 9.9 · AGP 9.5 (Kotlin integrado) · version catalog |
| SDK | minSdk 26 · compileSdk 37.2 · targetSdk 37 · JDK 17 |

## Arquitectura

Un solo módulo, separado por paquetes: `core/` con las bases y `feature/<nombre>/`
con tres capas (`domain`, `data`, `presentation`). La presentación sigue un flujo
unidireccional:

```
Screen ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ API / Room
   ▲                  │
   └──── State ───────┤
                      └── Effect ──▶ Route ──▶ Router (navegación)
```

Las reglas, qué va en cada capa, la política de nombres y el checklist para crear
una feature están en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Cómo correrlo

Requisitos: JDK 17 y Android SDK 37.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Los tests de los DAO y de las migraciones de Room corren en un dispositivo o emulador:

```bash
./gradlew connectedDebugAndroidTest
```

Cobertura con Jacoco (el reporte HTML queda en `app/build/reports/coverage/`):

```bash
./gradlew createDebugUnitTestCoverageReport          # tests unitarios
./gradlew createDebugAndroidTestCoverageReport       # tests en el dispositivo
```

Con los dos, el código con lógica (dominio, datos, ViewModels y reducers) queda
cubierto en un 95 %. La UI de Compose y la navegación no tienen tests.

## Estado

- [x] Proyecto base (Compose, tema claro/oscuro con color dinámico, pantalla de prueba)
- [x] Dependencias del stack
- [x] Arquitectura por features y capas (bases en `core/`)
- [x] Listado + filtros + búsqueda, y detalle del producto
- [x] Precios convertidos a pesos con la cotización del dólar oficial
- [x] Carrito + persistencia
- [x] Tests unitarios (bases, catálogo, detalle, cotización, carrito) e instrumentados (DAO y migraciones)
- [ ] CI

## Marca

El logo y los colores de [Conexa](https://conexa.ai) se usan sólo en la
presentación de este challenge; son de Conexa.

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
