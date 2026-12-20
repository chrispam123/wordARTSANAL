package com.artesanal.word.mockup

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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Barra superior con diseño de billete o pase de embarque editorial (Mockup).
 * Recibe el tema de mundo artístico activo para dinamismo cromático en tiempo real.
 */
@Composable
fun MockupTopBar(
    world: ArtisticWorld = ArtisticWorlds.Mundo1_Ferroviario,
    isDirty: Boolean = false,
    canUndo: Boolean = true,
    canRedo: Boolean = false,
    onNew: () -> Unit = {},
    onOpen: () -> Unit = {},
    onSave: () -> Unit = {},
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Esquinas rectas de 2dp (corte de guillotina) y muescas laterales troqueladas de 8dp
    val ticketShape = TicketShape(cornerRadius = 2.dp, notchRadius = 8.dp)

    Row(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = ticketShape, spotColor = world.shadowColor)
            .clip(ticketShape)
            .background(world.ticketBackground)
            .border(1.dp, world.ticketBorder, ticketShape)
            // Espaciado generoso para que las muescas laterales no ahoguen el contenido
            .padding(start = 28.dp, end = 28.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Ficha técnica / Número de serie de imprenta a la izquierda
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

        // 2. Acciones de Documento (Impresas directamente sobre el billete)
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

        // Botón GUARDAR con Sello de Caucho Dinámico
        SaveTicketStamp(
            world = world,
            isDirty = isDirty,
            onClick = onSave
        )

        // 3. Línea de perforación de desglose (troquel técnico vertical)
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(26.dp)
                .drawBehind {
                    val x = size.width / 2f
                    drawLine(
                        color = world.perforationColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 3.5f), 0f)
                    )
                }
        )

        // 4. Talón de control: Historial integrado en la cartulina
        HistoryRoundButton(
            label = "↶",
            tooltip = "Deshacer",
            world = world,
            enabled = canUndo,
            onClick = onUndo
        )

        HistoryRoundButton(
            label = "↷",
            tooltip = "Rehacer",
            world = world,
            enabled = canRedo,
            onClick = onRedo
        )
    }
}

/**
 * Botón integrado en la cartulina con filete tipográfico.
 */
@Composable
private fun TicketButton(
    label: String,
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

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
                    onTap = { onClick() }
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

/**
 * Sello de caucho de guardado inspirado en timbres postales y sellos de revisor.
 */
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
                    onTap = { onClick() }
                )
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Círculo de sello de tinta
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

/**
 * Botón circular de tránsito para historial (Deshacer / Rehacer).
 */
@Composable
private fun HistoryRoundButton(
    label: String,
    tooltip: String,
    world: ArtisticWorld,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (enabled) world.inkPrimary else world.inkMuted.copy(alpha = 0.4f)
    val borderColor = if (enabled) world.buttonBorder else world.buttonBorder.copy(alpha = 0.35f)
    var isPressed by remember { mutableStateOf(false) }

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
                        onTap = { onClick() }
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
