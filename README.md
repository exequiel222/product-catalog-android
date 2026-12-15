# Product Catalog (Android)

App Android de catálogo de productos con carrito de compras, sobre la
[FakeStore API](https://fakestoreapi.com/). Challenge técnico para
[Conexa](https://conexa.ai).

## Funcionalidades

- **Listado** con foto, título, precio en pesos argentinos (hasta 2 decimales) y
  controles para sumar y quitar del carrito.
- **Búsqueda y filtro por categoría** dentro del listado.
- **Detalle del producto**, desde donde también se agrega al carrito.
- **Carrito**: sumar, restar y eliminar desde el listado, el detalle o su
  pantalla, que muestra el total de unidades y el importe total. Se puede
  vaciar, con confirmación.
- **Persistencia local** del carrito: sobrevive al cierre de la app.
- **Estados de pantalla**: carga, error con reintento, lista vacía y «sin
  resultados» con un botón para limpiar los filtros.
- **Precios en pesos**: FakeStore da los precios en dólares y la app los
  convierte con la cotización del dólar oficial de [DolarApi](https://dolarapi.com).
- **Modo claro y oscuro**, con color dinámico en Android 12 o superior, y una
  presentación inicial con la marca de Conexa.

## Cómo levantar el proyecto

### Requisitos

- JDK 17 o superior.
- Android SDK 37 (compileSdk 37.2). El SDK lo instala Android Studio; si se
  compila por consola, `local.properties` tiene que apuntar a él (`sdk.dir=…`).
- Un dispositivo o emulador con Android 8.0 (API 26) o superior.
- Una versión de Android Studio que soporte AGP 9.5, si se abre desde el IDE.

No hace falta ninguna clave ni configuración: las dos APIs son públicas.

### Correr la app

```bash
git clone https://github.com/exequiel222/product-catalog-android.git
```

```bash
cd product-catalog-android
```

```bash
./gradlew installDebug
```

`installDebug` compila e instala la app en el dispositivo conectado. Desde
Android Studio alcanza con abrir la carpeta y ejecutar la configuración `app`.

### Tests

```bash
./gradlew testDebugUnitTest
```

Los tests de Room (DAO y migración de la base) corren en un dispositivo o
emulador conectado:

```bash
./gradlew connectedDebugAndroidTest
```

Cobertura con Jacoco; el reporte HTML queda en `app/build/reports/coverage/`:

```bash
./gradlew createDebugUnitTestCoverageReport
```

```bash
./gradlew createDebugAndroidTestCoverageReport
```

Son 107 tests unitarios y 7 instrumentados. Juntos cubren el 95 % del código con
lógica (dominio, datos, ViewModels y reducers). La UI de Compose y la
navegación no tienen tests.

## Arquitectura elegida

Un solo módulo `app`, organizado por features. Cada feature tiene tres capas, y
la presentación sigue un flujo unidireccional (MVI):

```
Screen ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ API / Room
   ▲                  │
   └──── State ───────┤
                      └── Effect ──▶ Route ──▶ Router (navegación)
```

| Capa | Qué tiene | Depende de |
|---|---|---|
| `domain` | Modelos con su lógica (`ProductModel`, `CartModel`, `MoneyModel`…), interfaces de repositorio y casos de uso | nada de Android |
| `data` | APIs de Retrofit, DTOs, DAOs y entidades de Room, mappers e implementaciones de los repositorios | `domain` |
| `presentation` | Contract (estado, intenciones y efectos), reducer y ViewModel; en `ui/`, las pantallas de Compose | `domain` |

```
app/src/main/kotlin/dev/exequiel/catalog/
├─ core/            bases compartidas: errores, DataResult, casos de uso base,
│                   ViewModel MVI, dinero, componentes Base* de Compose, tema
├─ feature/
│  ├─ splash/         presentación inicial
│  ├─ catalog/        listado, búsqueda y filtros
│  ├─ productdetail/  detalle del producto
│  ├─ cart/           carrito y su persistencia
│  └─ exchangerate/   cotización del dólar (sin pantallas)
├─ navigation/      AppRouter y AppNavHost: los únicos que conocen todas las features
├─ database/        AppDatabase (Room) y sus migraciones
└─ di/              appModules: la lista de módulos de Koin
```

Reglas principales:

- Una feature puede usar el `domain` de otra, nunca su `data` ni su
  `presentation`. Un componente de UI que comparten dos features va a
  `core/presentation` con el prefijo `Base`.
- El ViewModel nunca navega: emite un efecto y la `Route` le pide la navegación
  al router de su feature.
- Los errores tienen tipo: la capa de datos traduce las excepciones a un
  `AppError` (`Network`, `NotFound`, `Server`…) y los casos de uso devuelven un
  `DataResult`. El ViewModel nunca recibe una excepción.

El detalle de cada capa, la política de nombres y el checklist para crear una
feature están en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Librerías externas

| Librería | Versión | Para qué |
|---|---|---|
| Kotlin, Coroutines y Flow | 2.5 · 1.11 | Lenguaje y asincronismo: pedidos de red, observación del carrito |
| Jetpack Compose + Material 3 | BOM 2026.12 | UI declarativa, tema claro y oscuro |
| AndroidX Lifecycle | 2.11 | ViewModels y recolección del estado según el ciclo de vida |
| Navigation Compose | 2.10 | Navegación con rutas tipadas (`@Serializable`) |
| Retrofit + OkHttp | 3.0 · 5.5 | Cliente HTTP de FakeStore y DolarApi; logging de red sólo en debug |
| kotlinx.serialization | 1.13 | JSON de las APIs y rutas de navegación |
| Room (con KSP y su plugin de Gradle) | 2.8 | Carrito y cotización guardados; esquema exportado en `app/schemas` |
| Koin | 4.2 | Inyección de dependencias, un módulo por feature |
| Coil | 3.7 | Carga de las imágenes de los productos |
| JUnit 4, kotlinx-coroutines-test, Turbine | 4.13 · 1.11 · 1.2 | Tests unitarios de casos de uso, ViewModels y flujos |
| MockWebServer (OkHttp) | 5.5 | Tests de los repositorios contra respuestas HTTP |
| koin-test | 4.2 | Verifica que cada dependencia tenga su definición |
| room-testing y AndroidX Test | 2.8 · 1.3 | Tests de los DAO y de la migración en el dispositivo |

No se usan librerías de mocks: los tests usan fakes escritos a mano.

## Decisiones principales

1. **Un módulo, separado por paquetes.** Para una app de este tamaño, los
   módulos de Gradle suman configuración sin beneficio. Las reglas entre capas
   y features están escritas en `ARCHITECTURE.md`.
2. **MVI con un ViewModel base.** El estado es un único `StateFlow` inmutable
   que sólo cambia con las funciones puras del reducer. Los efectos de una sola
   vez (navegar, mostrar un error) van por un `Channel`: llegan una sola vez y no
   se pierden si la pantalla no estaba escuchando, por ejemplo durante una
   rotación.
3. **El modelo de dominio es el que usa la UI.** No hay un modelo de UI aparte
   que sólo copie campos: el modelo lleva su lógica (totales del carrito,
   conversión de precio, filtros) y se testea sin Android.
4. **Dinero en centavos, con su moneda.** `MoneyModel` guarda un `Long` en
   centavos y la moneda: no hay errores de redondeo al sumar, y no se pueden
   sumar dólares con pesos ni mostrar dólares como pesos. El formato
   (`$ 1.234,56`) usa separadores fijos para no depender del idioma del teléfono.
5. **Precios en pesos con el dólar oficial.** Se usa el precio de venta, que es
   lo que paga quien compra en pesos algo que cuesta dólares. Los productos y la
   cotización se piden en paralelo.
6. **La cotización no corta el flujo.** Se baja al arrancar la app y se guarda
   en Room. El catálogo usa la guardada al instante y, si tiene más de 15
   minutos, la actualiza en segundo plano; si la API falla, sigue la última
   conocida. Sólo la primera vez, sin nada guardado, hay que esperarla: si no
   hay conexión, el listado muestra el error con reintento en lugar de precios
   en otra moneda.
7. **El carrito guarda sólo qué producto y cuántas unidades.** Precio, título y
   foto salen del catálogo, así el carrito siempre muestra los mismos precios
   que el listado. Room lo expone como `Flow`: un cambio hecho en una pantalla
   se ve en todas.
8. **El listado se pide una vez por sesión.** Queda en memoria y lo comparten el
   catálogo y el carrito; un `Mutex` evita dos pedidos simultáneos. La búsqueda y
   el filtro se aplican sobre lo cargado, y las categorías salen de los
   productos: una llamada menos y nunca aparece una categoría vacía.
9. **El detalle es una feature propia**, con su endpoint (`products/{id}`), y
   comparte con el catálogo sólo modelos de dominio.
10. **Koin para la inyección de dependencias.** Es una DSL en Kotlin, sin
    procesamiento de anotaciones, y alcanza para este grafo. Un test verifica el
    grafo completo: una dependencia sin definir rompe el test y no la app.
11. **Los argumentos de la ruta llegan resueltos al ViewModel.** El módulo de
    Koin saca el id del producto de la ruta, y el ViewModel se testea sin
    `SavedStateHandle` ni navegación.
12. **Una sola transición entre pantallas**, definida en `AppNavHost`: un fade
    sin superposición, igual al avanzar y al volver.
13. **Tests que cuidan reglas.** Cada test cubre una regla que podría romperse
    sin que nadie lo note: un cálculo, un error, una carrera entre pedidos. Para
    cada uno se comprobó que falla si se rompe a propósito el código que cuida.

## Estado

- [x] Listado, búsqueda, filtro por categoría y detalle
- [x] Precios en pesos con la cotización del dólar oficial
- [x] Carrito con persistencia local
- [x] Estados de carga, error con reintento y vacío
- [x] Modo oscuro
- [x] Tests unitarios e instrumentados, con cobertura
- [ ] Caché offline del listado: hoy, sin conexión, el carrito y la cotización
      quedan guardados, pero el listado y el carrito no se pueden ver
- [ ] Ordenamiento del listado
- [ ] Inglés (hoy la app está sólo en español)
- [ ] CI y APK de release

## Marca

El logo y los colores de [Conexa](https://conexa.ai) se usan sólo en la
presentación de este challenge; son de Conexa.

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
