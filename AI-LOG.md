# AI-LOG

Registro de cómo se usó IA en este proyecto: qué se le pidió, qué se aceptó,
qué se corrigió a mano y por qué.

Herramienta: Claude Code (Claude Opus 5.5).

## Cómo se trabajó

- El autor decide qué se hace y revisa cada cambio archivo por archivo antes
  de commitearlo, contra su criterio y la idea inicial. La regla es que la IA
  no commitea ni pushea sin que el autor lo indique.
- El autor probó la app a mano en el teléfono: cada flujo, cada vista y todos
  los escenarios que encontró. Las pruebas que figuran en «Qué hizo la IA» son
  otra cosa: las corrió la IA por `adb`, antes de pasarle cada cambio al autor.
- Al revisar, el autor rechazó código de la IA por tres motivos:
  sobreingeniería, requisitos que nadie había pedido, y nombres de archivos o
  de código que no correspondían. Los casos más visibles están abajo: el
  multi-módulo, el caché del listado y la política de nombres.
- Las etiquetas de cada entrada:
  - **Decisión humana:** lo que eligió el autor, con su porqué.
  - **Corrección humana:** lo que el autor cambió al revisar.
  - **Problema que detectó el autor:** algo que encontró al revisar el código
    o al probar la app, y que dio origen a la entrada.
  - **Propuesta de la IA, aceptada:** lo que propuso la IA y el autor aceptó
    al revisarlo.
  - **Pedido:** una tarea que el autor le encargó a la IA.
  - **Commits:** dónde quedó cada entrada en el historial, para poder
    contrastarla.
- Al historial llega sólo lo que el autor aprobó. Lo que descartó al revisar
  no tiene commit: la primera arquitectura (multi-módulo), el listado de
  ejemplo y el caché con vencimiento. Una vez, al principio, la IA commiteó en
  local sin indicación: el commit se deshizo antes de llegar al historial.
- Los commits se hicieron por tandas, después de cada revisión: por eso varios
  tienen la misma hora. El código lo escribió la IA y lo revisó el autor.

## Decisiones principales del autor

- **Un solo módulo, separado por paquetes.** El multi-módulo con convention
  plugins que armó la IA era sobreingeniería para una app de este tamaño.
- **Rediseñar la app.** El diseño inicial no era entendible para el usuario, y
  el autor lo rehízo (ver «UI con las pautas de Material 3» y las entradas que
  siguen).
- **Empezar de cero y avanzar por etapas.** Después de la primera versión, el
  autor borró el código para rehacerlo por partes y revisar cada una antes de
  seguir.
- **El modelo de dominio es el que usa la UI**, con su lógica (invariantes,
  derivados, transiciones). No hay un modelo de UI aparte.
- **Un arquetipo agnóstico al problema, escalable y autodocumentado**, sin
  sobreingeniería.
- **Sufijo por rol en todos los nombres** (`XModel`, `XRepository`,
  `XUseCase`, `XViewModel`…): con el buscador del IDE se encuentra cualquier
  archivo escribiendo su rol.
- **Prefijo `Base`** para las piezas de impacto global, las que otros
  componentes extienden o usan: se reconocen a simple vista.
- **Cada feature completa e independiente**, también el detalle de producto,
  con todo lo de Compose en su paquete `ui`.
- **Nada hardcodeado en la app:** colores y textos salen de recursos.
- **Sin caché del listado:** los productos se piden siempre a la API.

## 2026-12-14 · Repositorio y proyecto base

- **Pedido:** crear el repositorio público con `gh` y un proyecto Android vacío
  con las versiones estables al día.
- **Qué hizo la IA:** creó el repo, consultó las últimas versiones estables en
  Google Maven, Maven Central y Gradle, y escribió el esqueleto (version catalog,
  AGP 9 con Kotlin integrado, Compose + Material 3, tema claro/oscuro, ícono
  adaptativo, `.gitignore`).
- **Revisión humana:** el autor lo revisó. En «Vuelta al proyecto base» quedó
  reducido a una pantalla de prueba y a las dependencias de Compose.
- **Commits:** `5c402b2`.

## 2026-12-14 · Arquitectura

- **Pedido:** tomar como base la arquitectura por features de un proyecto KMP
  propio (Intent → ViewModel → Presenter → State, use cases, router por
  feature, un módulo de DI por feature), analizarla y corregir sus debilidades
  antes de escribir funcionalidad.
- **Propuesta de la IA, aceptada:**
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
  (`:core:*`, `:feature:*`) con convention plugins en `build-logic/`. El autor
  lo descartó por sobreingeniería para una app de dos pantallas, y quedó un solo
  módulo separado por paquetes. Las fronteras entre capas se mantienen por
  convención (ver `docs/ARCHITECTURE.md`). Más adelante las hace cumplir un
  test (ver «Revisión del registro y test de arquitectura»).
- **Revisión humana:** además de la corrección anterior, el autor descartó este
  código para rehacerlo por etapas (ver «Vuelta al proyecto base»).
- **Commits:** ninguno: el autor lo descartó al revisarlo, antes de commitear.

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
- **Revisión humana:** el autor lo revisó y lo descartó junto con la
  arquitectura (ver «Vuelta al proyecto base»). El listado se rehízo en
  «Arquitectura (segunda vuelta) y feature de catálogo».
