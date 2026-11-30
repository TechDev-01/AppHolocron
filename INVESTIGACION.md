# Investigación — Holocrón Galáctico

Investigación previa al desarrollo. Cada tema responde las preguntas del taller.

---

## Tema 1 — Arquitectura recomendada por Google

Google recomienda como mínimo dos capas: **UI** y **datos**, con una capa de **dominio** opcional. La capa de UI presenta el estado y captura eventos; la de datos contiene repositorios, fuentes de datos (red o locales) y modelos; la de dominio agrupa casos de uso reutilizables. Las dependencias apuntan en una sola dirección: UI → dominio → datos, nunca al revés.

La capa de datos es la **fuente única de verdad** porque todo acceso a información pasa por sus repositorios. La UI no habla directamente con Retrofit ni guarda copias paralelas: pide los datos al Repository y dibuja lo que recibe. Así, si cambia la fuente, cambia una sola capa.

En el Holocrón, la capa de UI está formada por `MainActivity`, `HolocronNavHost`, las cuatro pantallas, los ViewModels y sus `UiState`. La capa de datos la componen `RetrofitClient`, `StarWarsApiService`, los DTO, `StarWarsMappers`, `StarWarsRepository` y los modelos de `data/model`. `AppContainer` solo conecta unas piezas con otras.

```
UI:      MainActivity → HolocronNavHost → Screens → ViewModels → UiState
Datos:   StarWarsRepository → StarWarsApiService → DTOs
         StarWarsRepository → StarWarsMappers → modelos de dominio
```

Como el taller no usa Room, los datos viven en memoria mientras la app está abierta. Aun así, el Repository sigue siendo la única puerta de entrada y cada ViewModel es dueño del estado de su pantalla.

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y flujo de datos unidireccional

En Compose, el **Model** es la lógica y los datos (Repository, modelos y reglas de conversión). La **View** son los Composables: solo dibujan el estado y reportan eventos mediante lambdas. El **ViewModel** conserva el `UiState`, sobrevive a cambios de configuración y traduce los eventos de la View en llamadas al Model.

El ViewModel expone `StateFlow` y mantiene `MutableStateFlow` privado. Si la View pudiera escribir el estado, habría dos dueños, aparecerían combinaciones incoherentes y sería imposible saber quién cambió qué. El flujo unidireccional exige que el estado baje desde el ViewModel y que los eventos suban como llamadas a funciones públicas como `cargarMas()`, `buscar()` o `reintentar()`. Esto también hace el ViewModel fácil de probar sin Compose.

El estado sobrevive a una rotación porque el ViewModel queda retenido en el `ViewModelStore` de la Activity o de la entrada de navegación, mientras que el árbol de Composables se destruye y se vuelve a crear. Al recomponer, `collectAsStateWithLifecycle()` vuelve a observar el mismo `StateFlow` y recibe el último valor. En `DetalleViewModel`, además, `idSolicitado` evita repetir la petición cuando `LaunchedEffect(id)` se ejecuta de nuevo tras la rotación.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture/ui-layer/state-production

---

## Tema 3 — Patrón Repository, DTO y Mapper

El Repository resuelve el acoplamiento entre la app y la fuente de datos. Centraliza las llamadas HTTP, la conversión de DTO a modelos, la combinación de peticiones y el manejo de errores. Los ViewModels solo ven funciones como `obtenerPersonajes()` y `obtenerDetalle()`, sin saber que existe Retrofit.

Si mañana SWAPI cambia por otra API con distinto JSON, se modifican `RetrofitClient` (la URL), los DTO, los mappers y, si cambian las rutas, `StarWarsApiService`. Los ViewModels, los `UiState` y las pantallas no cambian. Esa es la ventaja de tener una sola puerta de entrada.

Un **DTO** refleja exactamente el JSON, incluso sus imperfecciones. Un **modelo de dominio** es limpio y tipado. Para `mass`, el DTO recibe `String` porque llegan `"77"`, `"unknown"` y `"1,358"`. El mapper produce `77.0`, `null` y `1358.0`; la UI muestra `"77.0 kg"`, `"Desconocido"` y `"1358.0 kg"`.

