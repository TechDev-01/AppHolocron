package com.steban.holocron.ui.personajes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steban.holocron.ui.components.EmptyView
import com.steban.holocron.ui.components.ErrorView
import com.steban.holocron.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    onVolver: () -> Unit,
    onPersonajeClick: (Int) -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var textoBusqueda by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personajes") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Buscar personaje") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { viewModel.buscar(textoBusqueda) }
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { viewModel.buscar(textoBusqueda) }) {
                    Text("Buscar")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (val actual = estado) {
                    is PersonajesUiState.Loading -> LoadingView()

                    is PersonajesUiState.Error -> ErrorView(
                        mensaje = actual.mensaje,
                        onReintentar = viewModel::reintentar
                    )

                    is PersonajesUiState.Empty -> EmptyView(
                        mensaje = "Ningún registro del Holocrón coincide con «${actual.consulta}»"
                    )

                    is PersonajesUiState.Success -> ListaPersonajes(
                        estado = actual,
                        onPersonajeClick = onPersonajeClick,
                        onCargarMas = viewModel::cargarMas
                    )
                }
            }
        }
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = estado.personajes,
            key = { personaje -> personaje.id }
        ) { personaje ->
            Card(
                onClick = { onPersonajeClick(personaje.id) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = personaje.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Género: ${personaje.genero}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (estado.errorPaginacion != null) {
                    Text(
                        text = estado.errorPaginacion,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when {
                    estado.cargandoMas -> CircularProgressIndicator()

                    estado.hayMas || estado.errorPaginacion != null -> Button(
                        onClick = onCargarMas,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (estado.errorPaginacion != null) "Reintentar" else "Cargar más")
                    }
                }
            }
        }
    }
}