- **Commits:** ninguno: el autor lo descartó al revisarlo, antes de commitear.

## 2026-12-14 · Vuelta al proyecto base

- **Decisión humana:** borrar todo el código (arquitectura, listado y tests) y
  volver a un proyecto vacío con una pantalla de prueba, para avanzar por
  partes y revisar cada etapa antes de seguir.
- **Qué hizo la IA:** dejó sólo `MainActivity` con la pantalla de prueba y el
  tema, redujo las dependencias a las de Compose, y pasó `compileSdk` a 37.2
  porque Compose 1.13 (BOM 2026.12) pide la API 37.1 o posterior. Compiló
  `assembleDebug`.
- **Commits:** `fda53c7`, `dfda292`. El cambio de `compileSdk` quedó en el
  de dependencias, `3db6ec2`.

## 2026-12-14 · Dependencias

- **Pedido:** qué dependencias hacen falta para la consigna, y agregarlas.
- **Propuesta de la IA, aceptada:** Coroutines, Retrofit + OkHttp con
  kotlinx.serialization, Navigation Compose, Koin, lifecycle-compose, Coil y
  Room con KSP. Para tests: coroutines-test, Turbine y MockWebServer.
- **Decisiones:**
  - Room y no DataStore para el carrito: es una tabla de renglones, Room la
    expone como `Flow`, y la misma base podría guardar el listado para verlo
    sin conexión (eso no se hizo; ver el README).
  - Sin `material-icons-extended`: los pocos íconos van como vector drawables.
  - Room con su plugin de Gradle, para exportar el esquema en `app/schemas`.
- **Verificación:** `assembleDebug` compila sin warnings, y KSP funciona con el
  Kotlin integrado de AGP 9.
- **Commits:** `3db6ec2`, `8b6dea7`.

## 2026-12-14 · Arquitectura (segunda vuelta) y feature de catálogo

- **Pedido:** analizar el arquetipo de features de un proyecto anterior del
  autor, proponer mejoras punto por punto con una política de nombres explícita,
  e implementarlas con las clases base y una feature de ejemplo.
- **Análisis de la IA (resumido):** el arquetipo organizaba bien cada feature
  (intenciones, ViewModel, presenter, router y módulo de DI propios), pero el
  estado era un `MutableState` público, las fallas no tenían tipo (el error de
  red nunca llegaba a la pantalla), había capas que sólo reenviaban llamadas, el
  ViewModel navegaba y las pantallas grandes no escalaban.
- **Decisiones humanas:**
  - El modelo que usa la UI es el objeto de dominio, y lleva su lógica
    (invariantes, derivados, transiciones). No hay un modelo de UI aparte.
  - El arquetipo tiene que ser agnóstico al problema, escalable y
    autodocumentado, sin sobreingeniería.
- **Qué hizo la IA:**
  - Bases en `core/`: `AppError` + `safeCall` (excepciones → error tipado en un
    solo lugar), `DataResult`, `UseCase`, `FlowUseCase`, `Money`, `MviViewModel`
    (`StateFlow` privado, `update {}` atómico, efectos por `Channel`),
    `ContentState`, `ContentStateLayout` y `ObserveEffects`.
  - Feature `catalog` con dos pantallas: listado (búsqueda, filtro por categoría,
    carga, vacío, error con reintento y "sin resultados") y detalle del producto.
    Navegación tipada con un `CatalogRouter` que implementa `AppRouter`.
  - `docs/ARCHITECTURE.md` con las reglas, la política de nombres y el checklist
    para crear features.
  - Tests de las bases, del dominio, del reducer, de los dos ViewModels (con un
    repositorio falso, sin librerías de mocks) y del repositorio con MockWebServer.
- **Propuestas de la IA, aceptadas por el autor al revisarlas:**
  - El `Presenter` del arquetipo pasa a ser un archivo `XReducer.kt` con
    funciones puras, y las intenciones se nombran en pasado (`RetryClicked`).
  - El ViewModel del detalle recibe el id ya resuelto, no el `SavedStateHandle`:
    así se testea sin Android. El módulo de Koin lo saca de la ruta.
  - Las categorías salen de los productos cargados en lugar de pedirse aparte:
    una llamada menos y nunca aparece una categoría vacía.
  - El precio usa separadores fijos (`$ 1.234,56`) para no depender del locale.
- **Verificación:** `assembleDebug testDebugUnitTest` compila a la primera, sin
  warnings, y pasan los 42 tests. En un teléfono físico funcionan el listado con
  imágenes, la búsqueda, el filtro por categoría, «sin resultados» con «Limpiar
  filtros», el detalle (Koin le pasa el id de la ruta) y volver con la flecha y
  con el gesto del sistema, conservando el filtro. El log no muestra errores.
- **Corrección tras probar en el teléfono:** el teclado tapaba el mensaje de
  «sin resultados» y su botón (se sumó `imePadding`), y la tecla «Buscar» no
  hacía nada (ahora cierra el teclado: el filtro ya se aplica mientras se
  escribe).
- **Commits:** `318e8f4`, `1afdc51`, `1ace5cf`, `b672e9f`.

## 2026-12-15 · Precios en pesos con la cotización del dólar

- **Pedido:** la consigna pide el precio en pesos y FakeStore lo da en dólares.
  Convertirlo con la cotización de una API pública, respetando la arquitectura.
