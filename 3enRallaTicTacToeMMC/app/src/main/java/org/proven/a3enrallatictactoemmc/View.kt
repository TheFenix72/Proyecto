package org.proven.a3enrallatictactoemmc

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
import androidx.lifecycle.viewmodel.compose.viewModel

// Pantalla principal: muestra el mensaje, el tablero y el botón de reinicio
@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    // collectAsState() hace que la pantalla se redibuje sola cada vez que cambia el tablero
    val board by vm.board.collectAsState()

    // Texto que se muestra arriba según cómo va la partida
    val message = when {
        board.winner != null -> "¡Gana ${board.winner}!"
        board.isDraw -> "¡Empate!"
        else -> "Turno de ${board.currentTurn}"
    }

    // Column coloca todo uno debajo de otro, centrado
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, fontSize = 28.sp)
        Spacer(Modifier.height(16.dp)) // espacio vacío
        BoardGrid(board.cells, vm::onCellClick)
        Spacer(Modifier.height(16.dp))
        Button(onClick = vm::restartGame) { Text("Reiniciar") }
    }
}

// Dibuja el tablero de 3x3
@Composable
fun BoardGrid(cells: List<CellModel>, onClick: (Int) -> Unit) {
    // LazyVerticalGrid es una cuadrícula; Fixed(3) significa 3 columnas
    LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.size(300.dp)) {
        items(cells) { CellItemView(it, onClick) } // una vista por cada casilla
    }
}

// Dibuja una casilla: un cuadrado con borde que se puede pulsar
@Composable
fun CellItemView(cell: CellModel, onClick: (Int) -> Unit) {
    Box(
        Modifier.aspectRatio(1f) // hace que sea cuadrada
            .border(1.dp, Color.Gray)
            .clickable { onClick(cell.position) }, // avisa de qué casilla se ha pulsado
        contentAlignment = Alignment.Center
    ) {
        Text(cell.symbol, fontSize = 40.sp) // muestra X, O o nada
    }
}