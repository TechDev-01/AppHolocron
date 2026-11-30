package com.steban.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.steban.holocron.ui.theme.HolocronTheme

@Composable
fun HomeScreen(
    onPersonajes: () -> Unit,
    onPeliculas: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Holocrón Galáctico",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onPersonajes,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        ) {
            Text("Personajes")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onPeliculas,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
        ) {
            Text("Películas")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HolocronTheme {
        Surface {
            HomeScreen(onPersonajes = {}, onPeliculas = {})
        }
    }
}
