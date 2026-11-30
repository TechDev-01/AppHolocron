package com.steban.holocron.ui.personajes

import com.steban.holocron.data.model.Personaje

/**
 * Todos los estados posibles de la pantalla de personajes.
 */
sealed interface PersonajesUiState {

    data object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}
