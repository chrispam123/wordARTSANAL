package com.artesanal.word.ui.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Forma de billete o boleto de imprenta artesanal con esquinas rectas de guillotina
 * y muescas semicirculares de picadora de revisor (notches) en los extremos laterales.
 */
class TicketShape(
    private val cornerRadius: Dp = 2.dp,
    private val notchRadius: Dp = 8.dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cr = with(density) { cornerRadius.toPx() }
        val nr = with(density) { notchRadius.toPx() }
        val path = Path().apply {
            reset()
            val w = size.width
            val h = size.height
            val midY = h / 2f

            moveTo(0f, cr)
            if (cr > 0f) quadraticTo(0f, 0f, cr, 0f) else lineTo(0f, 0f)

            lineTo(w - cr, 0f)
            if (cr > 0f) quadraticTo(w, 0f, w, cr) else lineTo(w, 0f)

            lineTo(w, midY - nr)
            arcTo(
                rect = Rect(w - nr, midY - nr, w + nr, midY + nr),
                startAngleDegrees = 270f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            lineTo(w, h - cr)
            if (cr > 0f) quadraticTo(w, h, w - cr, h) else lineTo(w, h)

            lineTo(cr, h)
            if (cr > 0f) quadraticTo(0f, h, 0f, h - cr) else lineTo(0f, h)

            lineTo(0f, midY + nr)
            arcTo(
                rect = Rect(-nr, midY - nr, nr, midY + nr),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            close()
        }
        return Outline.Generic(path)
    }
}
