package com.matheusvfarah.territoryrun.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.matheusvfarah.territoryrun.ui.components.BotaoNeon
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.Roxo
import com.matheusvfarah.territoryrun.ui.theme.SuperficieAlta
import com.matheusvfarah.territoryrun.ui.theme.TextoSuave

private fun temPermissao(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/** Mostra o conteudo so quando a permissao de localizacao foi dada. Senao, a tela de pedido. */
@Composable
fun PermissaoGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var concedida by remember { mutableStateOf(temPermissao(context)) }
    var negou by remember { mutableStateOf(false) }

    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        concedida = r[Manifest.permission.ACCESS_FINE_LOCATION] == true
        negou = !concedida
    }

    // volta das configuracoes do sistema: confere de novo
    val dono = LocalLifecycleOwner.current
    DisposableEffect(dono) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) concedida = temPermissao(context)
        }
        dono.lifecycle.addObserver(observador)
        onDispose { dono.lifecycle.removeObserver(observador) }
    }

    if (concedida) {
        content()
    } else {
        PermissaoScreen(
            negou = negou,
            onPedir = {
                pedir.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            },
            onAbrirConfiguracoes = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                )
            },
        )
    }
}

@Composable
private fun PermissaoScreen(negou: Boolean, onPedir: () -> Unit, onAbrirConfiguracoes: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        RadarPulsando()
        Spacer(Modifier.height(40.dp))
        Text(
            text = if (negou) "Sem GPS não rola" else "Libera o GPS",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (negou) {
                "O app só funciona com a localização. Tenta de novo, ou libera nas configurações do celular."
            } else {
                "O Territory Run usa só o GPS pra desenhar o seu trajeto e medir a área que você conquista. Nada sai do aparelho."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSuave,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        BotaoNeon(
            texto = if (negou) "Tentar de novo" else "Liberar localização",
            onClick = onPedir,
            modifier = Modifier.fillMaxWidth(),
        )
        if (negou) {
            Spacer(Modifier.height(12.dp))
            BotaoNeon(
                texto = "Abrir configurações",
                onClick = onAbrirConfiguracoes,
                modifier = Modifier.fillMaxWidth(),
                cores = listOf(Roxo, Rosa),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Icone de pino com ondas se espalhando, tipo radar. */
@Composable
private fun RadarPulsando() {
    val transicao = rememberInfiniteTransition(label = "radar")
    val onda by transicao.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "onda",
    )

    Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            for (defasagem in listOf(0f, 0.5f)) {
                val t = (onda + defasagem) % 1f
                drawCircle(
                    color = Ciano.copy(alpha = (1f - t) * 0.6f),
                    radius = size.minDimension / 2f * t,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(SuperficieAlta),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Rosa, modifier = Modifier.size(48.dp))
        }
    }
}
