package com.steban.holocron.data.mapper

import com.steban.holocron.data.model.DetallePersonaje
import com.steban.holocron.data.model.PaginaPersonajes
import com.steban.holocron.data.model.Pelicula
import com.steban.holocron.data.model.Personaje
import com.steban.holocron.data.remote.dto.PageDto
import com.steban.holocron.data.remote.dto.PeliculaDto
import com.steban.holocron.data.remote.dto.PersonajeDto

/**
 * Extrae el id numérico de una URL de SWAPI.
 * Ejemplo: "https://swapi.dev/api/people/1/" -> 1
 */
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

/**
 * Convierte un número de SWAPI a Double, eliminando el separador de miles.
 * Ejemplo: "1,358" -> 1358.0 ; "unknown" -> null
 */
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

/**
 * Convierte un número de SWAPI a Int.
 * Ejemplo: "172" -> 172 ; "unknown" -> null
 */
fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()

private fun String.textoDesconocido(): String =
    if (equals("unknown", ignoreCase = true) || equals("n/a", ignoreCase = true) || equals("none", ignoreCase = true)) {
        "Desconocido"
    } else {
        this
    }

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender.textoDesconocido()
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name,
    alturaCm = height.aIntONull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear.textoDesconocido(),
    genero = gender.textoDesconocido(),
    planetaNatal = planeta,
    peliculas = peliculas
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
