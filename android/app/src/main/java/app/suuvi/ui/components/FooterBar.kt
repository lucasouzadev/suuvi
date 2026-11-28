package app.suuvi.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius

/** Rodape: botao Create central (cor de destaque) e, se [mode] vier, menu "..." com Grade/Lista. */
@Composable
fun FooterBar(
    onCreate: () -> Unit = {},
    modifier: Modifier = Modifier,
    mode: String? = null,
    onMode: (String) -> Unit = {},
) {
    val haptics = app.suuvi.design.rememberHaptics()
    Box(modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
        if (mode != null) {
            var expanded by remember { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Box {
                    IconAction(R.drawable.ic_ellipsis, stringResource(R.string.a11y_more), { expanded = true })
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("grid" to (R.string.shelf_mode_grid to R.drawable.ic_layout_grid), "list" to (R.string.shelf_mode_list to R.drawable.ic_list)).forEach { (key, res) ->
                            DropdownMenuItem(
                                text = { Text(stringResource(res.first)) },
                                leadingIcon = { Icon(painterResource(res.second), null, Modifier.size(20.dp)) },
                                trailingIcon = { if (mode == key) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp)) },
                                onClick = { if (mode != key) haptics.play(app.suuvi.design.Haptic.Select); expanded = false; onMode(key) },
                            )
                        }
                    }
                }
            }
        }
        androidx.compose.material3.Button(
            onClick = app.suuvi.design.hapticAction(app.suuvi.design.Haptic.Confirm, onCreate),
            shape = RoundedCornerShape(SuuviRadius.pill),
            colors = ButtonDefaults.buttonColors(containerColor = SuuviColor.accent, contentColor = SuuviColor.onAccent),
        ) {
            Text(stringResource(R.string.action_create), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
