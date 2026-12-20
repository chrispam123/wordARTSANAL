package com.artesanal.word.io

import com.artesanal.word.core.layout.DocumentPage
import com.artesanal.word.core.model.ArtesanalFont
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.ui.theme.FontRegistry
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.font.LineBreakMeasurer
import java.awt.font.TextAttribute
import java.io.File
import java.text.AttributedString
import java.util.concurrent.ConcurrentHashMap

/**
 * Renderizador editorial compartido en papel blanco limpio A4 (595 x 842 pt).
 * Alimenta tanto la impresión vectorial nativa de Windows como la exportación a PDF.
 * Solo texto con tipografía real (negrita, cursiva, subrayado, alineación) y numeración de página.
 */
object EditorialPageRenderer {

    const val A4_WIDTH_PT = 595f
    const val A4_HEIGHT_PT = 842f

    private const val MARGIN_LEFT_PT = 64f
    private const val MARGIN_RIGHT_PT = 56f
    private const val MARGIN_TOP_PT = 62f
    private const val MARGIN_BOTTOM_PT = 54f

    private val baseAwtFontCache = ConcurrentHashMap<ArtesanalFont, Font>()

    /**
     * Dibuja una página A4 completa en coordenadas de puntos (595 x 842 pt) sobre Graphics2D.
     * Por defecto, omite la numeración si el documento tiene una sola hoja (regla editorial inteligente).
     */
    fun renderPage(
        g2d: Graphics2D,
        page: DocumentPage,
        showPageNumbers: Boolean = page.totalPages > 1
    ) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)

        // 1. Papel blanco editorial puro
        g2d.color = Color.WHITE
        g2d.fillRect(0, 0, A4_WIDTH_PT.toInt() + 1, A4_HEIGHT_PT.toInt() + 1)

        val contentWidth = A4_WIDTH_PT - MARGIN_LEFT_PT - MARGIN_RIGHT_PT
        val maxContentY = A4_HEIGHT_PT - MARGIN_BOTTOM_PT - 24f
        var cursorY = MARGIN_TOP_PT

        g2d.color = Color(0x1F, 0x23, 0x28)

        // 2. Renderizar cada párrafo de la página con sus estilos reales
        for (item in page.items) {
            if (cursorY >= maxContentY) break
            cursorY = drawParagraph(
                g2d = g2d,
                paragraph = item.paragraph,
                x = MARGIN_LEFT_PT,
                startY = cursorY,
                maxWidth = contentWidth,
                maxY = maxContentY
            )
        }

        // 3. Pie de página editorial centrado (solo si showPageNumbers está activo)
        if (showPageNumbers) {
            val footerText = "— Página ${page.pageNumber} de ${page.totalPages} —"
            val footerFont = resolveAwtFont(ArtesanalFont.INTER, 9.5f, bold = false, italic = false)
            g2d.font = footerFont
            g2d.color = Color(0x88, 0x80, 0x76)
            val fm = g2d.fontMetrics
            val footerW = fm.stringWidth(footerText)
            val footerX = (A4_WIDTH_PT - footerW) / 2f
            val footerY = A4_HEIGHT_PT - 28f
            g2d.drawString(footerText, footerX, footerY)
        }
    }

    private fun drawParagraph(
        g2d: Graphics2D,
        paragraph: Paragraph,
        x: Float,
        startY: Float,
        maxWidth: Float,
        maxY: Float
    ): Float {
        // Renglón vacío: avanza el interlineado base
        val fullText = paragraph.plainText
        if (fullText.isEmpty()) {
            return startY + 22f
        }

        // Respetar saltos de línea internos (\n) si existen
        val segments = splitByNewlines(paragraph)
        var currentY = startY

        for (segment in segments) {
            if (currentY >= maxY) break
            if (segment.isEmpty()) {
                currentY += 22f
                continue
            }

            val attrStr = buildAttributedString(segment)
            val iterator = attrStr.iterator
            val measurer = LineBreakMeasurer(iterator, g2d.fontRenderContext)

            while (measurer.position < iterator.endIndex) {
                if (currentY >= maxY) break
                val rawLayout = measurer.nextLayout(maxWidth)
                val isLastLine = measurer.position >= iterator.endIndex
                val layout = if (paragraph.alignment == TextAlignment.JUSTIFY && !isLastLine) {
                    rawLayout.getJustifiedLayout(maxWidth)
                } else {
                    rawLayout
                }

                val lineAdvance = (layout.ascent + layout.descent + layout.leading).coerceAtLeast(20f)
                val drawX = when (paragraph.alignment) {
                    TextAlignment.LEFT, TextAlignment.JUSTIFY -> x
                    TextAlignment.CENTER -> x + ((maxWidth - layout.advance) / 2f).coerceAtLeast(0f)
                    TextAlignment.RIGHT -> x + (maxWidth - layout.advance).coerceAtLeast(0f)
                }

                layout.draw(g2d, drawX, currentY + layout.ascent)
                currentY += lineAdvance * 1.18f
            }
        }

        return currentY
    }

    private data class StyledChunk(
        val text: String,
        val font: ArtesanalFont,
        val sizePt: Float,
        val isBold: Boolean,
        val isItalic: Boolean,
        val isUnderline: Boolean
    )

    private fun splitByNewlines(paragraph: Paragraph): List<List<StyledChunk>> {
        val lines = mutableListOf<MutableList<StyledChunk>>(mutableListOf())
        for (run in paragraph.runs) {
            if (run.text.isEmpty()) continue
            val parts = run.text.split("\n")
            parts.forEachIndexed { idx, part ->
                if (idx > 0) {
                    lines.add(mutableListOf())
                }
                if (part.isNotEmpty()) {
                    lines.last().add(
                        StyledChunk(
                            text = part,
                            font = run.style.font,
                            // Escala proporcional de hoja en pantalla (760dp) a A4 real (595pt)
                            sizePt = (run.style.fontSizeSp * 0.80f).coerceIn(7f, 72f),
                            isBold = run.style.isBold,
                            isItalic = run.style.isItalic,
                            isUnderline = run.style.isUnderline
                        )
                    )
                }
            }
        }
        return lines
    }

    private fun buildAttributedString(chunks: List<StyledChunk>): AttributedString {
        val full = chunks.joinToString("") { it.text }
        val attr = AttributedString(full)
        var offset = 0
        for (chunk in chunks) {
            val end = offset + chunk.text.length
            val awtFont = resolveAwtFont(chunk.font, chunk.sizePt, chunk.isBold, chunk.isItalic)
            attr.addAttribute(TextAttribute.FONT, awtFont, offset, end)
            attr.addAttribute(TextAttribute.FOREGROUND, Color(0x1F, 0x23, 0x28), offset, end)
            if (chunk.isUnderline) {
                attr.addAttribute(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON, offset, end)
            }
            offset = end
        }
        return attr
    }

    private fun resolveAwtFont(
        font: ArtesanalFont,
        sizePt: Float,
        bold: Boolean,
        italic: Boolean
    ): Font {
        val base = baseAwtFontCache.computeIfAbsent(font) { f ->
            val physicalPath = FontRegistry.getPhysicalFontPath(f)
            if (physicalPath != null) {
                try {
                    val file = File(physicalPath)
                    if (file.exists()) {
                        Font.createFont(Font.TRUETYPE_FONT, file)
                    } else {
                        fallbackAwtFont(f)
                    }
                } catch (_: Exception) {
                    fallbackAwtFont(f)
                }
            } else {
                fallbackAwtFont(f)
            }
        }

        val styleBits = (if (bold) Font.BOLD else Font.PLAIN) or (if (italic) Font.ITALIC else Font.PLAIN)
        return base.deriveFont(styleBits, sizePt)
    }

    private fun fallbackAwtFont(font: ArtesanalFont): Font {
        val family = when {
            font.isMonospace -> Font.MONOSPACED
            font == ArtesanalFont.INTER || font == ArtesanalFont.BAUHAUS || font == ArtesanalFont.PEIGNOT || font == ArtesanalFont.LUNATIX -> Font.SANS_SERIF
            else -> Font.SERIF
        }
        return Font(family, Font.PLAIN, 12)
    }
}
