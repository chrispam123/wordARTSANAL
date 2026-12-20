@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.artesanal.word.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.ui.theme.ArtisticWorld
import com.artesanal.word.ui.theme.ArtisticWorlds
import com.artesanal.word.ui.theme.drawQuillSilhouette

/**
 * Emblema discreto de archivo en la esquina superior izquierda (reemplaza la taza de Java).
 */
@Composable
fun WindowTitleBadge(
    fileName: String,
    isDirty: Boolean,
    world: ArtisticWorld,
    modifier: Modifier = Modifier
) {
    val isDarkWorkspace = world.id == ArtisticWorlds.Mundo2_Sastreria.id
    val textColor = if (isDarkWorkspace) Color(0xFFE6DDD2) else Color(0xFF3E3832)
    val mutedColor = if (isDarkWorkspace) Color(0xFF9C9188) else Color(0xFF7D7469)
    val dotColor = if (isDirty) world.stampDirtyText else world.stampSavedText

    Row(
        modifier = modifier.height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mini silueta orgánica de pluma de ave (idéntica al icono oficial)
        Canvas(modifier = Modifier.size(20.dp)) {
            drawQuillSilhouette(
                inkColor = textColor.copy(alpha = 0.90f),
                cutoutColor = world.workspaceBackground,
                showFlourish = true
            )
        }

        Text(
            text = fileName,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.4.sp,
            color = textColor
        )

        if (isDirty) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        } else {
            Text(
                text = "·",
                fontSize = 11.sp,
                color = mutedColor
            )
        }
    }
}

/**
 * Controles minimalistas de ventana (Minimizar, Maximizar/Restaurar, Cerrar)
 * fundidos directamente en el espacio del escritorio sin barra blanca de Windows.
 */
@Composable
fun WindowControlButtons(
    world: ArtisticWorld,
    isMaximized: Boolean,
    isZenMode: Boolean,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkWorkspace = world.id == ArtisticWorlds.Mundo2_Sastreria.id
    val baseInk = if (isDarkWorkspace) Color(0xFFEBE4DC) else Color(0xFF2B2723)
    val baseAlpha = if (isZenMode) 0.30f else 0.72f
    val hoverBg = if (isDarkWorkspace) Color(0x26FFFFFF) else Color(0x16000000)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimizar
        WindowIconButton(
            inkColor = baseInk,
            baseAlpha = baseAlpha,
            hoverBackground = hoverBg,
            hoverInkColor = baseInk,
            onClick = onMinimize
        ) { color ->
            val y = size.height * 0.52f
            val pad = size.width * 0.30f
            drawLine(
                color = color,
                start = Offset(pad, y),
                end = Offset(size.width - pad, y),
                strokeWidth = 1.4f
            )
        }

        // Maximizar / Restaurar
        WindowIconButton(
            inkColor = baseInk,
            baseAlpha = baseAlpha,
            hoverBackground = hoverBg,
            hoverInkColor = baseInk,
            onClick = onToggleMaximize
        ) { color ->
            val pad = size.width * 0.31f
            val boxSize = size.width - pad * 2f
            if (isMaximized) {
                // Doble cuadrado sutil de restaurar
                val small = boxSize * 0.80f
                drawRect(
                    color = color,
                    topLeft = Offset(pad + boxSize * 0.20f, pad),
                    size = Size(small, small),
                    style = Stroke(width = 1.2f)
                )
                drawRect(
                    color = color,
                    topLeft = Offset(pad, pad + boxSize * 0.20f),
                    size = Size(small, small),
                    style = Stroke(width = 1.3f)
                )
            } else {
                drawRect(
                    color = color,
                    topLeft = Offset(pad, pad),
                    size = Size(boxSize, boxSize),
                    style = Stroke(width = 1.3f)
                )
            }
        }

        // Cerrar (con acento carmín artesanal al pasar el ratón)
        WindowIconButton(
            inkColor = baseInk,
            baseAlpha = baseAlpha,
            hoverBackground = Color(0xFFB83226),
            hoverInkColor = Color(0xFFFFF8F6),
            onClick = onClose
        ) { color ->
            val pad = size.width * 0.32f
            drawLine(
                color = color,
                start = Offset(pad, pad),
                end = Offset(size.width - pad, size.height - pad),
                strokeWidth = 1.4f
            )
            drawLine(
                color = color,
                start = Offset(size.width - pad, pad),
                end = Offset(pad, size.height - pad),
                strokeWidth = 1.4f
            )
        }
    }
}

@Composable
private fun WindowIconButton(
    inkColor: Color,
    baseAlpha: Float,
    hoverBackground: Color,
    hoverInkColor: Color,
    onClick: () -> Unit,
    drawIcon: androidx.compose.ui.graphics.drawscope.DrawScope.(Color) -> Unit
) {
    var isHovered by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)

    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isHovered) hoverBackground else Color.Transparent)
            .onPointerEvent(PointerEventType.Enter) { isHovered = true }
            .onPointerEvent(PointerEventType.Exit) { isHovered = false }
            .pointerInput(Unit) {
                detectTapGestures { currentOnClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        val activeColor = if (isHovered) hoverInkColor else inkColor.copy(alpha = baseAlpha)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIcon(activeColor)
        }
    }
}
