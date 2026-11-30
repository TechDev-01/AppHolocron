# Análisis de robustez — Holocrón Galáctico

**Entorno de prueba:** emulador Android 36 (Medium Phone, 1080 × 2400), API 36, APK `debug`, API `https://swapi.dev/api/`, fecha 29 de noviembre de 2026.
**Método:** cada escenario se probó la app instalada. Los mensajes de red se leyeron con `adb logcat` usando el tag `Holocron`. Las capturas están en [`screenshots/`](screenshots/).

---

## E1 — Sin internet desde el inicio

**(a) Qué esperaba:** al entrar a Personajes con el modo avión activo, ver el `ErrorView` con un mensaje de conexión y el botón «Reintentar». Al reactivar la red y pulsar «Reintentar», la lista debía cargar.

**(b) Qué pasó realmente:** activé el modo avión **antes** de abrir la app, la forcé a cerrar y la volví a abrir. Al entrar a Personajes apareció el mensaje «Sin conexión. Revisa tu internet e inténtalo de nuevo.» con el botón «Reintentar» (captura `10_e1_sin_internet.png`). Logcat mostró:

```
D Holocron: GET people/?page=1
E Holocron: Fallo de red: UnknownHostException
```

Desactivé el modo avión, esperé a que el emulador recuperara la red y pulsé «Reintentar». La lista cargó correctamente con Luke Skywalker y el resto de la página 1 (captura `11_e1_reintento.png`).

**(c) ¿Hubo bug?:** no. La `UnknownHostException` es una `IOException`, el Repository la convierte en `Result.failure`, el ViewModel la traduce con `aMensajeUsuario()` y la pantalla pasa a `Error` sin cerrarse.

---

## E2 — Se cae la red al paginar

**(a) Qué esperaba:** que la lista ya cargada se conservara y que apareciera el error de paginación, sin pasar a una pantalla de error completa.

**(b) Qué pasó realmente:** con la página 1 cargada, activé el modo avión y pulsé «Cargar más». La lista siguió visible y al final apareció «Sin conexión. Revisa tu internet e inténtalo de nuevo.» junto con el botón «Reintentar» (captura `12_e2_error_paginacion.png`). Logcat:

```
D Holocron: GET people/?page=2
E Holocron: Fallo de red: UnknownHostException
```

Al desactivar el modo avión y pulsar «Reintentar», se agregó la página 2 (aparecieron Anakin Skywalker, Obi-Wan Kenobi, etc.) sin repetir los diez personajes anteriores (captura `13_e2_reintento.png`).

**(c) ¿Hubo bug?:** no. `cargarMas()` conserva `personajes` y solo actualiza `cargandoMas = false` y `errorPaginacion`. La página actual solo avanza cuando la petición tiene éxito.

---

## E3 — Búsqueda sin resultados

**(a) Qué esperaba:** que una búsqueda sin coincidencias mostrara el estado vacío con la consulta, sin crash ni pantalla en blanco.

**(b) Qué pasó realmente:** busqué `xyz`. La API respondió `{"count":0,"next":null,"previous":null,"results":[]}` y la app mostró «Ningún registro del Holocrón coincide con «xyz»» (captura `06_busqueda_xyz.png`). Logcat:

```
D Holocron: GET people/?search=xyz
```

La barra de búsqueda y el botón «Volver» siguieron visibles y funcionales.

**(c) ¿Hubo bug?:** no. El ViewModel distingue una lista vacía de un error y emite `PersonajesUiState.Empty(consulta)`.

---

## E4 — Recurso inexistente (404)

**(a) Qué esperaba:** al navegar a `detalle/17`, ver el mensaje «No encontramos ese registro en el Holocrón.» y el botón «Reintentar», sin crash.

**(b) Qué pasó realmente:** ejecuté la prueba en el AVD local `holocron`. La API respondió HTTP 404 y la aplicación mostró «No encontramos ese registro en el Holocrón.» junto con el botón «Reintentar», sin cerrarse (captura `15_e4_404.png`). Logcat registró `HttpException: HTTP 404` con el tag `Holocron`.

**(c) ¿Hubo bug?:** no. El Repository devolvió `Result.failure`, el ViewModel produjo `DetalleUiState.Error` y la capa de UI convirtió el 404 en un mensaje comprensible.

---

## E5 — Rotación durante la carga

**(a) Qué esperaba:** que el estado no se perdiera al rotar y que en Logcat apareciera **una sola** línea `Detalle 1 en ... ms`, es decir, que no se duplicara la petición.

**(b) Qué pasó realmente:** abrí el detalle de Luke Skywalker y roté el AVD durante la carga. El detalle terminó mostrando Luke, Tatooine y sus películas (captura `14_e5_rotacion.png`). Logcat mostró una sola línea `Detalle 1 en 634 ms`; no apareció una segunda petición del mismo detalle.

**(c) ¿Hubo bug?:** no. `DetalleViewModel` conserva `idSolicitado` y descarta la segunda llamada de `LaunchedEffect(id)` después de la rotación.

---

## E6 — Secuencial vs. paralelo

Para comparar, se añadió temporalmente `obtenerDetalleSecuencial(id)` al Repository: pedía el personaje, luego el planeta y después cada película una tras otra, sin `async`. Se abrió el detalle de Luke Skywalker (id 1) tres veces con cada versión y se anotó el tiempo que imprime Logcat.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---:|---:|
| 1 | 459 | 196 |
| 2 | 462 | 183 |
| 3 | 444 | 210 |
| **Promedio** | **455,0** | **196,3** |

**Comparación con la estimación del Tema 5.** En la investigación estimé 1800 ms en secuencia y 600 ms en paralelo suponiendo 300 ms por petición. En el AVD, la secuencia promedió 455,0 ms y el paralelo 196,3 ms: el paralelo fue aproximadamente 2,3 veces más rápido. Los valores absolutos son menores porque el RTT real hacia `swapi.dev` fue de decenas de milisegundos, no de 300 ms. También influyen la conexión TLS reutilizada, la caché del servidor y la variabilidad de la red. La forma de la mejora se mantiene: en secuencia se encadenan las peticiones, mientras que en paralelo el planeta y las películas se solicitan en la misma oleada.

**Limpieza:** la función secuencial y el botón temporal de E4 se eliminaron antes de la entrega. El código final solo conserva la versión paralela con `async`/`awaitAll` dentro de `coroutineScope`.

---

## Conclusión

Los escenarios E1–E5 se comportaron como se esperaba. Los puntos clave fueron: capturar los errores en el Repository con `Result`, no perder la lista al fallar la paginación, distinguir el estado vacío del error, rellenar `idSolicitado` en el `DetalleViewModel` para evitar peticiones duplicadas al rotar y relanzar `CancellationException`. Las capturas y los logs permitieron verificar cada caso sin dejar código temporal en la entrega. La tabla de mediciones de E6 quedó completa y confirma el beneficio de `async`/`awaitAll`.
