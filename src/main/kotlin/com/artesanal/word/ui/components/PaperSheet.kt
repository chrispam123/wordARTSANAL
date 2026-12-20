@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.artesanal.word.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.layout.DocumentPage
import com.artesanal.word.core.layout.PageLayoutEngine
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.ui.theme.ArtesanalColors
import com.artesanal.word.ui.theme.FontRegistry

@Composable
fun PaperSheet(
    editorState: EditorState,
    modifier: Modifier = Modifier,
    paperBackground: Color = ArtesanalColors.PaperWhite,
    ruledLineColor: Color = ArtesanalColors.RuledLine,
    marginLineColor: Color = ArtesanalColors.MarginLine,
    shadowColor: Color = ArtesanalColors.PaperShadow
) {
    // Animación suave de parpadeo del cursor artesanal (caret)
    val infiniteTransition = rememberInfiniteTransition()
    val caretAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Cálculo dinámico de páginas discretas (Hojas A4)
    val pages = remember(editorState.document) {
        PageLayoutEngine.layout(editorState.document)
    }

    // Contenedor vertical de múltiples hojas de papel A4 sobre la mesa de trabajo
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        pages.forEach { page ->
            SinglePageView(
                page = page,
                editorState = editorState,
                caretAlpha = caretAlpha,
                paperBackground = paperBackground,
                ruledLineColor = ruledLineColor,
                marginLineColor = marginLineColor,
                shadowColor = shadowColor
            )
        }
    }
}

