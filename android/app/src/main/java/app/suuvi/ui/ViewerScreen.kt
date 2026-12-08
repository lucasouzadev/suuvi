package app.suuvi.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.MeshRules
import app.suuvi.domain.PrismMesh
import app.suuvi.domain.SampleShape
import app.suuvi.domain.ViewerRules
import app.suuvi.services.ShapeLoader
import app.suuvi.ui.components.IconAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** failed: a peca tem foto, mas ela nao virou solido; mostra o aviso em vez de uma moeda que nao e a peca. */
private class ViewerModel(val mesh: PrismMesh, val texture: ShapeLoader.Textured?, val frame: DoubleArray, val rings: Int, val failed: Boolean = false)

/** Visualizador 3D da peca: a malha e projetada e sombreada em Canvas; arrastar gira, pinca da zoom. */
@Composable
fun ViewerScreen(title: String, image: String?, onBack: () -> Unit, startLow: Boolean = false, embedded: Boolean = false, faces: List<String> = emptyList(), kind: String? = null) {
    var yaw by remember { mutableDoubleStateOf(-30.0) }
    var pitch by remember { mutableDoubleStateOf(20.0) }
    var scale by remember { mutableDoubleStateOf(1.0) }
    val context = androidx.compose.ui.platform.LocalContext.current
    // Suave (Chaikin + bevel) ou low-poly (facetado); a escolha fica guardada. startLow: so o CI.
    var smooth by remember { androidx.compose.runtime.mutableStateOf(if (startLow) false else Prefs.viewerSmooth(context)) }
    // Solido da peca pelo tipo (KindRules). So emoji (sem foto): moeda de exemplo. Com foto que nao virou solido: aviso.
    // Montado fora da thread da interface; recarrega quando a imagem, as faces, o tipo ou o modo mudam (R2.1).
    val model by produceState<ViewerModel?>(null, image, faces, kind, smooth) {
        value = withContext(Dispatchers.Default) {
            val rings = if (smooth) 4 else 2
            val solid = ShapeLoader.solid(context, image, faces, smooth, kind)
            if (solid == null && (image != null || faces.isNotEmpty())) {
                return@withContext ViewerModel(PrismMesh(emptyList(), emptyList()), null, doubleArrayOf(0.0, 0.0, 0.0, 1.0), rings, failed = true)
            }
            val mesh = solid?.mesh ?: SampleShape.coinMesh(smooth)
            // Foto do recorte aplicada na face frontal; sem tampa em z = 0 (ou sem recorte) fica cor lisa.
            val texture = solid?.takeIf { MeshRules.frontCap(it.mesh, rings).isNotEmpty() }
            ViewerModel(mesh, texture, ViewerRules.framing(mesh), rings)
        }
    }
    Column(
        if (embedded) Modifier.fillMaxSize()
        else Modifier.fillMaxSize().background(SuuviColor.bg)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = SuuviSpace.s5),
    ) {
        if (!embedded) Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text)
            Box(Modifier.align(Alignment.CenterStart)) {
                IconAction(R.drawable.ic_chevron_left, stringResource(R.string.a11y_back), onBack)
            }
            Box(Modifier.align(Alignment.CenterEnd)) {
                IconAction(
                    if (smooth) R.drawable.ic_box else R.drawable.ic_circle,
                    stringResource(if (smooth) R.string.viewer_lowpoly else R.string.viewer_smooth),
                ) { smooth = !smooth; Prefs.setViewerSmooth(context, smooth) }
            }
        }
        Canvas(
            Modifier.weight(1f).fillMaxWidth().padding(top = if (embedded) 0.dp else SuuviSpace.s4)
                .background(SuuviColor.canvas, RoundedCornerShape(SuuviRadius.md))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val r = ViewerRules.drag(yaw, pitch, pan.x.toDouble(), pan.y.toDouble())
                        yaw = r.first; pitch = r.second
                        scale = ViewerRules.zoom(scale, zoom.toDouble())
                    }
                },
        ) {
            val m0 = model ?: return@Canvas
            val mesh = m0.mesh; val texture = m0.texture; val frame = m0.frame; val rings = m0.rings
            val ry = Math.toRadians(yaw); val rp = Math.toRadians(pitch)
            val cy = cos(ry); val sy = sin(ry); val cp = cos(rp); val sp = sin(rp)
            val pts = mesh.vertices.map { v ->
                val x = v.x - frame[0]; val y = v.y - frame[1]; val z = v.z - frame[2]
                val x1 = x * cy + z * sy; val z1 = -x * sy + z * cy
                doubleArrayOf(x1, y * cp - z1 * sp, y * sp + z1 * cp)
            }
            val s = minOf(size.width, size.height) / (2 * frame[3]) * scale
            data class Face(val tri: List<Int>, val depth: Double, val light: Double, val region: String? = null)
            class Area(val path: Path = Path(), var count: Int = 0, var depth: Double = 0.0, var light: Double = 0.0)
            val faces = ArrayList<Face>()
            // Regioes com foto (frente, verso, lados): os triangulos de cada uma viram um unico desenho recortado.
            val ring = mesh.vertices.size / rings
            val areas = HashMap<String, Area>()
            val centerX = size.width / 2; val centerY = size.height / 2
            for (t in mesh.triangles) {
                val a = pts[t[0]]; val b = pts[t[1]]; val c = pts[t[2]]
                var nx = (b[1] - a[1]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[1] - a[1])
                var ny = (b[2] - a[2]) * (c[0] - a[0]) - (b[0] - a[0]) * (c[2] - a[2])
                var nz = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])
                val len = sqrt(nx * nx + ny * ny + nz * nz)
                if (len == 0.0) continue
                nx /= len; ny /= len; nz /= len
                val gx = (a[0] + b[0] + c[0]) / 3; val gy = (a[1] + b[1] + c[1]) / 3; val gz = (a[2] + b[2] + c[2]) / 3
                if (nx * gx + ny * gy + nz * gz < 0) { nx = -nx; ny = -ny; nz = -nz }   // normal para fora
                if (nz >= 0) continue                                                    // camera em -z
                val light = 0.55 + 0.45 * maxOf(0.0, -nz)
                val depth = (a[2] + b[2] + c[2]) / 3
                if (texture != null) {
                    val mx = nx * cy - (-ny * sp + nz * cp) * sy                         // normal x de volta ao espaco da malha
                    val my = ny * cp + nz * sp                                           // normal y de volta ao espaco da malha
                    val r = ViewerRules.region(t.toIntArray(), ring, rings, mx, my)
                    if (skinOf(r, texture) != null) {
                        val e = areas.getOrPut(r) { Area() }
                        t.forEachIndexed { i, idx ->
                            val x = (centerX + pts[idx][0] * s).toFloat(); val y = (centerY + pts[idx][1] * s).toFloat()
                            if (i == 0) e.path.moveTo(x, y) else e.path.lineTo(x, y)
                        }
                        e.path.close()
                        e.count++; e.depth += depth; e.light = light
                        continue
                    }
                }
                faces.add(Face(t, depth, light))
            }
            for ((r, e) in areas) faces.add(Face(emptyList(), e.depth / e.count, e.light, r))
            val cx = centerX; val cyy = centerY
            for (f in faces.sortedByDescending { it.depth }) {
                val area = f.region?.let { areas[it] }?.path
                val skin = if (f.region != null && texture != null) skinOf(f.region, texture) else null
                if (area != null && skin != null && texture != null) {
                    drawPath(area, androidx.compose.ui.graphics.lerp(SuuviColor.canvas, SuuviColor.accent, f.light.toFloat()))
                    val w = size.width.toDouble(); val h = size.height.toDouble()
                    val m = if (f.region == "front") ViewerRules.frontAffine(yaw, pitch, scale, w, h, frame, texture.step, texture.ox, texture.oy, texture.unit)
                    else ViewerRules.planeAffine(yaw, pitch, scale, w, h, frame, skin.plane)
                    val matrix = android.graphics.Matrix().apply {
                        // android.graphics.Matrix: [MSCALE_X, MSKEW_X, MTRANS_X, MSKEW_Y, MSCALE_Y, MTRANS_Y, 0, 0, 1]
                        setValues(floatArrayOf(m[0].toFloat(), m[2].toFloat(), m[4].toFloat(), m[1].toFloat(), m[3].toFloat(), m[5].toFloat(), 0f, 0f, 1f))
                    }
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        nc.save()
                        nc.clipPath(area.asAndroidPath())
                        nc.save(); nc.concat(matrix)
                        nc.drawBitmap(skin.image, 0f, 0f, android.graphics.Paint().apply { isFilterBitmap = true; isAntiAlias = true })
                        nc.restore()
                        nc.drawPath(area.asAndroidPath(), android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(((1 - f.light) * 0.6 * 255).toInt().coerceIn(0, 255), 0, 0, 0)
                        })
                        nc.restore()
                    }
                    continue
                }
                val path = Path()
                f.tri.forEachIndexed { i, idx ->
                    val p = Offset((cx + pts[idx][0] * s).toFloat(), (cyy + pts[idx][1] * s).toFloat())
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                path.close()
                val color = androidx.compose.ui.graphics.lerp(SuuviColor.canvas, SuuviColor.accent, f.light.toFloat())   // opaco: sem fios entre faces
                drawPath(path, color)
                drawPath(path, color, style = Stroke(width = 0.5f))
            }
        }
        if (model?.failed == true) Text(
            stringResource(R.string.viewer_failed),
            Modifier.fillMaxWidth().padding(vertical = SuuviSpace.s4),
            fontSize = 15.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center,
        )
        if (!embedded) Text(
            stringResource(R.string.viewer_hint),
            Modifier.fillMaxWidth().padding(vertical = SuuviSpace.s4),
            fontSize = 15.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center,
        )
    }
}

/** Foto de cada regiao (a frente usa o plano de frontAffine; o plano dela fica vazio). */
private fun skinOf(region: String, tex: ShapeLoader.Textured): ShapeLoader.Skin? = when (region) {
    "front" -> ShapeLoader.Skin(tex.image, DoubleArray(0))
    else -> tex.skins[region]
}
