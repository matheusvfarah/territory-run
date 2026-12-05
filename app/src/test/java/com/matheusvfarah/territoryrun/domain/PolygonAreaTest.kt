package com.matheusvfarah.territoryrun.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PolygonAreaTest {
    @Test
    fun quadradoDeCemPorCemDaDezMilMetrosQuadrados() {
        val quadrado = listOf(Ponto(0.0, 0.0), Ponto(100.0, 0.0), Ponto(100.0, 100.0), Ponto(0.0, 100.0))
        assertEquals(10_000.0, PolygonArea.area(quadrado), 1.0)
    }

    @Test
    fun ordemInversaDaMesmaArea() {
        val quadrado = listOf(Ponto(0.0, 0.0), Ponto(0.0, 100.0), Ponto(100.0, 100.0), Ponto(100.0, 0.0))
        assertEquals(10_000.0, PolygonArea.area(quadrado), 1.0)
    }

    @Test
    fun trianguloEMetadeDoQuadrado() {
        val triangulo = listOf(Ponto(0.0, 0.0), Ponto(100.0, 0.0), Ponto(0.0, 100.0))
        assertEquals(5_000.0, PolygonArea.area(triangulo), 1.0)
    }

    @Test
    fun poucosPontosNaoTemArea() {
        assertEquals(0.0, PolygonArea.area(listOf(Ponto(0.0, 0.0), Ponto(5.0, 5.0))), 0.0)
    }

    @Test
    fun pontosDeUmaRegra() {
        // 10000 m2 / 10 + 400 m / 100 = 1004
        assertEquals(1004, calcularPontos(10_000.0, 400.0))
    }
}
