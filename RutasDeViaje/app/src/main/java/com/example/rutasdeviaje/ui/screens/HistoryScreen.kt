package com.example.rutasdeviaje.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rutasdeviaje.model.RouteEntry
import com.example.rutasdeviaje.viewmodel.TravelDiaryViewModel

@Composable
fun HistoryScreen(
    viewModel: TravelDiaryViewModel,
    onOpenPostal: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Històric de rutes", style = MaterialTheme.typography.headlineSmall)

        if (state.savedRoutes.isEmpty()) {
            Text("Encara no hi ha rutes guardades.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.savedRoutes) { route: RouteEntry ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectRoute(route)
                                onOpenPostal()
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(route.routeName, style = MaterialTheme.typography.titleMedium)
                            Text("${route.destination} · ${route.date}")
                            Text("Dificultat: ${route.difficulty} · ${route.estimatedBudget} €")
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Tornar")
        }
    }
}
