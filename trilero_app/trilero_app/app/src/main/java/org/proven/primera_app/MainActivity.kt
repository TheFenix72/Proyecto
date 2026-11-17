package org.proven.primera_app

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.proven.primera_app.ui.theme.PrimeraappTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    private lateinit var bStart: Button
    private lateinit var ivCube1: ImageView
    private lateinit var ivCube2: ImageView
    private lateinit var ivCube3: ImageView
    private lateinit var textWin: TextView
    private lateinit var textCurrentWins: TextView
    private lateinit var textCurrentLoses: TextView
    var currentWins = 0
    var currentLoses = 0
    var playing = false
    var win = false
    var positionBall = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bStart = findViewById<Button>(R.id.bStart)
        textWin = findViewById<TextView>(R.id.textView)
        textCurrentWins = findViewById<TextView>(R.id.textCurrentWins)
        textCurrentLoses = findViewById<TextView>(R.id.textCurrentLoses)

        ivCube1 = findViewById<ImageView>(R.id.imageViewCube1)
        ivCube2 = findViewById<ImageView>(R.id.imageViewCube2)
        ivCube3 = findViewById<ImageView>(R.id.imageViewCube3)

        bStart.setText("Start the Game")
        textCurrentWins.setText("Wins: "+currentWins)
        textCurrentLoses.setText("Loses: "+currentLoses)

        bStart.setOnClickListener {

            if(!playing){
                resetGame()
                setPositionBall()
                bStart.visibility = View.INVISIBLE
                textWin.visibility = View.INVISIBLE
                playing = true

            }else {
                playing = false

            }
        }

        ivCube1.setOnClickListener {
            if (playing)
                if (positionBall == 1) {
                    ivCube1.setImageResource(R.drawable.levantaok)
                    win = true
                    detectWin()
                }
            else {
                ivCube1.setImageResource(R.drawable.levantafail)
                detectLoss()
            }
        }
        ivCube2.setOnClickListener {
            if (playing)
                if (positionBall == 2) {
                    ivCube2.setImageResource(R.drawable.levantaok)
                    win = true
                    detectWin()
            }else {
                ivCube2.setImageResource(R.drawable.levantafail)
                detectLoss()
            }
            playing = false
        }
        ivCube3.setOnClickListener {
            if (playing)
                if (positionBall == 3) {
                    ivCube3.setImageResource(R.drawable.levantaok)
                    win = true
                    detectWin()
            }else {
                ivCube3.setImageResource(R.drawable.levantafail)
                detectLoss()
            }
            playing = false
        }


    }

    private fun setPositionBall() {
        positionBall = Random.nextInt(from = 1, until = 4)
    }

    private fun detectWin(){
        if (win == true){
            playing = false
            textWin.visibility = View.VISIBLE
            bStart.setText("Start the game")
            bStart.visibility = View.VISIBLE
            currentWins++;
            textCurrentWins.setText("Wins: "+currentWins)

        }
    }

    private fun detectLoss(){
        bStart.setText("Has perdido! Reintentar?")
        bStart.visibility = View.VISIBLE
        playing = false
        currentLoses++;
        textCurrentLoses.setText("Loses: "+currentLoses)

    }

    private fun resetGame(){
        ivCube1.setImageResource(R.drawable.cubilete)
        ivCube2.setImageResource(R.drawable.cubilete)
        ivCube3.setImageResource(R.drawable.cubilete)
        playing = false
        bStart.visibility = View.VISIBLE
    }
}
