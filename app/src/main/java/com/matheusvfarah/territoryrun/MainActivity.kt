package com.matheusvfarah.territoryrun

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.matheusvfarah.territoryrun.ui.screens.PermissaoGate
import com.matheusvfarah.territoryrun.ui.screens.RunScreen
import com.matheusvfarah.territoryrun.ui.theme.TerritoryRunTheme
import com.matheusvfarah.territoryrun.vm.RunViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TerritoryRunTheme {
                PermissaoGate {
                    RunScreen(viewModel<RunViewModel>())
                }
            }
        }
    }
}
