package com.matheusvfarah.territoryrun

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.matheusvfarah.territoryrun.ui.screens.RastroTesteScreen
import com.matheusvfarah.territoryrun.ui.screens.PermissaoGate
import com.matheusvfarah.territoryrun.ui.theme.TerritoryRunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TerritoryRunTheme {
                PermissaoGate {
                    RastroTesteScreen()
                }
            }
        }
    }
}
