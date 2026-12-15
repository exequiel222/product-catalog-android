# Product Catalog (Android)

App Android de catálogo de productos con carrito de compras, sobre la
[FakeStore API](https://fakestoreapi.com/).

> 🚧 **En construcción.** Por ahora el repo tiene el proyecto base vacío; las
> features se suman por etapas (ver [Estado](#estado)).

## Funcionalidades previstas

- Listado de productos: foto, título, precio en pesos argentinos (máx. 2 decimales) y controles para sumar/quitar del carrito.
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
| Red | Retrofit 3 + OkHttp 5 + kotlinx.serialization |
| Navegación | Navigation Compose 2.10 (rutas type-safe) |
| DI | Koin 4.2 |
| Persistencia | Room 2.8 (KSP) |
| Imágenes | Coil 3 |
| Tests | JUnit 4, kotlinx-coroutines-test, Turbine, MockWebServer |
| Build | Gradle 9.9 · AGP 9.5 (Kotlin integrado) · version catalog |
| SDK | minSdk 26 · compileSdk 37.2 · targetSdk 37 · JDK 17 |

## Cómo correrlo

Requisitos: JDK 17 y Android SDK 37.

```bash
./gradlew assembleDebug
```

## Estado

- [x] Proyecto base (Compose, tema claro/oscuro con color dinámico, pantalla de prueba)
- [x] Dependencias del stack
- [ ] Arquitectura por features y capas
- [ ] Listado + filtros + búsqueda
- [ ] Carrito + persistencia
- [ ] Tests y CI

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
