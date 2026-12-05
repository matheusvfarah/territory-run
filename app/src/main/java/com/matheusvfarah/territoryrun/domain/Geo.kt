package com.matheusvfarah.territoryrun.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/** Ponto em metros: x pra leste, y pra norte, a partir da origem da corrida. */
data class Ponto(val x: Double, val y: Double)

object Geo {
    const val RAIO_TERRA_M = 6_371_000.0

    /** Distancia entre duas coordenadas (haversine), em metros. */
    fun distanciaMetros(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val p1 = Math.toRadians(lat1)
        val p2 = Math.toRadians(lat2)
        val dLat = p2 - p1
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) + cos(p1) * cos(p2) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * RAIO_TERRA_M * atan2(sqrt(a), sqrt(1 - a))
    }

    /** Distancia reta entre dois pontos em metros. */
    fun distancia(a: Ponto, b: Ponto): Double = hypot(a.x - b.x, a.y - b.y)
}

/**
 * Projecao equirretangular local: serve bem pra areas pequenas (uma corrida).
 * A origem vira o (0, 0) e o resto e medido em metros a partir dela.
 */
class Projecao(private val origemLat: Double, private val origemLon: Double) {
    private val cosLat = cos(Math.toRadians(origemLat))

    fun paraMetros(lat: Double, lon: Double): Ponto = Ponto(
        x = Math.toRadians(lon - origemLon) * Geo.RAIO_TERRA_M * cosLat,
        y = Math.toRadians(lat - origemLat) * Geo.RAIO_TERRA_M,
    )

    /** Caminho inverso: metros de volta pra (lat, lon). */
    fun paraLatLon(p: Ponto): Pair<Double, Double> = Pair(
        origemLat + Math.toDegrees(p.y / Geo.RAIO_TERRA_M),
        origemLon + Math.toDegrees(p.x / (Geo.RAIO_TERRA_M * cosLat)),
    )
}
