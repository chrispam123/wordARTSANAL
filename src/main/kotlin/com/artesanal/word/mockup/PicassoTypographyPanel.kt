package com.artesanal.word.mockup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.ArtesanalFont
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.ui.theme.FontRegistry

/**
 * Forma geométrica cubista compacta: Chaqueta con corte diagonal (chamfer) en la esquina superior izquierda.
 */
class CubistJacketShape(
    private val chamferSize: Dp = 29.dp,
    private val cornerRadius: Dp = 2.dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cut = with(density) { chamferSize.toPx() }
        val cr = with(density) { cornerRadius.toPx() }
        val w = size.width
        val h = size.height

        val path = Path().apply {
            reset()
            moveTo(cut, 0f)
            lineTo(w - cr, 0f)
            quadraticTo(w, 0f, w, cr)
            lineTo(w, h - cr)
            quadraticTo(w, h, w - cr, h)
            lineTo(cr, h)
            quadraticTo(0f, h, 0f, h - cr)
            lineTo(0f, cut)
            lineTo(cut, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Escultura tipográfica cubista inspirada en el "Retrato de Dora Maar con Chaqueta Marinera" (1937).
 * Reducido un 20% en escala total y con ajuste fino de tamaño de 1 en 1 pt.
 */
@Composable
fun PicassoTypographyPanel(
    editorState: EditorState,
    world: ArtisticWorld,
    modifier: Modifier = Modifier
) {
    val activeStyle = editorState.activeStyle
    val currentFont = activeStyle.font
    val currentSize = activeStyle.fontSizeSp
    val isBold = activeStyle.isBold
    val isItalic = activeStyle.isItalic
    val isUnderline = activeStyle.isUnderline
    val currentAlignment = editorState.currentParagraphAlignment

    var isFontListExpanded by remember { mutableStateOf(false) }

    val breastplateBlack = Color(0xFF141316)
    val jacketShape = CubistJacketShape(chamferSize = 29.dp, cornerRadius = 2.dp)

    Column(
        modifier = modifier
            .width(190.dp) // Reducido un 20% (de 238dp a 190dp)
            .shadow(elevation = 12.dp, shape = jacketShape, spotColor = world.shadowColor)
            .clip(jacketShape)
            .background(breastplateBlack)
            .border(1.8.dp, world.panelBorder, jacketShape)
    ) {
        // =========================================================================
        // 1. SOLAPAS TRIANGULARES ASIMÉTRICAS CUBISTAS (Escote superior a 68dp)
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp) // Reducido un 20% (de 84dp a 68dp)
                .background(Color(0xFF242228))
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val cut = 29.dp.toPx()

                    // 1. Ala triangular derecha
                    val rightLapelPath = Path().apply {
                        moveTo(w * 0.40f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h)
                        lineTo(w * 0.48f, h)
                        close()
                    }
                    drawPath(rightLapelPath, world.lapelBg.copy(alpha = 0.85f))
                    drawPath(rightLapelPath, world.panelBorder, style = Stroke(width = 2.2f))

                    // 2. Ala triangular izquierda con corte diagonal
                    val leftLapelPath = Path().apply {
                        moveTo(cut, 0f)
                        lineTo(w * 0.65f, 0f)
                        lineTo(w * 0.38f, h)
                        lineTo(0f, h * 0.75f)
                        lineTo(0f, cut)
                        close()
                    }
                    drawPath(leftLapelPath, world.lapelBg)
                    drawPath(leftLapelPath, world.panelBorder, style = Stroke(width = 2.5f))

                    // 3. Pequeño broche emblemático en la solapa izquierda
                    val broochCenter = Offset(w * 0.28f, h * 0.45f)
                    drawCircle(
                        color = world.lapelText,
                        radius = 3.2f,
                        center = broochCenter
                    )
                    drawLine(
                        color = world.lapelText,
                        start = Offset(broochCenter.x - 5f, broochCenter.y + 3f),
                        end = Offset(broochCenter.x + 6f, broochCenter.y - 4f),
                        strokeWidth = 1.5f
                    )

                    // Línea horizontal que sella el cuello con la pechera
                    drawLine(
                        color = world.panelBorder,
                        start = Offset(0f, h),
                        end = Offset(w, h),
                        strokeWidth = 2.5f
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { isFontListExpanded = !isFontListExpanded }
                }
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentFont.displayName,
                    fontFamily = FontRegistry.getFontFamily(currentFont),
                    fontSize = 12.5.sp, // Calibrado
                    fontWeight = FontWeight.Bold,
                    color = world.lapelText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "TIPOGRAFÍA",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        color = world.lapelText.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (isFontListExpanded) "▲" else "▼",
                        fontSize = 7.sp,
                        color = world.lapelText
                    )
                }
            }
        }

        // Desplegable de familias de fuentes cubistas
        AnimatedVisibility(
            visible = isFontListExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1C1A1E))
                    .border(1.dp, world.panelBorder)
            ) {
                ArtesanalFont.entries.forEach { font ->
                    val isSelected = font == currentFont
                    val fontFam = FontRegistry.getFontFamily(font)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) world.buttonActiveBg else Color.Transparent)
                            .pointerInput(font) {
                                detectTapGestures {
                                    editorState.setFont(font)
                                    isFontListExpanded = false
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = font.displayName,
                            fontFamily = fontFam,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) world.buttonActiveText else Color(0xFFF2ECE6)
                        )
                    }
                }
            }
        }

        // =========================================================================
        // 2. PECHERA MARINERA NEGRA (Proporciones reducidas un 20%)
        // =========================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp), // Espaciado compacto
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HILERA 1: Botones de cuerpo [A-] y [A+] con aumento fino de 1 en 1 pt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicassoNavalButton(
                    label = "A-",
                    world = world,
                    isActive = false,
                    onClick = { editorState.decreaseFontSize(1f) } // Aumento de 1 en 1 pt
                )

                // Dial central de medición de sastre
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${currentSize.toInt()}",
                        fontSize = 19.sp, // Calibrado
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFF5EFE6)
                    )
                    Text(
                        text = "PUNTOS",
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        color = world.buttonRingOuter
                    )
                }

                PicassoNavalButton(
                    label = "A+",
                    world = world,
                    isActive = false,
                    onClick = { editorState.increaseFontSize(1f) } // Aumento de 1 en 1 pt
                )
            }

            // Filete divisor de la chaqueta
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(1.dp)
                    .background(world.buttonRingOuter.copy(alpha = 0.35f))
            )

            // HILERA 2: Botones de énfasis militar [B] Negrita y [I] Cursiva
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicassoNavalButton(
                    label = "B",
                    world = world,
                    isActive = isBold,
                    onClick = { editorState.toggleBold() }
                )

                // Motivo concéntrico decorativo central
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .border(1.dp, world.buttonRingOuter.copy(alpha = 0.6f), CircleShape)
                )

                PicassoNavalButton(
                    label = "I",
                    world = world,
                    isActive = isItalic,
                    fontStyle = FontStyle.Italic,
                    onClick = { editorState.toggleItalic() }
                )
            }

            // Filete divisor de la chaqueta
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(1.dp)
                    .background(world.buttonRingOuter.copy(alpha = 0.35f))
            )

            // HILERA 3: Subrayado [U] y Alineación cíclica (Izq -> Centro -> Der -> Izq)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicassoNavalButton(
                    label = "U",
                    world = world,
                    isActive = isUnderline,
                    textDecoration = TextDecoration.Underline,
                    onClick = { editorState.toggleUnderline() }
                )

                Text(
                    text = "◆",
                    fontSize = 9.sp,
                    color = world.buttonRingOuter.copy(alpha = 0.45f)
                )

                PicassoAlignmentButton(
                    alignment = currentAlignment,
                    world = world,
                    onClick = { editorState.cycleParagraphAlignment() }
                )
            }
        }
    }
}

