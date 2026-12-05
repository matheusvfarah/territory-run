package com.matheusvfarah.territoryrun

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.matheusvfarah.territoryrun.ui.AppNav
import com.matheusvfarah.territoryrun.ui.screens.IntroScreen
import kotlinx.coroutines.delay
import com.matheusvfarah.territoryrun.ui.screens.PermissaoGate
import com.matheusvfarah.territoryrun.ui.theme.TerritoryRunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            TerritoryRunTheme {
                var intro by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1900)
                    intro = false
                }
                Crossfade(targetState = intro, animationSpec = tween(400), label = "intro") { mostrando ->
                    if (mostrando) {
                        IntroScreen()
                    } else {
                        PermissaoGate { AppNav() }
                    }
                }
            }
        }
    }
}
