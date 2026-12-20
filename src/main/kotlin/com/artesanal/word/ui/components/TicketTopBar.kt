package com.artesanal.word.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.ui.theme.ArtisticWorld
import com.artesanal.word.ui.theme.ArtisticWorlds

/**
 * Barra superior con diseño de billete o pase de embarque editorial.
 * Recibe el mundo artístico activo para dinamismo cromático en tiempo real.
 */
@Composable
fun TicketTopBar(
    world: ArtisticWorld = ArtisticWorlds.Mundo1_Ferroviario,
    isDirty: Boolean = false,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onNew: () -> Unit = {},
    onOpen: () -> Unit = {},
    onSave: () -> Unit = {},
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onPrint: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ticketShape = TicketShape(cornerRadius = 2.dp, notchRadius = 8.dp)

    Row(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = ticketShape, spotColor = world.shadowColor)
            .clip(ticketShape)
            .background(world.ticketBackground)
            .border(1.dp, world.ticketBorder, ticketShape)
            .padding(start = 28.dp, end = 28.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Ficha técnica / Número de serie de imprenta
        Column(
            modifier = Modifier.padding(end = 4.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Nº 012748",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp,
                color = world.inkPrimary
            )
            Text(
                text = "TALLER DE AUTOR",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp,
                color = world.inkMuted
            )
        }

        // Divisor vertical sutil de tinta
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(22.dp)
                .background(world.ticketBorder)
        )

        // 2. Acciones de Documento
        TicketButton(
            label = "+ NUEVO",
            world = world,
            onClick = onNew
        )

        TicketButton(
            label = "↗ ABRIR",
            world = world,
            onClick = onOpen
        )

        SaveTicketStamp(
            world = world,
            isDirty = isDirty,
            onClick = onSave
        )

        // 3. Línea de perforación de desglose (troquel técnico vertical)
        PerforationDivider(color = world.perforationColor)

        // 4. Talón de control: Historial
        HistoryRoundButton(
            label = "↶",
            world = world,
            enabled = canUndo,
            onClick = onUndo
        )

        HistoryRoundButton(
            label = "↷",
            world = world,
            enabled = canRedo,
            onClick = onRedo
        )

        // 5. Línea de perforación de desglose para salida editorial
        PerforationDivider(color = world.perforationColor)

        // 6. Salida editorial: Imprimir y Exportar PDF (solo iconos)
        PrinterRoundButton(
            world = world,
            onClick = onPrint
        )

        PdfExportRoundButton(
            world = world,
            onClick = onExportPdf
        )
    }
}

@Composable
private fun PerforationDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(14.dp)
            .height(26.dp)
            .drawBehind {
                val x = size.width / 2f
                drawLine(
                    color = color,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 3.5f), 0f)
                )
            }
    )
}

@Composable
private fun TicketButton(
    label: String,
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(2.dp))
            .border(1.dp, world.buttonBorder, RoundedCornerShape(2.dp))
            .background(if (isPressed) world.pressedTint else world.buttonBackground)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { currentOnClick() }
                )
            }
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = world.inkPrimary
        )
    }
}

@Composable
private fun SaveTicketStamp(
    world: ArtisticWorld,
    isDirty: Boolean,
    onClick: () -> Unit
) {
    val stampColor = if (isDirty) world.stampDirtyText else world.stampSavedText
    val stampBg = if (isDirty) world.stampDirtyBg else world.stampSavedBg
    val stampBorder = if (isDirty) world.stampDirtyBorder else world.stampSavedBorder
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(3.dp))
            .border(
                width = if (isDirty) 1.5.dp else 1.dp,
                color = stampBorder,
                shape = RoundedCornerShape(3.dp)
            )
            .background(if (isPressed) stampColor.copy(alpha = 0.22f) else stampBg)
            .pointerInput(isDirty) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { currentOnClick() }
                )
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(stampColor)
        )

        Text(
            text = if (isDirty) "GUARDAR" else "GUARDADO",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = stampColor
        )
    }
}

@Composable
private fun HistoryRoundButton(
    label: String,
    world: ArtisticWorld,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (enabled) world.inkPrimary else world.inkMuted.copy(alpha = 0.4f)
    val borderColor = if (enabled) world.buttonBorder else world.buttonBorder.copy(alpha = 0.35f)
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, borderColor, CircleShape)
            .background(if (isPressed && enabled) world.pressedTint else world.buttonBackground)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = { currentOnClick() }
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

/**
 * Botón circular de Imprimir con silueta vectorial clásica de impresora (solo icono).
 */
