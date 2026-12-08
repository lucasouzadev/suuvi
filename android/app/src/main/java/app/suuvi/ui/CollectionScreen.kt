package app.suuvi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.CollectionRules
import app.suuvi.domain.PieceItem
import app.suuvi.domain.SampleData
import app.suuvi.domain.ShelfRules
import app.suuvi.domain.collectionDetail
import app.suuvi.ui.components.EmptySlot
import app.suuvi.ui.components.IconAction
import app.suuvi.ui.components.PieceCard
import app.suuvi.ui.components.StatusMark

/** Colecao: voltar + chip, linha "de X" com @lugar/#n/status, grade 2x2 inclinada, legenda e rodape. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CollectionScreen(id: String, onBack: () -> Unit, onAdd: () -> Unit = {}, startProfile: Boolean = false, onPiece: (PieceItem) -> Unit = {}, onEdit: (PieceItem) -> Unit = {}, askDeleteFirst: Boolean = false) {
    val haptics = app.suuvi.design.rememberHaptics()
    val base = SampleData.collectionDetail(id) ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    val dao = remember { app.suuvi.data.SuuviDb.get(context).dao() }
    val saved by dao.savedPieces(id).collectAsState(initial = emptyList())
    val folders by dao.savedFolders().collectAsState(initial = emptyList())
    val stored = folders.firstOrNull { it.id == id }
    // Nome, lugar e dia base editados sobrepoem o exemplo; ultimo uso = maior entre o dia base e as pecas.
    val folder = base.folder.copy(
        name = stored?.name ?: base.folder.name,
        place = stored?.place ?: base.folder.place,
        lastUsedEpochDay = app.suuvi.domain.FolderRules.lastUsed(stored?.baseEpochDay ?: base.folder.lastUsedEpochDay, saved.map { ShelfRules.epochDay(it.createdAt) }),
    )
    val d = base.copy(folder = folder, pieces = base.pieces + saved.map { PieceItem(it.id, it.title, it.emoji, it.imagePath, saved = true, faces = app.suuvi.domain.FaceRules.decode(it.faces), kind = it.kind) })
    val filled = CollectionRules.slots(d.pieces.size)
    var showProfile by rememberSaveable { mutableStateOf(startProfile) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf(Prefs.collectionMode(context)) }
    var pendingDelete by remember { mutableStateOf<PieceItem?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // So para o CI (--es route deleteask): abre o dialogo de apagar na primeira peca salva.
    androidx.compose.runtime.LaunchedEffect(askDeleteFirst, saved.size) {
        if (askDeleteFirst && pendingDelete == null) saved.firstOrNull()?.let { pendingDelete = PieceItem(it.id, it.title, it.emoji, it.imagePath, saved = true) }
    }
    pendingDelete?.let { p ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    haptics.play(app.suuvi.design.Haptic.Destructive)
                    pendingDelete = null
                    scope.launch { dao.savedPiece(p.id)?.let { app.suuvi.services.PieceStore.delete(context, dao, it) } }
                }) { Text(stringResource(R.string.delete_confirm), color = SuuviColor.accentInk) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { haptics.play(app.suuvi.design.Haptic.Tap); pendingDelete = null }) { Text(stringResource(R.string.delete_cancel), color = SuuviColor.text) }
            },
        )
    }
    // Menu de segurar (editar/apagar), o mesmo na grade e no carrossel.
    val pieceMenu: @Composable (PieceItem) -> Unit = { piece ->
        androidx.compose.material3.DropdownMenu(expanded = menuFor == piece.id, onDismissRequest = { menuFor = null }) {
            androidx.compose.material3.DropdownMenuItem(text = { Text(stringResource(R.string.piece_edit)) }, leadingIcon = { Icon(painterResource(R.drawable.ic_pencil), null, Modifier.size(20.dp)) }, onClick = { haptics.play(app.suuvi.design.Haptic.Tap); menuFor = null; onEdit(piece) })
            androidx.compose.material3.DropdownMenuItem(text = { Text(stringResource(R.string.piece_delete)) }, leadingIcon = { Icon(painterResource(R.drawable.ic_trash_2), null, Modifier.size(20.dp)) }, onClick = { haptics.play(app.suuvi.design.Haptic.Destructive); menuFor = null; pendingDelete = piece })
        }
    }
    if (showProfile) CollectionProfileSheet(d, stored = stored, onDismiss = { showProfile = false }, onPiece = onPiece)
    Column(
        Modifier.fillMaxSize().background(SuuviColor.bg)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = SuuviSpace.s5),
        verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
            BadgeChip(letter = ShelfRules.chipLetter(d.folder.name), emoji = d.folder.emoji)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconAction(R.drawable.ic_chevron_left, stringResource(R.string.a11y_back), onBack)
                Spacer(Modifier.weight(1f))
                val carousel = mode == "carousel"
                IconAction(
                    if (carousel) R.drawable.ic_layout_grid else R.drawable.ic_gallery_horizontal,
                    stringResource(if (carousel) R.string.collection_mode_grid else R.string.collection_mode_carousel),
                ) {
                    mode = if (carousel) "grid" else "carousel"
                    Prefs.setCollectionMode(context, mode)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.collection_from, d.folder.name),
                Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (d.folder.place.isNotEmpty()) Text("@${d.folder.place}", fontSize = 13.sp, color = SuuviColor.textMuted)
            Text(" #${d.folder.number} ", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.textMuted)
            StatusMark(d.status)
        }
        // Grade preguicosa: so compoe os cards visiveis, entao crescer com as pecas nao pesa.
        if (mode == "carousel") {
            app.suuvi.ui.components.PieceCarousel(
                pieces = d.pieces, onPiece = onPiece, onAdd = onAdd, onLongPress = { menuFor = it.id },
                modifier = Modifier.weight(1f), menu = pieceMenu,
            )
        } else LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = SuuviSpace.s2, start = SuuviSpace.s2, end = SuuviSpace.s2),
            horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
            verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
        ) {
            items(filled.size, key = { if (filled[it]) d.pieces[it].id else "vaga$it" }) { i ->
                if (filled[i]) {
                    val piece = d.pieces[i]
                    Box(Modifier.combinedClickable(onClick = { haptics.play(app.suuvi.design.Haptic.Tap); onPiece(piece) }, onLongClick = { if (piece.saved) { haptics.play(app.suuvi.design.Haptic.Select); menuFor = piece.id } })) {
                        PieceCard(piece, CollectionRules.tilt(i))
                        pieceMenu(piece)
                    }
                }
                else EmptySlot(CollectionRules.tilt(i), onAdd)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.collection_caption), Modifier.fillMaxWidth().padding(top = SuuviSpace.s3),
                    fontSize = 15.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_timer), null, Modifier.size(16.dp), tint = SuuviColor.textMuted)
                Text(
                    " " + stringResource(R.string.collection_count, d.pieces.size),
                    fontSize = 15.sp, color = SuuviColor.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            androidx.compose.material3.Button(
                onClick = { haptics.play(app.suuvi.design.Haptic.Confirm); onAdd() },
                shape = RoundedCornerShape(SuuviRadius.pill),
                colors = ButtonDefaults.buttonColors(containerColor = SuuviColor.accent, contentColor = SuuviColor.onAccent),
            ) { Text(stringResource(R.string.collection_add), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
            Box(Modifier.size(48.dp)) {
                IconAction(R.drawable.ic_pencil, stringResource(R.string.a11y_info), { showProfile = true })
            }
        }
    }
}
