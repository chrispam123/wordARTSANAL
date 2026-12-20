@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class
)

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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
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
import kotlin.math.abs

/**
 * Registro espacial de cada párrafo en coordenadas locales del contenedor de PaperSheet.
 * Permite selección fluida multi-párrafo y multi-página en cualquier dirección (arriba↔abajo).
 */
private class ParagraphGeometry(
    val paragraphIndex: Int,
    var leftX: Float = 0f,
    var topY: Float = 0f,
    var bottomY: Float = 0f,
    var textLength: Int = 0,
    var layoutResult: TextLayoutResult? = null
)

@Composable
fun PaperSheet(
    editorState: EditorState,
    modifier: Modifier = Modifier,
    paperBackground: Color = ArtesanalColors.PaperWhite,
    ruledLineColor: Color = ArtesanalColors.RuledLine,
    marginLineColor: Color = ArtesanalColors.MarginLine,
    shadowColor: Color = ArtesanalColors.PaperShadow,
    onRequestFocus: () -> Unit = {},
    onContextMenuRequest: (Offset) -> Unit = {},
    onDismissContextMenu: () -> Unit = {}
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

    // Coordenadas raíz del documento y mapa de geometría de todos los párrafos visibles
    var sheetCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val geometryMap = remember { mutableMapOf<Int, ParagraphGeometry>() }

    // Traduce cualquier coordenada (x, y) del ratón sobre PaperSheet a TextPosition(párrafo, carácter)
    fun hitTest(pos: Offset): TextPosition {
        val entries = geometryMap.values.sortedBy { it.paragraphIndex }
        if (entries.isEmpty()) return TextPosition(0, 0)

        val first = entries.first()
        val last = entries.last()

        // Si el ratón arrastra por encima del primer renglón, ancla al inicio del documento
        if (pos.y < first.topY) {
            return TextPosition(first.paragraphIndex, 0)
        }
        // Si el ratón arrastra por debajo del último renglón, ancla al final del documento
        if (pos.y > last.bottomY) {
            return TextPosition(last.paragraphIndex, last.textLength)
        }

        // Buscar el párrafo que contiene pos.y, o el más cercano verticalmente (por ejemplo en el hueco entre páginas)
        val target = entries.firstOrNull { pos.y in it.topY..it.bottomY }
            ?: entries.minByOrNull { entry ->
                val midY = (entry.topY + entry.bottomY) * 0.5f
                abs(pos.y - midY)
            }
            ?: last

        val layout = target.layoutResult
        if (target.textLength == 0 || layout == null) {
            return TextPosition(target.paragraphIndex, 0)
        }

        val maxLocalY = (target.bottomY - target.topY - 1f).coerceAtLeast(0f)
        val localPos = Offset(
            x = pos.x - target.leftX,
            y = (pos.y - target.topY).coerceIn(0f, maxLocalY)
        )
        val offset = layout.getOffsetForPosition(localPos).coerceIn(0, target.textLength)
        return TextPosition(target.paragraphIndex, offset)
    }

    var lastClickTime by remember { mutableStateOf(0L) }
    var lastClickPos by remember { mutableStateOf(Offset.Zero) }
    var clickCount by remember { mutableStateOf(0) }
    val currentOnContextMenu by rememberUpdatedState(onContextMenuRequest)
    val currentOnDismissMenu by rememberUpdatedState(onDismissContextMenu)

    // Contenedor vertical unificado de páginas A4 con detector de gestos global
    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { sheetCoords = it }
            // Clic derecho nativo en Compose Desktop (awaitFirstDown solo escucha botón primario)
            .onPointerEvent(PointerEventType.Press) { event ->
                if (event.buttons.isSecondaryPressed) {
                    onRequestFocus()
                    val pos = event.changes.firstOrNull()?.position ?: return@onPointerEvent
                    val hit = hitTest(pos)
                    if (!editorState.hasSelection) {
                        editorState.moveCursor(hit.paragraphIndex, hit.offset, expandSelection = false)
                    }
                    val rootOffset = sheetCoords?.localToRoot(pos) ?: pos
                    currentOnContextMenu(rootOffset)
                    event.changes.forEach { it.consume() }
                }
            }
            .pointerInput(editorState) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (currentEvent.buttons.isSecondaryPressed) {
                        return@awaitEachGesture
                    }
                    onRequestFocus()
                    currentOnDismissMenu()
                    val startPos = hitTest(down.position)
                    val now = System.currentTimeMillis()
                    val isConsecutiveClick = (now - lastClickTime) < 400L &&
                        (down.position - lastClickPos).getDistance() < 35f

                    clickCount = if (isConsecutiveClick) ((clickCount % 3) + 1) else 1
                    lastClickTime = now
                    lastClickPos = down.position

                    val clickedParagraph = editorState.document.paragraphs.getOrNull(startPos.paragraphIndex)

                    when (clickCount) {
                        2 -> {
                            // Doble clic: seleccionar palabra completa
                            if (clickedParagraph != null && clickedParagraph.length > 0) {
                                val (wStart, wEnd) = clickedParagraph.getWordBoundariesAt(startPos.offset)
                                editorState.setSelectionRange(
                                    TextPosition(startPos.paragraphIndex, wStart),
                                    TextPosition(startPos.paragraphIndex, wEnd)
                                )
                            } else {
                                editorState.moveCursor(startPos.paragraphIndex, startPos.offset, expandSelection = false)
                            }
                        }
                        3 -> {
                            // Triple clic: seleccionar párrafo completo
                            if (clickedParagraph != null && clickedParagraph.length > 0) {
                                editorState.setSelectionRange(
                                    TextPosition(startPos.paragraphIndex, 0),
                                    TextPosition(startPos.paragraphIndex, clickedParagraph.length)
                                )
                            } else {
                                editorState.moveCursor(startPos.paragraphIndex, startPos.offset, expandSelection = false)
                            }
                        }
                        else -> {
                            // Clic simple: colocar cursor exacto y preparar arrastre libre en cualquier dirección
                            editorState.moveCursor(startPos.paragraphIndex, startPos.offset, expandSelection = false)
                        }
                    }

                    var hasDragged = false
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (change.pressed) {
                            val currentPos = hitTest(change.position)
                            val movedEnough = (change.position - down.position).getDistance() > 4f
                            if (hasDragged || (movedEnough && currentPos != startPos)) {
                                hasDragged = true
                                editorState.setSelectionRange(startPos, currentPos)
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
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
                shadowColor = shadowColor,
                sheetCoordsProvider = { sheetCoords },
                geometryMap = geometryMap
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
    shadowColor: Color = ArtesanalColors.PaperShadow,
    sheetCoordsProvider: () -> LayoutCoordinates?,
    geometryMap: MutableMap<Int, ParagraphGeometry>
) {
    // Geometría editorial de autor
    val marginX = 80.dp
    val contentTop = 70.dp
    val lineStep = 28.dp
    val baselineOffset = 22.dp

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

                // 2. Línea de margen vertical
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
                val sel = editorState.selection
                val isEmptySelected = item.paragraph.length == 0 &&
                    sel != null &&
                    !sel.isCollapsed &&
                    pIndex in sel.normalizedStart.paragraphIndex until sel.normalizedEnd.paragraphIndex

                ParagraphView(
                    paragraph = item.paragraph,
                    pIndex = pIndex,
                    isCursorHere = editorState.cursor.paragraphIndex == pIndex,
                    cursorOffset = editorState.cursor.offset,
                    caretAlpha = caretAlpha,
                    selectionRange = sel?.getParagraphRange(pIndex, item.paragraph.length),
                    isEmptyLineSelected = isEmptySelected,
                    hasGlobalSelection = editorState.hasSelection,
                    sheetCoordsProvider = sheetCoordsProvider,
                    geometryMap = geometryMap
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
    isEmptyLineSelected: Boolean,
    hasGlobalSelection: Boolean,
    sheetCoordsProvider: () -> LayoutCoordinates?,
    geometryMap: MutableMap<Int, ParagraphGeometry>
) {
    val textAlign = when (paragraph.alignment) {
        TextAlignment.LEFT -> TextAlign.Left
        TextAlignment.CENTER -> TextAlign.Center
        TextAlignment.RIGHT -> TextAlign.Right
        TextAlignment.JUSTIFY -> TextAlign.Justify
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    // Limpiar entrada de geometría si el párrafo desaparece del documento
    DisposableEffect(pIndex) {
        onDispose {
            geometryMap.remove(pIndex)
        }
    }

    // Mantener actualizada la longitud de texto en el mapa de geometría
    LaunchedEffect(pIndex, paragraph.length) {
        geometryMap.getOrPut(pIndex) { ParagraphGeometry(pIndex) }.textLength = paragraph.length
    }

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
            .onGloballyPositioned { coords ->
                val root = sheetCoordsProvider()
                if (root != null && root.isAttached && coords.isAttached) {
                    val topLeft = root.localPositionOf(coords, Offset.Zero)
                    val entry = geometryMap.getOrPut(pIndex) { ParagraphGeometry(pIndex) }
                    entry.leftX = topLeft.x
                    entry.topY = topLeft.y
                    entry.bottomY = topLeft.y + coords.size.height.toFloat()
                    entry.textLength = paragraph.length
                    entry.layoutResult = textLayoutResult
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
                if (isEmptyLineSelected) {
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(22.dp)
                            .background(ArtesanalColors.SelectionHighlight)
                    )
                }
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
                    geometryMap.getOrPut(pIndex) { ParagraphGeometry(pIndex) }.layoutResult = result
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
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
