package com.example.mibank_dmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mibank_dmp.core.navigation.AppNavHost
import com.example.mibank_dmp.ui.theme.MiBankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiBankTheme {
                AppNavHost()
            }
        }
    }
}
