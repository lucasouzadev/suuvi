package app.suuvi.domain

/**
 * Solido a partir das faces (spec R1.3-R1.5). Ordem: 0 frente, 1 e 2 lados, 3 verso.
 * Mesmas regras no iOS (SolidRules.swift); fixtures/solid.json valida as duas.
 */
object SolidRules {
    /** Indices das faces laterais disponiveis para uma contagem de faces. */
    fun sideIndices(count: Int): List<Int> =
        (if (count >= 2) listOf(1) else emptyList()) + (if (count >= 3) listOf(2) else emptyList())

    /** Caminhos das faces laterais da peca (na ordem de sideIndices). */
    fun sideFaces(faces: List<String>): List<String> = sideIndices(faces.size).map { faces[it] }

    /** Indice da face do verso (4a foto), se houver. */
    fun backIndex(count: Int): Int? = if (count >= 4) 3 else null

    /**
     * Profundidade em unidades da malha a partir da silhueta lateral: cada lado [w,h] em pixels da silhueta:
     * d = round(w*frontHeight/h) com meio para cima (minimo 1); resultado = media arredondada.
     * Lado com w<=0 ou h<=0 e ignorado; sem lado valido = null (usa a espessura padrao do contorno).
     */
    fun depth(frontHeight: Int, sides: List<List<Int>>): Int? {
        val ds = sides.filter { it.size >= 2 && it[0] > 0 && it[1] > 0 }
            .map { maxOf(1, (2 * it[0] * frontHeight + it[1]) / (2 * it[1])) }
        if (ds.isEmpty()) return null
        val n = ds.size
        return maxOf(1, (2 * ds.sum() + n) / (2 * n))
    }
}