- **Qué hizo la IA:**
  - `Money` pasó a llevar su moneda (`Currency`): no se puede sumar dólares con
    pesos ni mostrar un precio en dólares como si fueran pesos.
  - Feature `exchangerate`, sólo con dominio y datos: `ExchangeRate.convert`
    (redondeo al centavo), su repositorio y la API de DolarApi.
  - Los casos de uso del catálogo piden productos y cotización en paralelo y
    devuelven los precios en pesos. La conversión es del modelo
    (`Product.convertedWith`).
  - `core` dejó de crear un Retrofit único: da sólo el `OkHttpClient`, y cada API
    declara su URL base.
- **Decisiones:**
  - Dólar oficial, precio de venta: es lo que paga quien compra en pesos algo que
    cuesta dólares. Cambiar de cotización es cambiar el endpoint.
  - La cotización se pide una vez por sesión y queda en memoria: listado y
    detalle muestran los mismos precios, y el detalle no hace otro pedido. Si
    falla no se guarda, y «Reintentar» vuelve a pedirla.
  - Sin cotización no se muestran productos: la pantalla muestra el error con
    reintento, en lugar de mostrar precios en otra moneda.
- **Verificación:** compila sin warnings y pasan los 55 tests (se sumaron los de
  la conversión, la caché de la cotización y los casos de uso).
  En el teléfono: precios en pesos que coinciden con la venta del día, y un solo
  pedido a DolarApi aunque se abra el detalle.
- **Commits:** `6fc4988`, `eb1af4b`.

## 2026-12-15 · Prefijo `Base` para las piezas de la arquitectura

- **Decisión humana:** identificar a simple vista las clases y componentes que
  son base de la arquitectura, con el prefijo `Base`. **Por qué:** son las
  piezas de impacto global, las que otros componentes extienden o usan, y el
  prefijo las distingue del resto.
- **Qué hizo la IA:**
  - Propuso una regla para que el prefijo no se extienda a todo `core`: lo llevan
    las clases abstractas que una feature extiende y los composables con los que
    arma sus pantallas (incluidas sus previews). Los tipos que circulan
    (`DataResult`, `AppError`, `ContentState`), los modelos, las funciones y el
    tema quedan como estaban.
  - Renombró `BaseUseCase`, `BaseFlowUseCase`, `BaseMviViewModel`,
    `BaseContentStateLayout` (con `BaseLoadingView`, `BaseMessageView`,
    `BaseErrorView` y sus previews) y `BaseObserveEffects`, con sus archivos y
    tests.
  - Actualizó la política de nombres: `Base` estaba prohibido y pasó a tener su
    regla.
- **Corrección en el camino:** al revisar `BaseFlowUseCase` apareció que, si
  `execute` lanzaba al armar el flujo, la excepción escapaba del `catch`. Ahora
  `execute` corre adentro del flujo, con un test para ese caso.
- **Commits:** `a1a1ea6` (la corrección), `5ddb256`.

## 2026-12-15 · Carrito con persistencia

- **Pedido:** implementar el carrito: controles en el listado, pantalla con
  total de unidades e importe, y persistencia local.
- **Qué hizo la IA:**
  - Feature `cart` completa: modelos `Cart` y `CartItem` con sus totales, casos
    de uso para observar, sumar, restar, borrar y vaciar, Room (`CartDao`,
    `CartItemEntity`) y la pantalla con su resumen y el diálogo para vaciar.
  - En el listado: «Agregar», que pasa a ser − cantidad + cuando el producto ya
    está en el carrito, y el ícono del carrito con el contador.
  - `BaseQuantityStepper` en `core`, porque lo usan las dos features.
  - `DataResult.getOrThrow()`, para que un caso de uso use otro.
  - `AppDatabase` a nivel app, como la navegación: es lo único que conoce las
    tablas de todas las features.
- **Decisiones:**
  - Room guarda sólo id de producto y cantidad. Precio, título y foto salen del
    catálogo con la cotización de la sesión: si se guardara el precio, un
    producto agregado ayer mostraría en el carrito un precio distinto del listado.
    El costo es que el carrito necesita el catálogo; para no bajarlo otra vez, el
    repositorio de productos ahora lo guarda en memoria, como la cotización.
  - La regla «si la cantidad llega a cero, el producto sale» vive en una
    transacción del DAO: leer y escribir por separado perdía unidades con dos
    toques rápidos.
  - Vaciar pide confirmación. Restar la última unidad saca el producto sin
    preguntar, porque se deshace con un toque en «Agregar».
  - Un cambio que no se puede guardar muestra un snackbar; el snackbar corre en
    su propia corrutina para no demorar la navegación.
- **Verificación:** compila sin warnings, pasan los 80 tests unitarios y los 4
  del DAO en el teléfono (20 sumas simultáneas dan 20). En el teléfono: agregar
  desde el listado, dos toques seguidos al + suman dos, totales correctos, restar
  la última unidad saca el producto, el carrito sobrevive a cerrar la app, vaciar
  pide confirmación, y abrir el carrito no vuelve a pedir el catálogo.
- **Commits:** `de97264`.

## 2026-12-15 · Presentación con la marca de Conexa

- **Pedido:** un splash con el logo de Conexa y el nombre del autor, en modo
  claro y oscuro.
