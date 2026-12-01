package app.suuvi.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import app.suuvi.design.Haptic
import app.suuvi.design.SuuviColor
import app.suuvi.design.SuuviSpace
import app.suuvi.design.rememberHaptics
import app.suuvi.domain.CarouselRules
import app.suuvi.domain.PieceItem
import app.suuvi.services.Thumbs
import kotlinx.coroutines.launch

/**
 * Modo Carrossel da Colecao: uma peca grande no centro, vizinhas menores nas bordas, giro ao deslizar,
 * titulo com fade e linha de progresso. Escala, opacidade e giro vem de CarouselRules (mesmas no iOS).
 * Toque na central abre a peca; toque numa vizinha leva ate ela; [menu] e o menu de segurar (editar/apagar).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PieceCarousel(
    pieces: List<PieceItem>,
    onPiece: (PieceItem) -> Unit,
    onAdd: () -> Unit,
    onLongPress: (PieceItem) -> Unit,
    modifier: Modifier = Modifier,
    menu: @Composable (PieceItem) -> Unit = {},
) {
    val haptics = rememberHaptics()
    if (pieces.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { EmptySlot(0f, onAdd, Modifier.padding(horizontal = SuuviSpace.s9)) }
        return
    }
    val pager = rememberPagerState(pageCount = { pieces.size })
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val current = pager.currentPage.coerceIn(0, pieces.lastIndex)
    // Toque leve a cada peca nova no centro (nao na primeira leitura da tela).
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(current) { if (first) first = false else haptics.play(Haptic.Select) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(SuuviSpace.s4), horizontalAlignment = Alignment.CenterHorizontally) {
        Crossfade(targetState = pieces[current].title, label = "title") { t ->
            Text(
                t, Modifier.fillMaxWidth(), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SuuviColor.text,
                textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = SuuviSpace.s9),
            key = { pieces[it].id },
        ) { page ->
            val piece = pieces[page]
            // Posicao relativa ao centro, em paginas e com sinal (negativo = a esquerda), continua durante o deslize.
            val offset = (page - pager.currentPage) - pager.currentPageOffsetFraction
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val d = offset.toDouble()
                        val s = CarouselRules.scale(d).toFloat()
                        scaleX = s; scaleY = s
                        alpha = CarouselRules.opacity(d).toFloat()
                        rotationY = -CarouselRules.yaw(d).toFloat()
                        cameraDistance = 12f * density
                    }
                    .semantics(mergeDescendants = true) {}
                    .combinedClickable(
                        onClick = {
                            if (page == pager.currentPage) { haptics.play(Haptic.Tap); onPiece(piece) }
                            else scope.launch { pager.animateScrollToPage(page) }
                        },
                        onLongClick = { if (page == pager.currentPage && piece.saved) { haptics.play(Haptic.Select); onLongPress(piece) } },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val bmp = remember(piece.imagePath) { piece.imagePath?.let { Thumbs.get(ctx, it) } }
                if (bmp != null) {
                    Image(bmp.asImageBitmap(), piece.title, Modifier.fillMaxSize().padding(SuuviSpace.s3), contentScale = ContentScale.Fit)
                } else EmojiImage(piece.emoji, SuuviSpace.s9 + SuuviSpace.s7)
                menu(piece)
            }
        }
        Progress(CarouselRules.progress(current, pieces.size).toFloat())
    }
}

/** Linha fina de progresso com um marcador que acompanha a peca central. */
@Composable
private fun Progress(fraction: Float) {
    val f by animateFloatAsState(fraction, label = "progress")
    val track = SuuviColor.border
    val mark = SuuviColor.text
    Canvas(Modifier.fillMaxWidth().height(SuuviSpace.s4)) {
        val y = size.height / 2
        val stroke = (SuuviSpace.s1 / 2).toPx()
        drawLine(track, Offset(0f, y), Offset(size.width, y), stroke)
        val w = SuuviSpace.s7.toPx()
        val x = f * (size.width - w)
        drawLine(mark, Offset(x, y), Offset(x + w, y), stroke, StrokeCap.Round)
    }
}