@Composable
private fun PrinterRoundButton(
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    val ink = world.inkPrimary

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, world.buttonBorder, CircleShape)
            .background(if (isPressed) world.pressedTint else world.buttonBackground)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { currentOnClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 1.35f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // 1. Bandeja superior de papel
            val topTray = Path().apply {
                moveTo(w * 0.30f, h * 0.25f)
                lineTo(w * 0.34f, h * 0.10f)
                lineTo(w * 0.66f, h * 0.10f)
                lineTo(w * 0.70f, h * 0.25f)
            }
            drawPath(topTray, ink, style = stroke)

            // 2. Capó curvo superior de la impresora
            val hood = Path().apply {
                moveTo(w * 0.12f, h * 0.44f)
                quadraticTo(w * 0.14f, h * 0.27f, w * 0.26f, h * 0.25f)
                lineTo(w * 0.74f, h * 0.25f)
                quadraticTo(w * 0.86f, h * 0.27f, w * 0.88f, h * 0.44f)
            }
            drawPath(hood, ink, style = stroke)

            // Línea de detalle horizontal en el capó
            drawLine(
                color = ink,
                start = Offset(w * 0.30f, h * 0.34f),
                end = Offset(w * 0.70f, h * 0.34f),
                strokeWidth = 1.1f,
                cap = StrokeCap.Round
            )

            // 3. Cuerpo principal de la impresora
            val body = Path().apply {
                moveTo(w * 0.12f, h * 0.44f)
                lineTo(w * 0.88f, h * 0.44f)
                lineTo(w * 0.88f, h * 0.65f)
                quadraticTo(w * 0.88f, h * 0.72f, w * 0.80f, h * 0.72f)
                lineTo(w * 0.71f, h * 0.72f)
                moveTo(w * 0.29f, h * 0.72f)
                lineTo(w * 0.20f, h * 0.72f)
                quadraticTo(w * 0.12f, h * 0.72f, w * 0.12f, h * 0.65f)
                lineTo(w * 0.12f, h * 0.44f)
            }
            drawPath(body, ink, style = stroke)

            // 4. Ranura de salida + hoja saliendo en perspectiva trapezoidal
            drawRoundRect(
                color = ink,
                topLeft = Offset(w * 0.29f, h * 0.56f),
                size = Size(w * 0.42f, h * 0.08f),
                cornerRadius = CornerRadius(2f, 2f),
                style = Stroke(width = 1.2f)
            )
            val sheetOut = Path().apply {
                moveTo(w * 0.33f, h * 0.64f)
                lineTo(w * 0.26f, h * 0.90f)
                lineTo(w * 0.74f, h * 0.90f)
                lineTo(w * 0.67f, h * 0.64f)
            }
            drawPath(sheetOut, ink, style = stroke)

            // Pequeño reflejo lateral en la hoja impresa
            drawLine(
                color = ink,
                start = Offset(w * 0.37f, h * 0.70f),
                end = Offset(w * 0.34f, h * 0.82f),
                strokeWidth = 1.0f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Botón circular de Exportar PDF con icono de hoja doblada, etiqueta PDF y flecha hacia abajo (solo icono).
 */
@Composable
private fun PdfExportRoundButton(
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    val ink = world.inkPrimary
    val bgText = world.ticketBackground

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, world.buttonBorder, CircleShape)
            .background(if (isPressed) world.pressedTint else world.buttonBackground)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { currentOnClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(17.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = 1.25f, cap = StrokeCap.Round, join = StrokeJoin.Round)

                // 1. Contorno de hoja con esquina superior derecha doblada (dog-ear)
                val docOutline = Path().apply {
                    moveTo(w * 0.24f, h * 0.26f)
                    lineTo(w * 0.24f, h * 0.12f)
                    quadraticTo(w * 0.24f, h * 0.06f, w * 0.31f, h * 0.06f)
                    lineTo(w * 0.62f, h * 0.06f)
                    lineTo(w * 0.84f, h * 0.26f)
                    lineTo(w * 0.84f, h * 0.72f)
                    quadraticTo(w * 0.84f, h * 0.79f, w * 0.76f, h * 0.79f)
                    lineTo(w * 0.64f, h * 0.79f)
                    moveTo(w * 0.36f, h * 0.79f)
                    lineTo(w * 0.31f, h * 0.79f)
                    quadraticTo(w * 0.24f, h * 0.79f, w * 0.24f, h * 0.72f)
                    lineTo(w * 0.24f, h * 0.56f)
                }
                drawPath(docOutline, ink, style = stroke)

                // Pliegue curvo de la esquina superior derecha
                val fold = Path().apply {
                    moveTo(w * 0.62f, h * 0.06f)
                    quadraticTo(w * 0.64f, h * 0.26f, w * 0.84f, h * 0.26f)
                }
                drawPath(fold, ink, style = stroke)

                // 2. Cartela sólida "PDF" sobresaliendo por el borde izquierdo
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(w * 0.04f, h * 0.29f),
                    size = Size(w * 0.54f, h * 0.25f),
                    cornerRadius = CornerRadius(1.5f, 1.5f)
                )

                // 3. Flecha sólida de descarga hacia abajo en la base
                val arrow = Path().apply {
                    moveTo(w * 0.44f, h * 0.62f)
                    lineTo(w * 0.56f, h * 0.62f)
                    lineTo(w * 0.56f, h * 0.78f)
                    lineTo(w * 0.69f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.96f)
                    lineTo(w * 0.31f, h * 0.78f)
                    lineTo(w * 0.44f, h * 0.78f)
                    close()
                }
                drawPath(arrow, ink)
            }

            // Micro-etiqueta "PDF" nítida dentro de la cartela izquierda
            Text(
                text = "PDF",
                fontSize = 4.6.sp,
                lineHeight = 5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = bgText,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 1.dp, top = 4.5.dp)
            )
        }
    }
}
