package com.example.rutasdeviaje

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rutasdeviaje.ui.navigation.AppNavigation
import com.example.rutasdeviaje.viewmodel.TravelDiaryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val vm: TravelDiaryViewModel = viewModel()
                    AppNavigation(viewModel = vm)
                }
            }
        }
    }
}
