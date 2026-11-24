package com.example.rutasdeviaje.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rutasdeviaje.viewmodel.TravelDiaryViewModel

@Composable
fun PostalScreen(
    viewModel: TravelDiaryViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val route = state.currentPostal
    val context = LocalContext.current

    // Emmagatzematge extern: contracte natiu CreateDocument per desar la crònica
    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            route?.let { r ->
                val text = viewModel.buildChronicle(r)
                context.contentResolver.openOutputStream(it)?.use { os ->
                    os.write(text.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Postal / Crònica de viatge", style = MaterialTheme.typography.headlineSmall)

        if (route == null) {
            Text("No hi ha cap postal seleccionada.")
            OutlinedButton(onClick = onBack) { Text("Tornar") }
            return
        }

        // Targeta visual de viatge
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(route.date, style = MaterialTheme.typography.labelLarge)
                Text(
                    route.destination,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(route.difficulty) })
                    Text("Pressupost: ${route.estimatedBudget} €", style = MaterialTheme.typography.bodyMedium)
                }
                Text("Ruta: ${route.routeName}", style = MaterialTheme.typography.titleMedium)
                Text("Viatge en solitari: ${if (route.isSolo) "Sí" else "No"}")
                Spacer(Modifier.height(4.dp))
                Text(route.notes.ifBlank { "(Sense notes)" }, style = MaterialTheme.typography.bodyLarge)
            }
        }

        // Exportar a emmagatzematge extern (SAF)
        Button(
            onClick = { createDocumentLauncher.launch("cronica_${route.destination}.txt") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Exportar Crònica (.md / .txt)")
        }

        // Compartir mitjançant Intent.ACTION_SEND
        OutlinedButton(
            onClick = {
                val text = viewModel.buildChronicle(route)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Crònica: ${route.routeName}")
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Compartir crònica"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Compartir")
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar")
        }
    }
}
