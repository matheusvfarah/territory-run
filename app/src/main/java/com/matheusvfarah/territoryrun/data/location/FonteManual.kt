package com.matheusvfarah.territoryrun.data.location

import com.matheusvfarah.territoryrun.domain.Ponto
import com.matheusvfarah.territoryrun.domain.Projecao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Fonte controlada na mao pela tela de debug: cada [andar] manda um ponto novo
 * pelo mesmo caminho do GPS real, como se a pessoa tivesse dado um passo.
 */
class FonteManual(
    origemLat: Double = -19.9319,
    origemLon: Double = -43.9378,
) : FonteDePontos {

    private val canal = MutableSharedFlow<PontoGps>(extraBufferCapacity = 64)
    private val projecao = Projecao(origemLat, origemLon)

    private var x = 0.0
    private var y = 0.0

    /** Precisao que vai junto de cada ponto. Acima de 25 m o detector ignora o ponto. */
    @Volatile
    var precisao: Float = 5f

    override fun pontos(): Flow<PontoGps> = canal.asSharedFlow()

    fun voltarProInicio() {
        x = 0.0
        y = 0.0
    }

    /** Anda dx metros pra leste e dy metros pra norte e avisa a posicao nova. */
    fun andar(dx: Double, dy: Double) {
        x += dx
        y += dy
        val (lat, lon) = projecao.paraLatLon(Ponto(x, y))
        canal.tryEmit(PontoGps(lat, lon, precisao, System.currentTimeMillis()))
    }
}
