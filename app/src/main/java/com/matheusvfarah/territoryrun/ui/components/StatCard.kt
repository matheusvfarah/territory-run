package com.matheusvfarah.territoryrun.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.matheusvfarah.territoryrun.ui.theme.Superficie
import com.matheusvfarah.territoryrun.ui.theme.TextoPrincipal
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave

/** Card de estatistica. O numero anima de um valor pro outro em vez de pular. */
@Composable
fun StatCard(
    rotulo: String,
    valor: Float,
    cor: Color,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    formatar: (Float) -> String,
) {
    val animado by animateFloatAsState(
        targetValue = valor,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "numero",
    )
    val forma = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .clip(forma)
            .background(Brush.linearGradient(listOf(cor.copy(alpha = 0.28f), Superficie.copy(alpha = 0.88f))))
            .border(1.dp, cor.copy(alpha = 0.5f), forma)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = formatar(animado),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                color = TextoPrincipal,
            )
            Text(text = rotulo.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextoSuave)
        }
    }
}
