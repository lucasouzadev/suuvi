package app.suuvi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.KindRules

/** Seletor do tipo de objeto (KindRules.options): fichas em linha que rolam de lado; a escolhida fica com borda e fundo. */
@Composable
fun KindPicker(selection: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val haptics = app.suuvi.design.rememberHaptics()
    val shape = RoundedCornerShape(SuuviRadius.pill)
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s2),
    ) {
        KindRules.options.forEach { o ->
            val selected = o == selection
            Box(
                Modifier.heightIn(min = 40.dp)
                    .background(if (selected) SuuviColor.bg else SuuviColor.canvas, shape)
                    .border(1.dp, if (selected) SuuviColor.text else Color.Transparent, shape)
                    .semantics { this.selected = selected }
                    .clickable(role = Role.Tab) { if (!selected) haptics.play(app.suuvi.design.Haptic.Select); onSelect(o) }
                    .padding(horizontal = SuuviSpace.s4),
                contentAlignment = Alignment.Center,
            ) {
                Text(kindLabel(o), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text, maxLines = 1)
            }
        }
    }
}

/** Nome da opcao do seletor (KindRules.options). */
@Composable
fun kindLabel(option: String): String = stringResource(
    when (option) {
        KindRules.COIN -> R.string.kind_coin
        KindRules.CARD -> R.string.kind_card
        KindRules.POLAROID -> R.string.kind_polaroid
        KindRules.PUZZLE -> R.string.kind_puzzle
        KindRules.CUBE -> R.string.kind_cube
        else -> R.string.kind_object
    },
)

/** Nome da face pelo papel (KindRules.roles): "Frente", "Verso", "Lado esq."... */
@Composable
fun roleLabel(role: String): String = stringResource(
    when (role) {
        KindRules.BACK -> R.string.role_back
        KindRules.LEFT -> R.string.role_left
        KindRules.RIGHT -> R.string.role_right
        KindRules.TOP -> R.string.role_top
        KindRules.BOTTOM -> R.string.role_bottom
        else -> R.string.role_front
    },
)
