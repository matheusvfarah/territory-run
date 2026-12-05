package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.matheusvfarah.territoryrun.data.location.LocationTracker
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave
import java.util.Locale

/** Tela de teste da etapa 2: mostra lat, lon e precisao ao vivo. */
@Composable
fun GpsAoVivoScreen() {
    val context = LocalContext.current
    val fluxo = remember { LocationTracker(context).pontos() }
    val ponto = fluxo.collectAsState(initial = null).value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("GPS ao vivo", style = MaterialTheme.typography.headlineMedium, color = Rosa)
        Spacer(Modifier.height(24.dp))
        if (ponto == null) {
            Text("Procurando sinal...", style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
        } else {
            Text(String.format(Locale.US, "lat %.6f", ponto.lat), style = MaterialTheme.typography.titleMedium, color = Ciano)
            Text(String.format(Locale.US, "lon %.6f", ponto.lon), style = MaterialTheme.typography.titleMedium, color = Ciano)
            Spacer(Modifier.height(8.dp))
            Text(
                String.format(Locale.US, "precisão de %.0f m", ponto.precisao),
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSuave,
            )
        }
    }
}
