# Product Catalog (Android)

Catálogo de productos con carrito sobre la [FakeStore API](https://fakestoreapi.com/).
Challenge técnico para [Conexa](https://conexa.ai).

## Funcionalidades

- Listado con foto, título, precio en pesos y controles del carrito.
- Búsqueda, filtro por categoría, orden por precio o nombre y deslizar para actualizar.
- Detalle del producto, con agregar al carrito.
- Carrito con total de unidades e importe; sumar, restar, eliminar y vaciar.
- Persistencia local del carrito.
- Uso sin conexión: listado, detalles ya abiertos, cotización y carrito.
- Estados de carga, error con reintento, vacío y sin resultados.
- Precios convertidos a pesos con el dólar oficial de [DolarApi](https://dolarapi.com).
- Modo claro y oscuro, español e inglés, elegibles desde un menú lateral.
- Accesibilidad: descripciones para TalkBack y controles de 48 dp como mínimo.

## Alcance

| Consigna | Estado |
|---|---|
| Obligatorio: listado, filtro, búsqueda, carrito, persistencia y estados | Hecho |
| Deseable: tests y APK de release o CI | Hecho (Codemagic) |
| Plus: ordenamiento, vaciar carrito, caché offline, tests, modo oscuro, accesibilidad, multi-idioma, CI | Hecho |

Fuera de la consigna: menú lateral, cotización real del dólar, paleta y splash
con la marca de Conexa, cobertura con Jacoco y test de arquitectura.

## Cómo levantar el proyecto

Requisitos: JDK 17, Android SDK 37 y un dispositivo con Android 8.0 (API 26) o
superior. Las APIs son públicas: no hace falta ninguna clave.

```bash
git clone https://github.com/exequiel222/product-catalog-android.git
```

```bash
cd product-catalog-android
```

```bash
./gradlew installDebug
```

También se puede abrir la carpeta en Android Studio y ejecutar `app`.

### Tests

```bash
./gradlew testDebugUnitTest
```

```bash
./gradlew connectedDebugAndroidTest
```

```bash
./gradlew createDebugUnitTestCoverageReport
```

127 tests unitarios y 12 instrumentados (Room y migraciones), con 95 % de
cobertura del código con lógica. `ArchitectureTest` verifica las reglas entre
capas y features.

### Release y CI

Un tag `v*` dispara [Codemagic](https://codemagic.io) (`codemagic.yaml`): corre los
tests unitarios y arma el APK de release firmado. El keystore vive en Codemagic.

```bash
git tag v1.0.0 && git push origin v1.0.0
```

## Arquitectura

Un módulo `app`, organizado por features, con tres capas y MVI en la presentación.

```
Screen ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ API / Room
   ▲                  │
   └──── State ───────┤
                      └── Effect ──▶ Route ──▶ Router (navegación)
```

| Capa | Contenido | Depende de |
|---|---|---|
| `domain` | Modelos, interfaces de repositorio y casos de uso | nada de Android |
| `data` | APIs, DTOs, entidades y DAOs de Room, mappers y repositorios | `domain` |
| `presentation` | Contract, reducer, ViewModel y pantallas de Compose en `ui/` | `domain` |

```
app/src/main/kotlin/dev/exequiel/catalog/
├─ core/            errores, casos de uso y ViewModel base, dinero, estrategia offline, componentes Base*, tema
├─ feature/
│  ├─ splash/
│  ├─ catalog/        listado, búsqueda, filtros y orden
│  ├─ productdetail/  detalle
│  ├─ cart/           carrito
│  ├─ settings/       idioma y modo
│  └─ exchangerate/   cotización del dólar
├─ navigation/      AppRouter y AppNavHost
├─ database/        AppDatabase y migraciones
└─ di/              módulos de Koin
```

Reglas, política de nombres y checklist para una feature nueva:
[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Decisiones principales

1. Un solo módulo separado por paquetes.
2. MVI: un `StateFlow` inmutable por pantalla, reducer con funciones puras y efectos por `Channel`.
3. El modelo de dominio es el que usa la UI; no hay modelo de UI aparte.
4. Dinero en centavos con su moneda (`MoneyModel`).
5. Precios en pesos con el precio de venta del dólar oficial; productos y cotización se piden en paralelo.
6. Una sola estrategia offline (`fetchWithLastKnown`): primero la red y, si no responde, lo último guardado en Room.
7. El carrito guarda sólo producto y cantidad; precio, título y foto salen del listado.
8. Sin caché en memoria: el listado se pide a la API en cada pantalla.
9. El detalle es una feature propia, con su endpoint `products/{id}`.
10. Koin para la inyección de dependencias, con un test que verifica el grafo.
11. Paleta de Material 3 derivada de la marca, sólo en recursos y sin color dinámico.
12. Idioma y modo con `AppCompatDelegate`; el modo se guarda en DataStore.
13. Sólo las dependencias que se usan.
14. Tests con fakes escritos a mano, sin librerías de mocks.

## Librerías

| Librería | Versión | Uso |
|---|---|---|
| Kotlin, Coroutines y Flow | 2.5 · 1.11 | Lenguaje y asincronismo |
| Jetpack Compose + Material 3 | BOM 2026.12 | UI |
| AndroidX Lifecycle | 2.11 | ViewModels |
| Navigation Compose | 2.10 | Navegación tipada |
| Retrofit + OkHttp | 3.0 · 5.5 | HTTP |
| kotlinx.serialization | 1.13 | JSON y rutas |
| Room | 2.8 | Carrito y datos sin conexión |
| AppCompat | 1.7 | Idioma por app y modo |
| DataStore Preferences | 1.2 | Modo elegido |
| Koin | 4.2 | Inyección de dependencias |
| Coil | 3.7 | Imágenes |
| JUnit 4, coroutines-test, Turbine, MockWebServer, koin-test | | Tests unitarios |
| room-testing, AndroidX Test | 2.8 · 1.7 | Tests instrumentados |

## Marca

El logo y los colores de [Conexa](https://conexa.ai) se usan sólo en la
presentación de este challenge.

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
