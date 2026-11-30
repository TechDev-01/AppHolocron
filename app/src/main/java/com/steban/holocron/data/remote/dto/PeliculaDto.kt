package com.steban.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Reflejo exacto del JSON de `films/`.
 * `episode_id` llega como número y `release_date` como texto con guion bajo.
 */
data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