La limpieza ocurre en la capa de datos, concretamente en `StarWarsMappers.kt`, no en el Composable. Allí se quita la coma, se convierte `"unknown"` o `"n/a"` y se extrae el id de la URL. Si se hiciera en la UI, cada pantalla repetiría las mismas reglas, el Composables conocería rarezas de la API y un cambio de formato obligaría a tocar la presentación. Centralizarlo permite probar las conversiones con JUnit, como en `StarWarsMappersTest`.

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/topic/architecture/data-layer/offline-first

---

## Tema 4 — Modelado de estados de UI

Se usa una `sealed interface` porque la pantalla tiene un conjunto cerrado de estados mutuamente excluyentes. Cada variante lleva exactamente los datos que necesita y el `when` puede ser exhaustivo, de modo que el compilador avisa si falta un caso. Con varios booleanos (`isLoading`, `hasError`, `isEmpty`) es fácil crear combinaciones contradictorias y olvidar alguna.

En `PersonajesUiState` los estados son: `Loading`; `Success`, que contiene la lista, `hayMas`, `cargandoMas` y `errorPaginacion`; `Empty`, que guarda la consulta; y `Error`, con el mensaje. `Success` cubre la lista inicial, la paginación en curso y el fallo al paginar sin perder los datos ya cargados. `Empty` solo aparece cuando una búsqueda no devuelve resultados. También existe el caso de búsqueda exitosa, que es un `Success` con `hayMas = false`.

Un **estado imposible** sería, por ejemplo, `isLoading = true`, `hasError = true` y una lista con datos al mismo tiempo. La `sealed interface` lo evita porque solo puede existir una variante a la vez: si hay `Loading` no hay datos, si hay `Success` hay lista y no hay mensaje de error de pantalla completa, y `Empty` no puede contener personajes. El tipo obliga a construir estados coherentes.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture/ui-layer/state-holders

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

La **concurrencia estructurada** significa que toda coroutine hija pertenece a un alcance padre: el padre espera a sus hijas, la cancelación se propaga y un fallo cancela a las hermanas. `viewModelScope` limita la vida de las coroutines al ViewModel y las cancela cuando este se destruye. `coroutineScope { }` crea un subalcance que espera a todas sus hijas y, si una falla, cancela las demás.

`launch` sirve para lanzar un trabajo sin resultado, como actualizar el estado. `async` devuelve un `Deferred<T>` y se usa cuando se necesita el valor con `await()`. Varias `async` dentro del mismo `coroutineScope` corren en paralelo.

El detalle de Luke necesita seis peticiones: personaje, planeta y cuatro películas. En secuencia, a 300 ms cada una, tardaría 6 × 300 = 1800 ms. En paralelo, primero se pide el personaje (300 ms) porque de él salen las URLs; después el planeta y las cuatro películas se lanzan a la vez, así que el total ronda 300 + 300 = 600 ms. La mejora es de unas tres veces.

`CancellationException` no es un error de negocio: es la señal de que la coroutine fue cancelada. Si se captura como error, se muestra un mensaje falso al usuario, se rompe la concurrencia estructurada y el trabajo puede seguir vivo. Por eso `safeCall` la relanza antes del `catch` genérico.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

`IOException` representa fallos de transporte: no se pudo establecer la conexión, no se resolvió el nombre o se agotó el tiempo. `UnknownHostException` aparece sin internet o sin DNS; `SocketTimeoutException`, cuando el servidor tarda demasiado. `HttpException` es distinto: el servidor respondió, pero con un código que no es 2xx. Pedir `people/17/` produce un **404** porque ese id no existe; sin internet se produce una `UnknownHostException`, que es una `IOException`.

Que el Repository devuelva `Result<T>` evita que una excepción escape y tumbe la app. Obliga a manejar el éxito y el fallo de forma explícita, permite que el ViewModel traduzca el error a un `UiState.Error` y mantiene la capa de datos independiente de la UI. Eso sí, `CancellationException` se relanza para no confundir cancelación con fallo.

Mensajes propuestos: sin internet, «Sin conexión. Revisa tu internet e inténtalo de nuevo.»; recurso no encontrado, «No encontramos ese registro en el Holocrón.»; error del servidor, «El servidor tuvo un problema. Inténtalo de nuevo más tarde.» Estos textos se aplican en `Throwable.aMensajeUsuario()`.

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
