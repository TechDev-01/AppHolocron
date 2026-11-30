# Holocrón Galáctico

Aplicación Android desarrollada en **Kotlin + Jetpack Compose + MVVM** para explorar personajes y películas de Star Wars usando **SWAPI** (*The Star Wars API*). El proyecto corresponde al Taller Práctico Final de Programación para Dispositivos Móviles de la Universidad de Caldas.

## Funcionalidades

- **Home:** título de la app y acceso a las dos secciones.
- **Personajes:** lista paginada de 10 en 10, búsqueda en el servidor y estado vacío cuando no hay coincidencias.
- **Detalle de personaje:** altura, peso, año de nacimiento, género, planeta natal y títulos de sus películas. El planeta y las películas se piden en paralelo con coroutines.
- **Películas:** episodio, título, director y fecha de estreno, ordenadas por número de episodio.
- Las pantallas de red manejan **Loading**, **Success**, **Empty** y **Error** con botón «Reintentar».
- Tema oscuro con acentos amarillos.

No se usa Room ni persistencia local: los datos viven en memoria mientras la aplicación está abierta.

## API utilizada

- **SWAPI:** `https://swapi.dev/api/`
- Si el servicio principal no responde, el espejo `https://swapi.py4e.com/api/` tiene la misma estructura JSON. Para cambiar de espejo solo se modifica `BASE_URL` en `data/remote/RetrofitClient.kt`.
- Este proyecto fue desarrollado y verificado contra `swapi.dev`.

## Contrato de la API

Datos observados directamente en la API en vivo durante el desarrollo (noviembre de 2026).

### 1. Campos de `people` usados por la app

| Campo JSON | Tipo en el JSON | Tipo en el modelo de dominio | Observación |
|---|---|---|---|
| `name` | `String` | `String` | Nombre del personaje. |
| `height` | `String` (`"172"`, `"unknown"`) | `Int?` (`alturaCm`) | Se convierte con `aIntONull()`; `"unknown"` produce `null`. |
| `mass` | `String` (`"77"`, `"unknown"`, `"1,358"`) | `Double?` (`masaKg`) | Se quita la coma y se usa `toDoubleOrNull()`; `"unknown"` produce `null`. |
| `birth_year` | `String` (`"19BBY"`, `"unknown"`) | `String` (`anioNacimiento`) | `"unknown"` se muestra como «Desconocido». |
| `gender` | `String` (`"male"`, `"female"`, `"n/a"`) | `String` (`genero`) | `"unknown"`, `"n/a"` y `"none"` se muestran como «Desconocido». |
| `homeworld` | `String` (URL completa) | `String` (`planetaNatal`) | Se extrae el id de la URL y se pide `planets/{id}/` para obtener el nombre. |
| `films` | `List<String>` (URLs completas) | `List<String>` (`peliculas`) | Se extrae cada id y se piden los títulos a `films/{id}/`. |
| `url` | `String` (URL completa) | `Int` (`id`) | El id se extrae con `url.trimEnd('/').substringAfterLast('/').toInt()`. |

### 2. Paginación: `people/?page=9`

La respuesta de `https://swapi.dev/api/people/?page=9` es:

```json
{
  "count": 82,
  "next": null,
  "previous": "https://swapi.dev/api/people/?page=8",
  "results": [ ... 2 personajes ... ]
}
```

`next` es `null`, así que la página 9 es la última. La app traduce eso a `hayMas = false` y oculta el botón «Cargar más». `count` es 82 y cada página trae 10, por eso la última página solo tiene 2.

### 3. Ids no consecutivos: `people/17/`

`https://swapi.dev/api/people/17/` responde **HTTP 404** con `{"detail":"Not found."}`. Los ids de SWAPI no son consecutivos: no se puede usar la posición de la lista como id. Por eso el id se extrae de la URL de cada personaje, nunca del índice de `LazyColumn`.

### 4. Orden de las películas

`https://swapi.dev/api/films/` devuelve las películas en este orden: **4, 5, 6, 1, 2, 3**. La app las ordena por `episode_id` en el Repository (`obtenerPeliculas()` usa `sortedBy { it.episodio }`) y las muestra como **Episodio 1 → 6**. Ni el ViewModel ni el Composable reordenan.

## Capturas

Las capturas de las cuatro pantallas se encuentran en la carpeta [`screenshots/`](screenshots/):

| Pantalla | Archivo |
|---|---|
| Home | `screenshots/01_home.png` |
| Lista de personajes | `screenshots/02_personajes.png` |
| Detalle de personaje | `screenshots/03_detalle.png` |
| Lista de películas | `screenshots/04_peliculas.png` |

## Arquitectura

```
UI  ──▶  ViewModel  ──▶  Repository  ──▶  ApiService  ──▶  SWAPI
          StateFlow        Result<T>        Retrofit
```

- **UI:** `MainActivity`, `HolocronNavHost`, pantallas Compose y `UiState`.
- **Datos:** `RetrofitClient`, `StarWarsApiService`, DTO, mappers, modelos y `StarWarsRepository`.
- **Inyección de dependencias manual:** `AppContainer` crea el Repository y `HolocronApp` lo conserva.
- La capa de datos no importa nada de `ui/`.
- Los Composables no llaman a Retrofit ni al Repository; solo observan el estado y envían eventos.

### Estructura de paquetes

```
com.steban.holocron/
 ├── MainActivity.kt
 ├── HolocronApp.kt
 ├── di/AppContainer.kt
 ├── data/
 │    ├── remote/RetrofitClient.kt
 │    ├── remote/StarWarsApiService.kt
 │    ├── remote/dto/
 │    ├── mapper/StarWarsMappers.kt
 │    ├── model/
 │    └── repository/StarWarsRepository.kt
 └── ui/
      ├── navigation/HolocronNavHost.kt
      ├── home/HomeScreen.kt
      ├── personajes/
      ├── detalle/
      ├── peliculas/
      └── components/EstadosComunes.kt
```

## Cómo ejecutar

1. Abrir el proyecto en Android Studio.
2. Sincronizar Gradle.
3. Ejecutar en un emulador o dispositivo con **minSdk 26** o superior.
4. La app necesita conexión a internet (permiso `INTERNET` declarado en el manifest).

Compilación por consola:

```bash
./gradlew :app:assembleDebug
```

Pruebas unitarias de los mappers:

```bash
./gradlew :app:testDebugUnitTest
```

## Documentación del taller

- [`INVESTIGACION.md`](INVESTIGACION.md): los 6 temas de investigación con fuentes oficiales.
- [`ANALISIS.md`](ANALISIS.md): escenarios de robustez E1–E6 y tabla comparativa de concurrencia.
- [`screenshots/`](screenshots/): capturas de la aplicación.
