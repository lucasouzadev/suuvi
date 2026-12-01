package app.suuvi.services

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import app.suuvi.domain.FormatRules
import java.io.File

/**
 * Compoe a Polaroid: cartao de papel com cantos arredondados, foto quadrada centrada e margem inferior larga.
 * Devolve um PNG com fundo transparente, que o resto do app trata como qualquer recorte.
 * As medidas vem de FormatRules.polaroid (mesmas no iOS).
 */
object PolaroidComposer {
    fun compose(photo: File, out: File) {
        val src = BitmapFactory.decodeFile(photo.path) ?: error("decode failed")
        val l = FormatRules.polaroid(src.width, src.height) ?: error("empty image")
        val card = Bitmap.createBitmap(l.cardW, l.cardH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(card)
        val paper = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FormatRules.paperArgb }
        canvas.drawRoundRect(RectF(0f, 0f, l.cardW.toFloat(), l.cardH.toFloat()), l.radius.toFloat(), l.radius.toFloat(), paper)
        val from = Rect(l.cropX, l.cropY, l.cropX + l.side, l.cropY + l.side)
        val to = Rect(l.margin, l.margin, l.margin + l.side, l.margin + l.side)
        canvas.drawBitmap(src, from, to, Paint(Paint.FILTER_BITMAP_FLAG))
        out.outputStream().use { card.compress(Bitmap.CompressFormat.PNG, 100, it) }
        src.recycle()
        card.recycle()
    }
}
