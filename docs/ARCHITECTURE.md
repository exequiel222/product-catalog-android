# Arquitectura

Un solo módulo `app`, separado por paquetes. Cada feature tiene tres capas
(`domain`, `data`, `presentation`) y la presentación sigue un flujo
unidireccional: la UI manda intenciones, el ViewModel actualiza un estado y emite
efectos de una sola vez.

La feature [`catalog`](../app/src/main/kotlin/dev/exequiel/catalog/feature/catalog)
es la referencia: para crear una nueva, copiá su forma.

## Principios

1. **Una sola forma de hacer cada cosa.** Si dos features resuelven lo mismo de
   maneras distintas, una de las dos está mal.
2. **Cada regla de negocio tiene un único lugar:** el modelo o el caso de uso.
3. **Los nombres dicen qué es y qué hace.** Los comentarios explican el *por qué*.
4. **Si un estado no debería existir, que no compile:** tipos sellados y
   nullables en lugar de combinaciones de booleanos.
5. **Ninguna capa existe "por si acaso".** Una capa entra cuando tiene una
   responsabilidad propia.

## Estructura

```
core/
├─ domain/        AppError, DataResult (getOrThrow), BaseUseCase, BaseFlowUseCase, model/ (MoneyModel, CurrencyModel)
├─ data/          fetchWithLastKnown (la estrategia offline), safeCall (excepciones → AppError), network/createRetrofit
├─ presentation/  BaseMviViewModel, ContentState, BaseContentStateLayout, BaseMessageView,
│                 BaseObserveEffects, BaseQuantityStepper, BaseCartButton, formato de importes, theme/
└─ di/            coreModule (el OkHttpClient compartido)

feature/<feature>/
├─ domain/
│  ├─ model/        modelos con su lógica (son también los que usa la UI)
│  ├─ repository/   interfaces
│  └─ usecase/
├─ data/
│  ├─ remote/       XApi, XDto
│  ├─ local/        XDao, XEntity (sólo si persiste)
│  ├─ mapper/       XMappers.kt
│  └─ XRepositoryImpl.kt
├─ presentation/
│  ├─ <pantalla>/       XContract, XReducer, XViewModel: el estado, sin Compose
│  └─ ui/               todo lo de Compose
│     ├─ <pantalla>/    XRoute, XScreen, component/
│     ├─ component/     componentes que comparten las pantallas de la feature
│     └─ XPreviewData   datos de ejemplo para las previews
├─ navigation/      XNavigation.kt: destinos, router y registro en el grafo
└─ di/              xModule

navigation/         AppRouter y AppNavHost: los únicos que conocen todas las features
di/                 appModules: la lista de módulos de Koin de la app
database/           AppDatabase (Room): registra las entidades y los DAOs de cada feature, y sus migraciones
```

Features: `splash` (presentación), `catalog` (listado, filtros y búsqueda),
`productdetail` (detalle de un producto), `cart` (carrito), `settings` (menú
lateral con idioma y modo) y `exchangerate` (cotización). Cada pantalla de producto es una feature: el detalle tiene su
propia API, DTO, modelo, repositorio y caso de uso, aunque pegue a la misma API
que el listado. Así cada una evoluciona sin tocar a la otra, y el único que las
une es `AppRouter` (`openProductDetail` del catálogo navega a
`ProductDetailDestination`).

Una feature tiene sólo las capas que usa: `exchangerate` no tiene pantallas
(sólo `domain`, `data` y `di`) y la usa el catálogo a través de su dominio;
`splash` es sólo una pantalla, sin ViewModel, porque no tiene estado ni acciones
del usuario: su `XRoute` espera y llama al router, y por eso sólo tiene `ui/`.

Compose vive sólo en `presentation/ui`. Lo que queda afuera (contrato, reducer y
ViewModel) se testea con JUnit sin tocar la UI, y una pantalla nueva se puede
rediseñar entera sin abrir su lógica.

## Reglas de dependencia

```
presentation ──▶ domain ◀── data
```

- `domain` no importa frameworks: ni Compose, ni Retrofit, ni Room, ni `@Serializable`.
- `data` implementa las interfaces de `domain`. Es la única capa que sabe de
  dónde vienen los datos.
- `presentation` usa casos de uso y modelos de dominio; nunca repositorios ni DTOs.
- Una feature puede usar el `domain` de otra, nunca su `presentation` ni su `data`.
  Ejemplos: los casos de uso del catálogo usan `ExchangeRateRepository` para
  convertir los precios; el carrito usa `GetProductsUseCase` para armar sus
  ítems con los mismos precios del listado, el listado usa los casos de uso
  del carrito para sus controles, y el detalle usa `CategoryModel` del catálogo
  y los casos de uso del carrito.
