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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

/** Faces da peca (ate 4): miniaturas com mover, trocar e remover; um espaco "+" enquanto houver vaga. */
@Composable
fun FacesStrip(
    faces: List<String>, editable: Boolean,
    onMove: (from: Int, to: Int) -> Unit, onReplace: (Int) -> Unit, onRemove: (Int) -> Unit, onAdd: () -> Unit,
) {
    val ctx = LocalContext.current
    val shape = RoundedCornerShape(SuuviRadius.md)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SuuviSpace.s2)) {
        Text(stringResource(R.string.faces_title, faces.size, FaceRules.MAX), fontSize = 15.sp, color = SuuviColor.textMuted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s3)) {
            for (i in 0 until FaceRules.MAX) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SuuviSpace.s1), horizontalAlignment = Alignment.CenterHorizontally) {
                    val face = faces.getOrNull(i)
                    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(shape).border(1.dp, SuuviColor.border, shape), contentAlignment = Alignment.Center) {
                        if (face != null) {
                            val bmp = remember(face) { android.graphics.BitmapFactory.decodeFile(ImageStore.file(ctx, face).path)?.asImageBitmap() }
                            if (bmp != null) Image(bmp, stringResource(R.string.faces_face, i + 1), Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        } else if (editable && i == faces.size) {
                            Text("+", Modifier.clickable { onAdd() }.fillMaxSize().semantics { contentDescription = "add" }, fontSize = 24.sp, color = SuuviColor.textMuted)
                        }
                    }
                    if (face != null && editable) {
                        Row(horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s1)) {
                            if (i > 0) Act("‹", stringResource(R.string.faces_left)) { onMove(i, i - 1) }
                            Act("↻", stringResource(R.string.faces_replace)) { onReplace(i) }
                            Act("✕", stringResource(R.string.faces_remove)) { onRemove(i) }
                            if (i < faces.size - 1) Act("›", stringResource(R.string.faces_right)) { onMove(i, i + 1) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Act(glyph: String, label: String, onClick: () -> Unit) {
    Text(
        glyph,
        Modifier.widthIn(min = 24.dp).heightIn(min = 24.dp).clickable { onClick() }.semantics { contentDescription = label },
        fontSize = 15.sp, color = SuuviColor.text,
    )
}
