package app.suuvi.ui

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.CaptureRules
import app.suuvi.domain.CollectionRules
import app.suuvi.domain.KindRules
import app.suuvi.services.ImageStore
import app.suuvi.services.ObjectLifter
import app.suuvi.services.ShapeLoader
import app.suuvi.domain.CaptureStage
import app.suuvi.ui.components.BackBar
import app.suuvi.ui.components.CapturedPhoto
import app.suuvi.ui.components.EmptySlot
import app.suuvi.ui.components.PhotoCard
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import kotlin.math.roundToInt

/**
 * Captura: escolhe o tipo de objeto (KindRules), tira uma foto por face do tipo (camera ou galeria) em grade inclinada;
 * Lift recorta o objeto; "Construir" monta o solido com todas as faces; depois "Continuar". onCreate(faces, formato, tipo).
 */
@Composable
fun CaptureScreen(onBack: () -> Unit, onCreate: (String?, String, String) -> Unit, autoSample: Boolean = false, autoBuild: Boolean = false) {
    val haptics = app.suuvi.design.rememberHaptics()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val photos = remember { mutableStateListOf<CapturedPhoto>() }
    var lifting by remember { mutableStateOf(false) }
    var building by remember { mutableStateOf(false) }
    var built by remember { mutableStateOf(false) }
    var model by remember { mutableStateOf<String?>(null) }   // imagem usada pelo preview 3D
    var showSource by remember { mutableStateOf(false) }
    var cameraFile by remember { mutableStateOf<File?>(null) }
    // Opcao do seletor (KindRules.options); comeca no padrao das Configuracoes. Trocar refaz os recortes.
    var option by remember { mutableStateOf(Prefs.defaultKind(ctx)) }
    // O solido nao saiu das fotos (frente sem recorte num tipo que exige recorte): avisa em vez de seguir.
    var buildFailed by remember { mutableStateOf(false) }
    val kind = KindRules.kindOf(option)
    val format = KindRules.formatOf(option)
    val roles = KindRules.roles(kind)
    val isPolaroid = format == app.suuvi.domain.FormatRules.POLAROID

    suspend fun add(bytes: ByteArray) {
        if (!CaptureRules.canAdd(photos.size, roles.size)) return
        val item = withContext(Dispatchers.IO) {
            runCatching {
                val f = ImageStore.savePhoto(ctx, bytes)
                CapturedPhoto(f, android.graphics.BitmapFactory.decodeFile(f.path).asImageBitmap())
            }.getOrNull()
        }
        if (item != null) { photos.add(item); built = false; buildFailed = false }
    }

    suspend fun liftAll() {
        lifting = true; built = false
        for (i in photos.indices) {
            val p = photos.getOrNull(i) ?: continue
            if (p.cutout != null) continue
            val out = ImageStore.cutoutFile(ctx, p.file)
            val polaroid = isPolaroid && i == 0   // moldura so na frente; o verso e recortado
            val res = runCatching { if (polaroid) app.suuvi.services.PolaroidComposer.compose(p.file, out) else ObjectLifter.lift(ctx, p.file, out) }
            res.exceptionOrNull()?.let { android.util.Log.w("suuvi", "lift failed: $it", it) }
            val ok = res.isSuccess
            val bmp = if (ok) withContext(Dispatchers.IO) { android.graphics.BitmapFactory.decodeFile(out.path)?.asImageBitmap() } else null
            val idx = photos.indexOfFirst { it.file == p.file }
            if (idx >= 0) photos[idx] = photos[idx].copy(cutout = bmp, failed = bmp == null)
        }
        lifting = false
    }

    fun faces(): List<String?> = photos.map { if (it.cutout == null) null else "cutouts/" + it.file.nameWithoutExtension + ".png" }
    fun faceList() = app.suuvi.domain.FaceRules.fromCapture(faces(), photos.map { "photos/" + it.file.name }, roles.size)

    /**
     * Etapa "Construindo modelo": monta a malha 3D no aparelho com todas as faces e o tipo. Se nao sai solido,
     * avisa e fica na grade (antes seguia com uma moeda de reserva que nao era a peca).
     */
    suspend fun build() {
        val list = faceList()
        val cover = list.firstOrNull() ?: return
        building = true
        val ok = withContext(Dispatchers.Default) { runCatching { ShapeLoader.solid(ctx, cover, list, true, kind) }.getOrNull() != null }
        model = cover
        buildFailed = !ok
        built = ok
        building = false
    }

    fun resetCutouts() { photos.indices.forEach { photos[it] = photos[it].copy(cutout = null, failed = false) } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val bytes = withContext(Dispatchers.IO) { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } }
            if (bytes != null) add(bytes)
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = cameraFile
        if (ok && f != null) scope.launch { add(withContext(Dispatchers.IO) { f.readBytes() }) }
    }
    val hasCamera = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    fun launchPicker() = picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    fun launchCamera() {
        val f = File(ctx.cacheDir, "camera/${UUID.randomUUID()}.jpg").apply { parentFile?.mkdirs() }
        cameraFile = f
        camera.launch(FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f))
    }

    LaunchedEffect(autoSample) {
        if (autoSample && photos.isEmpty()) {
            add(withContext(Dispatchers.IO) { ctx.assets.open("sample-object.jpg").use { it.readBytes() } })
            liftAll()
            if (autoBuild) build()
        }
    }

    val stage = CaptureRules.stage(photos.size, photos.count { it.cutout != null }, lifting, built, building)

    if (showSource) {
        AlertDialog(
            onDismissRequest = { showSource = false },
            containerColor = SuuviColor.bg,
            title = { Text(stringResource(R.string.capture_add), color = SuuviColor.text) },
            text = {
                Column {
                    if (hasCamera) TextButton({ haptics.play(app.suuvi.design.Haptic.Tap); showSource = false; launchCamera() }) {
                        Text(stringResource(R.string.capture_take), color = SuuviColor.text)
                    }
                    TextButton({ haptics.play(app.suuvi.design.Haptic.Tap); showSource = false; launchPicker() }) {
                        Text(stringResource(R.string.capture_library), color = SuuviColor.text)
                    }
                }
            },
            confirmButton = {},
        )
    }

    Column(
        Modifier.fillMaxSize().background(SuuviColor.bg).windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = SuuviSpace.s5),
        verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
    ) {
        BackBar(stringResource(R.string.capture_title), onBack)
        if (stage != CaptureStage.READY) {
            app.suuvi.ui.components.KindPicker(option, onSelect = { o ->
                if (o != option) {
                    option = o
                    // Tipo com menos faces descarta as fotos que sobram (a ultima foto fica fora do molde).
                    val max = KindRules.roles(KindRules.kindOf(o)).size
                    while (photos.size > max) photos.removeAt(photos.lastIndex)
                    resetCutouts()
                    built = false; buildFailed = false
                }
            })
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SuuviSpace.s5),
        ) {
            if (stage == CaptureStage.READY) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2)) {
                    Box(Modifier.fillMaxWidth().height(240.dp)) { ViewerScreen("", model, {}, embedded = true, faces = faceList(), kind = kind) }
                    Text(stringResource(R.string.capture_ready_title), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.capture_ready_body, photos.size), fontSize = 15.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center)
                }
            }
            Column(
                Modifier.padding(top = SuuviSpace.s2, start = SuuviSpace.s2, end = SuuviSpace.s2),
                verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
            ) {
                // Uma vaga por face do tipo, duas por linha (cubo: 3 linhas; moeda/carta: 1).
                val rows = (roles.size + 1) / 2
                for (row in 0 until rows) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s4)) {
                        for (col in 0..1) {
                            val i = row * 2 + col
                            if (i >= roles.size) Box(Modifier.weight(1f)) else {
                                var cell by remember { mutableStateOf(IntSize.Zero) }
                                var drag by remember(photos.size, i) { mutableStateOf(Offset.Zero) }
                                Box(
                                    Modifier.weight(1f).onSizeChanged { cell = it }
                                        // Arrastar e soltar (segurar): reordena as fotos com FaceRules.move; a primeira e a capa.
                                        .then(if (photos.getOrNull(i) == null) Modifier else Modifier
                                            .zIndex(if (drag != Offset.Zero) 1f else 0f)
                                            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
                                            .pointerInput(i, photos.size, rows) {
                                                detectDragGesturesAfterLongPress(
                                                    onDrag = { change, amount -> change.consume(); drag += amount },
                                                    onDragEnd = {
                                                        val w = cell.width + SuuviSpace.s4.toPx()
                                                        val h = cell.height + SuuviSpace.s4.toPx()
                                                        val col = (i % 2 + (drag.x / w).roundToInt()).coerceIn(0, 1)
                                                        val row = (i / 2 + (drag.y / h).roundToInt()).coerceIn(0, rows - 1)
                                                        val to = (row * 2 + col).coerceIn(0, photos.lastIndex)
                                                        drag = Offset.Zero
                                                        if (to != i) {
                                                            val order = app.suuvi.domain.FaceRules.move(photos.indices.map { it.toString() }, i, to).map { it.toInt() }
                                                            val moved = order.map { photos[it] }
                                                            photos.clear(); photos.addAll(moved); built = false; buildFailed = false
                                                            // A moldura Polaroid so vale na frente: ao mover, refaz os recortes.
                                                            if (isPolaroid) resetCutouts()
                                                        }
                                                    },
                                                    onDragCancel = { drag = Offset.Zero },
                                                )
                                            }),
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s1)) {
                                        val p = photos.getOrNull(i)
                                        if (p != null) PhotoCard(p, lifting, CollectionRules.tilt(i), onRemove = { photos.removeAt(i); built = false; buildFailed = false })
                                        else EmptySlot(CollectionRules.tilt(i), onClick = { if (hasCamera) showSource = true else launchPicker() })
                                        Text(app.suuvi.ui.components.roleLabel(roles[i]), fontSize = 13.sp, color = SuuviColor.textMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Legenda: erro do solido, erro do recorte, ou quais fotos o tipo pede.
            val anyFailed = photos.any { it.failed } || buildFailed
            val labels = roles.map { app.suuvi.ui.components.roleLabel(it) }.joinToString(", ")
            Text(
                when {
                    buildFailed -> stringResource(R.string.capture_build_failed)
                    anyFailed -> stringResource(R.string.capture_failed)
                    roles.size == 1 -> stringResource(R.string.capture_caption_single)
                    else -> stringResource(R.string.capture_caption_kind, roles.size, labels)
                },
                Modifier.fillMaxWidth(),
                fontSize = 15.sp, color = if (anyFailed) SuuviColor.danger else SuuviColor.textMuted, textAlign = TextAlign.Center,
            )
        }
        // Contador em cima, CTA centrado embaixo: nada divide a linha com o botao (R2.5).
        Column(Modifier.fillMaxWidth().padding(bottom = SuuviSpace.s2), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_timer), null, Modifier.size(16.dp), tint = SuuviColor.textMuted)
                Text(
                    " " + stringResource(R.string.capture_count, photos.size, roles.size),
                    fontSize = 15.sp, color = SuuviColor.textMuted, maxLines = 1,
                )
            }
            val ready = stage == CaptureStage.READY
            OutlinedButton(
                onClick = {
                    haptics.play(app.suuvi.design.Haptic.Confirm)
                    when (stage) {
                        CaptureStage.READY -> onCreate(app.suuvi.domain.FaceRules.encode(faceList()), format, kind)
                        CaptureStage.BUILD -> scope.launch { build() }
                        else -> scope.launch { liftAll() }
                    }
                },
                enabled = stage != CaptureStage.EMPTY && stage != CaptureStage.LIFTING && stage != CaptureStage.BUILDING,
                modifier = Modifier.alpha(if (stage == CaptureStage.EMPTY) 0.4f else 1f),
                shape = RoundedCornerShape(SuuviRadius.pill),
                border = BorderStroke(1.dp, if (ready) SuuviColor.accent else SuuviColor.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (ready) SuuviColor.accent else SuuviColor.bg,
                    contentColor = SuuviColor.onAccent,
                    disabledContainerColor = SuuviColor.bg,
                    disabledContentColor = SuuviColor.onAccent,
                ),
            ) {
                Text(
                    stringResource(
                        when (stage) {
                            CaptureStage.READY -> R.string.capture_continue
                            CaptureStage.BUILD -> R.string.capture_build
                            CaptureStage.BUILDING -> R.string.capture_building
                            CaptureStage.LIFTING -> if (isPolaroid) R.string.capture_composing else R.string.capture_lifting
                            else -> if (isPolaroid) R.string.capture_polaroid else R.string.capture_lift
                        },
                    ),
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                )
            }
        }
    }
}
