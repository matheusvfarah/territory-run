package com.matheusvfarah.territoryrun.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoopDetectorTest {

    /** Quadrado de [lado] m, um ponto a cada [passo] m, parando um passo antes de voltar pro comeco. */
    private fun quadrado(lado: Double, passo: Double): List<Ponto> {
        val n = (lado / passo).toInt()
        val lista = mutableListOf<Ponto>()
        for (i in 0..n) lista.add(Ponto(i * passo, 0.0))
        for (i in 1..n) lista.add(Ponto(lado, i * passo))
        for (i in 1..n) lista.add(Ponto(lado - i * passo, lado))
        for (i in 1 until n) lista.add(Ponto(0.0, lado - i * passo))
        return lista
    }

    private fun rodar(detector: LoopDetector, pontos: List<Ponto>): List<ResultadoPonto> =
        pontos.map { detector.adicionar(it, precisao = 5f) }

    @Test
    fun fechaNumQuadrado() {
        val detector = LoopDetector()
        val resultados = rodar(detector, quadrado(100.0, 10.0))
        val conquistas = resultados.filterIsInstance<ResultadoPonto.Conquistou>()

        assertEquals(1, conquistas.size)
        assertEquals(10_000.0, conquistas.first().areaM2, 200.0)
        // depois da conquista a trilha recomeca do ponto de fechamento
        assertEquals(1, detector.trilha.size)
    }

    @Test
    fun naoFechaEmLinhaReta() {
        val detector = LoopDetector()
        val linha = (0..60).map { Ponto(it * 10.0, 0.0) }
        val resultados = rodar(detector, linha)

        assertTrue(resultados.none { it is ResultadoPonto.Conquistou })
        assertEquals(61, detector.trilha.size)
    }

    @Test
    fun naoFechaNaVoltaCurtaEmSiMesmo() {
        // andando devagar em linha, os ultimos pontos ficam perto mas sao ignorados
        val detector = LoopDetector()
        val resultados = rodar(detector, (0..20).map { Ponto(it * 4.0, 0.0) })
        assertTrue(resultados.none { it is ResultadoPonto.Conquistou })
    }

    @Test
    fun descartaLacoPequeno() {
        // quadrado de 8 m (uns 64 m2) fecha, mas fica abaixo dos 100 m2
        val detector = LoopDetector(distanciaParaFechar = 5.0, deslocamentoMinimo = 0.5)
        val resultados = rodar(detector, quadrado(8.0, 1.0))
        assertTrue(resultados.none { it is ResultadoPonto.Conquistou })
        assertTrue(resultados.any { it is ResultadoPonto.Descartou })
    }

    @Test
    fun ignoraPontoImpreciso() {
        val detector = LoopDetector()
        assertEquals(ResultadoPonto.Ignorado, detector.adicionar(Ponto(0.0, 0.0), precisao = 40f))
        assertEquals(0, detector.trilha.size)
    }

    @Test
    fun ignoraPontoParado() {
        val detector = LoopDetector()
        detector.adicionar(Ponto(0.0, 0.0), 5f)
        assertEquals(ResultadoPonto.Ignorado, detector.adicionar(Ponto(1.0, 1.0), 5f))
        assertEquals(1, detector.trilha.size)
    }
}