- **Qué hizo la IA:**
  - Tomó el logo (un SVG de un solo color) y los colores de marca de conexa.ai, y
    los pasó a vectores y recursos de Android.
  - Splash del sistema (Android 12+) con el isotipo, y una pantalla en Compose con
    el logo completo, un filete con el degradé de la marca, «Challenge técnico ·
    Android» y el nombre. Dura 1,5 s y sale de la pila: «Volver» desde el
    catálogo cierra la app.
  - Claro y oscuro salen de recursos con variante `night`: el splash del sistema
    y la pantalla de Compose usan los mismos colores, y el paso de uno a otro no
    se nota.
- **Decisiones:**
  - El degradé cian → violeta de la marca va como filete y no como color de
    texto: sobre blanco tiene un contraste de alrededor de 2:1.
  - La pantalla no tiene ViewModel: no tiene estado ni acciones del usuario, sólo
    una espera.
- **Verificación:** compila sin warnings y pasan los 80 tests. En el teléfono, en
  claro y en oscuro: el splash del sistema con el isotipo, la presentación con
  los mismos colores y el catálogo después; «Volver» desde el catálogo cierra la
  app.
- **Commits:** `243ab88`.

## 2026-12-15 · Sufijo `Model` para los modelos de dominio

- **Decisión humana:** que los modelos (como `Category`) lleven el sufijo
  `Model`, como todo lo demás: la política es siempre con sufijo por rol.
  **Por qué:** con el buscador del IDE se encuentra cualquier archivo
  escribiendo su rol. La política anterior, sustantivos sin sufijo, la había
  escrito la IA en «Arquitectura (segunda vuelta)».
- **Qué hizo la IA:** lo aplicó a todo lo que está en un paquete `model`, también
  en `core` para que la regla sea pareja: `CategoryModel`, `ProductModel`,
  `ProductFilterModel`, `CartModel`, `CartItemModel`, `ExchangeRateModel`,
  `MoneyModel` y `CurrencyModel`, con sus archivos y sus tests. Actualizó la
  política de nombres, que pedía sustantivos sin sufijo.
- **Commits:** `66243a6`.

## 2026-12-15 · Paquete `ui` para Compose

- **Decisión humana:** que cada feature tenga un paquete `ui` con todos los
  archivos de Compose y los componentes.
- **Qué hizo la IA:** en `catalog`, `cart` y `splash`, movió las `XRoute`, las
  `XScreen`, sus `component/`, los componentes compartidos y los datos de preview
  a `presentation/ui/`. En `presentation/<pantalla>` quedan el contrato, el
  reducer y el ViewModel, que no usan Compose. `core/presentation` no cambió: no
  es una feature. Actualizó la estructura y el checklist de ARCHITECTURE.
- **Decisión:** un solo `ui` por feature, con una carpeta por pantalla adentro, en
  lugar de un `ui` dentro de cada pantalla: así todo lo visual de la feature está
  en un lugar y los componentes compartidos tienen dónde ir.
- **Commits:** `89a2bc6`.

## 2026-12-15 · El detalle de producto como feature propia

- **Decisión humana:** que el detalle no esté adentro del catálogo sino que sea
  una feature independiente y completa, como las demás.
- **Qué hizo la IA:**
  - Creó `feature/productdetail` con todas las capas: `ProductDetailModel`,
    `ProductDetailRepository` y `GetProductDetailUseCase` (precio en pesos);
    `ProductDetailApi` (`products/{id}`), `ProductDetailDto`, su mapper y
    `ProductDetailRepositoryImpl`; `ProductDetailDestination` y
    `ProductDetailRouter`; y `productDetailModule`.
  - Movió el contrato, el reducer, el ViewModel, la ruta y la pantalla, con datos
    de preview propios.
  - Sacó del catálogo todo lo del detalle: `getProduct` de la API y del
    repositorio, `GetProductUseCase`, el destino y `goBack` de `CatalogRouter`,
    que ya no lo usaba.
  - `displayName` pasó de una extensión de la UI del catálogo a `CategoryModel`,
    porque la usan las dos features y una no puede importar la UI de la otra.
  - Tests propios: caso de uso (pesos, sin cotización, inexistente), repositorio
    con MockWebServer (mapeo y ruta, 404, sin conexión) y el ViewModel con un fake
    del detalle. Sumó un test de `displayName`.
- **Decisión:** el detalle tiene su propio DTO y modelo aunque hoy tengan los
  mismos campos que los del listado. Compartirlos obligaría al detalle a usar el
  `data` del catálogo, que las reglas no permiten, y ata los dos contratos: si el
  detalle suma el rating, el listado no se entera.
- **Commits:** `fc4942a`.

## 2026-12-15 · Carrito desde el detalle

- **Pedido:** poder agregar al carrito desde el detalle y ver ahí el ícono del
  carrito para entrar.
- **Qué hizo la IA:**
  - El ícono con el contador pasó del catálogo a `core` como `BaseCartButton`, y
    lo usan el listado y el detalle.
  - El detalle suma una barra abajo: «Agregar al carrito» y, con el producto en
    el carrito, «En el carrito» con − cantidad +. Usa los mismos casos de uso del
    carrito que el listado (`ObserveCartQuantities`, `AddToCart`,
    `RemoveFromCart`) y los errores salen en un snackbar.
  - `ProductDetailRouter` suma `openCart()`; `AppRouter` ya lo tenía por el
    catálogo, así que una sola implementación sirve a los dos.
  - Tests del ViewModel: agregar y quitar, cambios hechos en el carrito, error al
    guardar y abrir el carrito.
