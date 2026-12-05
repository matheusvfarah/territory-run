package com.matheusvfarah.territoryrun.data.location

import com.matheusvfarah.territoryrun.domain.Projecao
import com.matheusvfarah.territoryrun.domain.RotaSimulada
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Fonte falsa pra demonstrar sem sair de casa. Entrega os mesmos PontoGps do GPS real,
 * so que seguindo a [RotaSimulada] a partir de uma coordenada fixa.
 */
class SimuladorDeRota(
    private val origemLat: Double = -19.9319,
    private val origemLon: Double = -43.9378,
    private val intervaloMs: Long = 250L,
) : FonteDePontos {

    override fun pontos(): Flow<PontoGps> = flow {
        val projecao = Projecao(origemLat, origemLon)
        for (p in RotaSimulada.pontos()) {
            val (lat, lon) = projecao.paraLatLon(p)
            emit(PontoGps(lat, lon, precisao = 5f, tempoMs = System.currentTimeMillis()))
            delay(intervaloMs)
        }
    }
}
