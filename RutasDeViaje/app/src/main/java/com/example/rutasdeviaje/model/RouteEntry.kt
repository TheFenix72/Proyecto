package com.example.rutasdeviaje.model

import java.util.UUID

/**
 * Model immutable que representa una ruta/escapada del diari de viatges.
 * No conté lògica de presentació: només dades.
 */
data class RouteEntry(
    val id: String = UUID.randomUUID().toString(),
    val routeName: String,
    val destination: String,
    val difficulty: String,        // "Fàcil", "Moderada" o "Exigent"
    val estimatedBudget: Double,
    val date: String,
    val isSolo: Boolean,
    val notes: String
)
