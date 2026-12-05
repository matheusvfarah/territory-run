package com.matheusvfarah.territoryrun.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.matheusvfarah.territoryrun.data.db.AppDatabase
import com.matheusvfarah.territoryrun.data.db.RunEntity
import com.matheusvfarah.territoryrun.data.location.FonteDePontos
import com.matheusvfarah.territoryrun.data.location.FonteManual
import com.matheusvfarah.territoryrun.data.location.LocationTracker
import com.matheusvfarah.territoryrun.data.location.PontoGps
import com.matheusvfarah.territoryrun.data.location.SimuladorDeRota
import com.matheusvfarah.territoryrun.domain.LoopDetector
import com.matheusvfarah.territoryrun.domain.Ponto
import com.matheusvfarah.territoryrun.domain.Projecao
import com.matheusvfarah.territoryrun.domain.ResultadoPonto
import com.matheusvfarah.territoryrun.domain.Territorio
import com.matheusvfarah.territoryrun.domain.calcularPontos
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RunUiState(
    val rodando: Boolean = false,
    val simulado: Boolean = false,
    val trilha: List<Ponto> = emptyList(),
    val territorios: List<Territorio> = emptyList(),
    val posicao: Ponto? = null,
    val distanciaM: Double = 0.0,
    val areaM2: Double = 0.0,
    val pontos: Int = 0,
    val segundos: Long = 0,
    val precisao: Float? = null,
)

class RunViewModel(app: Application) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(RunUiState())
    val estado: StateFlow<RunUiState> = _estado.asStateFlow()

    private val dao = AppDatabase.get(app).runDao()

    /** Fonte da tela de debug: quem anda e a tela, na mao. */
    val manual = FonteManual()
    private val detector = LoopDetector()
    private var projecao: Projecao? = null
    private var jobPontos: Job? = null
    private var jobRelogio: Job? = null

    /** Comeca uma corrida. A fonte padrao e o GPS real. */
    fun iniciar(fonte: FonteDePontos = LocationTracker(getApplication()), simulado: Boolean = false) {
        if (_estado.value.rodando) return
        detector.reiniciar()
        projecao = null
        _estado.value = RunUiState(rodando = true, simulado = simulado)

        jobPontos = viewModelScope.launch {
            fonte.pontos().collect { aoReceberPonto(it) }
        }
        jobRelogio = viewModelScope.launch {
            while (true) {
                delay(1000)
                _estado.update { it.copy(segundos = it.segundos + 1) }
            }
        }
    }

    /** Mesma corrida de sempre, so que os pontos vem da rota falsa. */
    fun iniciarSimulacao() = iniciar(SimuladorDeRota(), simulado = true)

    /** Corrida em que os passos vem da tela de debug (setinhas). */
    fun iniciarManual() {
        manual.voltarProInicio()
        iniciar(manual, simulado = true)
        manual.andar(0.0, 0.0)
    }

    fun parar() {
        if (!_estado.value.rodando) return
        jobPontos?.cancel()
        jobRelogio?.cancel()
        _estado.update { it.copy(rodando = false) }
        salvar(_estado.value)
    }

    /** Corrida sem nenhum deslocamento nao vale a pena guardar. */
    private fun salvar(e: RunUiState) {
        if (e.distanciaM < 1.0) return
        viewModelScope.launch {
            dao.inserir(
                RunEntity(
                    dataMs = System.currentTimeMillis(),
                    distanciaM = e.distanciaM,
                    duracaoS = e.segundos,
                    areaM2 = e.areaM2,
                    pontos = e.pontos,
                ),
            )
        }
    }

    private fun aoReceberPonto(gps: PontoGps) {
        val proj = projecao ?: Projecao(gps.lat, gps.lon).also { projecao = it }
        val p = proj.paraMetros(gps.lat, gps.lon)
        val resultado = detector.adicionar(p, gps.precisao)

        _estado.update { atual ->
            var distancia = atual.distanciaM
            var area = atual.areaM2
            var territorios = atual.territorios
            when (resultado) {
                is ResultadoPonto.Avancou -> distancia += resultado.distancia
                is ResultadoPonto.Descartou -> distancia += resultado.distancia
                is ResultadoPonto.Conquistou -> {
                    distancia += resultado.distancia
                    area += resultado.areaM2
                    territorios = territorios + Territorio(resultado.poligono, resultado.areaM2, territorios.size)
                }
                ResultadoPonto.Ignorado -> Unit
            }
            atual.copy(
                trilha = detector.trilha,
                territorios = territorios,
                posicao = p,
                distanciaM = distancia,
                areaM2 = area,
                pontos = calcularPontos(area, distancia),
                precisao = gps.precisao,
            )
        }
    }
}
