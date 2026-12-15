# Product Catalog (Android)

App Android de catálogo de productos con carrito de compras, sobre la
[FakeStore API](https://fakestoreapi.com/).

> 🚧 **En construcción.** Ya están la arquitectura y el catálogo (listado,
> búsqueda, filtro por categoría y detalle); el carrito se suma en la próxima
> etapa (ver [Estado](#estado)).

## Funcionalidades previstas

- Listado de productos: foto, título, precio en pesos argentinos (máx. 2 decimales) y controles para sumar/quitar del carrito.
  FakeStore da los precios en dólares: se convierten a pesos con la cotización del
  dólar oficial (precio de venta) de [DolarApi](https://dolarapi.com), que se pide
  una vez por sesión.
- Filtro por categoría y búsqueda dentro del listado.
- Carrito: sumar, restar y eliminar; total de ítems e importe total.
- Persistencia local del carrito.
- Estados de pantalla: carga, error con reintento y lista vacía.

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
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, MockWebServer |
| Build | Gradle 9.9 · AGP 9.5 (Kotlin integrado) · version catalog |
| SDK | minSdk 26 · compileSdk 37.2 · targetSdk 37 · JDK 17 |

## Arquitectura

Un solo módulo, separado por paquetes: `core/` con las bases y `feature/<nombre>/`
con tres capas (`domain`, `data`, `presentation`). La presentación sigue un flujo
unidireccional:

```
Screen ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ API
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

## Estado

- [x] Proyecto base (Compose, tema claro/oscuro con color dinámico, pantalla de prueba)
- [x] Dependencias del stack
- [x] Arquitectura por features y capas (bases en `core/`)
- [x] Listado + filtros + búsqueda, y detalle del producto
- [x] Precios convertidos a pesos con la cotización del dólar oficial
- [ ] Carrito + persistencia
- [ ] Tests (bases, catálogo) y CI

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
