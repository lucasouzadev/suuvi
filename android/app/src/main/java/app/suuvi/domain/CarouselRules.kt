package app.suuvi.domain

import kotlin.math.abs

/** Regras do modo Carrossel da Colecao. Mesmas regras no iOS (CarouselRules.swift); fixtures/carousel.json valida as duas. */
object CarouselRules {
    private const val MAX_DISTANCE = 2.0

    /** Escala da peca pela distancia (em paginas) ate a central: 1 no centro, 0,45 no minimo. */
    fun scale(distance: Double): Double = maxOf(0.45, 1.0 - 0.35 * minOf(abs(distance), MAX_DISTANCE))

    /** Opacidade da peca pela distancia ate a central: 1 no centro, 0,4 no minimo. */
    fun opacity(distance: Double): Double = maxOf(0.4, 1.0 - 0.3 * minOf(abs(distance), MAX_DISTANCE))

    /** Giro em graus pelo deslocamento com sinal (negativo = a esquerda): offset*50 entre -90 e 90. */
    fun yaw(offset: Double): Double = (offset * 50.0).coerceIn(-90.0, 90.0)

    /** Posicao da peca central na linha de progresso, de 0 a 1; 0 com uma peca ou nenhuma. */
    fun progress(index: Int, count: Int): Double =
        if (count <= 1) 0.0 else (index.toDouble() / (count - 1)).coerceIn(0.0, 1.0)

    /** Modo salvo no aparelho: so "carousel" liga o carrossel; o resto e a grade. */
    fun viewMode(stored: String?): String = if (stored == "carousel") "carousel" else "grid"
}
