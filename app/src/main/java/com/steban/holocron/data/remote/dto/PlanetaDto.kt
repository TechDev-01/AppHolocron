package com.steban.holocron.data.remote.dto

/**
 * Reflejo exacto del JSON de `planets/`.
 * Solo se declaran los campos que necesita la app; Gson ignora el resto.
 */
data class PlanetaDto(
    val name: String,
    val climate: String,
    val population: String,
    val url: String
)
