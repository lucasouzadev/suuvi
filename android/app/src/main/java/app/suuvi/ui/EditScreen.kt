package app.suuvi.ui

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.EditRules
import app.suuvi.domain.PieceRules
import app.suuvi.domain.FaceRules
import app.suuvi.ui.components.FacesStrip
import kotlinx.coroutines.launch
import app.suuvi.domain.SampleData
import app.suuvi.domain.collectionDetail
import app.suuvi.ui.components.HeroStack
import app.suuvi.ui.components.CascadeStack
import kotlinx.coroutines.flow.first
import app.suuvi.ui.components.IconAction
import app.suuvi.ui.components.PillField

/** Edicao de peca: cascata a esquerda, tres campos em pilula a direita, botao que muda de rotulo ao salvar. */
@Composable
fun EditScreen(folderId: String, preset: Boolean = false, autoCreate: Boolean = false, image: String? = null, pieceId: String? = null, format: String? = null, kind: String? = null, onBack: () -> Unit) {
    val haptics = app.suuvi.design.rememberHaptics()
    var title by rememberSaveable { mutableStateOf(if (preset) "Moeda de Lisboa" else "") }
    var place by rememberSaveable { mutableStateOf(if (preset) "lisboa" else "") }
    var tag by rememberSaveable { mutableStateOf(if (preset) "viagem" else "") }
    var note by rememberSaveable { mutableStateOf("") }
    // Coordenadas do botao "usar localizacao atual"; null = lugar digitado a mao.
    var lat by rememberSaveable { mutableStateOf<Double?>(null) }
    var lon by rememberSaveable { mutableStateOf<Double?>(null) }
    var locating by rememberSaveable { mutableStateOf(false) }
    var locationFailed by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(preset) }
    // Tipo de objeto escolhido na Captura (KindRules); na edicao vem da peca salva. Limita quantas faces cabem.
    var pieceKind by rememberSaveable { mutableStateOf(kind) }
    // Nome da colecao como o usuario deixou (SavedFolder); sem registro, o nome de exemplo.
    var folderName by rememberSaveable { mutableStateOf<String?>(null) }
    // Imagem guardada da peca (topo da cascata); com "@sample" (so CI) so existe depois de salvar.
    // Faces da peca como texto "a|b|c" (FaceRules); a primeira e a capa.
    var facesText by rememberSaveable { mutableStateOf<String?>(if (image == "@sample") null else image) }
    val faces = FaceRules.decode(facesText)
    val shownImage = FaceRules.cover(faces)
    var replacing by rememberSaveable { mutableStateOf(-1) }   // -2 = nenhum, -1 = adicionar, >=0 = trocar a face
    var originalFaces by rememberSaveable { mutableStateOf<String?>(null) }
    val detail = SampleData.collectionDetail(folderId)
    val cascade = ((detail?.pieces?.map { it.emoji } ?: emptyList()) + (detail?.folder?.emoji ?: "🏺")).take(3)
    val valid = EditRules.isValid(title, place)
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val dao = androidx.compose.runtime.remember { app.suuvi.data.SuuviDb.get(context).dao() }
    // Edicao de peca ja salva (id; "first" = primeira da colecao, so CI): preenche os campos uma vez.
    var editing by androidx.compose.runtime.remember { mutableStateOf<app.suuvi.data.SavedPiece?>(null) }
    androidx.compose.runtime.LaunchedEffect(pieceId) {
        if (pieceId == null) return@LaunchedEffect
        val found = if (pieceId == "first") firstSaved(dao, folderId) else dao.savedPiece(pieceId)
        found?.let { title = it.title; place = it.place; lat = it.lat; lon = it.lon; tag = it.tag ?: ""; note = it.note ?: ""; val f = it.faces ?: it.imagePath; facesText = f; originalFaces = f; pieceKind = it.kind; editing = it }
    }
    androidx.compose.runtime.LaunchedEffect(folderId) {
        folderName = dao.savedFolder(folderId)?.name
    }

    // Nova face: foto da galeria -> recorte no aparelho -> entra em faces.
    val facePicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
        val target = replacing
        replacing = -2
        if (uri != null && target > -2) scope.launch {
            val rel = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
                val f = app.suuvi.services.ImageStore.savePhoto(context, bytes)
                val out = app.suuvi.services.ImageStore.cutoutFile(context, f)
                if (runCatching { app.suuvi.services.ObjectLifter.lift(context, f, out) }.isSuccess) "cutouts/" + out.name else "photos/" + f.name
            } ?: return@launch
            val cur = FaceRules.decode(facesText)
            facesText = FaceRules.encode(if (target >= 0) FaceRules.replace(cur, target, rel) else FaceRules.add(cur, rel, app.suuvi.domain.KindRules.maxFaces(pieceKind)))
        }
    }
    fun pickFace(index: Int) {
        replacing = index
        facePicker.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // Usar localizacao atual: pede a permissao aproximada, le uma vez e preenche o lugar (editavel) e as coordenadas.
    fun locate() {
        locating = true; locationFailed = false
        scope.launch {
            val r = app.suuvi.services.LocationService.current(context)
            if (r != null) { place = r.name; lat = r.lat; lon = r.lon } else locationFailed = true
            locating = false
        }
    }
    val locationPermission = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) locate() else locationFailed = true
    }
    fun useLocation() {
        haptics.play(app.suuvi.design.Haptic.Tap)
        val ok = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (ok) locate() else locationPermission.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    /** Valida, normaliza, emite o #n e grava. Nada acontece se a peca for invalida. */
    fun save() {
        scope.launch {
            if (pieceId != null) {
                val cur = editing ?: return@launch
                val e = PieceRules.update(title, place, tag, note) ?: return@launch
                dao.updateSavedPiece(cur.id, e.title, e.place, e.tag, e.note)
                dao.updateSavedPieceLocation(cur.id, lat, lon)
                dao.updateFaces(cur.id, facesText, shownImage)
                // Arquivos das faces que sairam (removidas ou trocadas) nao ficam orfaos.
                FaceRules.decode(originalFaces).filter { it !in faces }.forEach { app.suuvi.services.ImageStore.deleteFiles(context, it) }
                onBack()
                return@launch
            }
            val existing = dao.savedNumbers(folderId)
            val p = PieceRules.create(title, place, tag, existing, PieceRules.issued(existing, app.suuvi.services.PieceStore.stored(context, folderId)), note) ?: return@launch
            val sample = if (image == "@sample") app.suuvi.services.ImageStore.saveSample(context) else null   // "@sample": so o CI
            val list = if (sample != null) listOf(sample) else faces
            val img = FaceRules.cover(list)
            dao.insertSavedPiece(
                app.suuvi.data.SavedPiece(
                    java.util.UUID.randomUUID().toString(), folderId, p.number, p.title, p.place, p.tag, "🪙", img,
                    System.currentTimeMillis(), p.note,
                    FaceRules.encode(list), lat, lon, format, pieceKind,
                ),
            )
            facesText = FaceRules.encode(list)
            app.suuvi.services.PieceStore.setIssued(context, folderId, p.number)
            title = p.title
            place = p.place
            tag = p.tag ?: ""
            note = p.note ?: ""
            saved = true
        }
    }
    // So para o CI: cria uma peca sozinha, para provar que salvar grava no banco.
    androidx.compose.runtime.LaunchedEffect(autoCreate) {
        if (autoCreate && !saved) { title = if (image == "@sample") "Cha" else "Bonde 29"; place = "lisboa"; tag = "viagem"; note = if (image == "@sample") "Chá numa tarde de chuva." else "Bonde amarelo da linha 28."; save() }
    }
    val enabled = saved || valid

    Column(
        Modifier.fillMaxSize().background(SuuviColor.bg)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = SuuviSpace.s5),
        verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(if (saved) R.string.edit_saved_title else if (pieceId == null) R.string.edit_title else R.string.edit_title_edit), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconAction(R.drawable.ic_chevron_left, stringResource(R.string.a11y_back), onBack)
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                if (saved) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ic_check), stringResource(R.string.a11y_saved), tint = SuuviColor.accentInk)
                    }
                }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = if (shownImage == null) SuuviSpace.s3 else SuuviSpace.s7),
            verticalArrangement = Arrangement.spacedBy(SuuviSpace.s7),
        ) {
            val fields: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s3)) {
                    PillField(1, stringResource(R.string.edit_field_title), title, { title = it }, saved)
                    PillField(2, stringResource(R.string.edit_field_place), place, { place = it; lat = null; lon = null }, saved)
                    if (!saved) {
                        androidx.compose.material3.TextButton(onClick = { useLocation() }, enabled = !locating) {
                            Text(stringResource(if (locating) R.string.edit_locating else R.string.edit_use_location), color = SuuviColor.accentInk)
                        }
                        if (locationFailed) Text(stringResource(R.string.edit_location_failed), fontSize = 13.sp, color = SuuviColor.textMuted)
                    }
                    PillField(3, stringResource(R.string.edit_field_tag), tag, { tag = it }, saved)
                    PillField(4, stringResource(R.string.edit_field_note), note, { note = it.take(EditRules.MAX_NOTE) }, saved)
                }
            }
            val img = shownImage
            if (img != null) {
                // Com foto: ela vem inteira na frente, campos embaixo ocupando a tela.
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s7)) {
                    HeroStack(img, cascade.take(2))
                    FacesStrip(faces, editable = !saved, roles = app.suuvi.domain.KindRules.roles(pieceKind), onMove = { a, b -> facesText = FaceRules.encode(FaceRules.move(faces, a, b)) },
                        onReplace = { pickFace(it) }, onRemove = { facesText = FaceRules.encode(FaceRules.remove(faces, it)) }, onAdd = { pickFace(-1) })
                    fields(Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s4)) {
                    CascadeStack(cascade)
                    fields(Modifier.weight(1f))
                }
            }
            if (saved) {
                Column(
                    Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2),
                ) {
                    Text(stringResource(R.string.edit_saved_title), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.edit_saved_body, folderName ?: detail?.folder?.name ?: ""), fontSize = 17.sp, color = SuuviColor.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.edit_saved_hint), fontSize = 15.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
            OutlinedButton(
                onClick = {
                    if (saved) { haptics.play(app.suuvi.design.Haptic.Tap); onBack() } else { haptics.play(app.suuvi.design.Haptic.Confirm); save() }
                },
                enabled = enabled,
                shape = RoundedCornerShape(SuuviRadius.pill),
                border = BorderStroke(1.dp, SuuviColor.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SuuviColor.text, disabledContentColor = SuuviColor.textMuted,
                    containerColor = SuuviColor.bg, disabledContainerColor = SuuviColor.canvas,
                ),
            ) {
                Text(
                    stringResource(if (saved) R.string.edit_done else R.string.edit_save),
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** So para o CI e para "first": a peca salva de menor numero da colecao. */
private suspend fun firstSaved(dao: app.suuvi.data.SuuviDao, folderId: String): app.suuvi.data.SavedPiece? =
    dao.savedPieces(folderId).first().firstOrNull()
