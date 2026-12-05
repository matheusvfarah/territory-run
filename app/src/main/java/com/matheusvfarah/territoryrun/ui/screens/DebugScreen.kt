package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.matheusvfarah.territoryrun.domain.Geo
import com.matheusvfarah.territoryrun.ui.components.BotaoNeon
import com.matheusvfarah.territoryrun.ui.components.TrailCanvas
import com.matheusvfarah.territoryrun.ui.theme.Amarelo
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.Roxo
import com.matheusvfarah.territoryrun.ui.theme.Superficie
import com.matheusvfarah.territoryrun.ui.theme.SuperficieAlta
import com.matheusvfarah.territoryrun.ui.theme.TextoPrincipal
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave
import com.matheusvfarah.territoryrun.ui.theme.Verde
import com.matheusvfarah.territoryrun.vm.RunViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val Br = Locale.forLanguageTag("pt-BR")

/** Velocidades de teste em metros por segundo. */
private enum class Velocidade(val rotulo: String, val ms: Double, val icone: ImageVector, val cor: Color) {
    Andando("Andando", 1.5, Icons.Rounded.DirectionsWalk, Ciano),
    Correndo("Correndo", 3.5, Icons.Rounded.DirectionsRun, Amarelo),
    Turbo("Turbo", 10.0, Icons.Rounded.Bolt, Rosa),
}

private const val TICK_MS = 250L

/**
 * Tela de debug: da pra andar pelo mapa na mao (segurando as setas) ou soltar a rota
 * automatica, sem sair de casa. Tudo passa pelo mesmo caminho do GPS real.
 */
@Composable
fun DebugScreen(vm: RunViewModel, modifier: Modifier = Modifier) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var velocidade by remember { mutableStateOf(Velocidade.Andando) }
    var sinalRuim by remember { mutableStateOf(false) }
    val manualAtivo = estado.rodando && estado.simulado

    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Debug", style = MaterialTheme.typography.headlineMedium, color = Verde)

        // mini mapa com as mesmas trilha e territorios da corrida
        Box(
            Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Verde.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
        ) {
            TrailCanvas(trilha = estado.trilha, posicao = estado.posicao, territorios = estado.territorios)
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
                texto = "Iniciar andando na mão",
                icone = Icons.Rounded.PlayArrow,
                onClick = vm::iniciarManual,
                modifier = Modifier.fillMaxWidth(),
                cores = listOf(Verde, Ciano),
            )
        }

        Setas(
            habilitado = manualAtivo,
            aoAndar = { dx, dy ->
                val passo = velocidade.ms * TICK_MS / 1000.0
                vm.manual.andar(dx * passo, dy * passo)
            },
        )

        Text("VELOCIDADE", style = MaterialTheme.typography.labelSmall, color = TextoSuave)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (v in Velocidade.entries) {
                ChipVelocidade(v, v == velocidade, Modifier.weight(1f)) { velocidade = v }
            }
        }

        PainelDeInfo(
            linhas = listOf(
                "posição" to (estado.posicao?.let { String.format(Br, "x %.1f m  y %.1f m", it.x, it.y) } ?: "sem sinal"),
                "pontos na trilha" to estado.trilha.size.toString(),
                "territórios" to estado.territorios.size.toString(),
                "precisão" to (estado.precisao?.let { String.format(Br, "%.0f m", it) } ?: "nenhuma"),
                "pra fechar o laço" to textoParaFechar(estado.trilha, estado.posicao),
            ),
        )

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Superficie)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Sinal ruim", style = MaterialTheme.typography.titleMedium)
                Text("manda precisão de 40 m e o app ignora os pontos", style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
            }
            Switch(
                checked = sinalRuim,
                onCheckedChange = {
                    sinalRuim = it
                    vm.manual.precisao = if (it) 40f else 5f
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Rosa, checkedThumbColor = Fundo),
            )
        }

        if (!estado.rodando) {
            BotaoNeon(
                texto = "Rota automática",
                icone = Icons.Rounded.AutoMode,
                onClick = vm::iniciarSimulacao,
                modifier = Modifier.fillMaxWidth(),
                cores = listOf(Roxo, Rosa),
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Quanto falta pra chegar perto de um ponto antigo da trilha (o laço fecha com menos de 15 m). */
private fun textoParaFechar(trilha: List<com.matheusvfarah.territoryrun.domain.Ponto>, pos: com.matheusvfarah.territoryrun.domain.Ponto?): String {
    if (pos == null) return "sem trilha ainda"
    val antigos = trilha.dropLast(5)
    if (antigos.size < 8) return "ande mais um pouco"
    val menor = antigos.minOf { Geo.distancia(it, pos) }
    return String.format(Br, "%.0f m (fecha com menos de 15 m)", menor)
}

@Composable
private fun PainelDeInfo(linhas: List<Pair<String, String>>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Superficie)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for ((nome, valor) in linhas) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(nome, style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
                Text(valor, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = TextoPrincipal)
            }
        }
    }
}

@Composable
private fun ChipVelocidade(v: Velocidade, ativo: Boolean, modifier: Modifier = Modifier, aoClicar: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (ativo) v.cor.copy(alpha = 0.2f) else Superficie)
            .border(1.5.dp, if (ativo) v.cor else Color.Transparent, RoundedCornerShape(18.dp))
            .clickable(onClick = aoClicar)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(v.icone, contentDescription = null, tint = if (ativo) v.cor else TextoSuave, modifier = Modifier.size(24.dp))
        Text(v.rotulo, style = MaterialTheme.typography.labelSmall, color = if (ativo) v.cor else TextoSuave)
        Text(String.format(Br, "%.1f m/s", v.ms), style = MaterialTheme.typography.labelSmall, color = TextoSuave)
    }
}

/** Direcional em cruz. Segurar a seta faz a pessoa andar sem parar naquela direcao. */
@Composable
private fun Setas(habilitado: Boolean, aoAndar: (dx: Double, dy: Double) -> Unit) {
    Column(
        Modifier.fillMaxWidth().alpha(if (habilitado) 1f else 0.35f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Seta(Icons.Rounded.KeyboardArrowUp, "Norte", habilitado) { aoAndar(0.0, 1.0) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Seta(Icons.Rounded.KeyboardArrowLeft, "Oeste", habilitado) { aoAndar(-1.0, 0.0) }
            Box(Modifier.size(56.dp))
            Seta(Icons.Rounded.KeyboardArrowRight, "Leste", habilitado) { aoAndar(1.0, 0.0) }
        }
        Seta(Icons.Rounded.KeyboardArrowDown, "Sul", habilitado) { aoAndar(0.0, -1.0) }
        if (!habilitado) {
            Text("Inicie a corrida na mão pra usar as setas", style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
        }
    }
}

@Composable
private fun Seta(icone: ImageVector, descricao: String, habilitado: Boolean, passo: () -> Unit) {
    val passoAtual by rememberUpdatedState(passo)
    Box(
        Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(SuperficieAlta)
            .border(1.5.dp, Verde.copy(alpha = 0.5f), CircleShape)
            .pointerInput(habilitado) {
                if (!habilitado) return@pointerInput
                detectTapGestures(
                    onPress = {
                        coroutineScope {
                            val andando = launch {
                                while (true) {
                                    passoAtual()
                                    delay(TICK_MS)
                                }
                            }
                            tryAwaitRelease()
                            andando.cancel()
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, contentDescription = descricao, tint = Verde, modifier = Modifier.size(36.dp))
    }
}
