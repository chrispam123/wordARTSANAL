package com.artesanal.word.core.layout

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import kotlin.math.ceil
import kotlin.math.max

/**
 * Representa un párrafo (o fragmento de párrafo) ubicado en una página física específica.
 * @param globalParagraphIndex El índice original del párrafo en el Document.
 * @param paragraph El párrafo a renderizar en esta página.
 */
data class PageItem(
    val globalParagraphIndex: Int,
    val paragraph: Paragraph
)

/**
 * Representa una hoja física discreta (A4) generada por el motor de maquetación.
 */
data class DocumentPage(
    val pageNumber: Int,
    val totalPages: Int,
    val items: List<PageItem>
)

/**
 * Motor de maquetación geométrica que distribuye el flujo de texto en páginas físicas A4
 * sincronizado con la pauta de renglones del papel artesanal.
 */
object PageLayoutEngine {

    // Altura útil de renglones por página A4 (en dp lógicos, reservando cabecera y pie de página)
    const val DEFAULT_USABLE_PAGE_HEIGHT_DP = 890f

    // Ancho útil para texto dentro de la columna (760dp total - 94dp margen izquierdo - 64dp margen derecho)
    const val USABLE_PAGE_WIDTH_DP = 602f

    // Altura fija de cada renglón pautado en el papel
    const val RULED_LINE_HEIGHT_DP = 28f

    /**
     * Calcula la distribución de páginas para un documento dado.
     */
    fun layout(
        document: Document,
        usableHeightDp: Float = DEFAULT_USABLE_PAGE_HEIGHT_DP
    ): List<DocumentPage> {
        val rawPages = mutableListOf<MutableList<PageItem>>()
        var currentPageItems = mutableListOf<PageItem>()
        var currentHeightAccumulated = 0f

        val paragraphs = document.paragraphs

        if (paragraphs.isEmpty()) {
            rawPages.add(mutableListOf(PageItem(0, Paragraph())))
        } else {
            paragraphs.forEachIndexed { index, paragraph ->
                val paragraphHeight = estimateParagraphHeight(paragraph)

                // Si añadir este párrafo excede la altura útil de la hoja y ya hay contenido en la hoja actual
                if (currentHeightAccumulated + paragraphHeight > usableHeightDp && currentPageItems.isNotEmpty()) {
                    rawPages.add(currentPageItems)
                    currentPageItems = mutableListOf()
                    currentHeightAccumulated = 0f
                }

                currentPageItems.add(PageItem(index, paragraph))
                currentHeightAccumulated += paragraphHeight
            }

            if (currentPageItems.isNotEmpty() || rawPages.isEmpty()) {
                rawPages.add(currentPageItems)
            }
        }

        val totalPages = max(1, rawPages.size)
        return rawPages.mapIndexed { pageIndex, items ->
            DocumentPage(
                pageNumber = pageIndex + 1,
                totalPages = totalPages,
                items = items
            )
        }
    }

    /**
     * Estima la altura en dp que ocupará un párrafo considerando el tamaño de fuente,
     * el ritmo de renglones pautados y el número de líneas según el ancho de columna A4.
     */
    fun estimateParagraphHeight(paragraph: Paragraph): Float {
        val maxFontSize = paragraph.runs.maxOfOrNull { it.style.fontSizeSp } ?: 16f
        val linesPerGridRow = ceil(maxFontSize / 20f).toInt().coerceAtLeast(1)
        val lineGridHeight = RULED_LINE_HEIGHT_DP * linesPerGridRow

        if (paragraph.length == 0) {
            return lineGridHeight
        }

        val isMono = paragraph.runs.any { it.style.font.isMonospace }
        val charWidthMultiplier = if (isMono) 0.60f else 0.52f
        val charWidth = max(maxFontSize * charWidthMultiplier, 6f)
        val charsPerLine = max(1, (USABLE_PAGE_WIDTH_DP / charWidth).toInt())

        val textLines = ceil(paragraph.length.toFloat() / charsPerLine).toInt().coerceAtLeast(1)
        return textLines * lineGridHeight
    }

    /**
     * Determina el número de página (1..N) en el que se encuentra un párrafo dado.
     */
    fun findPageForParagraph(pages: List<DocumentPage>, paragraphIndex: Int): Int {
        for (page in pages) {
            if (page.items.any { it.globalParagraphIndex == paragraphIndex }) {
                return page.pageNumber
            }
        }
        return pages.lastOrNull()?.pageNumber ?: 1
    }
}
