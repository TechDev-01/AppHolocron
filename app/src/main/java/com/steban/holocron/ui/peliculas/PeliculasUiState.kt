package com.steban.holocron.ui.peliculas

import com.steban.holocron.data.model.Pelicula

sealed interface PeliculasUiState {

    data object Loading : PeliculasUiState

    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState

    data class Error(val mensaje: String) : PeliculasUiState
}
