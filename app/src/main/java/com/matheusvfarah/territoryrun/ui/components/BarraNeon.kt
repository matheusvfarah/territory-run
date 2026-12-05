package com.matheusvfarah.territoryrun.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.matheusvfarah.territoryrun.ui.theme.Superficie
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave

class ItemBarra(val rota: String, val rotulo: String, val icone: ImageVector, val cor: Color)

/** Barra de navegacao de baixo: cantos de cima bem redondos e item ativo em pilula neon. */
@Composable
fun BarraNeon(
    itens: List<ItemBarra>,
    rotaAtual: String?,
    aoEscolher: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Superficie)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (item in itens) {
            val ativo = item.rota == rotaAtual
            val cor by animateColorAsState(if (ativo) item.cor else TextoSuave, label = "corItem")
            val fundo by animateColorAsState(if (ativo) item.cor.copy(alpha = 0.18f) else Color.Transparent, label = "fundoItem")
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(fundo)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { aoEscolher(item.rota) }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(item.icone, contentDescription = item.rotulo, tint = cor, modifier = Modifier.size(26.dp))
                Text(item.rotulo, style = MaterialTheme.typography.labelSmall, color = cor)
            }
        }
    }
}
