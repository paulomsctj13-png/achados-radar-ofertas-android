package com.achados.radar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.achados.radar.ui.screens.AchadosApp
import com.achados.radar.ui.theme.AchadosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AchadosTheme {
                AchadosApp()
            }
        }
    }
}
