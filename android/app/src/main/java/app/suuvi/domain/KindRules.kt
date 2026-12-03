package app.suuvi.domain

/**
 * Tipo de objeto (molde): quantas faces a peca tem, o que cada uma e e qual solido sai delas.
 * Moeda e carta tem 2 lados, cubo tem 6, objeto livre (pedra, cristal, caneca) ate 4.
 * Mesmas regras no iOS (KindRules.swift); fixtures/kind.json valida as duas.
 */
object KindRules {
    const val OBJECT = "object"
    const val COIN = "coin"
    const val CARD = "card"
    const val PUZZLE = "puzzle"
    const val CUBE = "cube"

    /** Ordem do seletor; o primeiro e o padrao. */
    val all = listOf(OBJECT, COIN, CARD, PUZZLE, CUBE)

    /** Opcoes do seletor da Captura e das Configuracoes: os tipos, mais Polaroid (carta com moldura na frente). */
    const val POLAROID = "polaroid"
    val options = listOf(OBJECT, COIN, CARD, POLAROID, PUZZLE, CUBE)

    /** Opcao guardada (Configuracoes): desconhecida ou vazia = objeto. */
    fun option(stored: String?): String = stored?.takeIf { it in options } ?: OBJECT

    /** Tipo da peca para a opcao escolhida (Polaroid e uma carta). */
    fun kindOf(option: String?): String = if (option(option) == POLAROID) CARD else option(option)

    /** Formato da frente (FormatRules): Polaroid compoe a moldura so na frente; o resto e recorte. */
    fun formatOf(option: String?): String = if (option(option) == POLAROID) FormatRules.POLAROID else FormatRules.CUTOUT

    /** Opcao de uma peca salva (tipo + formato), para reabrir o seletor no lugar certo. */
    fun optionOf(kind: String?, format: String?): String =
        if (normalize(kind) == CARD && format == FormatRules.POLAROID) POLAROID else orDefault(kind)

    const val FRONT = "front"
    const val BACK = "back"
    const val LEFT = "left"
    const val RIGHT = "right"
    const val TOP = "top"
    const val BOTTOM = "bottom"

    const val TRACE = "trace"
    const val ELLIPSE = "ellipse"
    const val RECT = "rect"

    /** Tipo guardado na peca: so os conhecidos valem; null = peca antiga (sem tipo). */
    fun normalize(stored: String?): String? = stored?.takeIf { it in all }

    /** Tipo de uma peca nova a partir do padrao das Configuracoes (vazio ou desconhecido = objeto). */
    fun orDefault(stored: String?): String = normalize(stored) ?: OBJECT

    /** Papel de cada face, na ordem em que as fotos entram. Peca antiga (sem tipo): frente, 2 lados, verso. */
    fun roles(kind: String?): List<String> = when (normalize(kind)) {
        COIN, CARD, PUZZLE -> listOf(FRONT, BACK)
        CUBE -> listOf(FRONT, RIGHT, BACK, LEFT, TOP, BOTTOM)
        OBJECT -> listOf(FRONT, BACK, LEFT, RIGHT)
        else -> listOf(FRONT, LEFT, RIGHT, BACK)
    }

    fun maxFaces(kind: String?): Int = roles(kind).size

    /** Indice de um papel entre as [count] faces que existem; null se a peca nao tem essa face. */
    fun index(kind: String?, role: String, count: Int): Int? = roles(kind).indexOf(role).takeIf { it in 0 until count }

    /** Contorno do solido: silhueta da frente, elipse (moeda) ou retangulo de cantos redondos (carta, cubo). */
    fun outline(kind: String?): String = when (normalize(kind)) {
        COIN -> ELLIPSE
        CARD, CUBE -> RECT
        else -> TRACE
    }

    /** Faces laterais cuja silhueta da a espessura (SolidRules.depth): so objeto livre e peca antiga. */
    fun depthSides(kind: String?, count: Int): List<Int> =
        if (depthPermille(kind) != null) emptyList() else listOf(LEFT, RIGHT).mapNotNull { index(kind, it, count) }

    /** Espessura em milesimos da maior medida da frente (cubo: da largura). null = silhueta lateral ou espessura padrao. */
    fun depthPermille(kind: String?): Int? = when (normalize(kind)) {
        COIN -> 80
        CARD -> 15
        PUZZLE -> 80
        CUBE -> 1000
        else -> null
    }

    /** Chanfro em milesimos da espessura. */
    fun bevelPermille(kind: String?): Int = when (normalize(kind)) {
        CUBE -> 80
        COIN -> 300
        else -> 250
    }

    /** Raio dos cantos do retangulo em milesimos do menor lado. */
    fun cornerPermille(kind: String?): Int = if (normalize(kind) == CUBE) 80 else 35

