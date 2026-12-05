package com.matheusvfarah.territoryrun.data.location

import kotlinx.coroutines.flow.Flow

/** Uma leitura de posicao (do GPS real ou do simulador). */
data class PontoGps(
    val lat: Double,
    val lon: Double,
    val precisao: Float,
    val tempoMs: Long,
)

/** De onde vem os pontos. O resto do app nao sabe se e GPS ou simulador. */
interface FonteDePontos {
    fun pontos(): Flow<PontoGps>
}