/**
 * Botón naval concéntrico compacto (38dp).
 */
@Composable
private fun PicassoNavalButton(
    label: String,
    world: ArtisticWorld,
    isActive: Boolean,
    fontStyle: FontStyle = FontStyle.Normal,
    textDecoration: TextDecoration = TextDecoration.None,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    val ringOuterColor = if (isActive) world.buttonActiveRing else world.buttonRingOuter
    val ringInnerColor = if (isActive) world.buttonActiveRing.copy(alpha = 0.85f) else world.buttonRingInner
    val bgColor = if (isActive) world.buttonActiveBg else if (isPressed) Color(0xFF28252C) else Color(0xFF1C1A1E)
    val textColor = if (isActive) world.buttonActiveText else Color(0xFFF5EFE6)

    Box(
        modifier = Modifier
            .size(38.dp) // Reducido un 20% (de 48dp a 38dp)
            .clip(CircleShape)
            .background(bgColor)
            .drawBehind {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = (size.minDimension / 2f) - 1.5f
                val innerRadius = outerRadius * 0.70f

                // Anillo exterior con trazo calibrado a 1.8f
                drawCircle(
                    color = ringOuterColor,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 1.8f)
                )

                // Anillo concéntrico interior a 1.2f
                drawCircle(
                    color = ringInnerColor,
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 1.2f)
                )
            }
            .pointerInput(isActive) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp, // Calibrado
            fontWeight = FontWeight.Bold,
            fontStyle = fontStyle,
            textDecoration = textDecoration,
            color = textColor
        )
    }
}

