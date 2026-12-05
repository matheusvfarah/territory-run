package com.matheusvfarah.territoryrun.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoTest {
    @Test
    fun umGrauDeLatitudeSao111Km() {
        val d = Geo.distanciaMetros(0.0, 0.0, 1.0, 0.0)
        assertEquals(111_195.0, d, 50.0)
    }

    @Test
    fun mesmoPontoDaZero() {
        assertEquals(0.0, Geo.distanciaMetros(-19.9, -43.9, -19.9, -43.9), 0.001)
    }

    @Test
    fun projecaoEHaversineConcordam() {
        val proj = Projecao(-19.9319, -43.9378)
        val p = proj.paraMetros(-19.9319 + 0.0009, -43.9378 + 0.0009)
        val real = Geo.distanciaMetros(-19.9319, -43.9378, -19.9319 + 0.0009, -43.9378 + 0.0009)
        assertEquals(real, Geo.distancia(Ponto(0.0, 0.0), p), 0.5)
    }

    @Test
    fun projecaoIdaEVolta() {
        val proj = Projecao(-19.9319, -43.9378)
        val (lat, lon) = proj.paraLatLon(Ponto(120.0, -80.0))
        val p = proj.paraMetros(lat, lon)
        assertEquals(120.0, p.x, 0.001)
        assertEquals(-80.0, p.y, 0.001)
    }
}
