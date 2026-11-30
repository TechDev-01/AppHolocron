package com.steban.holocron.data.model

/**
 * Modelo limpio del detalle de un personaje.
 * Los valores desconocidos de la API ya llegan aquí como `null` o "Desconocido".
 */
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>
)
