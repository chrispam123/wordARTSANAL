package com.artesanal.word.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.layout.DocumentPage
import com.artesanal.word.core.layout.PageLayoutEngine
import com.artesanal.word.core.model.Document
import com.artesanal.word.io.DocumentPrinter
import com.artesanal.word.io.EditorialPageRenderer
import com.artesanal.word.ui.theme.ArtisticWorld
import com.artesanal.word.ui.theme.ArtisticWorlds
import java.awt.image.BufferedImage
import javax.print.PrintService

/**
 * Diálogo de impresión propio de wordARTESANAL: "Orden de Imprenta".
 * Incluye botón de lupa bajo demanda para inspeccionar la prueba de imprenta A4 real antes de imprimir.
 */
@Composable
fun ArtesanalPrintDialog(
    document: Document,
    world: ArtisticWorld,
    onDismiss: () -> Unit,
    onConfirmPrint: (PrintService?, Int, Int, Int, Boolean) -> Unit
) {
    val printers = remember { DocumentPrinter.listPrinters() }
    val defaultService = remember { DocumentPrinter.defaultPrinter() ?: printers.firstOrNull() }
    val pages = remember(document) { PageLayoutEngine.layout(document) }
    val totalPages = pages.size.coerceAtLeast(1)

    var selectedPrinter by remember { mutableStateOf(defaultService) }
    var isPrinterMenuOpen by remember { mutableStateOf(false) }
    var printAllPages by remember { mutableStateOf(true) }
    var fromPage by remember { mutableStateOf(1) }
    var toPage by remember { mutableStateOf(totalPages) }
    var copies by remember { mutableStateOf(1) }

    // Regla inteligente de numeración: apagada en 1 página, encendida en 2+ (ajustable en vivo)
    var includePageNumbers by remember(totalPages) { mutableStateOf(totalPages > 1) }

    // Prueba de imprenta bajo demanda (controlada por el botón circular de lupa)
    var showPreview by remember { mutableStateOf(false) }
    var previewPageIndex by remember { mutableStateOf(0) }

    val isDarkWorld = world.id == ArtisticWorlds.Mundo2_Sastreria.id
    val cardBg = if (isDarkWorld) Color(0xFF1A1619) else world.ticketBackground
    val cardInk = if (isDarkWorld) Color(0xFFF5EFE6) else world.inkPrimary
    val cardMuted = if (isDarkWorld) Color(0xFFA89E96) else world.inkMuted
    val cardBorder = if (isDarkWorld) world.panelBorder else world.ticketBorder
    val headerBg = if (isDarkWorld) world.ticketBackground else world.lapelBg
    val headerInk = if (isDarkWorld) Color(0xFF1A1416) else world.lapelText
    val accentBg = world.buttonActiveBg
    val accentText = world.buttonActiveText

    val cardShape = CubistJacketShape(chamferSize = 24.dp, cornerRadius = 3.dp)

    // Velo oscuro translúcido sobre el escritorio
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x880D0B0C))
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() }
            },
        contentAlignment = Alignment.Center
    ) {
        // Ficha "Orden de Imprenta" (compacta por defecto; despliega prueba A4 al pulsar la lupa)
        Column(
            modifier = Modifier
                .width(if (showPreview) 670.dp else 410.dp)
                .shadow(elevation = 20.dp, shape = cardShape, spotColor = Color(0x66000000))
                .clip(cardShape)
                .background(cardBg)
                .border(1.8.dp, cardBorder, cardShape)
                .pointerInput(Unit) {
                    detectTapGestures { }
                }
        ) {
            // 1. CABECERA DE TALLER (con botón circular de Lupa junto al ×)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(start = 28.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ORDEN DE IMPRENTA",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.4.sp,
                        color = headerInk
                    )
                    Text(
                        text = "TIRADA A4 · PAPEL BLANCO EDITORIAL",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.9.sp,
                        color = headerInk.copy(alpha = 0.72f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón circular de Lupa (Prueba de Imprenta bajo demanda)
                    MagnifierHeaderButton(
                        isActive = showPreview,
                        headerInk = headerInk,
                        activeBg = accentBg,
                        activeInk = accentText,
                        onClick = { showPreview = !showPreview }
                    )

                    // Botón cerrar modal
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(1.dp, headerInk.copy(alpha = 0.4f), CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures { onDismiss() }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "×",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = headerInk
                        )
                    }
                }
            }

            // 2. CUERPO DE LA ORDEN (+ Prueba de Imprenta desplegable a la derecha)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top
            ) {
                // COLUMNA IZQUIERDA: Controles de la Orden de Imprenta
                Column(
                    modifier = Modifier
                        .width(410.dp)
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // A. SELECTOR DE IMPRESORA
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "IMPRESORA DE DESTINO",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.1.sp,
                            color = cardMuted
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(3.dp))
                                .border(1.dp, cardBorder, RoundedCornerShape(3.dp))
                                .background(if (isDarkWorld) Color(0xFF231E22) else Color.White.copy(alpha = 0.35f))
                                .pointerInput(printers) {
                                    if (printers.isNotEmpty()) {
                                        detectTapGestures { isPrinterMenuOpen = !isPrinterMenuOpen }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedPrinter?.name ?: "No se encontraron impresoras instaladas",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cardInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isPrinterMenuOpen) "▲" else "▼",
                                    fontSize = 9.sp,
                                    color = cardMuted,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isPrinterMenuOpen && printers.isNotEmpty(),
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, cardBorder, RoundedCornerShape(3.dp))
                                    .background(if (isDarkWorld) Color(0xFF211C20) else cardBg)
                            ) {
                                printers.forEach { service ->
                                    val isChosen = service.name == selectedPrinter?.name
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (isChosen) accentBg else Color.Transparent)
                                            .pointerInput(service) {
                                                detectTapGestures {
                                                    selectedPrinter = service
                                                    isPrinterMenuOpen = false
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = service.name,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isChosen) accentText else cardInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // B. PÁGINAS Y COPIAS EN PARALELO
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.25f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PÁGINAS ($totalPages TOTAL)",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.1.sp,
                                color = cardMuted
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PrintOptionStamp(
                                    label = "TODAS",
                                    selected = printAllPages,
                                    accentBg = accentBg,
                                    accentText = accentText,
                                    inkColor = cardInk,
                                    borderColor = cardBorder,
                                    onClick = { printAllPages = true }
                                )
                                PrintOptionStamp(
                                    label = "RANGO",
                                    selected = !printAllPages,
                                    accentBg = accentBg,
                                    accentText = accentText,
                                    inkColor = cardInk,
                                    borderColor = cardBorder,
                                    onClick = { printAllPages = false }
                                )
                            }

                            if (!printAllPages) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CompactStepper(
                                        value = fromPage,
                                        inkColor = cardInk,
                                        ringColor = cardBorder,
                                        onDecrement = { if (fromPage > 1) fromPage-- },
                                        onIncrement = { if (fromPage < toPage) fromPage++ }
                                    )
                                    Text("a", fontSize = 10.sp, color = cardMuted)
                                    CompactStepper(
                                        value = toPage,
                                        inkColor = cardInk,
                                        ringColor = cardBorder,
                                        onDecrement = { if (toPage > fromPage) toPage-- },
                                        onIncrement = { if (toPage < totalPages) toPage++ }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "COPIAS",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.1.sp,
                                color = cardMuted
                            )

                            CompactStepper(
                                value = copies,
                                inkColor = cardInk,
                                ringColor = cardBorder,
                                onDecrement = { if (copies > 1) copies-- },
                                onIncrement = { if (copies < 99) copies++ }
                            )
                        }
                    }

                    // Línea de perforación horizontal
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .drawBehind {
                                val y = size.height / 2f
                                drawLine(
                                    color = world.perforationColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 4f), 0f)
                                )
                            }
                    )

                    // PIE DE CONFIRMACIÓN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pagesSummary = if (printAllPages) {
                            if (totalPages == 1) "1 hoja" else "$totalPages hojas"
                        } else {
                            "Págs. $fromPage–$toPage"
                        }
                        Text(
                            text = "$pagesSummary · ${if (copies == 1) "1 copia" else "$copies copias"}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = cardMuted
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .border(1.dp, cardBorder, RoundedCornerShape(3.dp))
                                    .pointerInput(Unit) {
                                        detectTapGestures { onDismiss() }
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "CANCELAR",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.8.sp,
                                    color = cardInk
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(accentBg)
                                    .pointerInput(selectedPrinter, copies, printAllPages, fromPage, toPage, includePageNumbers) {
                                        detectTapGestures {
                                            val start = if (printAllPages) 1 else fromPage
                                            val end = if (printAllPages) totalPages else toPage
                                            onConfirmPrint(selectedPrinter, copies, start, end, includePageNumbers)
                                        }
                                    }
                                    .padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "IMPRIMIR",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp,
                                    color = accentText
                                )
                            }
                        }
                    }
                }

                // COLUMNA DERECHA: PRUEBA DE IMPRENTA A4 DESPLEGABLE (Bajo demanda)
                AnimatedVisibility(
                    visible = showPreview,
                    enter = expandHorizontally() + fadeIn(),
                    exit = shrinkHorizontally() + fadeOut()
                ) {
                    Row(modifier = Modifier.width(260.dp).fillMaxHeight()) {
                        // Perforación vertical separadora
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .padding(vertical = 14.dp)
                                .drawBehind {
                                    val x = size.width / 2f
                                    drawLine(
                                        color = world.perforationColor,
                                        start = Offset(x, 0f),
                                        end = Offset(x, size.height),
                                        strokeWidth = 1.5f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 4f), 0f)
                                    )
                                }
                        )

                        val safeIdx = previewPageIndex.coerceIn(0, pages.lastIndex)
                        val previewPage = pages[safeIdx]
                        val previewBitmap = remember(document, safeIdx, includePageNumbers) {
                            renderPreviewBitmap(previewPage, includePageNumbers)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PRUEBA DE IMPRENTA",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.1.sp,
                                color = cardMuted
                            )

                            // Hoja A4 blanca real renderizada con EditorialPageRenderer
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = "Vista previa de página ${safeIdx + 1}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .width(168.dp)
                                    .aspectRatio(EditorialPageRenderer.A4_WIDTH_PT / EditorialPageRenderer.A4_HEIGHT_PT)
                                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(2.dp))
                                    .clip(RoundedCornerShape(2.dp))
                                    .border(0.8.dp, cardBorder, RoundedCornerShape(2.dp))
                            )

                            // Navegación entre páginas de la prueba
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (totalPages > 1) {
                                    MiniConcentricStepButton("‹", cardInk, cardBorder) {
                                        if (previewPageIndex > 0) previewPageIndex--
                                    }
                                }
                                Text(
                                    text = "PÁGINA ${safeIdx + 1} DE $totalPages",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.8.sp,
                                    color = cardMuted
                                )
                                if (totalPages > 1) {
                                    MiniConcentricStepButton("›", cardInk, cardBorder) {
                                        if (previewPageIndex < pages.lastIndex) previewPageIndex++
                                    }
                                }
                            }

                            // Selector circular concéntrico de numeración al pie (SÍ / NO)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "NUMERAR",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.9.sp,
                                    color = cardMuted
                                )
                                ConcentricToggleCircle(
                                    label = "SÍ",
                                    selected = includePageNumbers,
                                    inkColor = cardInk,
                                    ringColor = cardBorder,
                                    accentBg = accentBg,
                                    accentText = accentText,
                                    onClick = { includePageNumbers = true }
                                )
                                ConcentricToggleCircle(
                                    label = "NO",
                                    selected = !includePageNumbers,
                                    inkColor = cardInk,
                                    ringColor = cardBorder,
                                    accentBg = accentBg,
                                    accentText = accentText,
                                    onClick = { includePageNumbers = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renderiza una página A4 editorial real en un ImageBitmap nítido para la prueba de imprenta.
 */
private fun renderPreviewBitmap(page: DocumentPage, showPageNumbers: Boolean): ImageBitmap {
    val scale = 1.25f
    val w = (EditorialPageRenderer.A4_WIDTH_PT * scale).toInt()
    val h = (EditorialPageRenderer.A4_HEIGHT_PT * scale).toInt()
    val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
    val g2d = img.createGraphics()
    try {
        g2d.scale(scale.toDouble(), scale.toDouble())
        EditorialPageRenderer.renderPage(g2d, page, showPageNumbers = showPageNumbers)
    } finally {
        g2d.dispose()
    }
    return img.toComposeImageBitmap()
}

/**
 * Botón circular de Lupa dibujado en Skia (junto al botón × de la cabecera).
 */
@Composable
private fun MagnifierHeaderButton(
    isActive: Boolean,
    headerInk: Color,
    activeBg: Color,
    activeInk: Color,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val strokeColor = if (isActive) activeInk else headerInk

    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (isActive) activeBg else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isActive) activeBg else headerInk.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectTapGestures { currentOnClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(13.dp)) {
            val w = size.width
            val h = size.height
            val lensCenter = Offset(w * 0.42f, h * 0.42f)
            val lensRadius = w * 0.30f

            // Lente circular de la lupa
            drawCircle(
                color = strokeColor,
                radius = lensRadius,
                center = lensCenter,
                style = Stroke(width = 1.4f)
            )
            // Mango diagonal de la lupa
            drawLine(
                color = strokeColor,
                start = Offset(lensCenter.x + lensRadius * 0.72f, lensCenter.y + lensRadius * 0.72f),
                end = Offset(w * 0.88f, h * 0.88f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PrintOptionStamp(
    label: String,
    selected: Boolean,
    accentBg: Color,
    accentText: Color,
    inkColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    Box(
        modifier = Modifier
            .height(26.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) accentBg else Color.Transparent)
            .border(1.dp, if (selected) accentBg else borderColor, RoundedCornerShape(2.dp))
            .pointerInput(Unit) {
                detectTapGestures { currentOnClick() }
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.8.sp,
            color = if (selected) accentText else inkColor
        )
    }
}

@Composable
private fun CompactStepper(
    value: Int,
    inkColor: Color,
    ringColor: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val curDec by rememberUpdatedState(onDecrement)
    val curInc by rememberUpdatedState(onIncrement)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MiniConcentricStepButton("−", inkColor, ringColor) { curDec() }
        Text(
            text = "$value",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = inkColor
        )
        MiniConcentricStepButton("+", inkColor, ringColor) { curInc() }
    }
}

@Composable
private fun ConcentricToggleCircle(
    label: String,
    selected: Boolean,
    inkColor: Color,
    ringColor: Color,
    accentBg: Color,
    accentText: Color,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val outerRing = if (selected) accentText.copy(alpha = 0.85f) else ringColor
    val innerRing = if (selected) accentText.copy(alpha = 0.50f) else ringColor.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (selected) accentBg else Color.Transparent)
            .drawBehind {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = (size.minDimension / 2f) - 1.2f
                drawCircle(outerRing, r, c, style = Stroke(width = 1.4f))
                drawCircle(innerRing, r * 0.72f, c, style = Stroke(width = 0.9f))
            }
            .pointerInput(Unit) {
                detectTapGestures { currentOnClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = if (selected) accentText else inkColor
        )
    }
}

@Composable
private fun MiniConcentricStepButton(
    symbol: String,
    inkColor: Color,
    ringColor: Color,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .drawBehind {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = (size.minDimension / 2f) - 1f
                drawCircle(ringColor, r, c, style = Stroke(width = 1.3f))
                drawCircle(ringColor.copy(alpha = 0.45f), r * 0.72f, c, style = Stroke(width = 0.9f))
            }
            .pointerInput(Unit) {
                detectTapGestures { currentOnClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = inkColor
        )
    }
}
