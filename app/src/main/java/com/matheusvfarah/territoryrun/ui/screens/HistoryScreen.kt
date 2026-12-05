package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matheusvfarah.territoryrun.data.db.RunEntity
import com.matheusvfarah.territoryrun.ui.theme.Amarelo
import com.matheusvfarah.territoryrun.ui.theme.CoresDoJogo
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Superficie
import com.matheusvfarah.territoryrun.ui.theme.TextoPrincipal
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave
import com.matheusvfarah.territoryrun.vm.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val formatoData = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"))

@Composable
fun HistoryScreen(vm: HistoryViewModel, modifier: Modifier = Modifier) {
    val corridas by vm.corridas.collectAsStateWithLifecycle()

    Column(
        modifier
            .fillMaxSize()
            .background(Fundo)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Histórico", style = MaterialTheme.typography.headlineMedium, color = TextoPrincipal)
        val total = corridas.sumOf { it.pontos }
        Text(
            text = if (corridas.isEmpty()) "Nenhuma corrida ainda" else "${corridas.size} corridas, $total pontos no total",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSuave,
        )
        Spacer(Modifier.height(16.dp))

        if (corridas.isEmpty()) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Corre uma vez e ela aparece aqui", style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)) {
                items(corridas, key = { it.id }) { corrida ->
                    val cor = CoresDoJogo[(corrida.id % CoresDoJogo.size).toInt()]
                    CorridaCard(corrida, cor)
                }
            }
        }
    }
}

@Composable
private fun CorridaCard(corrida: RunEntity, cor: Color) {
    val forma = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Brush.linearGradient(listOf(cor.copy(alpha = 0.3f), Superficie)))
            .border(1.dp, cor.copy(alpha = 0.5f), forma)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = corrida.pontos.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                color = cor,
            )
            Text(
                text = "  pontos",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSuave,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Text(formatoData.format(Date(corrida.dataMs)), style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Mini(Icons.Rounded.Straighten, formatarDistancia(corrida.distanciaM.toFloat()))
            Mini(Icons.Rounded.Flag, formatarArea(corrida.areaM2.toFloat()))
            Mini(Icons.Rounded.Timer, formatarTempo(corrida.duracaoS.toFloat()))
        }
    }
}

@Composable
private fun Mini(icone: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icone, contentDescription = null, tint = Amarelo, modifier = Modifier.size(18.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextoPrincipal)
    }
}
