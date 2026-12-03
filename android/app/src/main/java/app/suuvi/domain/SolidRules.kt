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

/** Alfa de uma face (0..255 por pixel, em linhas) e o tamanho da imagem. */
class FaceMask(val alpha: IntArray, val width: Int, val height: Int)

/**
 * Plano do solido de uma peca: malha, forma da frente (mapeamento da textura) e, por papel (back, left, right, top, bottom),
 * a face que vira textura e o plano dela na malha ([origem xyz, u xyz, v xyz]).
 */
class SolidPlan(
    val mesh: PrismMesh, val shape: Shape, val unit: Int, val planes: List<Pair<String, Pair<Int, DoubleArray>>>,
    val back: GeneratedBack? = null,
)

/** Verso gerado (o tipo so tem a frente): icone (KindRules.backMark), tamanho da imagem e o plano dela no verso da malha. */
class GeneratedBack(val mark: String, val width: Int, val height: Int, val plane: DoubleArray)

object SolidPlanner {
    /** Caixa [x,y,w,h] do que esta recortado na face; foto toda opaca so vale se o tipo aceita a foto inteira. */
    fun box(mask: FaceMask?, fullFrame: Boolean): IntArray? {
        if (mask == null) return null
        val b = CaptureRules.alphaBounds(mask.alpha, mask.width, mask.height) ?: return null
        if (b.w >= mask.width && b.h >= mask.height && !fullFrame) return null
        return intArrayOf(b.x, b.y, b.w, b.h)
    }

    /**
     * Solido de uma peca a partir das faces (na ordem de KindRules.roles). null = a frente nao tem recorte e o tipo
     * nao aceita a foto inteira, ou o contorno nao fecha. Mesmas regras no iOS (SolidPlanner em SolidRules.swift).
     */
    fun plan(kind: String?, faces: List<FaceMask?>, smooth: Boolean): SolidPlan? {
        val front = faces.firstOrNull() ?: return null
        val full = KindRules.acceptsFullFrame(kind)
        val fb = CaptureRules.alphaBounds(front.alpha, front.width, front.height) ?: return null
        val opaque = fb.w >= front.width && fb.h >= front.height
        val s = ShapeRules.shape(front.alpha, front.width, front.height)
            ?: (if (opaque && full) ShapeRules.frame(front.width, front.height) else null) ?: return null
        val ys = s.points.map { it.y }
        val frontHeight = (ys.maxOrNull() ?: 0) - (ys.minOrNull() ?: 0)
        val sides = KindRules.depthSides(kind, faces.size).mapNotNull { box(faces[it], false) }.map { listOf(it[2], it[3]) }
        val depth = SolidRules.depth(frontHeight, sides) ?: s.depth
        val mesh = KindRules.solid(kind, s.points, depth, smooth) ?: return null
        val unit = ShapeRules.unit(smooth)
        val v = mesh.vertices
        val minX = v.minOf { it.x }.toDouble(); val maxX = v.maxOf { it.x }.toDouble()
        val minY = v.minOf { it.y }.toDouble(); val maxY = v.maxOf { it.y }.toDouble()
        val minZ = v.minOf { it.z }.toDouble(); val maxZ = v.maxOf { it.z }.toDouble()
        val planes = ArrayList<Pair<String, Pair<Int, DoubleArray>>>()
        KindRules.roles(kind).forEachIndexed { i, role ->
            if (i == 0 || i >= faces.size) return@forEachIndexed
            val b = box(faces[i], full) ?: return@forEachIndexed
            val plane = when (role) {
                KindRules.BACK -> ViewerRules.backPlane(b, doubleArrayOf(minX, minY, maxX, maxY), maxZ)
                KindRules.LEFT -> ViewerRules.sidePlane(true, b, doubleArrayOf(minY, maxY), minX, doubleArrayOf(minZ, maxZ))
                KindRules.RIGHT -> ViewerRules.sidePlane(false, b, doubleArrayOf(minY, maxY), maxX, doubleArrayOf(minZ, maxZ))
                KindRules.TOP -> ViewerRules.topPlane(true, b, doubleArrayOf(minX, maxX), minY, doubleArrayOf(minZ, maxZ))
                KindRules.BOTTOM -> ViewerRules.topPlane(false, b, doubleArrayOf(minX, maxX), maxY, doubleArrayOf(minZ, maxZ))
                else -> null
            } ?: return@forEachIndexed
            planes.add(role to (i to plane))
        }
        val mark = KindRules.backMark(kind)
        val back = if (mark == null || planes.any { it.first == KindRules.BACK }) null else {
            val size = KindRules.backSize((maxX - minX).toInt(), (maxY - minY).toInt())
            GeneratedBack(mark, size[0], size[1],
                ViewerRules.backPlane(intArrayOf(0, 0, size[0], size[1]), doubleArrayOf(minX, minY, maxX, maxY), maxZ))
        }
        return SolidPlan(mesh, s, unit, planes, back)
    }
}
