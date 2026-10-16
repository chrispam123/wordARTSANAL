package com.artesanal.word.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.core.model.TextRun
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val paragraphs = editorState.document.paragraphs
            paragraphs.forEachIndexed { pIndex, paragraph ->
                ParagraphView(
                    paragraph = paragraph,
                    pIndex = pIndex,
                    isCursorHere = editorState.cursor.paragraphIndex == pIndex,
                    cursorOffset = editorState.cursor.offset,
                    caretAlpha = caretAlpha,
                    onParagraphClick = { offset ->
                        editorState.moveCursor(pIndex, offset)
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
    onParagraphClick: (Int) -> Unit
) {
    val textAlign = when (paragraph.alignment) {
        TextAlignment.LEFT -> TextAlign.Left
        TextAlignment.CENTER -> TextAlign.Center
        TextAlignment.RIGHT -> TextAlign.Right
        TextAlignment.JUSTIFY -> TextAlign.Justify
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(paragraph.length) {
                // Solo reacciona a toques físicos de ratón (NO a Enter del teclado)
                detectTapGestures {
                    onParagraphClick(paragraph.length)
                }
            }
            .padding(vertical = 2.dp)
    ) {
        if (paragraph.length == 0) {
            // Párrafo vacío: muestra el cursor artesanal y el placeholder si está aquí
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isCursorHere) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(20.dp)
                            .background(ArtesanalColors.AccentBrown.copy(alpha = caretAlpha))
                    )
                }
                Text(
                    text = if (isCursorHere) "" else "Párrafo vacío...",
                    fontSize = 16.sp,
                    color = ArtesanalColors.InkMuted.copy(alpha = 0.4f),
                    fontStyle = FontStyle.Italic
                )
            }
        } else {
            // Párrafo con contenido: dividimos visualmente en la posición del cursor si está activo
            if (isCursorHere) {
                val clampedOffset = cursorOffset.coerceIn(0, paragraph.length)
                val beforeRuns = sliceRuns(paragraph.runs, 0, clampedOffset)
                val afterRuns = sliceRuns(paragraph.runs, clampedOffset, paragraph.length)

                val beforeText = buildAnnotatedFromRuns(beforeRuns)
                val afterText = buildAnnotatedFromRuns(afterRuns)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (beforeText.isNotEmpty()) {
                        Text(
                            text = beforeText,
                            textAlign = textAlign,
                            lineHeight = 24.sp
                        )
                    }

                    // Cursor activo en la posición exacta
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(22.dp)
                            .background(ArtesanalColors.AccentBrown.copy(alpha = caretAlpha))
                    )

                    if (afterText.isNotEmpty()) {
                        Text(
                            text = afterText,
                            textAlign = textAlign,
                            lineHeight = 24.sp
                        )
                    }
                }
            } else {
                // Párrafo inactivo (sin cursor)
                val fullText = buildAnnotatedFromRuns(paragraph.runs)
                Text(
                    text = fullText,
                    textAlign = textAlign,
                    lineHeight = 24.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun buildAnnotatedFromRuns(runs: List<TextRun>): AnnotatedString {
    return buildAnnotatedString {
        for (run in runs) {
            val spanStyle = SpanStyle(
                fontWeight = if (run.style.isBold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (run.style.isItalic) FontStyle.Italic else FontStyle.Normal,
                fontSize = run.style.fontSizeSp.sp,
                color = ArtesanalColors.InkPrimary
            )
            pushStyle(spanStyle)
            append(run.text)
            pop()
        }
    }
}

private fun sliceRuns(runs: List<TextRun>, start: Int, end: Int): List<TextRun> {
    if (start >= end) return emptyList()
    val result = mutableListOf<TextRun>()
    var currentOffset = 0

    for (run in runs) {
        val runEnd = currentOffset + run.length
        if (end <= currentOffset || start >= runEnd) {
            // Fuera de rango
        } else {
            val s = (start - currentOffset).coerceAtLeast(0)
            val e = (end - currentOffset).coerceIn(0, run.length)
            val sub = run.text.substring(s, e)
            if (sub.isNotEmpty()) {
                result.add(run.copy(text = sub))
            }
        }
        currentOffset = runEnd
    }
    return result
}
