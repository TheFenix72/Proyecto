package org.proven.primera_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.proven.primera_app.ui.theme.PrimeraappTheme
import kotlin.random.Random

class MainComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PrimeraappTheme {
                TrileroGame()
            }
        }
    }
}

enum class GameMode(val label: String) {
    EVOLUTIVE("2 (Evolutivo)"),
    FIXED_3("3 cubos"),
    FIXED_6("6 cubos")
}

@Composable
fun TrileroGame() {
    var currentMode by remember { mutableStateOf(GameMode.EVOLUTIVE) }
    var numCubes by remember { mutableIntStateOf(2) }
    var ballPosition by remember { mutableIntStateOf(-1) }
    var playing by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var wins by remember { mutableIntStateOf(0) }
    var loses by remember { mutableIntStateOf(0) }
    var gameStatusText by remember { mutableStateOf("¡Pulsa Start para empezar!") }

    fun startNewRound() {
        if (currentMode == GameMode.EVOLUTIVE) {
            if (selectedIndex != -1 && selectedIndex != ballPosition) {
                // Si perdió en modo evolutivo, reinicia a 2 cubos al reintentar
                numCubes = 2
            }
        } else if (currentMode == GameMode.FIXED_3) {
            numCubes = 3
        } else if (currentMode == GameMode.FIXED_6) {
            numCubes = 6
        }

        ballPosition = Random.nextInt(numCubes)
        selectedIndex = -1
        playing = true
        gameStatusText = "¡Adivina dónde está la bola!"
    }

    fun onCubeClick(index: Int) {
        if (!playing) return
        playing = false
        selectedIndex = index
        if (index == ballPosition) {
            wins++
            if (currentMode == GameMode.EVOLUTIVE) {
                numCubes++
                gameStatusText = "¡Has acertado! Se añade un cubilete."
            } else {
                gameStatusText = "¡Has acertado!"
            }
        } else {
            loses++
            gameStatusText = "¡Has perdido!"
        }
    }

    fun changeGameMode(newMode: GameMode) {
        if (currentMode == newMode) return
        currentMode = newMode
        playing = false
        selectedIndex = -1
        ballPosition = -1
        wins = 0
        loses = 0
        numCubes = when (newMode) {
            GameMode.EVOLUTIVE -> 2
            GameMode.FIXED_3 -> 3
            GameMode.FIXED_6 -> 6
        }
        gameStatusText = "¡Modo ${newMode.label} seleccionado!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.fondo),
                contentScale = ContentScale.Crop
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header / Marcador y Selección de Modo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Juego del Trilero",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Selector de modo de juego
                Text(
                    text = "Modo de juego:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val isSelected = currentMode == mode
                        FilterChip(
                            selected = isSelected,
                            onClick = { changeGameMode(mode) },
                            label = {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF1565C0),
                                selectedLabelColor = Color.White,
                                containerColor = Color.White.copy(alpha = 0.85f),
                                labelColor = Color.Black
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Marcador (Victorias y Derrotas) con recuadro oscuro
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF333333)),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Victorias: $wins",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81C784)
                        )
                        Text(
                            text = "Derrotas: $loses",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE57373)
                        )
                    }
                }
            }

            // Área del juego (Cuadrícula de cubiletes)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(numCubes) { index ->
                        val imageRes = when {
                            playing -> R.drawable.cubilete
                            selectedIndex == -1 -> R.drawable.cubilete
                            selectedIndex == index && index == ballPosition -> R.drawable.levantaok
                            selectedIndex == index && index != ballPosition -> R.drawable.levantafail
                            index == ballPosition -> R.drawable.levantaok
                            else -> R.drawable.cubilete
                        }

                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = "Cubilete ${index + 1}",
                            modifier = Modifier
                                .size(105.dp)
                                .clickable(enabled = playing) {
                                    onCubeClick(index)
                                }
                        )
                    }
                }
            }

            // Área inferior: Texto de estado y Botón de acción
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = gameStatusText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val buttonText = when {
                    playing -> "¡Elige un cubilete!"
                    selectedIndex == -1 -> "Start"
                    selectedIndex == ballPosition -> {
                        if (currentMode == GameMode.EVOLUTIVE) {
                            "Siguiente ronda ($numCubes cubiletes)"
                        } else {
                            "Siguiente ronda"
                        }
                    }
                    else -> "Reintentar"
                }

                Button(
                    onClick = {
                        if (!playing) {
                            startNewRound()
                        }
                    },
                    enabled = !playing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(50.dp)
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTrileroGame() {
    PrimeraappTheme {
        TrileroGame()
    }
}
