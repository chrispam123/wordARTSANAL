@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.artesanal.word.ui.components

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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.ui.theme.ArtisticWorld
import com.artesanal.word.ui.theme.ArtisticWorlds
import kotlin.math.roundToInt

/**
 * Menú contextual artesanal de clic derecho sobre el papel.
 * Ficha flotante traslúcida (opacidad calibrada ~89 %) con esquinas de guillotina (2dp),
 * filetes finos y paleta del Mundo Artístico activo.
 */
@Composable
fun ArtesanalContextMenu(
    anchorOffset: Offset,
    containerSize: IntSize,
    world: ArtisticWorld,
    hasSelection: Boolean,
    canPaste: Boolean,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onSelectAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val menuWidthDp = 128.dp
    val estimatedHeightDp = 104.dp
    val menuWidthPx = with(density) { menuWidthDp.toPx() }
    val menuHeightPx = with(density) { estimatedHeightDp.toPx() }
    val marginPx = with(density) { 10.dp.toPx() }

    // Ajustar coordenadas para que la ficha nunca se corte en los bordes de la ventana
    val clampedX = anchorOffset.x
        .coerceIn(marginPx, (containerSize.width - menuWidthPx - marginPx).coerceAtLeast(marginPx))
    val clampedY = anchorOffset.y
        .coerceIn(marginPx, (containerSize.height - menuHeightPx - marginPx).coerceAtLeast(marginPx))

    val isDarkWorld = world.id == ArtisticWorlds.Mundo2_Sastreria.id
    // Colores puros dentro de una capa unificada al 80 % de opacidad (fondo + borde + texto + filete)
    val surfaceColor = if (isDarkWorld) Color(0xFF1A1619) else world.ticketBackground
    val borderColor = if (isDarkWorld) world.panelBorder else world.ticketBorder
    val inkColor = if (isDarkWorld) Color(0xFFF5EFE6) else world.inkPrimary
    val hoverBg = if (isDarkWorld) world.ticketBackground.copy(alpha = 0.24f) else world.pressedTint
    val shape = RoundedCornerShape(2.dp)

    // Capa invisible para cerrar al hacer clic fuera de la ficha
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() }
            }
    ) {
        Column(
            modifier = Modifier
                .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                .width(menuWidthDp)
                .graphicsLayer { alpha = 0.80f }
                .clip(shape)
                .background(surfaceColor)
                .border(1.dp, borderColor, shape)
                .pointerInput(Unit) {
                    detectTapGestures { }
                }
                .padding(vertical = 3.dp)
        ) {
            ContextMenuRow(
                label = "CORTAR",
                enabled = hasSelection,
                inkColor = inkColor,
                hoverBg = hoverBg,
                onClick = {
                    onCut()
                    onDismiss()
                }
            )

            ContextMenuRow(
                label = "COPIAR",
                enabled = hasSelection,
                inkColor = inkColor,
                hoverBg = hoverBg,
                onClick = {
                    onCopy()
                    onDismiss()
                }
            )

            ContextMenuRow(
                label = "PEGAR",
                enabled = canPaste,
                inkColor = inkColor,
                hoverBg = hoverBg,
                onClick = {
                    onPaste()
                    onDismiss()
                }
            )

            // Filete punteado de separación editorial
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    .height(1.dp)
                    .drawBehind {
                        drawLine(
                            color = world.perforationColor.copy(alpha = 0.75f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 3f), 0f)
                        )
                    }
            )

            ContextMenuRow(
                label = "SELECCIONAR TODO",
                enabled = true,
                inkColor = inkColor,
                hoverBg = hoverBg,
                onClick = {
                    onSelectAll()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    enabled: Boolean,
    inkColor: Color,
    hoverBg: Color,
    onClick: () -> Unit
) {
    var isHovered by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHovered && enabled) hoverBg else Color.Transparent)
            .onPointerEvent(PointerEventType.Enter) { isHovered = true }
            .onPointerEvent(PointerEventType.Exit) { isHovered = false }
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures { currentOnClick() }
                }
            }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.7.sp,
            color = if (enabled) inkColor else inkColor.copy(alpha = 0.36f)
        )
    }
}
