package com.example.rutasdeviaje.model

/**
 * Estat immutable de la interfície. Conté els camps del formulari actual,
 * els errors de validació i la llista de rutes guardades a l'històric.
 */
data class TravelDiaryUiState(
    val routeName: String = "",
    val routeNameError: String? = null,
    val destination: String = "",
    val destinationError: String? = null,
    val difficulty: String = "Fàcil",
    val budgetText: String = "",
    val budgetError: String? = null,
    val date: String = "",
    val dateError: String? = null,
    val isSolo: Boolean = false,
    val notes: String = "",
    val savedRoutes: List<RouteEntry> = emptyList(),
    val isFormValid: Boolean = false,
    val currentPostal: RouteEntry? = null
)
