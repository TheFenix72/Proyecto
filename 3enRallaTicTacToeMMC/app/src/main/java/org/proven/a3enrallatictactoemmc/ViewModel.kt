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

class GameViewModel : ViewModel() {
    // Guarda el tablero actual. Es privado: solo el ViewModel puede cambiarlo
    private val _board = MutableStateFlow(BoardModel.createInitialBoard())
    // Versión de solo lectura para que la pantalla pueda ver el tablero pero no modificarlo
    val board = _board.asStateFlow()

    // Se llama cuando el jugador pulsa una casilla
    fun onCellClick(position: Int) {
        _board.value = _board.value.makeMove(position)
    }

    // Empieza una partida nueva
    fun restartGame() {
        _board.value = BoardModel.createInitialBoard()
    }
}