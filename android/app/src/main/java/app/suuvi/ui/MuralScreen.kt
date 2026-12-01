package app.suuvi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.suuvi.R
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviRadius
import app.suuvi.design.SuuviSpace
import app.suuvi.domain.WallRules
import app.suuvi.services.Thumbs
import app.suuvi.ui.components.BackBar
import app.suuvi.ui.components.EmojiImage

/** Mural: as memorias de todas as colecoes numa parede 2,5D (2 colunas, inclinacao e sombra). Toque abre a peca. */
@Composable
fun MuralScreen(onBack: () -> Unit, onPiece: (app.suuvi.data.SavedPiece) -> Unit = {}) {
    val context = LocalContext.current
    val pieces by remember { app.suuvi.data.SuuviDb.get(context).dao().allSavedPieces() }.collectAsState(initial = emptyList())
    Column(
        Modifier.fillMaxSize().background(SuuviColor.bg)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = SuuviSpace.s5),
        verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
    ) {
        BackBar(stringResource(R.string.mural_title), onBack)
        if (pieces.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.mural_empty), fontSize = 17.sp, color = SuuviColor.textMuted, textAlign = TextAlign.Center)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(WallRules.COLUMNS),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(SuuviSpace.s4),
                verticalArrangement = Arrangement.spacedBy(SuuviSpace.s5),
            ) {
                itemsIndexed(pieces) { i, piece -> WallCard(i, piece, onClick = { onPiece(piece) }) }
            }
        }
    }
}

/** Peca na parede: inclinada como as pecas da Colecao, com sombra para dar profundidade. */
@Composable
private fun WallCard(index: Int, piece: app.suuvi.data.SavedPiece, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val bmp = remember(piece.imagePath) { piece.imagePath?.let { Thumbs.get(ctx, it) } }
    val shape = RoundedCornerShape(SuuviRadius.md)
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationZ = WallRules.tilt(index)
                shadowElevation = 10f
                this.shape = shape
                clip = false
            }
            .background(SuuviColor.canvas, shape)
            .border(1.dp, SuuviColor.border, shape)
            .padding(SuuviSpace.s3)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.9f), contentAlignment = Alignment.Center) {
            if (bmp != null) {
                androidx.compose.foundation.Image(bmp.asImageBitmap(), piece.title, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            } else EmojiImage(piece.emoji, 56.dp)
        }
        Spacer(Modifier.height(SuuviSpace.s2))
        Text(piece.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text, maxLines = 1)
    }
}
