package org.proven.primera_app

import kotlin.random.Random

/**
 * MODELO: lógica pura del juego, para cualquier número de cubos.
 * No usa nada de Android, así que se puede testear con JUnit.
 */
class ModelGame(val size: Int = 3) {

    companion object {
        const val NO_BALL = -1
    }

    var playing: Boolean = false
        private set

    /** Cubo (0 until size) que esconde la bola. La vista no lo muestra hasta el final. */
    var ballPosition: Int = NO_BALL
        private set

    var wins: Int = 0
        private set

    var loses: Int = 0
        private set

    /** Empieza una ronda: coloca la bola al azar */
    fun startGame() {
        ballPosition = Random.nextInt(size)
        playing = true
    }

    /**
     * El usuario elige un cubo.
     * @return true si acierta, false si falla o si no hay partida en curso.
     */
    fun checkResult(userPosition: Int): Boolean {
        if (!playing) return false
        playing = false
        val win = userPosition == ballPosition
        if (win) wins++ else loses++
        return win
    }
}
