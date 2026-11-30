package com.steban.holocron.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.steban.holocron.HolocronApp
import com.steban.holocron.data.repository.StarWarsRepository
import com.steban.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var idSolicitado: Int? = null

    /**
     * Carga el detalle una sola vez por id. Al rotar, el Composable vuelve a llamar
     * `cargar(id)`, pero el ViewModel ya tiene registrado ese id y no repite la petición.
     */
    fun cargar(id: Int) {
        if (idSolicitado == id) return
        idSolicitado = id
        _uiState.value = DetalleUiState.Loading
        viewModelScope.launch {
            _uiState.value = repository.obtenerDetalle(id).fold(
                onSuccess = { DetalleUiState.Success(it) },
                onFailure = { DetalleUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun reintentar() {
        val id = idSolicitado ?: return
        idSolicitado = null
        cargar(id)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}