/**
 * Botón naval de alineación cíclica dibujado en Skia (Izquierda -> Centro -> Derecha -> Izquierda).
 * Dibuja 4 filetes tipográficos nítidos que reflejan visualmente el estado real del párrafo.
 */
@Composable
private fun PicassoAlignmentButton(
    alignment: TextAlignment,
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val isActive = alignment != TextAlignment.LEFT

    val ringOuterColor = if (isActive) world.buttonActiveRing else world.buttonRingOuter
    val ringInnerColor = if (isActive) world.buttonActiveRing.copy(alpha = 0.85f) else world.buttonRingInner
    val bgColor = if (isActive) world.buttonActiveBg else if (isPressed) Color(0xFF28252C) else Color(0xFF1C1A1E)
    val inkColor = if (isActive) world.buttonActiveText else Color(0xFFF5EFE6)

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .drawBehind {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = (size.minDimension / 2f) - 1.5f
                val innerRadius = outerRadius * 0.70f

                drawCircle(
                    color = ringOuterColor,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 1.8f)
                )
                drawCircle(
                    color = ringInnerColor,
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 1.2f)
                )

                // 4 líneas horizontales representando la alineación activa
                val fullW = size.width * 0.38f
                val leftEdge = center.x - fullW / 2f
                val rightEdge = center.x + fullW / 2f
                val lineFractions = when (alignment) {
                    TextAlignment.LEFT -> listOf(1.0f, 0.70f, 0.90f, 0.55f)
                    TextAlignment.CENTER -> listOf(1.0f, 0.65f, 0.90f, 0.55f)
                    TextAlignment.RIGHT -> listOf(1.0f, 0.70f, 0.90f, 0.55f)
                    TextAlignment.JUSTIFY -> listOf(1.0f, 1.0f, 1.0f, 1.0f)
                }
                val startY = center.y - 5.4f
                val stepY = 3.6f

                lineFractions.forEachIndexed { idx, frac ->
                    val y = startY + idx * stepY
                    val lineW = fullW * frac
                    val xStart = when (alignment) {
                        TextAlignment.LEFT, TextAlignment.JUSTIFY -> leftEdge
                        TextAlignment.CENTER -> center.x - lineW / 2f
                        TextAlignment.RIGHT -> rightEdge - lineW
                    }
                    drawLine(
                        color = inkColor,
                        start = Offset(xStart, y),
                        end = Offset(xStart + lineW, y),
                        strokeWidth = 1.6f
                    )
                }
            }
            .pointerInput(alignment) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            }
    )
}
