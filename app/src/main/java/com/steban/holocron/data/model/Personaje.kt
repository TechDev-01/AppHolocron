package com.steban.holocron.data.model

/**
 * Modelo limpio de un personaje para la lista.
 * El id se extrae de la URL de SWAPI, nunca de la posición en la lista.
 */
data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String
)

/**
 * Resultado de una página de personajes.
 * `hayMas` se calcula con `next != null`.
 */
data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)
