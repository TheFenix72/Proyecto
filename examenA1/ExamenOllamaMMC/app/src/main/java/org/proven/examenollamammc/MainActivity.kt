package org.proven.examenollamammc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val viewModel: OllamaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaPregunta(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun PantallaPregunta(viewModel: OllamaViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "OllamaChat",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = state.pregunta,
            onValueChange = { viewModel.actualitzaPregunta(it) },
            label = { Text("Escriu la teva pregunta") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.carregant
        )

        Button(
            onClick = { viewModel.preguntar() },
            enabled = !state.carregant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.carregant) "Pensant..." else "Pregunta")
        }

        if (state.carregant) {
            Text(
                text = "Pensant...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        state.error?.let { missatgeError ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Error: $missatgeError",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (state.resposta.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = state.resposta,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}