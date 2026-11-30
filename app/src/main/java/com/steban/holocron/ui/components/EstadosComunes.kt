package com.steban.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import retrofit2.HttpException
import java.io.IOException

/**
 * Traduce una excepción técnica a un mensaje entendible por el usuario.
 * Vive en la capa de UI: la capa de datos solo devuelve `Result.failure`.
 */
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException ->
        if (code() == 404) {
            "No encontramos ese registro en el Holocrón."
        } else {
            "El servidor tuvo un problema (${code()})."
        }

    else -> "Ocurrió un error inesperado."
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ErrorView(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onReintentar) {
            Text("Reintentar")
        }
    }
}

@Composable
fun EmptyView(mensaje: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingViewPreview() {
    HolocronTheme {
        Surface(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            LoadingView()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewPreview() {
    HolocronTheme {
        Surface(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            ErrorView(
                mensaje = "Sin conexión. Revisa tu internet e inténtalo de nuevo.",
                onReintentar = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyViewPreview() {
    HolocronTheme {
        Surface(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            EmptyView(mensaje = "Ningún registro del Holocrón coincide con «xyz»")
        }
    }
}
