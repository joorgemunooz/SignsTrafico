package net.azarquiel.signstraficosh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Pasamos la activity como parametro
            // para acceder al SharePreferences desde el ViewModel
            MainScreen(MainViewModel(this))
        }
    }
}