- **Decisión:** en el detalle el control va en una barra fija abajo y no al lado
  del precio: es la acción principal de la pantalla y tiene que estar a mano aunque
  la descripción sea larga.
- **Commits:** `a47a85d`.

## 2026-12-15 · Transición al volver

- **Problema que detectó el autor:** al cerrarse, el detalle no hacía el fade
  inverso al de entrada.
- **Qué hizo la IA:**
  - Leyó las transiciones por defecto de Navigation 2.10.2 en su código: un
    fundido cruzado de 700 ms al avanzar y al volver, y un `scaleOut` al 70 %
    con el gesto de volver predictivo.
  - Grabó la pantalla del teléfono al entrar y al salir. Al entrar el fundido se
    ve limpio porque el detalle todavía está cargando; al volver, el detalle ya
    tiene contenido y durante el fundido se ve encimado sobre el listado.
  - Definió en `AppNavHost` un fade sin superposición, el mismo para avanzar,
    volver y el gesto predictivo: la pantalla que se va se desvanece en 300 ms y
    la nueva aparece en 400 ms. Dura lo mismo que antes, 700 ms.
- **Decisión:** se aplica a toda la app y no sólo al detalle, para que todas las
  pantallas entren y salgan igual.
- **Commits:** `a6d3556`.

## 2026-12-15 · Cotización con último valor conocido

- **Problema que detectó el autor:** una falla de la cotización rompía el
  flujo.
- **Decisión humana:** bajarla apenas arranca la app, guardarla localmente y,
  en cada uso, usar la guardada y actualizarla; si la actualización falla,
  queda la última conocida.
- **Qué hizo la IA:**
  - Tabla `exchange_rates` en Room (`ExchangeRateEntity` + `ExchangeRateDao`), con
    la cotización como texto para no perder decimales. La base pasa a la versión
    2 con una migración automática: quien ya tiene la app no pierde el carrito.
  - `ExchangeRateRepositoryImpl`: si hay una guardada la devuelve al instante y,
    si no se bajó en los últimos 15 minutos, pide otra en segundo plano en el
    `CoroutineScope` de la app. Si ese pedido falla, sigue la guardada. Sólo
    espera a la red (y puede fallar) la primera vez, cuando no hay nada guardado.
    Un `Mutex` evita pedidos repetidos si se pide desde varios lugares a la vez.
  - `RefreshExchangeRateUseCase`, que la app llama al arrancar.
  - `CoroutineScope` de la app en `coreModule`, con `SupervisorJob`.
  - Tests del repositorio con fakes de la API y del DAO y un `TestTimeSource`
    (primera vez, sin conexión, actualización en segundo plano, falla con último
    valor conocido, no repetir pedidos, volver a pedir después de 15 minutos), y
    en el dispositivo el DAO y la migración 1 → 2 con `MigrationTestHelper`.
- **Decisiones:**
  - La guardada se usa sin esperar a la red (stale-while-revalidate): con señal
    mala el catálogo no espera el timeout de la cotización. Como la app la baja
    al arrancar, lo normal es que el catálogo ya la encuentre fresca.
  - Si nunca se pudo bajar una, el catálogo muestra el error con reintento: sin
    cotización no hay precios en pesos.
- **Verificación:** 93 tests unitarios y 7 instrumentados en el teléfono (DAO del
  carrito, DAO de la cotización y migración 1 → 2). Dos tests del repositorio
  fallaron al principio: `advanceUntilIdle` no corre las tareas de
  `backgroundScope`; se cambió por `runCurrent`. En el teléfono: instalar la
  versión nueva sobre la vieja conservó el carrito y dejó la base en la versión 2
  con la cotización guardada; sin red, la app abre sin caerse y el refresco de la
  cotización falla en silencio, y al volver la red «Reintentar» carga el listado
  con la cotización guardada mientras pide la nueva en segundo plano.
- **Commits:** `b4801b3`.

## 2026-12-15 · Cancelación en los casos de uso con cotización

- **Problema que detectó el autor:** al leer `GetProductsUseCase` dudó del
  comentario «si uno falla, se cancela el otro» y pidió revisarlo.
- **Qué hizo la IA:** explicó que es correcto (`coroutineScope` cancela al hermano
  y relanza el error original), pero que con la cotización guardada el
  paralelismo importa sobre todo la primera vez. Reescribió el comentario en
  `GetProductsUseCase` y `GetProductDetailUseCase`, y sumó un test en cada uno:
  si la cotización falla mientras el producto se está pidiendo, ese pedido se
  cancela y llega el error de la cotización (`PendingRequest`, un pedido que
  nunca termina y registra si lo cancelaron).
- **Commits:** `bd43770`.

## 2026-12-15 · Tests que cuidan regresiones

- **Pedido:** analizar las capas de todas las features y cubrir con tests
  unitarios lo que falte.
- **Decisión humana:** cada test tiene que cuidar la lógica ante una regresión
  y ser simple de leer; no se suman tests sólo para subir la cobertura.
