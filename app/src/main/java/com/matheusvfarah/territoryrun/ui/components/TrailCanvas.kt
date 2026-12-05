package com.matheusvfarah.territoryrun.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.matheusvfarah.territoryrun.domain.Ponto
import com.matheusvfarah.territoryrun.domain.Territorio
import com.matheusvfarah.territoryrun.ui.theme.CoresDoJogo
import com.matheusvfarah.territoryrun.ui.theme.Amarelo
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.Roxo
import com.matheusvfarah.territoryrun.ui.theme.SobreNeon
import com.matheusvfarah.territoryrun.ui.theme.SuperficieAlta
import kotlin.math.floor

/** Quantos metros cabem na largura da tela. */
private const val METROS_NA_LARGURA = 100f

/**
 * Mapa estilo radar: fundo escuro, grade de 10 m e a trilha em neon.
 * A camera fica sempre centrada no jogador ([posicao]).
 */
@Composable
fun TrailCanvas(
    trilha: List<Ponto>,
    posicao: Ponto?,
    territorios: List<Territorio> = emptyList(),
    modifier: Modifier = Modifier,
) {
    // "pop": quando entra um territorio novo, ele cresce com mola e passa um pouco do tamanho
    val pop = remember { Animatable(1f) }
    LaunchedEffect(territorios.size) {
        if (territorios.isNotEmpty()) {
            pop.snapTo(0f)
            pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow))
        }
    }

    val pulso = rememberInfiniteTransition(label = "pulso")
    val fase by pulso.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "fase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val escala = size.width / METROS_NA_LARGURA
        val centro = Offset(size.width / 2f, size.height / 2f)
        val camera = posicao ?: trilha.lastOrNull() ?: Ponto(0.0, 0.0)

        // metros -> pixels (y do mundo cresce pro norte, y da tela cresce pra baixo)
        fun tela(p: Ponto) = Offset(
            centro.x + ((p.x - camera.x) * escala).toFloat(),
            centro.y - ((p.y - camera.y) * escala).toFloat(),
        )

        desenharFundo(centro)
        desenharGrade(camera, escala, centro)

        territorios.forEachIndexed { i, t ->
            val novo = i == territorios.lastIndex
            desenharTerritorio(
                pontos = t.poligono.map(::tela),
                cor = CoresDoJogo[t.indiceCor % CoresDoJogo.size],
                escala = if (novo) pop.value else 1f,
                brilho = if (novo) (1f - pop.value).coerceIn(0f, 1f) else 0f,
            )
        }

        if (trilha.isNotEmpty()) {
            val pontos = if (posicao != null) trilha + posicao else trilha
            desenharTrilha(pontos.map(::tela))
        }

        desenharJogador(centro, fase)
    }
}

private fun DrawScope.desenharFundo(centro: Offset) {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(SuperficieAlta, Fundo),
            center = centro,
            radius = size.maxDimension * 0.7f,
        ),
    )
}

private fun DrawScope.desenharGrade(camera: Ponto, escala: Float, centro: Offset) {
    val passo = 10.0
    val cor = Roxo.copy(alpha = 0.10f)
    val metrosX = size.width / escala / 2.0
    val metrosY = size.height / escala / 2.0

    var x = floor((camera.x - metrosX) / passo) * passo
    while (x <= camera.x + metrosX) {
        val px = centro.x + ((x - camera.x) * escala).toFloat()
        drawLine(cor, Offset(px, 0f), Offset(px, size.height), strokeWidth = 2f)
        x += passo
    }
    var y = floor((camera.y - metrosY) / passo) * passo
    while (y <= camera.y + metrosY) {
        val py = centro.y - ((y - camera.y) * escala).toFloat()
        drawLine(cor, Offset(0f, py), Offset(size.width, py), strokeWidth = 2f)
        y += passo
    }

    // aneis do radar em volta do jogador (25 m, 50 m, 75 m)
    for (raio in listOf(25f, 50f, 75f)) {
        drawCircle(
            color = Roxo.copy(alpha = 0.22f),
            radius = raio * escala,
            center = centro,
            style = Stroke(width = 2f),
        )
    }
}

private fun DrawScope.desenharTerritorio(pontos: List<Offset>, cor: Color, escala: Float, brilho: Float) {
    val caminho = Path().apply {
        moveTo(pontos.first().x, pontos.first().y)
        for (i in 1 until pontos.size) lineTo(pontos[i].x, pontos[i].y)
        close()
    }
    val pivo = Offset(pontos.sumOf { it.x.toDouble() }.toFloat() / pontos.size, pontos.sumOf { it.y.toDouble() }.toFloat() / pontos.size)
    withTransform({ scale(escala, escala, pivo) }) {
        drawPath(caminho, cor.copy(alpha = 0.22f + 0.4f * brilho))
        drawPath(caminho, cor.copy(alpha = 0.2f + 0.3f * brilho), style = Stroke(width = 14f, join = StrokeJoin.Round))
        drawPath(caminho, cor, style = Stroke(width = 4f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.desenharTrilha(pontos: List<Offset>) {
    if (pontos.size < 2) return
    val caminho = Path().apply {
        moveTo(pontos.first().x, pontos.first().y)
        for (i in 1 until pontos.size) lineTo(pontos[i].x, pontos[i].y)
    }
    // camadas de fora pra dentro, cada uma mais fina e mais forte: da o brilho neon
    val camadas = listOf(34f to 0.10f, 22f to 0.18f, 12f to 0.35f, 6f to 1f)
    for ((largura, alfa) in camadas) {
        drawPath(
            path = caminho,
            color = Rosa.copy(alpha = alfa),
            style = Stroke(width = largura, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
    drawPath(
        path = caminho,
        color = Color.White.copy(alpha = 0.7f),
        style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

private fun DrawScope.desenharJogador(centro: Offset, fase: Float) {
    // onda que se espalha e some
    drawCircle(Amarelo.copy(alpha = (1f - fase) * 0.45f), radius = 18f + 50f * fase, center = centro)
    drawCircle(Amarelo.copy(alpha = 0.25f), radius = 24f, center = centro)
    drawCircle(SobreNeon, radius = 16f, center = centro)
    drawCircle(Amarelo, radius = 12f, center = centro)
    drawCircle(Fundo, radius = 4.5f, center = centro)
}
