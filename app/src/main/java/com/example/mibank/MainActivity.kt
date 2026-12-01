package com.example.mibank

import androidx.compose.runtime.LaunchedEffect
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import com.example.mibank.core.navigation.AppNavHost
import com.example.mibank.ui.theme.MiBankTheme
import com.example.mibank.ui.theme.darkThemeState
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Recuperar el tema (claro u oscuro) que el usuario dejó la última vez
        val prefs = getSharedPreferences("mibank_prefs", MODE_PRIVATE)
        darkThemeState.value = prefs.getBoolean("dark_theme", false)

        setContent {
            // Cada vez que cambia el tema desde Perfil, se guarda para la próxima vez
            LaunchedEffect(darkThemeState.value) {
                prefs.edit().putBoolean("dark_theme", darkThemeState.value).apply()
            }

            MiBankTheme(darkTheme = darkThemeState.value) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AppNavHost()
                }
            }
        }
    }
}