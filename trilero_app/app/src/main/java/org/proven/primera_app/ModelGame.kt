package org.proven.primera_app

import kotlin.random.Random

class ModelGame(var numCubes: Int = 2) {

    companion object {
        const val NO_BALL = -1
    }

    var playing: Boolean = false
        private set

    var ballPosition: Int = NO_BALL
        private set

    var wins: Int = 0
        private set

    var loses: Int = 0
        private set

    fun startGame() {
        if (numCubes < 2) numCubes = 2
        ballPosition = Random.nextInt(numCubes)
        playing = true
    }

    fun checkResult(userPosition: Int): Boolean {
        if (!playing) return false
        playing = false
        val win = userPosition == ballPosition
        if (win) {
            wins++
            numCubes++
        } else {
            loses++
        }
        return win
    }

    fun onRetry() {
        numCubes = 2
        startGame()
    }

    fun resetAll() {
        numCubes = 2
        playing = false
        ballPosition = NO_BALL
        wins = 0
        loses = 0
    }
}
