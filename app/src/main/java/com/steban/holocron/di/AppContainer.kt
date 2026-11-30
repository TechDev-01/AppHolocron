package com.steban.holocron.di

import com.steban.holocron.data.remote.RetrofitClient
import com.steban.holocron.data.repository.StarWarsRepository

/**
 * Inyección de dependencias manual: crea y comparte las instancias de la capa de datos.
 */
class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
