package com.example.rutasdeviaje.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rutasdeviaje.viewmodel.TravelDiaryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    viewModel: TravelDiaryViewModel,
    onGeneratePostal: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val difficulties = listOf("Fàcil", "Moderada", "Exigent")

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Nova Ruta / Escapada", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.routeName,
            onValueChange = viewModel::onRouteNameChange,
            label = { Text("Nom de la ruta *") },
            isError = state.routeNameError != null,
            supportingText = { state.routeNameError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.destination,
            onValueChange = viewModel::onDestinationChange,
            label = { Text("Destí *") },
            isError = state.destinationError != null,
            supportingText = { state.destinationError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        // Selector d'opció única mitjançant FilterChips
        Text("Nivell de dificultat", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            difficulties.forEach { diff ->
                FilterChip(
                    selected = state.difficulty == diff,
                    onClick = { viewModel.onDifficultyChange(diff) },
                    label = { Text(diff) }
                )
            }
        }

        OutlinedTextField(
            value = state.budgetText,
            onValueChange = viewModel::onBudgetChange,
            label = { Text("Pressupost estimat (€) *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = state.budgetError != null,
            supportingText = { state.budgetError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        // Data de la ruta: camp que obre un DatePickerDialog de Material 3
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.date,
                onValueChange = {},
                readOnly = true,
                label = { Text("Data de la ruta *") },
                isError = state.dateError != null,
                supportingText = { state.dateError?.let { Text(it) } },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { showDatePicker = true }) { Text("Triar data") }
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val formatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
                            viewModel.onDateChange(formatted)
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel·lar") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Switch(checked = state.isSolo, onCheckedChange = viewModel::onSoloChange)
            Text("Ruta feta en solitari")
        }

        OutlinedTextField(
            value = state.notes,
            onValueChange = viewModel::onNotesChange,
            label = { Text("Notes de l'experiència") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onGeneratePostal,
            enabled = state.isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generar Postal / Crònica")
        }

        TextButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar històric de rutes")
        }
    }
}
