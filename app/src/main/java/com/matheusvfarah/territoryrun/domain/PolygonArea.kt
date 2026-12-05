package com.matheusvfarah.territoryrun.domain

import kotlin.math.abs

object PolygonArea {
    /** Area em m2 pela formula de Shoelace. O poligono fecha sozinho (ultimo liga no primeiro). */
    fun area(pontos: List<Ponto>): Double {
        if (pontos.size < 3) return 0.0
        var soma = 0.0
        for (i in pontos.indices) {
            val a = pontos[i]
            val b = pontos[(i + 1) % pontos.size]
            soma += a.x * b.y - b.x * a.y
        }
        return abs(soma) / 2.0
    }
}
