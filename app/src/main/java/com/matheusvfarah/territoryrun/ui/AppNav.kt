package com.matheusvfarah.territoryrun.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.matheusvfarah.territoryrun.ui.components.BarraNeon
import com.matheusvfarah.territoryrun.ui.components.ItemBarra
import com.matheusvfarah.territoryrun.ui.screens.DebugScreen
import com.matheusvfarah.territoryrun.ui.screens.HistoryScreen
import com.matheusvfarah.territoryrun.ui.screens.RunScreen
import com.matheusvfarah.territoryrun.ui.theme.Ciano
import com.matheusvfarah.territoryrun.ui.theme.Fundo
import com.matheusvfarah.territoryrun.ui.theme.Rosa
import com.matheusvfarah.territoryrun.ui.theme.Verde
import com.matheusvfarah.territoryrun.vm.HistoryViewModel
import com.matheusvfarah.territoryrun.vm.RunViewModel

private const val ROTA_CORRIDA = "corrida"
private const val ROTA_HISTORICO = "historico"
private const val ROTA_DEBUG = "debug"

private val Itens = listOf(
    ItemBarra(ROTA_CORRIDA, "Corrida", Icons.Rounded.Place, Rosa),
    ItemBarra(ROTA_HISTORICO, "Histórico", Icons.Rounded.History, Ciano),
    ItemBarra(ROTA_DEBUG, "Debug", Icons.Rounded.BugReport, Verde),
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val atual by nav.currentBackStackEntryAsState()
    // os dois ViewModels ficam na Activity, entao a corrida continua ao trocar de aba
    val runVm = viewModel<RunViewModel>()
    val historyVm = viewModel<HistoryViewModel>()

    Scaffold(
        containerColor = Fundo,
        bottomBar = {
            BarraNeon(Itens, atual?.destination?.route) { rota ->
                nav.navigate(rota) {
                    popUpTo(ROTA_CORRIDA) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = ROTA_CORRIDA, modifier = Modifier.padding(bottom = padding.calculateBottomPadding())) {
            composable(ROTA_CORRIDA) { RunScreen(runVm) }
            composable(ROTA_HISTORICO) { HistoryScreen(historyVm) }
            composable(ROTA_DEBUG) { DebugScreen(runVm) }
        }
    }
}
