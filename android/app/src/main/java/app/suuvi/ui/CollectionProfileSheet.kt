package app.suuvi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.data.SavedFolder
import app.suuvi.data.SuuviDb
import app.suuvi.design.Haptic
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.CollectionDetail
import app.suuvi.domain.PieceItem
import app.suuvi.domain.PieceTier
import app.suuvi.domain.SouvenirStatus
import app.suuvi.ui.components.EmojiImage
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private const val DAY_MILLIS = 86_400_000L

/**
 * Editor da colecao (nativo Material 3): nome, @lugar e data base (dia UTC, como no iOS).
 * Salva em SavedFolder (upsert). Aba Pecas: toque abre a peca (fecha a folha antes). Aba Detalhes: formato e status.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionProfileSheet(
    detail: CollectionDetail,
    stored: SavedFolder?,
    onDismiss: () -> Unit,
    onPiece: (PieceItem) -> Unit = {},
) {
    val haptics = app.suuvi.design.rememberHaptics()
    val context = LocalContext.current
    val dao = remember { SuuviDb.get(context).dao() }
    val scope = rememberCoroutineScope()
    var segment by remember { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf(detail.folder.name) }
    var place by rememberSaveable { mutableStateOf(detail.folder.place) }
    // Edita o dia base (nao o ultimo uso, que pode vir de uma peca).
    var day by rememberSaveable { mutableStateOf(stored?.baseEpochDay ?: detail.folder.lastUsedEpochDay) }
    var showDate by remember { mutableStateOf(false) }
    val trimmedName = name.trim()
    // Remove "@" digitados no inicio: o campo ja mostra o prefixo.
    val cleanPlace = place.trim().trimStart('@').trim()
    val dateText = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    fun save() {
        if (trimmedName.isEmpty()) return
        scope.launch {
            val id = detail.folder.id
            // Upsert: atualiza se ja existe a linha, senao insere.
            if (dao.savedFolder(id) != null) dao.updateSavedFolder(id, trimmedName, cleanPlace, day)
            else dao.insertSavedFolder(SavedFolder(id, trimmedName, cleanPlace, day))
            haptics.play(Haptic.Confirm)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SuuviColor.bg,
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = SuuviSpace.s4),
            verticalArrangement = Arrangement.spacedBy(SuuviSpace.s3),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { haptics.play(Haptic.Tap); onDismiss() }) {
                    Icon(painterResource(R.drawable.ic_x), stringResource(R.string.a11y_close), tint = SuuviColor.text)
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { save() }, enabled = trimmedName.isNotEmpty()) {
                    Text(
                        stringResource(R.string.folder_save),
                        fontWeight = FontWeight.SemiBold,
                        color = if (trimmedName.isEmpty()) SuuviColor.textMuted else SuuviColor.accentInk,
                    )
                }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2)) {
                EmojiImage(detail.folder.emoji, 72.dp)
                Text("#${detail.folder.number}", fontSize = 15.sp, color = SuuviColor.textMuted)
            }
            Column(Modifier.fillMaxWidth()) {
                ProfileRow {
                    Text(stringResource(R.string.folder_name), fontSize = 17.sp, color = SuuviColor.text)
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 17.sp, color = SuuviColor.text, textAlign = TextAlign.End),
                        cursorBrush = SolidColor(SuuviColor.accent),
                        modifier = Modifier.weight(1f),
                    )
                }
                ProfileRow {
                    Text(stringResource(R.string.folder_place), fontSize = 17.sp, color = SuuviColor.text)
                    BasicTextField(
                        value = place,
                        onValueChange = { place = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 17.sp, color = SuuviColor.text, textAlign = TextAlign.End),
                        cursorBrush = SolidColor(SuuviColor.accent),
                        modifier = Modifier.weight(1f),
                    )
                }
                ProfileRow(onClick = { haptics.play(Haptic.Tap); showDate = true }) {
                    Text(stringResource(R.string.folder_date), Modifier.weight(1f), fontSize = 17.sp, color = SuuviColor.text)
                    Text(dateText, fontSize = 17.sp, color = SuuviColor.textMuted)
                }
            }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val labels = listOf(stringResource(R.string.profile_pieces), stringResource(R.string.profile_details))
                labels.forEachIndexed { i, label ->
                    SegmentedButton(
                        selected = segment == i,
                        onClick = { if (segment != i) haptics.play(Haptic.Select); segment = i },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                    ) { Text(label) }
                }
            }
            Column(Modifier.fillMaxWidth().heightIn(min = 220.dp).verticalScroll(rememberScrollState())) {
                if (segment == 0) {
                    if (detail.pieces.isEmpty()) {
                        Text(
                            stringResource(R.string.profile_empty),
                            Modifier.padding(top = SuuviSpace.s6),
                            fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.textMuted,
                        )
                    }
                    detail.pieces.forEach { piece ->
                        ProfileRow(onClick = { haptics.play(Haptic.Tap); onDismiss(); onPiece(piece) }) {
                            EmojiImage(piece.emoji, 24.dp)
                            Text(piece.title, Modifier.weight(1f), fontSize = 17.sp, color = SuuviColor.text)
                            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(16.dp), tint = SuuviColor.textMuted)
                        }
                    }
                } else {
                    val tier = when (PieceTier.Default) {
                        PieceTier.COIN -> R.string.tier_coin
                        PieceTier.PIN -> R.string.tier_pin
                        PieceTier.MAGNET -> R.string.tier_magnet
                    }
                    val status = when (detail.status) {
                        SouvenirStatus.READY -> R.string.a11y_status_ready
                        SouvenirStatus.DRAFT -> R.string.a11y_status_draft
                        SouvenirStatus.FAILED -> R.string.a11y_status_failed
                    }
                    ProfileRow {
                        Text(stringResource(R.string.profile_format), Modifier.weight(1f), fontSize = 17.sp, color = SuuviColor.text)
                        Text(stringResource(tier), fontSize = 17.sp, color = SuuviColor.textMuted)
                    }
                    ProfileRow {
                        Text(stringResource(R.string.profile_status), Modifier.weight(1f), fontSize = 17.sp, color = SuuviColor.text)
                        Text(stringResource(status), fontSize = 17.sp, color = SuuviColor.textMuted)
                    }
                }
            }
        }
    }

    if (showDate) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = day * DAY_MILLIS)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    // DatePicker devolve meia-noite UTC: divide pelo dia para voltar ao epoch day.
                    pickerState.selectedDateMillis?.let { day = Math.floorDiv(it, DAY_MILLIS) }
                    showDate = false
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun ProfileRow(
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).let { if (onClick != null) it.clickable(onClick = onClick) else it },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s3),
            content = content,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(SuuviColor.border))
    }
}
