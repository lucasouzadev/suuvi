package app.suuvi.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import app.suuvi.domain.CaptureRules
import app.suuvi.domain.PrismMesh
import app.suuvi.domain.ShapeRules
import app.suuvi.domain.SolidRules

/** Le a imagem guardada da peca e monta a malha 3D com ShapeRules. null = sem recorte (foto opaca, arquivo ausente). */
object ShapeLoader {
    private const val MAX_SIDE = 512

    /** Malha + a propria imagem (textura da face frontal) e o mapeamento imagem -> malha (ShapeRules.Shape). */
    /** unit: unidades da malha por celula (ShapeRules.unit): 16 suave, 1 low-poly. */
    class Textured(val mesh: PrismMesh, val image: Bitmap, val step: Int, val ox: Int, val oy: Int, val unit: Int)

    fun mesh(ctx: Context, relative: String?): PrismMesh? = solid(ctx, relative)?.mesh

    /** sides: faces laterais (SolidRules.sideFaces); a silhueta delas da a profundidade (SolidRules.depth). */
    fun solid(ctx: Context, relative: String?, sides: List<String> = emptyList(), smooth: Boolean = true): Textured? {
        val (bmp, alpha) = pixels(ctx, relative) ?: return null
        val s = ShapeRules.shape(alpha, bmp.width, bmp.height) ?: return null
        val ys = s.points.map { it.y }
        val frontHeight = (ys.maxOrNull() ?: 0) - (ys.minOrNull() ?: 0)
        val depth = SolidRules.depth(frontHeight, sides.mapNotNull { sideBox(ctx, it) }) ?: s.depth
        val mesh = (if (smooth) ShapeRules.solid(s.points, depth) else ShapeRules.lowPoly(s.points, depth)) ?: return null
        return Textured(mesh, bmp, s.step, s.ox, s.oy, ShapeRules.unit(smooth))
    }

    /** Caixa [w,h] da silhueta de uma face lateral; null = arquivo ausente ou foto sem recorte (toda opaca). */
    private fun sideBox(ctx: Context, relative: String): List<Int>? {
        val (bmp, alpha) = pixels(ctx, relative) ?: return null
        val b = CaptureRules.alphaBounds(alpha, bmp.width, bmp.height) ?: return null
        if (b.w >= bmp.width && b.h >= bmp.height) return null
        return listOf(b.w, b.h)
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
