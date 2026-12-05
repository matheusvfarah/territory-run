package com.matheusvfarah.territoryrun.domain

/** Area conquistada. [indiceCor] escolhe a cor neon na hora de desenhar. */
data class Territorio(
    val poligono: List<Ponto>,
    val areaM2: Double,
    val indiceCor: Int,
)

/** Regra de pontos: area / 10 + distancia / 100. */
fun calcularPontos(areaM2: Double, distanciaM: Double): Int =
    (areaM2 / 10.0 + distanciaM / 100.0).toInt()