- Un componente que muestran varias features va a `core/presentation` con
  prefijo `Base` (`BaseCartButton`, `BaseQuantityStepper`): una feature no puede
  importar la UI de otra.
- Un caso de uso puede usar otro: adentro de `execute` lo desenvuelve con
  `getOrThrow()`, y si falla el error sigue viaje como `AppException`.
- `core` no conoce las features.

`ArchitectureTest` lee los imports del código y falla si se rompe alguna de
estas reglas.

## Qué va dónde

| Si la lógica… | va en |
|---|---|
| sólo necesita los datos del propio modelo (invariantes, derivados, transiciones) | el **modelo** |
| necesita un repositorio, o coordina varios | el **caso de uso** |
| traduce un evento en un cambio de pantalla | el **reducer** (sin decisiones de negocio) |
| da formato (precios, fechas) | la **UI** |

Los modelos son inmutables: las transiciones devuelven una copia. No hay un
modelo de UI aparte salvo que una pantalla necesite una forma muy distinta.

Los importes son `MoneyModel` (centavos + moneda), nunca `Double`. Sumar monedas
distintas o convertir con la cotización equivocada falla con `require`: es un
error de programación, no del usuario.

## Flujo de una pantalla

```
XScreen ──onIntent(XIntent)──▶ XViewModel ──▶ XUseCase ──▶ Repository ──▶ Api / Dao
   ▲                               │
   │                               ├── setState { transición del XReducer }
   └──── state: StateFlow ─────────┘
                                   └── sendEffect(XEffect) ──▶ XRoute ──▶ XRouter
```

- **`XContract.kt`**: `XState`, `XIntent` y `XEffect`. Abriendo este archivo se ve
  todo lo que la pantalla muestra, recibe y emite.
- **`XReducer.kt`**: las transiciones del estado, como funciones puras con nombre.
  El ViewModel nunca hace `copy` directo.
- **`XViewModel`** extiende `BaseMviViewModel`: decide, llama a casos de uso y aplica
  transiciones. La carga inicial va en el `init`.
- **`XRoute`**: obtiene el ViewModel, recolecta estado y efectos, y llama al router.
- **`XScreen`**: UI sin estado (`state` + `onIntent`). Tiene previews.

### Estado o efecto

- Si tiene que sobrevivir a una rotación y se cierra con una acción del usuario
  (diálogo, panel, sheet), es **estado**. Ausencia = `null`:
  `itemPendingDeletion: Item? = null`, no `showDialog` + `itemId`.
- Si se dispara una vez y se olvida (navegar, snackbar), es **efecto**.
- Lo que se calcula a partir del estado es una propiedad del `XState`, no un campo.

## Errores

1. La capa de datos envuelve cada acceso en `safeCall`, que traduce las
   excepciones técnicas a un `AppError` (`Network`, `Unauthorized`, `NotFound`,
   `Server`, `Unknown`).
2. `BaseUseCase` y `BaseFlowUseCase` devuelven `DataResult`: el ViewModel nunca recibe
   una excepción. Un repositorio local (Room) no usa `safeCall`: si la base
   falla, la base del caso de uso lo convierte en `AppError.Unknown`.
3. La UI muestra `AppError.messageRes()`. El `when` es exhaustivo: sumar un error
   obliga a darle un mensaje.

Un error de negocio con código propio se suma a `AppError` cuando aparece el primero.

### Sin conexión: último valor conocido

La app tiene una sola estrategia offline, `fetchWithLastKnown` en `core/data`, y
todo repositorio que guarda algo localmente la usa igual:

```kotlin
override suspend fun getProducts(): List<ProductModel> = fetchWithLastKnown(
    fetch = { api.getProducts().map(ProductDto::toDomain) },
    save = { products -> dao.replaceAll(products.mapIndexed { position, product -> product.toEntity(position) }) },
    loadLastKnown = { dao.getAll().map(ProductEntity::toDomain).ifEmpty { null } },
)
```

1. Primero la red: con conexión, la pantalla siempre ve lo del momento, y eso
   se guarda en Room.
2. Si la API no responde (`AppError.Network` o `AppError.Server`), se devuelve lo
   último guardado.
3. Si nunca se guardó nada, el error sigue viaje y la pantalla muestra su
   reintento. Un `NotFound` o un `Unauthorized` no se tapan con un dato viejo.

La usan el listado (`ProductRepositoryImpl`), el detalle
(`ProductDetailRepositoryImpl`) y la cotización (`ExchangeRateRepositoryImpl`).
El carrito no la necesita: vive sólo en Room y arma sus ítems con el listado.

