package com.steban.holocron.data.remote.dto

/**
 * Estructura común de todas las respuestas paginadas de SWAPI.
 * Los campos coinciden exactamente con el JSON que devuelve la API.
 */
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