- **Qué hizo la IA:** cruzó cada clase con los 95 tests existentes y propuso los
  huecos. Para cada uno rompió el código a propósito y comprobó que ningún test
  lo detectaba; después escribió el test y volvió a romper el código para ver
  que ahora falla. Quedaron 10 tests nuevos (105 en total):
  - grafo de Koin (`AppModulesTest`, con la lista `appModules` compartida con la
    Application): detecta un binding que falta;
  - cotización: el arranque y el catálogo pidiéndola a la vez la bajan una sola
    vez, la primera vez y con una guardada (detectan sacar el `Mutex` o bajar
    sin esperar al arranque);
  - cotización guardada en Room: vuelve con todos los decimales (detecta
    guardarla como `Double`);
  - `BaseMviViewModel`: un efecto sin nadie escuchando llega después y una sola
    vez (detecta un `SharedFlow` sin buffer o con replay);
  - productos: el catálogo y el carrito a la vez hacen un solo pedido;
  - dinero: todo monto con hasta dos decimales da sus centavos exactos (detecta
    truncar en vez de redondear);
  - catálogo: recargar conserva la búsqueda y la categoría;
  - catálogo y detalle: un segundo «Reintentar» descarta el primero, que seguía
    esperando (detecta no cancelar la carga anterior).
- **Qué no se testeó y por qué:** los reducers del carrito y del detalle (romperlos
  ya hace fallar los tests de sus ViewModels), `RefreshExchangeRateUseCase` (sólo
  delega en el repositorio; la conversión de errores la prueba `BaseUseCaseTest`),
  y DTOs, entidades, interfaces y modelos sin lógica. `AppModulesTest` no detecta
  que falte `RefreshExchangeRateUseCase`, porque sólo lo pide la Application y
  no otra definición.
- **Commits:** `a3753d0`.

## 2026-12-15 · Cobertura y lectura del carrito que falla

- **Pedido:** correr todos los tests y medir la cobertura.
- **Decisión humana:** cubrir sólo el hueco que cuida una regla real.
- **Qué hizo la IA:** activó Jacoco en debug. Con los tests unitarios y los del
  dispositivo, el código con lógica quedó en 95 %. El hueco con una regla detrás
  era la lectura del carrito que falla en el catálogo y en el detalle: sumó un
  test en cada uno (se muestra el error y la pantalla sigue con su contenido) y
  comprobó que fallan si el error se ignora o si tumba la pantalla. 107 tests.
- **Commits:** `dee217f`, `47f46e8`; el README de ese momento, `f4a6531`.

## 2026-12-15 · UI con las pautas de Material 3

- **Problema que detectó el autor:** probando la app, el diseño inicial no era
  entendible para el usuario y se veía desabrido.
- **Decisión humana:** rediseñarla con Material Design y sus recomendaciones de
  UI/UX, sin componentes propios.
- **Diagnóstico de la IA** sobre capturas del teléfono: tarjetas grises
  (`Card` relleno) que aplanaban la jerarquía, miniaturas de 72 dp en una lista
  de una columna, búsqueda con un `OutlinedTextField` sin botón para borrar,
  chips sin check de selección, estados vacíos y de error sólo con texto, y
  barras armadas a mano.
- **Qué hizo la IA**, sólo con componentes de Material 3:
  - Catálogo en `LazyVerticalGrid` adaptable (tarjetas de 160 dp como mínimo:
    dos columnas en un teléfono, más en una tablet), con `ElevatedCard`, la foto
    cuadrada arriba y el título siempre en dos líneas para alinear las filas.
  - Búsqueda con la forma, el alto y el color de la barra de búsqueda de
    Material, con botón para borrar, y `FilterChip` con el check en el
    seleccionado. Al cambiar el filtro, la grilla vuelve arriba.
  - `BaseMessageView` en `core`: ícono, mensaje y acción para vacío, sin
    resultados y error (sin conexión muestra otro ícono). El carrito vacío
    ofrece «Ver productos».
  - Barras superiores que se tiñen al hacer scroll (`pinnedScrollBehavior`) y
    `BottomAppBar` en el detalle y el resumen del carrito.
  - Detalle con la sección «Descripción» separada por un `HorizontalDivider`, y
    formas del tema (`shapes`) en lugar de radios fijos.
- **Decisión:** se mantiene el color dinámico (Material You), que es lo que
  recomienda Google.
- **Corrección tras probar en el teléfono:** el `SearchBar` de Material 3 1.5
  (con `SearchBarState`), cerrado, no abre el teclado: sólo expande una pantalla
  de sugerencias, que esta app no usa; y la versión anterior está deprecada. Se
  reemplazó por un `TextField` con `CircleShape`, el alto de
  `SearchBarDefaults.InputFieldHeight` y el color `surfaceContainerHigh`. Además,
  al elegir una categoría la grilla quedaba a mitad de la lista: ahora vuelve
  arriba al cambiar el filtro (no al componer, para conservar la posición al
  volver del detalle).
- **Verificación:** compila sin warnings y pasan los 107 tests. En el teléfono,
  en claro y oscuro: grilla de dos columnas, búsqueda con teclado y ✕, chips con
  check, detalle con «Descripción» y barra tintada al scrollear, carrito, vaciar
  con confirmación, carrito vacío con «Ver productos» y sin conexión con su ícono
  y «Reintentar».
- **Commits:** `65ff38d`, junto con las dos entradas que siguen.

## 2026-12-15 · Paleta de marca para claro y oscuro