Para que una feature nueva funcione sin conexión: una entidad y un DAO en
`data/local`, sus mappers `toEntity()` / `toDomain()`, la tabla registrada en
`AppDatabase` con su migración, y el repositorio con `fetchWithLastKnown`.

## Navegación

- Destinos tipados (`@Serializable`), uno por pantalla.
- Cada feature declara un `XRouter` con los lugares a los que puede ir. Los
  implementa `AppRouter`, que también evita sacar la última pantalla.
- El router se usa sólo desde `XRoute`, en respuesta a un efecto. El ViewModel
  nunca navega.
- Si un ViewModel necesita argumentos de la ruta, los recibe ya resueltos en el
  constructor; el módulo de Koin los saca del `SavedStateHandle`. Así el
  ViewModel no depende de la navegación y se testea sin Android.
- El menú lateral (`settings`) no es un destino: es el `ModalNavigationDrawer`
  que envuelve al NavHost. El catálogo lo abre con `CatalogRouter.openMenu()`, y
  sólo ahí se abre deslizando; en las otras pantallas el borde queda para el
  gesto de volver. Su ViewModel vive en la Activity, porque cambiar el idioma o
  el modo la recrea.
- Las transiciones se definen una sola vez, en `AppNavHost`: un fade sin
  superposición (sale una pantalla y después entra la otra), igual al avanzar y
  al volver, con o sin el gesto predictivo. Ningún destino las cambia.

## Inyección de dependencias (Koin)

Un módulo por feature, con la DSL de constructores. `coreModule` da el
`OkHttpClient`; cada API declara su `BASE_URL` y su módulo arma el Retrofit con
`createRetrofit`, así no hacen falta calificadores para distinguir APIs.


- repositorios: `singleOf(::XRepositoryImpl) { bind<XRepository>() }`
- casos de uso: `factoryOf(::XUseCase)`
- ViewModels: `viewModelOf(::XViewModel)`, o `viewModel { }` cuando reciben
  argumentos de la ruta.

Los módulos se listan en `appModules` (`di/AppModules.kt`), que usan la
`ProductCatalogApplication` y `AppModulesTest`. Ese test verifica que cada
dependencia tenga su definición: un binding que falta rompe el test, no la app
al abrir una pantalla.

## Colores

La paleta son los roles de Material 3 en `res/values/colors.xml` (`md_primary`,
`md_surface_container_low`…), con los mismos nombres en `values-night` para el
modo oscuro. `CatalogTheme` arma el `ColorScheme` desde esos recursos, y el
splash del sistema y el fondo de la ventana los usan directo.

- Una pantalla toma los colores de `MaterialTheme.colorScheme`; nunca escribe un
  `Color(0x…)`, `Color.White` ni similares.
- Un color que no es un rol de Material (hoy, el fondo blanco de las fotos de
  producto) va como recurso con nombre propio y una extensión de `ColorScheme`
  en `theme/` (`productImageBackground`).

## Política de nombres

Todo nombre lleva un **sufijo según su rol** (`XModel`, `XRepository`,
`XUseCase`, `XViewModel`, `XScreen`…): con el buscador del IDE se encuentra
cualquier archivo escribiendo su rol. El **prefijo `Base`** marca las piezas de
impacto global, las que otros componentes extienden o usan, para reconocerlas
a simple vista.

**Generales**

| Qué | Regla | Ejemplo |
|---|---|---|
| Idioma | identificadores en inglés; comentarios y KDoc en español | |
| Archivos | un tipo público por archivo, con su nombre. Excepciones: `XContract`, `XReducer`, `XMappers`, `XNavigation` | |
| Paquetes | minúscula y en singular | `model`, `usecase`, `component` |
| Booleanos | `is` / `has` / `can` | `isActive`, `hasNoResults` |
| Ausencia | nullable con el nombre de lo que espera | `selectedCategory: CategoryModel?` |
| Colecciones | plural | `products` |
| Base de la arquitectura | prefijo `Base`, sólo en `core`: clases abstractas que una feature extiende y composables que arma con ellas (incluidas sus previews). No lo llevan los tipos que circulan (`DataResult`, `AppError`, `ContentState`), los modelos (`MoneyModel`), las funciones (`safeCall`) ni el tema | `BaseUseCase`, `BaseMviViewModel`, `BaseContentStateLayout` |
| Prohibidos | prefijo `I`, `Mock` en código real, `Manager` / `Helper` / `Utils`, abreviaturas | |

**Por capa**

