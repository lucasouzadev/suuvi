package app.suuvi.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.FaceRules
import app.suuvi.services.ImageStore

/**
 * Faces da peca (ate 4): sempre 4 casas de mesma largura; tocar numa face abre um menu com rotulos
 * (mover, trocar, remover; regra em FaceRules.actions). Sem botoes extras sob a miniatura (R2.3/R2.7).
 */
@Composable
fun FacesStrip(
    faces: List<String>, editable: Boolean,
    /** Papel de cada casa (KindRules.roles): uma casa por face que o tipo aceita. */
    roles: List<String> = app.suuvi.domain.KindRules.roles(null),
    onMove: (from: Int, to: Int) -> Unit, onReplace: (Int) -> Unit, onRemove: (Int) -> Unit, onAdd: () -> Unit,
) {
    val ctx = LocalContext.current
    val haptics = app.suuvi.design.rememberHaptics()
    val shape = RoundedCornerShape(SuuviRadius.md)
    var menuFor by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2)) {
        Text(stringResource(R.string.faces_title, faces.size, roles.size), fontSize = 15.sp, color = SuuviColor.textMuted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s3)) {
            for (i in 0 until roles.size) {
                val face = faces.getOrNull(i)
                Box(Modifier.weight(1f)) {
                    val faceLabel = stringResource(R.string.faces_face, i + 1)
                    var cell = Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
                    if (face != null || (editable && i == faces.size)) cell = cell.border(1.dp, SuuviColor.border, shape)
                    if (face != null && editable) cell = cell.clickable { haptics.play(app.suuvi.design.Haptic.Tap); menuFor = i }
                    Box(cell, contentAlignment = Alignment.Center) {
                        if (face != null) {
                            val bmp = remember(face) { android.graphics.BitmapFactory.decodeFile(ImageStore.file(ctx, face).path)?.asImageBitmap() }
                            if (bmp != null) Image(bmp, faceLabel, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                            Text("${i + 1}", Modifier.align(Alignment.TopStart).padding(SuuviSpace.s1), fontSize = 12.sp, color = SuuviColor.textMuted)
                        } else if (editable && i == faces.size) {
                            val addLabel = stringResource(R.string.faces_add)
                            Text("+", Modifier.clickable { haptics.play(app.suuvi.design.Haptic.Confirm); onAdd() }.fillMaxSize().semantics { contentDescription = addLabel }, fontSize = 24.sp, color = SuuviColor.textMuted)
                        }
                    }
                    DropdownMenu(expanded = menuFor == i, onDismissRequest = { menuFor = null }) {
                        for (a in FaceRules.actions(i, faces.size)) {
                            val label = when (a) {
                                "left" -> R.string.faces_left
                                "right" -> R.string.faces_right
                                "remove" -> R.string.faces_remove
                                else -> R.string.faces_replace
                            }
                            DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = {
                                menuFor = null
                                haptics.play(if (a == "remove") app.suuvi.design.Haptic.Destructive else app.suuvi.design.Haptic.Select)
                                when (a) {
                                    "left" -> onMove(i, i - 1)
                                    "right" -> onMove(i, i + 1)
                                    "remove" -> onRemove(i)
                                    else -> onReplace(i)
                                }
                            })
                        }
                    }
                }
            }
        }
        if (editable && faces.isNotEmpty()) Text(stringResource(R.string.faces_hint), fontSize = 13.sp, color = SuuviColor.textMuted)
    }
}
