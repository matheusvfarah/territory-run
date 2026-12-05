package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matheusvfarah.territoryrun.ui.components.BotaoNeon
import com.matheusvfarah.territoryrun.ui.components.StatCard
import com.matheusvfarah.territoryrun.ui.components.TrailCanvas
import com.matheusvfarah.territoryrun.ui.theme.Amarelo
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.SobreNeon
import com.matheusvfarah.territoryrun.ui.theme.Roxo
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave
import com.matheusvfarah.territoryrun.ui.theme.Verde
import com.matheusvfarah.territoryrun.vm.RunViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private val Br = Locale.forLanguageTag("pt-BR")

fun formatarDistancia(m: Float): String =
    if (m < 1000f) String.format(Br, "%.0f m", m) else String.format(Br, "%.2f km", m / 1000f)

fun formatarArea(m2: Float): String = String.format(Br, "%.0f m²", m2)

fun formatarTempo(segundos: Float): String {
    val total = segundos.toInt()
    return String.format(Br, "%02d:%02d", total / 60, total % 60)
}

@Composable
fun RunScreen(vm: RunViewModel, modifier: Modifier = Modifier) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Box(modifier.fillMaxSize()) {
        TrailCanvas(
            trilha = estado.trilha,
            posicao = estado.posicao,
            territorios = estado.territorios,
        )

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Distância", estado.distanciaM.toFloat(), Ciano, Icons.Rounded.Straighten, Modifier.weight(1f), ::formatarDistancia)
                StatCard("Área", estado.areaM2.toFloat(), Verde, Icons.Rounded.Flag, Modifier.weight(1f), ::formatarArea)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Pontos", estado.pontos.toFloat(), Amarelo, Icons.Rounded.Bolt, Modifier.weight(1f)) {
                    String.format(Br, "%.0f", it)
                }
                StatCard("Tempo", estado.segundos.toFloat(), Roxo, Icons.Rounded.Timer, Modifier.weight(1f), ::formatarTempo)
            }
        }

        AvisoDeConquista(estado.territorios.lastOrNull()?.areaM2, estado.territorios.size, Modifier.align(Alignment.Center))

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val dica = when {
                !estado.rodando && estado.trilha.isEmpty() -> "Toque em iniciar e saia correndo"
                estado.rodando && estado.posicao == null -> "Procurando sinal de GPS..."
                else -> null
            }
            if (dica != null) {
                Text(dica, style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
            }
            if (estado.rodando && estado.simulado) {
                Text("SIMULADOR", style = MaterialTheme.typography.labelSmall, color = Verde)
            }
            if (!estado.rodando) {
                // botao de debug, discreto de proposito
                Row(
                    modifier = Modifier
                        .alpha(0.55f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = vm::iniciarSimulacao)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.BugReport, contentDescription = null, tint = TextoSuave, modifier = Modifier.size(16.dp))
                    Text("modo simulador", style = MaterialTheme.typography.labelSmall, color = TextoSuave)
                }
            }
            if (estado.rodando) {
                BotaoNeon(
                    texto = "Parar",
                    icone = Icons.Rounded.Stop,
                    onClick = vm::parar,
                    modifier = Modifier.fillMaxWidth(),
                    cores = listOf(Roxo, Rosa),
                )
            } else {
                BotaoNeon(
                    texto = "Iniciar corrida",
                    icone = Icons.Rounded.PlayArrow,
                    onClick = { vm.iniciar() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Faixa que aparece uns 2 segundos quando um territorio e conquistado. */
@Composable
private fun AvisoDeConquista(areaUltima: Double?, quantidade: Int, modifier: Modifier = Modifier) {
    var visivel by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf("") }

    LaunchedEffect(quantidade) {
        if (areaUltima != null) {
            texto = "+${(areaUltima / 10.0).toInt()} pontos"
            visivel = true
            delay(2000)
            visivel = false
        }
    }

    AnimatedVisibility(
        visible = visivel,
        modifier = modifier,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.horizontalGradient(listOf(Verde, Ciano)))
                .padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Território conquistado!", style = MaterialTheme.typography.titleMedium, color = SobreNeon)
            Text(texto, style = MaterialTheme.typography.headlineMedium, color = SobreNeon)
        }
    }
}
