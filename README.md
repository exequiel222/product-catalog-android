# Product Catalog (Android)

App Android de catálogo de productos con carrito de compras, sobre la
[FakeStore API](https://fakestoreapi.com/). Challenge técnico para
[Conexa](https://conexa.ai).

## Funcionalidades

- **Listado** con foto, título, precio en pesos argentinos (hasta 2 decimales) y
  controles para sumar y quitar del carrito.
- **Búsqueda, filtro por categoría y orden** (por precio o por nombre, en los
  dos sentidos) dentro del listado, y **deslizar para actualizar**.
- **Detalle del producto**, desde donde también se agrega al carrito.
- **Carrito**: sumar, restar y eliminar desde el listado, el detalle o su
  pantalla, que muestra el total de unidades y el importe total. Se puede
  vaciar, con confirmación.
- **Persistencia local** del carrito: sobrevive al cierre de la app.
- **Sin conexión**: el listado, los precios en pesos, el carrito y los
  detalles ya abiertos se ven con lo último que se bajó.
- **Estados de pantalla**: carga, error con reintento, lista vacía y «sin
  resultados» con un botón para limpiar los filtros.
- **Precios en pesos**: FakeStore da los precios en dólares y la app los
  convierte con la cotización del dólar oficial de [DolarApi](https://dolarapi.com).
- **Modo claro y oscuro** con una paleta propia de Material 3, derivada de los
  colores de Conexa, y una presentación inicial con su marca.
- **Español e inglés**, y un **menú lateral** para elegir a mano el idioma y el
  modo claro u oscuro (o seguir al teléfono). La elección se recuerda.

## Alcance

**Obligatorio en la consigna**, todo hecho:

- Listado con foto, título, precio en pesos (hasta 2 decimales) y controles
  del carrito.
- Filtro por categoría y búsqueda.
- Carrito: sumar, restar y eliminar, con total de unidades e importe total.
- Persistencia local del carrito.
- Estados de carga, error con reintento y vacío.
- Kotlin, Compose, capas separadas, Coroutines + Flow, Retrofit + OkHttp,
  Navigation Compose e inyección de dependencias.
- Repositorio público, README y AI-LOG.

**Deseable en la consigna:** tests, y un APK de release o un CI que compile.
Están los dos: el CI de Codemagic arma el APK firmado.

**Plus que lista la consigna:**

| Plus | Estado |
|---|---|
| Ordenamiento | Hecho: por precio y por nombre |
| Botón para vaciar el carrito | Hecho, con confirmación |
| Caché offline del catálogo | Hecho: el listado, los detalles abiertos y la cotización (decisión 6) |
| Tests de ViewModels y repositorios | Hecho |
| Modo oscuro | Hecho |
| Accesibilidad | Hecho: descripciones y roles para TalkBack |
| Multi-idioma | Hecho: español e inglés |
| CI | Hecho: Codemagic |

**Fuera de la consigna:**

- El menú lateral, que es dónde se eligen el idioma y el modo claro u oscuro.
- La cotización real del dólar oficial para convertir a pesos: FakeStore da
  los precios en dólares.
- La paleta propia y la presentación inicial con la marca de Conexa.
- La cobertura con Jacoco y el test de arquitectura.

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

Son 127 tests unitarios y 12 instrumentados. Juntos cubren el 95 % del código con
lógica (dominio, datos, ViewModels y reducers). La UI de Compose y la
navegación no tienen tests. `ArchitectureTest` hace cumplir las reglas de
dependencia entre capas y features.

### Release y CI

El APK de release (con R8) se arma en [Codemagic](https://codemagic.io) con
`codemagic.yaml`: un tag `v*` corre los tests unitarios y, si pasan, arma el APK
firmado. El tag da el `versionName` y el número de build da el `versionCode`. El
keystore vive en Codemagic, nunca en el repo.

```bash
git tag v1.0.0 && git push origin v1.0.0
```

En local, `./gradlew assembleRelease` firma con la clave de debug, para probar
el release en un teléfono.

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
│  ├─ settings/       menú lateral: idioma y modo claro u oscuro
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
| Room (con KSP y su plugin de Gradle) | 2.8 | Carrito, y el último listado, detalles y cotización para usar la app sin conexión; esquema exportado en `app/schemas` |
| AppCompat | 1.7 | Idioma por app y modo claro u oscuro elegidos en el menú |
| DataStore Preferences | 1.2 | Guarda el modo claro u oscuro elegido |
| Koin | 4.2 | Inyección de dependencias, un módulo por feature |
| Coil | 3.7 | Carga de las imágenes de los productos |
| JUnit 4, kotlinx-coroutines-test, Turbine | 4.13 · 1.11 · 1.2 | Tests unitarios de casos de uso, ViewModels y flujos |
| MockWebServer (OkHttp) | 5.5 | Tests de los repositorios contra respuestas HTTP |
| koin-test | 4.2 | Verifica que cada dependencia tenga su definición |
| room-testing y AndroidX Test (runner y JUnit) | 2.8 · 1.7 | Tests de los DAO y de la migración en el dispositivo |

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
6. **Una sola estrategia offline para toda la app: primero la red y, si no
   responde, lo último que se bajó.** El listado, el detalle y la cotización
   usan la misma función (`fetchWithLastKnown`), cada uno con su tabla de Room.
   Con conexión siempre se ve lo del momento; sin conexión, lo último guardado.
   Sólo si nunca se bajó nada aparece el error con reintento, en lugar de, por
   ejemplo, precios en otra moneda. El detalle guarda cada producto que se
   abre: sin conexión se ven los ya abiertos, y uno que nunca se abrió muestra
   el error con reintento. Ver ARCHITECTURE, «Sin conexión».
7. **El carrito guarda sólo qué producto y cuántas unidades.** Precio, título y
   foto salen del catálogo, así el carrito siempre muestra los mismos precios
   que el listado. Room lo expone como `Flow`: un cambio hecho en una pantalla
   se ve en todas.
8. **El listado se pide siempre a la API, sin caché en memoria.** Cada
   pantalla que lo necesita (catálogo, carrito) lo baja de nuevo y ve los
   productos y precios del momento; en el catálogo se actualiza deslizando
   hacia abajo (`PullToRefreshBox` de Material). Un caché en memoria ahorraba un
   pedido al abrir el carrito, pero no se enteraba de los cambios y pedía reglas
   de vencimiento: para una app de este tamaño no compensa. Lo guardado en Room
   se usa sólo cuando la API no responde (decisión 6). La búsqueda y el
   filtro se aplican sobre lo cargado, y las categorías salen de los productos:
   una llamada menos y nunca aparece una categoría vacía.
9. **El detalle es una feature propia**, con su endpoint (`products/{id}`), y
   comparte con el catálogo sólo modelos de dominio.
10. **Koin para la inyección de dependencias.** Es una DSL en Kotlin, sin
    procesamiento de anotaciones, y alcanza para este grafo. Un test verifica el
    grafo completo: una dependencia sin definir rompe el test y no la app.
11. **Los argumentos de la ruta llegan resueltos al ViewModel.** El módulo de
    Koin saca el id del producto de la ruta, y el ViewModel se testea sin
    `SavedStateHandle` ni navegación.
12. **Una paleta de marca, sin colores en el código.** Los roles de Material 3
    (claro y oscuro) se generaron por tonos a partir del cian, el violeta y el
    azul marino de Conexa, y todos los pares de texto y fondo pasan el contraste
    AA. Viven en `colors.xml` y `values-night`: los leen el tema de Compose, el
    splash del sistema y la ventana, y ninguna pantalla define un color. No se
    usa el color dinámico, para que la app tenga la misma identidad en todos
    los teléfonos.
13. **Idioma y modo con las APIs de AppCompat.** El idioma se aplica con
    `AppCompatDelegate.setApplicationLocales`, la API de Google para el idioma
    por app: en Android 13 o superior lo guarda el sistema y aparece en sus
    ajustes, y antes lo guarda AppCompat. El modo se aplica con
    `setDefaultNightMode`, que cambia la configuración de la Activity: así los
    colores de `values-night` siguen al modo elegido y no al del teléfono. El
    modo se guarda en DataStore y se aplica al arrancar, antes de la primera
    pantalla, para que no se vea el cambio. Los datos de FakeStore (títulos,
    descripciones y categorías) llegan en inglés y no se traducen.
14. **Dependencias justas.** Cada una se usa en el código: se sacaron las que
    no tenían uso (Espresso, los tests de UI de Compose) y las que vienen vacías
    desde que su API pasó a la librería base (`core-ktx`, `lifecycle-runtime-ktx`,
    `room-ktx`). Koin usa `koin-compose-viewmodel` y no `koin-android`, que
    traía AppCompat y Fragment sólo para registrar el `Context`.
15. **Una sola transición entre pantallas**, definida en `AppNavHost`: un fade
    sin superposición, igual al avanzar y al volver.
16. **Tests que cuidan reglas.** Cada test cubre una regla que podría romperse
    sin que nadie lo note: un cálculo, un error, una carrera entre pedidos. Para
    cada uno se comprobó que falla si se rompe a propósito el código que cuida.

## Estado

- [x] Listado, búsqueda, filtro por categoría, orden y detalle
- [x] Precios en pesos con la cotización del dólar oficial
- [x] Carrito con persistencia local
- [x] Estados de carga, error con reintento y vacío
- [x] Modo oscuro, y menú para elegir el modo y el idioma
- [x] Español e inglés
- [x] Tests unitarios e instrumentados, con cobertura
- [x] Uso sin conexión: listado, detalles abiertos, cotización y carrito
- [x] CI y APK de release en Codemagic

## Marca

El logo y los colores de [Conexa](https://conexa.ai) se usan sólo en la
presentación de este challenge; son de Conexa.

## Uso de IA

Ver [`AI-LOG.md`](AI-LOG.md).
