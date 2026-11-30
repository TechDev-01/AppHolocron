package com.steban.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.steban.holocron.ui.detalle.DetalleScreen
import com.steban.holocron.ui.home.HomeScreen
import com.steban.holocron.ui.peliculas.PeliculasScreen
import com.steban.holocron.ui.personajes.PersonajesScreen

object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val DETALLE = "detalle"
    const val PELICULAS = "peliculas"

    const val DETALLE_ARG_ID = "id"
    const val DETALLE_RUTA = "$DETALLE/{$DETALLE_ARG_ID}"

    fun detalle(id: Int): String = "$DETALLE/$id"
}

@Composable
fun HolocronNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Rutas.HOME
    ) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculas = { navController.navigate(Rutas.PELICULAS) }
            )
        }

        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                onVolver = { navController.popBackStack() },
                onPersonajeClick = { id -> navController.navigate(Rutas.detalle(id)) }
            )
        }

        composable(
            route = Rutas.DETALLE_RUTA,
            arguments = listOf(
                navArgument(Rutas.DETALLE_ARG_ID) { type = NavType.IntType }
            )
        ) { entrada ->
            val id = entrada.arguments?.getInt(Rutas.DETALLE_ARG_ID) ?: return@composable
            DetalleScreen(
                id = id,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.PELICULAS) {
            PeliculasScreen(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
