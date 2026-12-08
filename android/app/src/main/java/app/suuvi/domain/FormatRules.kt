package app.suuvi.domain

/** Moldura Polaroid calculada a partir do tamanho da foto (tudo em pixels inteiros). */
data class PolaroidLayout(
    val cropX: Int, val cropY: Int, val side: Int,
    val cardW: Int, val cardH: Int,
    val margin: Int, val bottom: Int, val radius: Int,
)

/** Regras dos formatos de peca. Mesmas regras no iOS (FormatRules.swift); fixtures/format.json valida as duas. */
object FormatRules {
    const val CUTOUT = "cutout"
    const val POLAROID = "polaroid"
    val all = listOf(CUTOUT, POLAROID)

    /** Cor do papel da Polaroid (ARGB). */
    val paperArgb: Int = 0xFFF7F4EC.toInt()

    /** Formato salvo no aparelho: so "polaroid" e "cutout" valem; vazio ou desconhecido = cutout. */
    fun normalize(stored: String?): String = if (stored == POLAROID) POLAROID else CUTOUT

    /** Layout da Polaroid para uma foto de [width] x [height]; null se a foto for vazia. */
    fun polaroid(width: Int, height: Int): PolaroidLayout? {
        if (width <= 0 || height <= 0) return null
        val s = minOf(width, height)
        val margin = (s * 57 + 500) / 1000
        val bottom = (s * 297 + 500) / 1000
        val radius = (s * 20 + 500) / 1000
        return PolaroidLayout(
            cropX = (width - s) / 2, cropY = (height - s) / 2, side = s,
            cardW = s + 2 * margin, cardH = s + margin + bottom,
            margin = margin, bottom = bottom, radius = radius,
        )
    }
}
