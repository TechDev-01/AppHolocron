package com.steban.holocron.data.model

/**
 * Modelo limpio de una película. `episodio` permite ordenar la lista.
 */
data class Pelicula(
    val id: Int,
    val episodio: Int,
    val titulo: String,
    val director: String,
    val fechaEstreno: String
)
