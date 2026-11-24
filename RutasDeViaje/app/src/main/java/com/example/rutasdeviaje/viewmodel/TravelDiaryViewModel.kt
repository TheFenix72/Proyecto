package com.example.rutasdeviaje.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rutasdeviaje.data.DiaryRepository
import com.example.rutasdeviaje.model.RouteEntry
import com.example.rutasdeviaje.model.TravelDiaryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel reactiu de l'aplicació. Estat privat amb MutableStateFlow i públic
 * amb StateFlow. Totes les actualitzacions són immutables via .copy().
 */
class TravelDiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DiaryRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(TravelDiaryUiState())
    val uiState: StateFlow<TravelDiaryUiState> = _uiState.asStateFlow()

    init {
        // Carrega l'històric privat en obrir l'app
        viewModelScope.launch(Dispatchers.IO) {
            val routes = repository.loadRoutes()
            _uiState.update { it.copy(savedRoutes = routes) }
        }
    }

    // ---------- Camps del formulari ----------
    fun onRouteNameChange(value: String) {
        _uiState.update { validate(it.copy(routeName = value)) }
    }

    fun onDestinationChange(value: String) {
        _uiState.update { validate(it.copy(destination = value)) }
    }

    fun onDifficultyChange(value: String) {
        _uiState.update { validate(it.copy(difficulty = value)) }
    }

    fun onBudgetChange(value: String) {
        _uiState.update { validate(it.copy(budgetText = value)) }
    }

    fun onDateChange(value: String) {
        _uiState.update { validate(it.copy(date = value)) }
    }

    fun onSoloChange(value: Boolean) {
        _uiState.update { validate(it.copy(isSolo = value)) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { validate(it.copy(notes = value)) }
    }

    // ---------- Validació ----------
    private fun validate(state: TravelDiaryUiState): TravelDiaryUiState {
        val nameError = if (state.routeName.isBlank()) "El nom de la ruta és obligatori" else null
        val destError = if (state.destination.isBlank()) "El destí és obligatori" else null

        val budgetError = when {
            state.budgetText.isBlank() -> "El pressupost és obligatori"
            state.budgetText.toDoubleOrNull() == null -> "Introdueix un número vàlid"
            state.budgetText.toDouble() < 0 -> "El pressupost no pot ser negatiu"
            else -> null
        }

        val dateError = if (state.date.isBlank()) "Selecciona una data" else null

        val valid = nameError == null && destError == null && budgetError == null && dateError == null
        return state.copy(
            routeNameError = nameError,
            destinationError = destError,
            budgetError = budgetError,
            dateError = dateError,
            isFormValid = valid
        )
    }

    // ---------- Generar postal / crònica ----------
    fun generatePostal(): RouteEntry? {
        val state = _uiState.value
        if (!state.isFormValid) return null

        val route = RouteEntry(
            routeName = state.routeName.trim(),
            destination = state.destination.trim(),
            difficulty = state.difficulty,
            estimatedBudget = state.budgetText.toDouble(),
            date = state.date,
            isSolo = state.isSolo,
            notes = state.notes.trim()
        )

        val updated = state.savedRoutes + route
        // Persistència interna (filesDir)
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRoutes(updated)
        }

        _uiState.update {
            validate(
                it.copy(
                    savedRoutes = updated,
                    currentPostal = route,
                    // Reiniciem el formulari per a una nova ruta
                    routeName = "",
                    destination = "",
                    budgetText = "",
                    date = "",
                    isSolo = false,
                    notes = ""
                )
            )
        }
        return route
    }

    fun selectRoute(route: RouteEntry) {
        _uiState.update { it.copy(currentPostal = route) }
    }

    // ---------- Text per exportar / compartir ----------
    fun buildChronicle(route: RouteEntry): String = buildString {
        appendLine("# Crònica de viatge")
        appendLine()
        appendLine("**Ruta:** ${route.routeName}")
        appendLine("**Destí:** ${route.destination}")
        appendLine("**Data:** ${route.date}")
        appendLine("**Dificultat:** ${route.difficulty}")
        appendLine("**Pressupost estimat:** ${route.estimatedBudget} €")
        appendLine("**Viatge en solitari:** ${if (route.isSolo) "Sí" else "No"}")
        appendLine()
        appendLine("## Relat de l'experiència")
        appendLine(route.notes.ifBlank { "(Sense notes)" })
    }
}
