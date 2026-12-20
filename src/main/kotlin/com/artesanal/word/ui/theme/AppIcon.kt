package com.artesanal.word.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter

/**
 * Icono vectorial nativo de wordARTESANAL para la barra de tareas de Windows y Alt+Tab.
 * Pluma de ave (quill pen) orgánica en tinta carbón con trazo caligráfico fluido sobre cartulina manila.
 */
object AppIconPainter : Painter() {
    override val intrinsicSize: Size = Size(64f, 64f)

    override fun DrawScope.onDraw() {
        val w = size.width
        val h = size.height
        val pad = w * 0.05f

        // Tablilla de cartulina manila cálida (alto contraste en barra de tareas clara u oscura)
        drawRoundRect(
            color = Color(0xFFF5EEDB),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2f, h - pad * 2f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
        )

        // Filete exterior de tinta carbón
        drawRoundRect(
            color = Color(0xFF1E1B18),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2f, h - pad * 2f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f),
            style = Stroke(width = w * 0.035f)
        )

        // Silueta orgánica de pluma (quill) + trazo fluido de escritura
        drawQuillSilhouette(
            inkColor = Color(0xFF1A1715),
            cutoutColor = Color(0xFFF5EEDB),
            showFlourish = true
        )
    }
}

/**
 * Dibuja la silueta orgánica de la pluma de ave inclinada (con muescas en las barbas,
 * raquis central curvo y trazo caligráfico opcional) adaptable a cualquier tamaño.
 */
fun DrawScope.drawQuillSilhouette(
    inkColor: Color,
    cutoutColor: Color,
    showFlourish: Boolean = true
) {
    val w = size.width
    val h = size.height

    // 1. Silueta de la pluma inclinada (punta abajo-izquierda -> copa arriba-centro-derecha)
    val featherPath = Path().apply {
        // Base de las barbas cerca de la punta
        moveTo(w * 0.25f, h * 0.72f)
        // Borde izquierdo continuo y elegante subiendo hasta la cima
        cubicTo(
            w * 0.23f, h * 0.50f,
            w * 0.34f, h * 0.25f,
            w * 0.50f, h * 0.13f
        )
        // Punta redondeada superior de la pluma
        cubicTo(
            w * 0.56f, h * 0.10f,
            w * 0.62f, h * 0.14f,
            w * 0.60f, h * 0.22f
        )
        // Borde derecho bajando con 2 muescas características de pluma natural
        cubicTo(
            w * 0.59f, h * 0.28f,
            w * 0.56f, h * 0.33f,
            w * 0.54f, h * 0.36f
        )
        // Muesca superior derecha
        lineTo(w * 0.45f, h * 0.39f)
        lineTo(w * 0.53f, h * 0.41f)

        // Tramo medio del borde derecho
        cubicTo(
            w * 0.50f, h * 0.48f,
            w * 0.47f, h * 0.53f,
            w * 0.44f, h * 0.57f
        )
        // Muesca inferior derecha
        lineTo(w * 0.35f, h * 0.60f)
        lineTo(w * 0.42f, h * 0.62f)

        // Cierre inferior derecho hacia el cálamo
        cubicTo(
            w * 0.37f, h * 0.68f,
            w * 0.31f, h * 0.73f,
            w * 0.25f, h * 0.72f
        )
        close()
    }
    drawPath(featherPath, inkColor)

    // 2. Cálamo / Punta fina inferior que baja hasta el papel (abajo-izquierda)
    val nibShaft = Path().apply {
        moveTo(w * 0.17f, h * 0.87f)
        lineTo(w * 0.24f, h * 0.70f)
        lineTo(w * 0.29f, h * 0.72f)
        close()
    }
    drawPath(nibShaft, inkColor)

    // 3. Raquis central calado (línea curva luminosa que recorre el interior de la pluma)
    val spinePath = Path().apply {
        moveTo(w * 0.26f, h * 0.72f)
        cubicTo(
            w * 0.32f, h * 0.54f,
            w * 0.41f, h * 0.34f,
            w * 0.54f, h * 0.16f
        )
    }
    drawPath(
        path = spinePath,
        color = cutoutColor,
        style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
    )

    // 4. Trazo caligráfico ondulado que nace desde la punta hacia la derecha
    if (showFlourish) {
        val flourishPath = Path().apply {
            moveTo(w * 0.22f, h * 0.86f)
            cubicTo(
                w * 0.30f, h * 0.86f,
                w * 0.31f, h * 0.75f,
                w * 0.38f, h * 0.78f
            )
            cubicTo(
                w * 0.45f, h * 0.81f,
                w * 0.46f, h * 0.87f,
                w * 0.53f, h * 0.80f
            )
            cubicTo(
                w * 0.60f, h * 0.73f,
                w * 0.66f, h * 0.67f,
                w * 0.84f, h * 0.66f
            )
        }
        drawPath(
            path = flourishPath,
            color = inkColor,
            style = Stroke(
                width = w * 0.032f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
