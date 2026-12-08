package app.suuvi.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.toArgb
import app.suuvi.design.SuuviColor
import app.suuvi.domain.FaceMask
import app.suuvi.domain.KindRules
import app.suuvi.domain.PrismMesh
import app.suuvi.domain.SolidPlanner

/** Le as imagens guardadas da peca e monta a malha 3D com SolidPlanner (tipo de objeto + faces). */
object ShapeLoader {
    private const val MAX_SIDE = 512

    /**
     * Malha + a propria imagem (textura da face frontal) e o mapeamento imagem -> malha (ShapeRules.Shape).
     * unit: unidades da malha por celula (ShapeRules.unit): 16 suave, 1 low-poly.
     * skins: fotos das outras faces por papel (back, left, right, top, bottom) com o plano na malha (SolidPlanner).
     */
    class Textured(
        val mesh: PrismMesh, val image: Bitmap, val step: Int, val ox: Int, val oy: Int, val unit: Int,
        val skins: Map<String, Skin> = emptyMap(),
    )

    /** Imagem + plano [origem xyz, u xyz, v xyz] da malha onde ela e aplicada. */
    class Skin(val image: Bitmap, val plane: DoubleArray)

    fun mesh(ctx: Context, relative: String?, kind: String? = null): PrismMesh? = solid(ctx, relative, kind = kind)?.mesh

    /**
     * faces: todas as faces da peca, na ordem de KindRules.roles(kind). kind null = peca antiga (frente, lados, verso).
     * null = a frente nao vira solido (sem recorte num tipo que nao aceita a foto inteira, ou arquivo ausente).
     */
    fun solid(ctx: Context, relative: String?, faces: List<String> = emptyList(), smooth: Boolean = true, kind: String? = null): Textured? {
        val list = if (faces.isEmpty()) listOfNotNull(relative) else faces
        val frontPath = relative ?: list.firstOrNull() ?: return null
        val (bmp, alpha) = pixels(ctx, frontPath) ?: return null
        val images = ArrayList<Bitmap?>(); val masks = ArrayList<FaceMask?>()
        images.add(bmp); masks.add(FaceMask(alpha, bmp.width, bmp.height))
        for (path in list.drop(1)) {
            val p = pixels(ctx, path)
            images.add(p?.first); masks.add(p?.let { FaceMask(it.second, it.first.width, it.first.height) })
        }
        val plan = SolidPlanner.plan(kind, masks, smooth) ?: return null
        val skins = HashMap<String, Skin>()
        for ((role, fp) in plan.planes) {
            val img = images.getOrNull(fp.first) ?: continue
            skins[role] = Skin(img, fp.second)
        }
        plan.back?.let { skins[KindRules.BACK] = Skin(backImage(it.mark, it.width, it.height), it.plane) }
        return Textured(plan.mesh, bmp, plan.shape.step, plan.shape.ox, plan.shape.oy, plan.unit, skins)
    }

    /** Verso gerado: fundo escuro com o icone do tipo (KindRules.markShapes). */
    fun backImage(mark: String, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val dark = SuuviColor.text.toArgb(); val light = SuuviColor.canvas.toArgb()
        c.drawColor(dark)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (f in KindRules.markShapes(mark, w, h)) {
            paint.color = if (f[6] == 1) light else dark
            if (f[0] == 0) {
                c.drawRoundRect(RectF(f[1].toFloat(), f[2].toFloat(), (f[1] + f[3]).toFloat(), (f[2] + f[4]).toFloat()), f[5].toFloat(), f[5].toFloat(), paint)
            } else {
                c.drawCircle(f[1].toFloat(), f[2].toFloat(), f[5].toFloat(), paint)
            }
        }
        return bmp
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
