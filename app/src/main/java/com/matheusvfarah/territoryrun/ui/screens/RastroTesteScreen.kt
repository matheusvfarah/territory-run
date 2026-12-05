package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.matheusvfarah.territoryrun.data.location.LocationTracker
import com.matheusvfarah.territoryrun.domain.Geo
import com.matheusvfarah.territoryrun.domain.Ponto
import com.matheusvfarah.territoryrun.domain.Projecao
import com.matheusvfarah.territoryrun.ui.components.TrailCanvas
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave
import java.util.Locale

/** Tela de teste da etapa 3: a trilha do GPS real seguindo o jogador. */
@Composable
fun RastroTesteScreen() {
    val context = LocalContext.current
    var trilha by remember { mutableStateOf(listOf<Ponto>()) }
    var posicao by remember { mutableStateOf<Ponto?>(null) }
    var info by remember { mutableStateOf("procurando sinal...") }

    LaunchedEffect(Unit) {
        var projecao: Projecao? = null
        LocationTracker(context).pontos().collect { gps ->
            val proj = projecao ?: Projecao(gps.lat, gps.lon).also { projecao = it }
            val p = proj.paraMetros(gps.lat, gps.lon)
            posicao = p
            info = String.format(Locale.US, "%.6f, %.6f (%.0f m)", gps.lat, gps.lon, gps.precisao)
            val ultimo = trilha.lastOrNull()
            if (ultimo == null || Geo.distancia(ultimo, p) > 3.0) trilha = trilha + p
        }
    }

    Box(Modifier.fillMaxSize()) {
        TrailCanvas(trilha = trilha, posicao = posicao)
        Text(
            text = info,
            style = MaterialTheme.typography.bodyMedium,
            color = Ciano,
            modifier = Modifier.padding(24.dp),
        )
    }
}
