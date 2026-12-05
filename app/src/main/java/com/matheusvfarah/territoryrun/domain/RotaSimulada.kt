package com.matheusvfarah.territoryrun.domain

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Rota fake em metros: um quadrado de 60 m e depois um circulo de 40 m de raio. Um ponto a cada 5 m. */
object RotaSimulada {
    private const val PASSO = 5.0
    private const val LADO = 60.0
    private const val RAIO = 40.0

    fun pontos(): List<Ponto> {
        val lista = mutableListOf<Ponto>()

        // quadrado: sai da origem, sobe o lado leste, norte, oeste e volta quase pro comeco
        val n = (LADO / PASSO).toInt()
        for (i in 0..n) lista.add(Ponto(i * PASSO, 0.0))
        for (i in 1..n) lista.add(Ponto(LADO, i * PASSO))
        for (i in 1..n) lista.add(Ponto(LADO - i * PASSO, LADO))
        for (i in 1 until n) lista.add(Ponto(0.0, LADO - i * PASSO))

        // circulo: comeca onde o quadrado terminou (0, 5) e da uma volta completa pro oeste
        val centro = Ponto(-RAIO, PASSO)
        val passoAngulo = PASSO / RAIO
        for (k in 1..(2 * PI / passoAngulo).toInt() + 2) {
            val ang = k * passoAngulo
            lista.add(Ponto(centro.x + RAIO * cos(ang), centro.y + RAIO * sin(ang)))
        }
        return lista
    }
}
