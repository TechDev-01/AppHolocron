package com.steban.holocron.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Única instancia de Retrofit de la aplicación.
 * Si se cambia al espejo swapi.py4e.com solo se modifica BASE_URL.
 */
object RetrofitClient {

    private const val BASE_URL = "https://swapi.dev/api/"

    val api: StarWarsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApiService::class.java)
    }
}
