package com.matheusvfarah.territoryrun.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matheusvfarah.territoryrun.ui.theme.Amarelo
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave

/** Intro curta: o laço se desenha sozinho e o nome aparece embaixo. */
@Composable
fun IntroScreen() {
    val traco = remember { Animatable(0f) }
    val nome = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        traco.animateTo(1f, tween(900))
        nome.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(Modifier.size(140.dp)) {
            val w = size.width
            val pontos = listOf(
                Offset(0.15f * w, 0.55f * w), Offset(0.4f * w, 0.15f * w), Offset(0.85f * w, 0.3f * w),
                Offset(0.8f * w, 0.8f * w), Offset(0.35f * w, 0.85f * w), Offset(0.15f * w, 0.55f * w),
            )
            val caminho = Path().apply {
                moveTo(pontos[0].x, pontos[0].y)
                for (i in 1 until pontos.size) lineTo(pontos[i].x, pontos[i].y)
            }
            // desenha so uma parte do caminho, que cresce com a animacao
            val medida = androidx.compose.ui.graphics.PathMeasure().apply { setPath(caminho, false) }
            val parcial = Path()
            medida.getSegment(0f, medida.length * traco.value, parcial, true)
            for ((largura, alfa) in listOf(26f to 0.12f, 14f to 0.3f, 7f to 1f)) {
                drawPath(parcial, Rosa.copy(alpha = alfa), style = Stroke(largura, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            if (traco.value >= 1f) drawPath(caminho.also { it.close() }, Ciano.copy(alpha = 0.25f))
            drawCircle(Amarelo, radius = 9f, center = pontos[2].takeIf { traco.value >= 1f } ?: pontos[0])
        }
        Spacer(Modifier.height(24.dp))
        Box(Modifier.graphicsLayer { alpha = nome.value; scaleX = 0.7f + 0.3f * nome.value; scaleY = 0.7f + 0.3f * nome.value }) {
            Text(
                text = "TERRITORY RUN",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 32.sp,
                    brush = Brush.horizontalGradient(listOf(Rosa, Ciano)),
                ),
            )
        }
        Text("corra, feche o laço e conquiste", style = MaterialTheme.typography.bodyMedium, color = TextoSuave, modifier = Modifier.graphicsLayer { alpha = nome.value })
    }
}