- **Pedido:** elegir una paleta y aplicarla para que la app quede linda en los
  dos modos.
- **Decisión humana:** nada hardcodeado en la app: cada color sale de un
  recurso, en claro y en oscuro.
- **Qué hizo la IA:**
  - Generó los roles de Material 3 para claro y oscuro por tonos (L* de CIELAB,
    el mismo eje de tono que usa Material) a partir de los colores de Conexa:
    primario desde el cian (azul petróleo `#00677E` en claro, cian `#40D7FF` en
    oscuro), terciario desde el violeta y neutros desde el azul marino. Midió el
    contraste: todos los pares de texto y fondo pasan AA (el más bajo, 5,9:1).
  - La paleta vive sólo en `colors.xml` y `values-night`; `CatalogTheme` arma el
    `ColorScheme` desde esos recursos y el splash del sistema usa la misma
    superficie. Se borró la paleta violeta de la plantilla y el color dinámico
    que la entrada anterior había mantenido: en Android 12 o posterior, el
    color dinámico reemplaza la paleta por los colores del fondo de pantalla, y
    la paleta de marca no se vería.
  - Quitó los colores del código: el fondo de las fotos pasó a un recurso con
    una extensión `ColorScheme.productImageBackground`, y la línea inferior
    de la búsqueda toma el color del contenedor en lugar de `Color.Transparent`. También los textos fijos de dos previews.
  - Documentó la regla en ARCHITECTURE («Colores») y la decisión en el README.
- **Commits:** `65ff38d`.

## 2026-12-15 · UI más prolija y dependencias justas

- **Pedido:** que la app se vea más profesional y sacar las dependencias
  innecesarias.
- **Decisión humana:** el cambio visual, sólo en la UI, sin tocar las otras
  capas.
- **Qué hizo la IA:**
  - UI: títulos en semibold, tarjetas con contorno en lugar de sombra, la
    categoría como etiqueta en el color primario, los precios en el color del
    texto y la foto del detalle a lo ancho.
  - Dependencias: buscó en el código el uso de cada una y leyó los POM en la
    caché de Gradle. Sacó Espresso y los tests de UI de Compose (sin uso), y
    `core-ktx`, `lifecycle-runtime-ktx` y `room-ktx`, que hoy son artefactos
    vacíos. Cambió `koin-android` (traía AppCompat y Fragment sólo por
    `androidContext`) por un `single<Context>`, y `koin-androidx-compose` por
    `koin-compose-viewmodel`, que es donde está `koinViewModel`. Declaró el
    runner de los tests instrumentados, que antes llegaba por Espresso. El APK
    de debug bajó de 25,0 a 21,4 MB.
- **Commits:** `65ff38d` (UI), `6ea52ed` (dependencias).

## 2026-12-15 · Inglés y menú de ajustes

- **Pedido:** varios idiomas y un menú lateral para elegir a mano el idioma y el
  modo claro u oscuro.
- **Qué hizo la IA:**
  - Tradujo todos los textos al inglés (`values-en`) y marcó como no
    traducibles el nombre de la app, la marca y los nombres de los idiomas.
  - Creó la feature `settings` con sus capas: modelos, repositorio, casos de
    uso, ViewModel MVI y el drawer con `NavigationDrawerItem` de Material.
  - Idioma con `AppCompatDelegate.setApplicationLocales` y `generateLocaleConfig`
    (Android 13+ lo muestra en sus ajustes). El modo, con `setDefaultNightMode`
    y guardado en DataStore, se aplica en el arranque para no parpadear.
    Por eso volvió AppCompat, ahora declarado y usado.
  - Tests del ViewModel: muestra lo guardado, guarda y marca lo elegido, no
    reaplica lo que ya estaba (recrearía la pantalla) y, si falla, mantiene lo
    anterior y muestra el error.
  - Verificó en el teléfono el cambio en vivo, que se recuerda al reabrir la
    app (el splash ya sale en inglés y oscuro), y dejó el teléfono como estaba.
- **Commits:** `236cf58`.

## 2026-12-15 · Release en Codemagic

- **Pedido:** configurar Codemagic para lanzar el release.
- **Qué hizo la IA:**
  - Compiló por primera vez el release con R8 y lo recorrió entero en el
    teléfono (catálogo, detalle, carrito y menú) sin errores: Retrofit y
    kotlinx.serialization traen sus propias reglas.
  - Sumó la firma de release desde las variables que inyecta Codemagic (en
    local firma con la clave de debug) y la versión desde el tag y el número de
    build.
  - Escribió `codemagic.yaml`: un tag `v*` corre los tests y arma el APK.
  - Por la cola de la Mac, probó una máquina Linux, que alcanza para Android.
    El plan gratuito no la incluye, así que volvió a la Mac M2.
  - El keystore lo creó y lo subió a Codemagic el autor: las contraseñas no
    pasan por la IA.
- **Commits:** `bd18539`, `e8c4ee1` y `77973d6` (la prueba en Linux y la vuelta a la Mac).

## 2026-12-15 · Caché del listado: del vencimiento a ninguno

- **Problema que detectó el autor:** el repositorio guardaba el listado en
  memoria y, una vez lleno, no volvía a la red hasta cerrar la app: un producto
  o un precio nuevo no aparecía.
