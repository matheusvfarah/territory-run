package com.matheusvfarah.territoryrun.domain

/** O que aconteceu com um ponto novo. */
sealed interface ResultadoPonto {
    /** Ponto ruim (impreciso ou parado). Nada mudou. */
    data object Ignorado : ResultadoPonto

    /** Ponto entrou na trilha. [distancia] e quanto andou desde o ponto anterior. */
    data class Avancou(val distancia: Double) : ResultadoPonto

    /** Fechou um laco grande o bastante: [poligono] virou territorio. */
    data class Conquistou(val poligono: List<Ponto>, val areaM2: Double, val distancia: Double) : ResultadoPonto

    /** Fechou um laco, mas a area ficou pequena demais. O laco foi descartado. */
    data class Descartou(val distancia: Double) : ResultadoPonto
}

/**
 * Guarda a trilha atual e avisa quando ela fecha um laco.
 * Tudo em metros (veja [Projecao]).
 */
class LoopDetector(
    private val precisaoMaxima: Float = 25f,
    private val deslocamentoMinimo: Double = 3.0,
    private val distanciaParaFechar: Double = 15.0,
    private val pontosRecentesIgnorados: Int = 5,
    private val minimoDePontos: Int = 8,
    private val areaMinima: Double = 100.0,
) {
    private val pontos = mutableListOf<Ponto>()

    val trilha: List<Ponto> get() = pontos.toList()

    fun reiniciar() = pontos.clear()

    fun adicionar(p: Ponto, precisao: Float = 0f): ResultadoPonto {
        if (precisao >= precisaoMaxima) return ResultadoPonto.Ignorado

        val ultimo = pontos.lastOrNull()
        if (ultimo == null) {
            pontos.add(p)
            return ResultadoPonto.Avancou(0.0)
        }
        val andou = Geo.distancia(ultimo, p)
        if (andou <= deslocamentoMinimo) return ResultadoPonto.Ignorado

        val inicio = indiceDoFechamento(p)
        if (inicio == null) {
            pontos.add(p)
            return ResultadoPonto.Avancou(andou)
        }

        val poligono = pontos.subList(inicio, pontos.size).toList() + p
        val area = PolygonArea.area(poligono)
        if (area < areaMinima) {
            // laco pequeno: joga fora a volta e segue da onde ele comecou
            while (pontos.size > inicio + 1) pontos.removeAt(pontos.size - 1)
            return ResultadoPonto.Descartou(andou)
        }

        // conquista: a trilha recomeca do ponto de fechamento
        pontos.clear()
        pontos.add(p)
        return ResultadoPonto.Conquistou(poligono, area, andou)
    }

    /** Indice do primeiro ponto antigo que fica a menos de 15 m de [p], ou null se nao fecha. */
    private fun indiceDoFechamento(p: Ponto): Int? {
        val limite = pontos.size - pontosRecentesIgnorados
        for (i in 0 until limite) {
            // pontos do laco: de i ate o ultimo, mais o novo
            val tamanho = pontos.size - i + 1
            if (tamanho < minimoDePontos) break
            if (Geo.distancia(pontos[i], p) < distanciaParaFechar) return i
        }
        return null
    }
}