@Composable
private fun SinglePageView(
    page: DocumentPage,
    editorState: EditorState,
    caretAlpha: Float,
    paperBackground: Color = ArtesanalColors.PaperWhite,
    ruledLineColor: Color = ArtesanalColors.RuledLine,
    marginLineColor: Color = ArtesanalColors.MarginLine,
    shadowColor: Color = ArtesanalColors.PaperShadow
) {
    // Geometría editorial de autor
    val marginX = 80.dp       // Posición de la línea de margen vertical
    val contentTop = 70.dp    // Inicio del bloque de texto
    val lineStep = 28.dp      // Altura del renglón
    val baselineOffset = 22.dp // Posición exacta de la línea de base dentro del renglón

    Box(
        modifier = Modifier
            .width(760.dp)
            .defaultMinSize(minHeight = 1075.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(3.dp),
                spotColor = shadowColor
            )
            .clip(RoundedCornerShape(3.dp))
            .background(paperBackground)
            .border(1.dp, ArtesanalColors.PaperBorder, RoundedCornerShape(3.dp))
            .drawBehind {
                val marginXPx = marginX.toPx()
                val lineStepPx = lineStep.toPx()
                val firstBaselinePx = (contentTop + baselineOffset).toPx()
                val pageWidth = size.width
                val pageHeight = size.height

                // 1. Renglones horizontales (nacen desde la línea de margen hacia la derecha)
                // El margen izquierdo queda completamente limpio y liso como en los cuadernos de autor
                var currentY = firstBaselinePx
                while (currentY < pageHeight - 50.dp.toPx()) {
                    drawLine(
                        color = ruledLineColor,
                        start = Offset(marginXPx, currentY),
                        end = Offset(pageWidth, currentY),
                        strokeWidth = 1f
                    )
                    currentY += lineStepPx
                }

                // 2. Línea de margen vertical (protagonista solitaria, sin cortes horizontales rígidos)
                drawLine(
                    color = marginLineColor,
                    start = Offset(marginXPx, 0f),
                    end = Offset(marginXPx, pageHeight),
                    strokeWidth = 1.2f
                )
            }
            .padding(start = 94.dp, end = 64.dp, top = contentTop, bottom = 54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.Top
        ) {
            page.items.forEach { item ->
                val pIndex = item.globalParagraphIndex
                ParagraphView(
                    paragraph = item.paragraph,
                    pIndex = pIndex,
                    isCursorHere = editorState.cursor.paragraphIndex == pIndex,
                    cursorOffset = editorState.cursor.offset,
                    caretAlpha = caretAlpha,
                    selectionRange = editorState.selection?.getParagraphRange(pIndex, item.paragraph.length),
                    hasGlobalSelection = editorState.hasSelection,
                    onMoveCursor = { offset ->
                        editorState.moveCursor(pIndex, offset, expandSelection = false)
                    },
                    onDragSelect = { startOffset, currentOffset ->
                        editorState.setSelectionRange(
                            TextPosition(pIndex, startOffset),
                            TextPosition(pIndex, currentOffset)
                        )
                    }
                )
            }
        }

        // Pie de página sutil con numeración editorial centrada
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "— Página ${page.pageNumber} de ${page.totalPages} —",
                fontSize = 11.sp,
                color = ArtesanalColors.InkMuted,
                fontWeight = FontWeight.Normal,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun ParagraphView(
    paragraph: Paragraph,
    pIndex: Int,
    isCursorHere: Boolean,
    cursorOffset: Int,
    caretAlpha: Float,
    selectionRange: Pair<Int, Int>?,
    hasGlobalSelection: Boolean,
    onMoveCursor: (Int) -> Unit,
    onDragSelect: (Int, Int) -> Unit
) {
    val textAlign = when (paragraph.alignment) {
        TextAlignment.LEFT -> TextAlign.Left
        TextAlignment.CENTER -> TextAlign.Center
        TextAlignment.RIGHT -> TextAlign.Right
        TextAlignment.JUSTIFY -> TextAlign.Justify
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var lastClickTime by remember { mutableStateOf(0L) }
    var lastClickPos by remember { mutableStateOf(Offset.Zero) }

    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    if (isCursorHere) {
        LaunchedEffect(cursorOffset, isCursorHere, pIndex) {
            bringIntoViewRequester.bringIntoView(
                Rect(
                    left = 0f,
                    top = -80f,
                    right = 100f,
                    bottom = 240f
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .pointerInput(paragraph) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startOffset = textLayoutResult?.getOffsetForPosition(down.position) ?: paragraph.length
                    val now = System.currentTimeMillis()
                    val timeDiff = now - lastClickTime
                    val dist = (down.position - lastClickPos).getDistance()

                    if (timeDiff < 350 && dist < 35f && paragraph.length > 0) {
                        // Doble clic: seleccionar palabra completa
                        val (wStart, wEnd) = paragraph.getWordBoundariesAt(startOffset)
                        onDragSelect(wStart, wEnd)
                        lastClickTime = 0L
                    } else {
                        lastClickTime = now
                        lastClickPos = down.position
                        onMoveCursor(startOffset)

                        var hasDragged = false
                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (change.pressed) {
                                val currentOffset = textLayoutResult?.getOffsetForPosition(change.position) ?: paragraph.length
                                if (currentOffset != startOffset || hasDragged) {
                                    hasDragged = true
                                    onDragSelect(startOffset, currentOffset)
                                    change.consume()
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
            }
    ) {
        if (paragraph.length == 0) {
            // Renglón vacío en la pauta (altura idéntica al paso de renglón: 28dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (isCursorHere && !hasGlobalSelection) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .width(2.dp)
                            .height(20.dp)
                            .background(ArtesanalColors.AccentBrown.copy(alpha = caretAlpha))
                    )
                }
            }
        } else {
            // Construir texto con estilos individuales y fondo de selección
            val annotatedString = buildAnnotatedString {
                var currentPos = 0
                for (run in paragraph.runs) {
                    val runEnd = currentPos + run.length
                    val baseSpanStyle = SpanStyle(
                        fontFamily = FontRegistry.getFontFamily(run.style.font),
                        fontWeight = if (run.style.isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (run.style.isItalic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = if (run.style.isUnderline) TextDecoration.Underline else TextDecoration.None,
                        fontSize = run.style.fontSizeSp.sp,
                        color = ArtesanalColors.InkPrimary
                    )

                    pushStyle(baseSpanStyle)
                    append(run.text)
                    pop()

                    currentPos = runEnd
                }

                // Resaltar rango seleccionado con velo de tinta artesanal
                if (selectionRange != null && selectionRange.first < selectionRange.second) {
                    addStyle(
                        style = SpanStyle(
                            background = ArtesanalColors.SelectionHighlight,
                            color = ArtesanalColors.InkPrimary
                        ),
                        start = selectionRange.first,
                        end = selectionRange.second
                    )
                }
            }

            Text(
                text = annotatedString,
                textAlign = textAlign,
                lineHeight = 28.sp,
                onTextLayout = { result ->
                    textLayoutResult = result
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        // Dibujar cursor artesanal en la coordenada precisa calculada por Skia
                        if (isCursorHere && !hasGlobalSelection && textLayoutResult != null) {
                            val safeOffset = cursorOffset.coerceIn(0, paragraph.length)
                            val rect = textLayoutResult!!.getCursorRect(safeOffset)
                            drawRect(
                                color = ArtesanalColors.AccentBrown.copy(alpha = caretAlpha),
                                topLeft = Offset(rect.left, rect.top),
                                size = Size(2.dp.toPx(), rect.height.coerceAtLeast(18.dp.toPx()))
                            )
                        }
                    }
            )
        }
    }
}