- **Primer intento:** un vencimiento de 10 minutos, como el de la cotización,
  con el listado guardado como respaldo si la red fallaba, y «deslizar para
  actualizar» para forzar la bajada. La IA lo implementó y lo probó en el
  teléfono.
- **Decisión humana:** sacar el caché y pedir siempre los productos a la API.
  Un caché que hay que vencer, respaldar y forzar es sobreingeniería para una
  app de este tamaño.
- **Qué quedó:** el repositorio es una llamada a la API, y «deslizar para
  actualizar» sólo vuelve a pedir el listado. Un test comprueba que cada pedido
  va a la API. La decisión está en el README (decisión 8).
- **Commits:** `80f34d3`. El vencimiento nunca llegó a commitearse.

## 2026-12-15 · Orden del catálogo

- **Pedido:** botones para ordenar el catálogo por precio y alfabéticamente.
- **Qué hizo la IA:**
  - `ProductSortModel` en el dominio (predeterminado, precio de menor a mayor y
    al revés, nombre de A a Z y al revés), aparte del filtro: ordenar no saca
    productos, así que «Limpiar filtros» lo mantiene.
  - En la barra del catálogo, un botón «Ordenar» con el `DropdownMenu` de
    Material, la opción elegida marcada y anunciada por TalkBack; cambiar el
    orden vuelve la grilla arriba.
  - Tests del orden (precio, nombre sin distinguir mayúsculas, empates
    estables) y del ViewModel (el orden se aplica sobre lo filtrado y
    sobrevive a limpiar los filtros). Textos en español e inglés.
- **Commits:** `6b092a4`.

## 2026-12-15 · Revisión del registro y test de arquitectura

- **Problema que detectó el autor:** al leer este registro, parte de su trabajo
  no se veía. Quedaban campos «Revisión humana: pendiente» que nadie cerró, una
  lista de decisiones «a revisar» que ya estaban aceptadas, y decisiones suyas
  anotadas como pedidos.
- **Qué hizo la IA:**
  - Cerró cada revisión con su resultado real y sumó «Cómo se trabajó» y las
    decisiones principales del autor al principio.
  - Unió las dos entradas del caché en una, con el problema y la decisión del
    autor.
  - Sumó a cada entrada sus commits, para que el registro se pueda contrastar
    con el historial.
  - Sumó al README una sección de alcance con la consigna real: lo
    obligatorio, lo deseable, los plus que ella misma lista (ordenamiento,
    vaciar el carrito, modo oscuro, accesibilidad, multi-idioma, CI…) y lo
    poco que queda fuera de ella.
  - Escribió `ArchitectureTest`: lee los imports del código y falla si `domain`
    usa un framework u otra capa, si `presentation` usa `data`, si una feature
    usa algo de otra que no sea su `domain`, o si `core` conoce una feature.
    Antes eso se cumplía sólo por convención. Se comprobó que falla con un
    import prohibido.
  - Reetiquetó entradas que figuraban como «Pedido» cuando su origen era una
    decisión o un hallazgo del autor: pasaron a «Decisión humana» o «Problema
    que detectó el autor». El contenido de cada entrada no cambió.
  - Corrigió datos: dónde quedó el cambio de `compileSdk`, por qué se sacó el
    color dinámico y qué se dijo de la caché offline.
- **Decisión humana:** las razones de la política de nombres (sufijo por rol y
  prefijo `Base`) las dio el autor.
- **Commits:** `fde6d9e` y el siguiente.

## 2026-12-15 · La app sin conexión

- **Problema que detectó el autor:** sin conexión, el carrito y la cotización
  quedaban guardados, pero no se podía ver el listado ni, por lo tanto, el
  carrito.
- **Decisión humana:** que la app funcione sin conexión con una estrategia de
  caché homogénea en toda la app, con la misma estructura y la misma forma de
  uso en cada feature.
- **Propuesta de la IA, aceptada:** una sola regla, «primero la red y, si no
  responde, lo último que se bajó», en una función de `core/data`
  (`fetchWithLastKnown`) que usan igual el listado, el detalle y la cotización,
  cada uno con su entidad, su DAO y sus mappers en `data/local`.
- **Qué hizo la IA:**
  - Tablas `products` (con la posición, para conservar el orden de la API) y
    `product_details`. La base pasa a la versión 3 con una migración
    automática que conserva el carrito y la cotización.
  - La cotización dejó su estrategia propia (guardada al instante, refresco en
    segundo plano cada 15 minutos y bajada al arrancar la app) por la común.
    Con eso se fueron `RefreshExchangeRateUseCase`, el `CoroutineScope` de la
    app y el `Mutex`.
  - Tests de la estrategia, de los tres repositorios con y sin conexión, de los
    DAOs nuevos y de la migración de la versión 2 a la 3: 127 unitarios y 12
    instrumentados.
  - Lo probó en el teléfono por `adb`, con datos limpios: abrió con conexión el
    catálogo, un detalle y agregó un producto al carrito. Después cerró la app
    y la abrió en modo avión. Se vieron el listado con sus precios en pesos, el
    detalle ya abierto y el carrito con su total. Un detalle nunca abierto
    mostró «No hay conexión» con su reintento, y al volver la conexión,
    «Reintentar» lo cargó.
- **Limitación conocida:** el detalle es una feature propia con su tabla, así
  que sin conexión sólo se ven los productos que ya se abrieron con conexión.
