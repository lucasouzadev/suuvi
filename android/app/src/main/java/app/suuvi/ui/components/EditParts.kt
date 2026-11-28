package app.suuvi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.CollectionRules
import app.suuvi.domain.EditRules

/** Cascata de cards sobrepostos e inclinados (lado esquerdo da Edicao). */
@Composable
fun CascadeStack(emojis: List<String>, modifier: Modifier = Modifier) {
    val step = 52
    val shape = RoundedCornerShape(SuuviRadius.md)
    Box(modifier.width(104.dp).height((108 + step * maxOf(emojis.size - 1, 0)).dp)) {
        emojis.forEachIndexed { i, glyph ->
            Box(
                Modifier.offset(x = 4.dp, y = (i * step).dp).size(96.dp, 108.dp).rotate(CollectionRules.tilt(i))
                    .background(SuuviColor.canvas, shape).border(1.dp, SuuviColor.border, shape),
                contentAlignment = Alignment.TopCenter,
            ) { EmojiImage(glyph, 36.dp, Modifier.padding(top = SuuviSpace.s2)) }
        }
    }
}

/** Foto da peca em destaque (card da frente, inteira) com cards de emoji atras, so as bordas. */
@Composable
fun HeroStack(image: String, behind: List<String>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(SuuviRadius.md)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Box(modifier.width(168.dp).height(176.dp), contentAlignment = Alignment.Center) {
        behind.forEachIndexed { i, glyph ->
            Box(
                Modifier.offset(x = ((i + 1) * (if (i % 2 == 0) 10 else -10)).dp, y = ((i + 1) * 4).dp)
                    .size(128.dp, 160.dp).rotate(CollectionRules.tilt(i + 1) * 2)
                    .background(SuuviColor.canvas, shape).border(1.dp, SuuviColor.border, shape),
                contentAlignment = Alignment.TopCenter,
            ) { EmojiImage(glyph, 36.dp, Modifier.padding(top = SuuviSpace.s2)) }
        }
        Box(
            Modifier.size(128.dp, 160.dp).background(SuuviColor.canvas, shape).border(1.dp, SuuviColor.border, shape),
            contentAlignment = Alignment.Center,
        ) {
            val bmp = androidx.compose.runtime.remember(image) { app.suuvi.services.Thumbs.get(ctx, image) }
            if (bmp != null) {
                androidx.compose.foundation.Image(
                    bmp.asImageBitmap(), null,
                    Modifier.fillMaxSize().padding(SuuviSpace.s3).clip(RoundedCornerShape(SuuviRadius.sm)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                )
            } else EmojiImage("🪙", 48.dp)
        }
    }
}

/** Campo em pilula com circulo numerado; preenchido (salvo) vira check. */
@Composable
fun PillField(number: Int, hint: String, text: String, onChange: (String) -> Unit, done: Boolean) {
    val pill = RoundedCornerShape(SuuviRadius.pill)
    val check = EditRules.showCheck(done, text)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .background(if (done) SuuviColor.canvas else SuuviColor.bg, pill)
            .then(if (done) Modifier else Modifier.border(BorderStroke(1.dp, SuuviColor.border), pill))
            .padding(horizontal = SuuviSpace.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(26.dp).border(1.5.dp, if (check) SuuviColor.accentInk else SuuviColor.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (check) Icon(painterResource(R.drawable.ic_check), null, Modifier.size(14.dp), tint = SuuviColor.accentInk)
            else Text("$number", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.textMuted)
        }
        Spacer(Modifier.width(SuuviSpace.s2))
        Box(Modifier.weight(1f)) {
            if (done) {
                Text(text, fontSize = 17.sp, color = SuuviColor.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            } else {
                if (text.isEmpty()) {
                    Text(hint, fontSize = 17.sp, color = SuuviColor.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicTextField(
                    value = text, onValueChange = onChange, singleLine = true,
                    textStyle = TextStyle(fontSize = 17.sp, color = SuuviColor.text),
                    cursorBrush = SolidColor(SuuviColor.text), modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
