package com.matheusvfarah.territoryrun.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RotaSimuladaTest {
    @Test
    fun rotaSimuladaConquistaUmQuadradoEUmCirculo() {
        val detector = LoopDetector()
        val conquistas = RotaSimulada.pontos()
            .map { detector.adicionar(it, precisao = 5f) }
            .filterIsInstance<ResultadoPonto.Conquistou>()

        assertEquals(2, conquistas.size)
        assertEquals(3600.0, conquistas[0].areaM2, 400.0)
        assertEquals(5000.0, conquistas[1].areaM2, 800.0)
    }
}