| Elemento | Patrón | Ejemplo |
|---|---|---|
| Modelo de dominio | `XModel`: todo lo que está en un paquete `model`, también los de `core` | `ProductModel`, `MoneyModel` |
| DTO / entidad / DAO / API | `XDto`, `XEntity`, `XDao`, `XApi` | `ProductDto`, `ProductApi` |
| Mapper | `toDomain()`, `toEntity()`, `toDto()` en `XMappers.kt` | `ProductDto.toDomain()` |
| Repositorio | `XRepository` / `XRepositoryImpl` | `ProductRepositoryImpl` |
| Métodos del repositorio | `getX` (una vez), `observeX` (`Flow`), `saveX`, `updateX`, `deleteX`, `refreshX` | `getProducts()`, `updateQuantity()` |
| Caso de uso | `VerboSustantivoUseCase`; verbos: Get, Observe, Add, Remove, Update, Delete, Save, Clear | `GetProductsUseCase` |
| Contrato | `XState`, `XIntent`, `XEffect` | `CatalogState` |
| Intent | lo que hizo el usuario, en pasado | `RetryClicked`, `QueryChanged` |
| Effect | orden imperativa; si navega, igual que el método del router | `OpenProductDetail`, `GoBack` |
| Transición del reducer | evento en pasado | `productsLoaded()`, `filtersCleared()` |
| ViewModel | `XViewModel` | `CatalogViewModel` |
| Composable con ViewModel | `XRoute` | `CatalogRoute` |
| Composable sin estado | `XScreen` | `CatalogScreen` |
| Componente | sustantivo de UI | `ProductCard` |
| Lambda de evento | `onXClick`, `onXChange`, `onXSelect` | `onProductClick` |
| Preview | `XPreview`, privada | `CatalogScreenPreview` |
| Destino | `XDestination` | `ProductDetailDestination(productId)` |
| Router | `XRouter`, con métodos `openX()` y `goBack()` | `CatalogRouter` |
| Registro en el grafo | `NavGraphBuilder.xDestinations(router)` | `catalogDestinations` |
| Módulo de Koin | `xModule` | `catalogModule` |
| Strings | `feature_elemento`; los compartidos, `action_x`, `error_x`, `content_x` | `catalog_search_placeholder` |
| Test | `XTest`, con nombres en backticks como oraciones | `` `retrying after a failure loads the product` `` |
| Fake de test | `FakeX` | `FakeProductRepository` |

Una acción se puede seguir de punta a punta con el buscador del IDE:
`onProductClick` → `ProductClicked` → `OpenProductDetail` → `openProductDetail()`.

## Checklist para una feature nueva

1. `domain/model`, con tests de su lógica.
2. `domain/repository` (interfaz) y `domain/usecase`.
3. `data`: `XApi`, `XDto` (y `XEntity` + `XDao` si persiste), `XMappers` y `XRepositoryImpl`.
4. `presentation/<pantalla>`: `XContract` → `XReducer` → `XViewModel`; después
   `presentation/ui/<pantalla>`: `XScreen` (con preview) → `XRoute`.
5. `navigation`: destinos, `XRouter` y `xDestinations`. Implementar el router en
   `AppRouter` y registrar la feature en `AppNavHost`.
6. `di`: `xModule`, sumado a `appModules`.
7. Tests: reducer, ViewModel (con fakes) y repositorio (MockWebServer o Room en memoria).
   Si suma una tabla: subir la versión de `AppDatabase`, migración y su test.

## Tests

Cada test cuida una regla de la app que podría romperse sin que nadie lo note:
un cálculo, un caso de error, una carrera entre pedidos. No hay tests de código
sin lógica (DTOs, entidades, interfaces, modelos que sólo guardan datos) ni de
algo que el compilador ya garantiza, como un `when` exhaustivo.

Para saber si un test aporta, se rompe a propósito el código que cuida (sacar un
`Mutex`, truncar en vez de redondear, no cancelar la carga anterior) y se
comprueba que falla. Si ya fallaba otro test, el nuevo sobra.

Los tests se leen como la regla que cuidan: el nombre la dice en una frase, el
cuerpo arma la situación, hace una cosa y compara el resultado. Los fakes viven
en `testing/` de cada feature y sólo tienen lo que algún test usa.

## Lo que no se usa, a propósito

| No | Por qué |
|---|---|
| Multimódulo y convention plugins | para una app de este tamaño alcanza con paquetes |
| `DataSource` entre el repositorio y la API | el repositorio ya combina fuentes |
| Inyección de dispatchers | Retrofit y Room ya son seguros desde el hilo principal |
| Librerías de mocks | los fakes son más claros y no se atan a la implementación |
| Bus de eventos entre features | los datos compartidos se observan desde el repositorio |
