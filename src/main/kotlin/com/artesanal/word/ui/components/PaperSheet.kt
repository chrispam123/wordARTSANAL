package com.artesanal.word.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.ui.theme.ArtesanalColors

@Composable
fun PaperSheet(
    editorState: EditorState,
    modifier: Modifier = Modifier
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

    // Contenedor de la Hoja de Papel con proporciones A4
    Box(
        modifier = modifier
            .widthIn(min = 720.dp, max = 840.dp)
            .defaultMinSize(minHeight = 1100.dp)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(2.dp), spotColor = ArtesanalColors.PaperShadow)
            .clip(RoundedCornerShape(2.dp))
            .background(ArtesanalColors.PaperWhite)
            .border(1.dp, ArtesanalColors.PaperBorder, RoundedCornerShape(2.dp))
            .padding(horizontal = 64.dp, vertical = 72.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val paragraphs = editorState.document.paragraphs
            paragraphs.forEachIndexed { pIndex, paragraph ->
                ParagraphView(
                    paragraph = paragraph,
                    pIndex = pIndex,
                    isCursorHere = editorState.cursor.paragraphIndex == pIndex,
                    cursorOffset = editorState.cursor.offset,
                    caretAlpha = caretAlpha,
                    selectionRange = editorState.selection?.getParagraphRange(pIndex, paragraph.length),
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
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
            .padding(vertical = 2.dp)
    ) {
        if (paragraph.length == 0) {
            // Párrafo completamente vacío (hoja limpia, sin texto fantasma)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (isCursorHere && !hasGlobalSelection) {
                    Box(
                        modifier = Modifier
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
                        fontWeight = if (run.style.isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (run.style.isItalic) FontStyle.Italic else FontStyle.Normal,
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
                lineHeight = 24.sp,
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
