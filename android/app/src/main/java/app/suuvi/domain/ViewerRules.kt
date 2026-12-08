package app.suuvi.domain

/** Gestos do visualizador 3D. Mesmas regras no iOS (ViewerRules.swift); fixtures/viewer.json valida as duas. */
object ViewerRules {
    const val MAX_PITCH = 85.0
    const val MIN_SCALE = 0.5
    const val MAX_SCALE = 4.0

    /** Arrastar: dx gira (yaw), dy inclina (pitch, limitado). Retorna (yaw, pitch). */
    fun drag(yaw: Double, pitch: Double, dx: Double, dy: Double): Pair<Double, Double> =
        Pair(yaw + dx * 0.5, minOf(MAX_PITCH, maxOf(-MAX_PITCH, pitch - dy * 0.5)))

    fun zoom(scale: Double, pinch: Double): Double = minOf(MAX_SCALE, maxOf(MIN_SCALE, scale * pinch))

    /** Matriz [a, b, c, d, tx, ty] que leva um pixel (u, v) da imagem a tela na face frontal (z = 0 da malha), com a mesma
     *  projecao do desenho: x' = a*u + c*v + tx; y' = b*u + d*v + ty. step/ox/oy: Shape; unit: ShapeRules.unit(smooth). */
    fun frontAffine(yaw: Double, pitch: Double, scale: Double, width: Double, height: Double, frame: DoubleArray, step: Int, ox: Int, oy: Int, unit: Int = ShapeRules.SCALE): DoubleArray {
        val k = unit.toDouble() / step
        return planeAffine(yaw, pitch, scale, width, height, frame,
            doubleArrayOf(-(unit * ox).toDouble(), -(unit * oy).toDouble(), 0.0, k, 0.0, 0.0, 0.0, k, 0.0))
    }

    /** Mesma matriz para um plano qualquer da malha: plane = [origem xyz, u xyz, v xyz]; pixel (px, py) = origem + u*px + v*py. */
    fun planeAffine(yaw: Double, pitch: Double, scale: Double, width: Double, height: Double, frame: DoubleArray, plane: DoubleArray): DoubleArray {
        val ry = Math.toRadians(yaw); val rp = Math.toRadians(pitch)
        val cy = Math.cos(ry); val sy = Math.sin(ry); val cp = Math.cos(rp); val sp = Math.sin(rp)
        val s = minOf(width, height) / (2 * frame[3]) * scale
        fun lx(x: Double, y: Double, z: Double) = s * (x * cy + z * sy)
        fun ly(x: Double, y: Double, z: Double) = s * (y * cp + x * sy * sp - z * cy * sp)
        val p = plane
        val ox = p[0] - frame[0]; val oy = p[1] - frame[1]; val oz = p[2] - frame[2]
        return doubleArrayOf(
            lx(p[3], p[4], p[5]), ly(p[3], p[4], p[5]), lx(p[6], p[7], p[8]), ly(p[6], p[7], p[8]),
            width / 2 + lx(ox, oy, oz), height / 2 + ly(ox, oy, oz),
        )
    }

    /** Plano do verso (foto 4) espelhado em x. box = caixa alfa [x,y,w,h] da foto; bounds = [minX,minY,maxX,maxY] da malha. */
    fun backPlane(box: IntArray, bounds: DoubleArray, z: Double): DoubleArray {
        val sx = (bounds[2] - bounds[0]) / box[2]; val sy = (bounds[3] - bounds[1]) / box[3]
        return doubleArrayOf(bounds[2] + box[0] * sx, bounds[1] - box[1] * sy, z, -sx, 0.0, 0.0, 0.0, sy, 0.0)
    }

    /** Parede lateral (fotos 2 e 3) projetada ao longo de x; na esquerda a direita da foto e a frente, na direita o contrario. */
    fun sidePlane(left: Boolean, box: IntArray, yRange: DoubleArray, x: Double, zRange: DoubleArray): DoubleArray {
        val sz = (zRange[1] - zRange[0]) / box[2]; val sy = (yRange[1] - yRange[0]) / box[3]
        val oy = yRange[0] - box[1] * sy
        return if (left) doubleArrayOf(x, oy, zRange[1] + box[0] * sz, 0.0, 0.0, -sz, 0.0, sy, 0.0)
        else doubleArrayOf(x, oy, zRange[0] - box[0] * sz, 0.0, 0.0, sz, 0.0, sy, 0.0)
    }

    /** Tampa de cima (top) ou de baixo: x ao longo da foto, z do fundo (alto da foto) para a frente; embaixo o contrario. */
    fun topPlane(top: Boolean, box: IntArray, xRange: DoubleArray, y: Double, zRange: DoubleArray): DoubleArray {
        val sx = (xRange[1] - xRange[0]) / box[2]; val sz = (zRange[1] - zRange[0]) / box[3]
        val ox = xRange[0] - box[0] * sx
        return if (top) doubleArrayOf(ox, y, zRange[1] + box[1] * sz, sx, 0.0, 0.0, 0.0, 0.0, -sz)
        else doubleArrayOf(ox, y, zRange[0] - box[1] * sz, sx, 0.0, 0.0, 0.0, 0.0, sz)
    }

    /** Regiao do triangulo para textura: tampa da frente, tampa do verso, parede esquerda/direita (normal x da malha),
     *  cima/baixo (normal y da malha, y cresce para baixo) ou lisa. */
    fun region(tri: IntArray, ring: Int, rings: Int, nx: Double, ny: Double = 0.0): String = when {
        tri.all { it < ring } -> "front"
        tri.all { it >= (rings - 1) * ring } -> "back"
        nx <= -0.5 -> "left"
        nx >= 0.5 -> "right"
        ny <= -0.5 -> "top"
        ny >= 0.5 -> "bottom"
        else -> "plain"
    }

    /** Enquadramento: centro (meio da caixa) e raio (meia diagonal) dos vertices; serve para qualquer malha. Retorna (cx, cy, cz, r). */
    fun framing(m: PrismMesh): DoubleArray {
        if (m.vertices.isEmpty()) return doubleArrayOf(0.0, 0.0, 0.0, 1.0)
        val loX = m.vertices.minOf { it.x }; val hiX = m.vertices.maxOf { it.x }
        val loY = m.vertices.minOf { it.y }; val hiY = m.vertices.maxOf { it.y }
        val loZ = m.vertices.minOf { it.z }; val hiZ = m.vertices.maxOf { it.z }
        val dx = (hiX - loX).toDouble(); val dy = (hiY - loY).toDouble(); val dz = (hiZ - loZ).toDouble()
        return doubleArrayOf((loX + hiX) / 2.0, (loY + hiY) / 2.0, (loZ + hiZ) / 2.0, maxOf(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz) / 2))
    }
}

/** Forma de reserva (moeda) para pecas sem recorte: disco 64x64 -> contorno -> prisma. */
object SampleShape {
    fun coinMesh(smooth: Boolean = true): PrismMesh {
        val n = 64; val r = 26.0
        val contour = ContourRules.trace(n, n) { x, y ->
            val dx = x + 0.5 - 32; val dy = y + 0.5 - 32
            dx * dx + dy * dy <= r * r
        }
        val pts = ContourRules.simplify(contour, 1).map { IPoint(it.x - 32, it.y - 32) }
        return (if (smooth) ShapeRules.solid(pts, 8) else ShapeRules.lowPoly(pts, 8)) ?: PrismMesh(emptyList(), emptyList())
    }
}
