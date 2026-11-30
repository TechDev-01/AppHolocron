package com.steban.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steban.holocron.ui.components.ErrorView
import com.steban.holocron.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Películas") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val actual = estado) {
                is PeliculasUiState.Loading -> LoadingView()

                is PeliculasUiState.Error -> ErrorView(
                    mensaje = actual.mensaje,
                    onReintentar = viewModel::reintentar
                )

                is PeliculasUiState.Success -> ListaPeliculas(actual)
            }
        }
    }
}

@Composable
private fun ListaPeliculas(estado: PeliculasUiState.Success) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = estado.peliculas,
            key = { pelicula -> pelicula.id }
        ) { pelicula ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Director: ${pelicula.director}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Estreno: ${pelicula.fechaEstreno}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
