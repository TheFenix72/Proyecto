package org.proven.primera_app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity

/**
 * CONTROLADOR común. Cada pantalla (3 cubos, 6 cubos) solo indica
 * su layout, los ids de sus cubos y a qué pantalla cambiar.
 */
abstract class BaseGameActivity : ComponentActivity() {

    protected abstract val layoutRes: Int
    protected abstract val cubeIds: IntArray
    protected abstract val otherActivity: Class<out ComponentActivity>
    protected abstract val switchText: String

    private lateinit var modelGame: ModelGame

    // Vista
    private lateinit var ivCube: Array<ImageView>
    private lateinit var btStart: Button
    private lateinit var btSwitch: Button
    private lateinit var tvResult: TextView
    private lateinit var tvWins: TextView
    private lateinit var tvLoses: TextView

    private lateinit var listener: View.OnClickListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layoutRes)

        modelGame = ModelGame(cubeIds.size)
        initElements()
        prepareListener()
        addElementsToListener()
        renderScores()
    }

    private fun initElements() {
        btStart = findViewById(R.id.btStart)
        btSwitch = findViewById(R.id.btSwitch)
        tvResult = findViewById(R.id.tvResult)
        tvWins = findViewById(R.id.tvWins)
        tvLoses = findViewById(R.id.tvLoses)
        ivCube = Array(cubeIds.size) { findViewById<ImageView>(cubeIds[it]) }
        btStart.text = "Start the Game"
        btSwitch.text = switchText
    }

    private fun prepareListener() {
        listener = View.OnClickListener { view ->
            when (view.id) {
                btStart.id -> onStartClicked()
                btSwitch.id -> {
                    startActivity(Intent(this, otherActivity))
                    finish()
                }
                else -> {
                    val position = ivCube.indexOfFirst { it.id == view.id }
                    if (position != -1) onCubeClicked(position)
                }
            }
        }
    }

    private fun addElementsToListener() {
        btStart.setOnClickListener(listener)
        btSwitch.setOnClickListener(listener)
        for (iv in ivCube) iv.setOnClickListener(listener)
    }

    // ---------- Controlador ----------

    private fun onStartClicked() {
        modelGame.startGame()          // la bola queda oculta, nadie sabe dónde está
        resetCubes()
        btStart.visibility = View.INVISIBLE
        tvResult.visibility = View.INVISIBLE
    }

    private fun onCubeClicked(position: Int) {
        if (!modelGame.playing) return

        val win = modelGame.checkResult(position)
        if (win) {
            ivCube[position].setImageResource(R.drawable.levantaok)
            tvResult.text = "You win"
        } else {
            ivCube[position].setImageResource(R.drawable.levantafail)
            ivCube[modelGame.ballPosition].setImageResource(R.drawable.levantaok)
            tvResult.text = "Has perdido!"
        }
        tvResult.visibility = View.VISIBLE
        btStart.text = if (win) "Start the game" else "Has perdido! Reintentar?"
        btStart.visibility = View.VISIBLE
        renderScores()
    }

    // ---------- Vista ----------

    private fun resetCubes() {
        for (iv in ivCube) iv.setImageResource(R.drawable.cubilete)
    }

    private fun renderScores() {
        tvWins.text = "Wins: ${modelGame.wins}"
        tvLoses.text = "Loses: ${modelGame.loses}"
    }
}
