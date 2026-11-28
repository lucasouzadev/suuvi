package app.suuvi.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** Tipos de resposta haptica do app (mapa em docs/HAPTICS.md). Um unico ponto de entrada. */
enum class Haptic { Tap, Select, Confirm, Destructive }

class Haptics(private val feedback: HapticFeedback) {
    fun play(kind: Haptic) = feedback.performHapticFeedback(
        when (kind) {
            Haptic.Tap -> HapticFeedbackType.TextHandleMove
            Haptic.Select -> HapticFeedbackType.SegmentTick
            Haptic.Confirm -> HapticFeedbackType.Confirm
            Haptic.Destructive -> HapticFeedbackType.Reject
        },
    )
}

@Composable
fun rememberHaptics(): Haptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { Haptics(feedback) }
}

/** Embrulha uma acao: toca o haptic e depois executa a acao. */
@Composable
fun hapticAction(kind: Haptic = Haptic.Tap, action: () -> Unit): () -> Unit {
    val h = rememberHaptics()
    return { h.play(kind); action() }
}