    /** Foto sem recorte (toda opaca) ainda vale: o objeto enche a foto (moeda, carta, cubo). */
    fun acceptsFullFrame(kind: String?): Boolean = normalize(kind) in setOf(COIN, CARD, CUBE)

    /** Espessura em unidades da malha a partir da frente [w] x [h] (unidades da malha); null = regra antiga. Minimo 2. */
    fun depth(kind: String?, w: Int, h: Int): Int? {
        val p = depthPermille(kind) ?: return null
        val base = if (normalize(kind) == CUBE) w else maxOf(w, h)
        return maxOf(2, (base * p + 500) / 1000)
    }

    /** 1024 * cos(2*pi*k/32); seno(k) = cosseno(k - 8). Tabela fixa: o mesmo contorno nas duas plataformas. */
    private val COS = intArrayOf(
        1024, 1004, 946, 851, 724, 569, 392, 200, 0, -200, -392, -569, -724, -851, -946, -1004,
        -1024, -1004, -946, -851, -724, -569, -392, -200, 0, 200, 392, 569, 724, 851, 946, 1004,
    )

    private fun cos(k: Int): Int = COS[((k % 32) + 32) % 32]
    private fun sin(k: Int): Int = cos(k - 8)

    /** Tira pontos repetidos em sequencia (e o ultimo igual ao primeiro). */
    private fun dedupe(p: List<IPoint>): List<IPoint> {
        val out = ArrayList<IPoint>()
        for (q in p) if (out.isEmpty() || out.last() != q) out.add(q)
        while (out.size > 1 && out.last() == out.first()) out.removeAt(out.size - 1)
        return out
    }

    /** Elipse inscrita na caixa [x0,y0]-[x1,y1] (unidades da malha): 32 pontos, ou 32/step; area2 > 0. */
    fun ellipse(x0: Int, y0: Int, x1: Int, y1: Int, step: Int = 1): List<IPoint> {
        val cx2 = x0 + x1; val cy2 = y0 + y1; val rx = x1 - x0; val ry = y1 - y0
        return dedupe((0 until 32 step step).map { k ->
            IPoint((cx2 * 1024 + rx * cos(k)) / 2048, (cy2 * 1024 + ry * sin(k)) / 2048)
        })
    }

    /** Retangulo de cantos redondos (raio r) na caixa [x0,y0]-[x1,y1]: 9 pontos por canto, ou 8/step + 1; area2 > 0. */
    fun roundRect(x0: Int, y0: Int, x1: Int, y1: Int, r: Int, step: Int = 1): List<IPoint> {
        val rr = maxOf(0, minOf(r, (x1 - x0) / 2, (y1 - y0) / 2))
        val centers = listOf(IPoint(x1 - rr, y1 - rr), IPoint(x0 + rr, y1 - rr), IPoint(x0 + rr, y0 + rr), IPoint(x1 - rr, y0 + rr))
        val out = ArrayList<IPoint>()
        for (q in 0 until 4) {
            val c = centers[q]
            var k = 8 * q
            while (k <= 8 * q + 8) {
                out.add(IPoint(c.x + rr * cos(k) / 1024, c.y + rr * sin(k) / 1024))
                k += step
            }
        }
        return dedupe(out)
    }

    /**
     * Solido da peca pelo tipo. points/gridDepth: contorno e espessura padrao da frente (ShapeRules.Shape, em celulas);
     * gridDepth ja vem da silhueta lateral quando o tipo usa os lados. smooth: Chaikin + chanfro; senao low-poly.
     */
    fun solid(kind: String?, points: List<IPoint>, gridDepth: Int, smooth: Boolean): PrismMesh? {
        if (points.size < 3) return null
        if (depthPermille(kind) == null) {
            return if (smooth) ShapeRules.solid(points, gridDepth) else ShapeRules.lowPoly(points, gridDepth)
        }
        val u = ShapeRules.unit(smooth)
        val x0 = points.minOf { it.x } * u; val x1 = points.maxOf { it.x } * u
        val y0 = points.minOf { it.y } * u; val y1 = points.maxOf { it.y } * u
        if (x1 - x0 < 2 || y1 - y0 < 2) return null
        val d = depth(kind, x1 - x0, y1 - y0) ?: return null
        val step = if (smooth) 1 else 4
        val p = when (outline(kind)) {
            ELLIPSE -> ellipse(x0, y0, x1, y1, step)
            RECT -> roundRect(x0, y0, x1, y1, (minOf(x1 - x0, y1 - y0) * cornerPermille(kind) + 500) / 1000, step)
            else -> if (smooth) MeshRules.chaikin(points.map { IPoint(it.x * u, it.y * u) }, 2) else points
        }
        if (p.size < 3) return null
        return if (smooth) MeshRules.beveled(p, d, maxOf(1, d * bevelPermille(kind) / 1000)) else MeshRules.extrude(p, d)
    }
}
