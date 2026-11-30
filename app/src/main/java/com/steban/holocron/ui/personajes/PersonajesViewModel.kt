package com.steban.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.steban.holocron.HolocronApp
import com.steban.holocron.data.repository.StarWarsRepository
import com.steban.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Dueño único del estado de la lista de personajes (SSOT).
 * La View solo puede llamar a cargarMas(), buscar() y reintentar().
 */
class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var cargaJob: Job? = null
    private var paginacionJob: Job? = null

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        cargaJob?.cancel()
        paginacionJob?.cancel()
        _uiState.value = PersonajesUiState.Loading
        paginaActual = 1
        ultimaConsulta = ""
        cargaJob = viewModelScope.launch {
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { pagina ->
                    PersonajesUiState.Success(
                        personajes = pagina.personajes,
                        hayMas = pagina.hayMas
                    )
                },
                onFailure = { error ->
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas) return

        // Se marca la carga de forma síncrona para ignorar dobles pulsaciones.
        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)

        paginacionJob = viewModelScope.launch {
            val siguientePagina = paginaActual + 1
            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { pagina ->
                    paginaActual = siguientePagina
                    val estado = _uiState.value as? PersonajesUiState.Success
                    if (estado != null) {
                        _uiState.value = estado.copy(
                            personajes = estado.personajes + pagina.personajes,
                            hayMas = pagina.hayMas,
                            cargandoMas = false,
                            errorPaginacion = null
                        )
                    }
                },
                onFailure = { error ->
                    val estado = _uiState.value as? PersonajesUiState.Success
                    if (estado != null) {
                        // Se conserva la lista ya cargada y solo se informa el error de paginación.
                        _uiState.value = estado.copy(
                            cargandoMas = false,
                            errorPaginacion = error.aMensajeUsuario()
                        )
                    }
                }
            )
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()

        if (consulta.isBlank()) {
            cargarPrimeraPagina()
            return
        }

        cargaJob?.cancel()
        paginacionJob?.cancel()
        ultimaConsulta = consulta
        _uiState.value = PersonajesUiState.Loading
        cargaJob = viewModelScope.launch {
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta)
                    } else {
                        PersonajesUiState.Success(
                            personajes = personajes,
                            hayMas = false
                        )
                    }
                },
                onFailure = { error ->
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        if (ultimaConsulta.isBlank()) {
            cargarPrimeraPagina()
        } else {
            buscar(ultimaConsulta)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
