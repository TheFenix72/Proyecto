package org.proven.a3enrallatictactoemmc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Una casilla: su número, su posición en el tablero y qué símbolo tiene ("X", "O" o vacío)
data class CellModel(val id: Int, val position: Int, val symbol: String = "")

// El tablero entero: guarda las 9 casillas, de quién es el turno y cómo va la partida
data class BoardModel(
    val cells: List<CellModel>,
    val currentTurn: String = "X",   // quién juega ahora
    val winner: String? = null,      // quién ha ganado (null = nadie todavía)
    val isDraw: Boolean = false,     // true si hay empate
    val isGameOver: Boolean = false  // true si la partida ha terminado
) {
    companion object {
        // Crea un tablero nuevo con las 9 casillas vacías
        fun createInitialBoard() = BoardModel(List(9) { CellModel(it, it) })
    }

    // Pone el símbolo del turno actual en la casilla elegida y devuelve un tablero nuevo
    fun makeMove(position: Int): BoardModel {
        // Si la partida acabó o la casilla ya está ocupada, no hace nada
        if (isGameOver || cells[position].symbol.isNotEmpty()) return this
        // copy() hace una copia de la casilla/tablero cambiando solo lo que le indicamos
        val newCells = cells.map { if (it.position == position) it.copy(symbol = currentTurn) else it }
        val next = if (currentTurn == "X") "O" else "X" // cambia el turno
        return copy(cells = newCells, currentTurn = next).checkWinner()
    }

    // Mira si alguien ha ganado o si hay empate
    fun checkWinner(): BoardModel {
        // Todas las líneas de 3 que dan la victoria (filas, columnas y diagonales)
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (l in lines) {
            val s = cells[l[0]].symbol
            // Si las 3 casillas de la línea tienen el mismo símbolo (y no está vacío), hay ganador
            if (s.isNotEmpty() && l.all { cells[it].symbol == s }) return copy(winner = s, isGameOver = true)
        }
        // Si no hay ganador y todas las casillas están llenas, es empate
        if (cells.all { it.symbol.isNotEmpty() }) return copy(isDraw = true, isGameOver = true)
        return this // si no pasa nada, la partida sigue igual
    }
}