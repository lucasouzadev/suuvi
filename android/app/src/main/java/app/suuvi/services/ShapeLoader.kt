package app.suuvi.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import app.suuvi.domain.CaptureRules
import app.suuvi.domain.PrismMesh
import app.suuvi.domain.ShapeRules
import app.suuvi.domain.SolidRules
import app.suuvi.domain.ViewerRules

/** Le a imagem guardada da peca e monta a malha 3D com ShapeRules. null = sem recorte (foto opaca, arquivo ausente). */
object ShapeLoader {
    private const val MAX_SIDE = 512

    /** Malha + a propria imagem (textura da face frontal) e o mapeamento imagem -> malha (ShapeRules.Shape). */
    /** unit: unidades da malha por celula (ShapeRules.unit): 16 suave, 1 low-poly. */
    /** back/left/right: fotos do verso (4a, espelhada) e dos lados (2a esquerda, 3a direita) (ViewerRules.backPlane/sidePlane). */
    class Textured(
        val mesh: PrismMesh, val image: Bitmap, val step: Int, val ox: Int, val oy: Int, val unit: Int,
        val back: Skin? = null, val left: Skin? = null, val right: Skin? = null,
    )

    /** Imagem + plano [origem xyz, u xyz, v xyz] da malha onde ela e aplicada. */
    class Skin(val image: Bitmap, val plane: DoubleArray)

    fun mesh(ctx: Context, relative: String?): PrismMesh? = solid(ctx, relative)?.mesh

    /**
     * faces: todas as faces da peca (0 frente, 1 e 2 lados, 3 verso). Lados dao a profundidade (SolidRules.depth) e,
     * com o verso, as texturas das outras paredes.
     */
    fun solid(ctx: Context, relative: String?, faces: List<String> = emptyList(), smooth: Boolean = true): Textured? {
        val sides = SolidRules.sideFaces(faces)
        val (bmp, alpha) = pixels(ctx, relative) ?: return null
        val s = ShapeRules.shape(alpha, bmp.width, bmp.height) ?: return null
        val ys = s.points.map { it.y }
        val frontHeight = (ys.maxOrNull() ?: 0) - (ys.minOrNull() ?: 0)
        val depth = SolidRules.depth(frontHeight, sides.mapNotNull { sideBox(ctx, it) }) ?: s.depth
        val mesh = (if (smooth) ShapeRules.solid(s.points, depth) else ShapeRules.lowPoly(s.points, depth)) ?: return null
        val v = mesh.vertices
        if (v.isEmpty()) return Textured(mesh, bmp, s.step, s.ox, s.oy, ShapeRules.unit(smooth))
        val minX = v.minOf { it.x }.toDouble(); val maxX = v.maxOf { it.x }.toDouble()
        val minY = v.minOf { it.y }.toDouble(); val maxY = v.maxOf { it.y }.toDouble()
        val minZ = v.minOf { it.z }.toDouble(); val maxZ = v.maxOf { it.z }.toDouble()
        val back = SolidRules.backIndex(faces.size)?.let { i ->
            cutout(ctx, faces[i])?.let { (img, b) ->
                Skin(img, ViewerRules.backPlane(b, doubleArrayOf(minX, minY, maxX, maxY), maxZ))
            }
        }
        val walls = SolidRules.sideIndices(faces.size).mapIndexed { n, i ->
            cutout(ctx, faces[i])?.let { (img, b) ->
                Skin(img, ViewerRules.sidePlane(n == 0, b, doubleArrayOf(minY, maxY), if (n == 0) minX else maxX, doubleArrayOf(minZ, maxZ)))
            }
        }
        return Textured(mesh, bmp, s.step, s.ox, s.oy, ShapeRules.unit(smooth), back, walls.getOrNull(0), walls.getOrNull(1))
    }

    /** Caixa [w,h] da silhueta de uma face lateral; null = arquivo ausente ou foto sem recorte (toda opaca). */
    private fun sideBox(ctx: Context, relative: String): List<Int>? =
        cutout(ctx, relative)?.let { listOf(it.second[2], it.second[3]) }

    /** Imagem e caixa alfa [x,y,w,h] de uma face; null = arquivo ausente ou foto sem recorte (toda opaca). */
    private fun cutout(ctx: Context, relative: String): Pair<Bitmap, IntArray>? {
        val (bmp, alpha) = pixels(ctx, relative) ?: return null
        val b = CaptureRules.alphaBounds(alpha, bmp.width, bmp.height) ?: return null
        if (b.w >= bmp.width && b.h >= bmp.height) return null
        return bmp to intArrayOf(b.x, b.y, b.w, b.h)
    }

    /** Imagem reduzida (lado maximo MAX_SIDE) e o alfa de cada pixel. */
    private fun pixels(ctx: Context, relative: String?): Pair<Bitmap, IntArray>? {
        if (relative == null) return null
        val file = ImageStore.file(ctx, relative)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val bmp = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }) ?: return null
        val w = bmp.width; val h = bmp.height
        val px = IntArray(w * h)
        bmp.getPixels(px, 0, w, 0, 0, w, h)
        return bmp to IntArray(w * h) { px[it] ushr 24 }
    }
}
