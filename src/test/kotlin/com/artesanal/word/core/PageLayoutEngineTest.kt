package com.artesanal.word.core

import com.artesanal.word.core.layout.PageLayoutEngine
import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.Style
import com.artesanal.word.core.model.TextRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PageLayoutEngineTest {

    @Test
    fun testEmptyDocumentGeneratesSinglePage() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("")))))
        val pages = PageLayoutEngine.layout(doc)

        assertEquals(1, pages.size)
        assertEquals(1, pages[0].pageNumber)
        assertEquals(1, pages[0].totalPages)
        assertEquals(1, pages[0].items.size)
    }

    @Test
    fun testShortDocumentFitsOnOnePage() {
        val doc = Document(
            paragraphs = listOf(
                Paragraph(listOf(TextRun("Primer párrafo corto."))),
                Paragraph(listOf(TextRun("Segundo párrafo corto.")))
            )
        )
        val pages = PageLayoutEngine.layout(doc)

        assertEquals(1, pages.size)
        assertEquals(1, pages[0].pageNumber)
        assertEquals(1, pages[0].totalPages)
        assertEquals(2, pages[0].items.size)
    }

    @Test
    fun testOverflowGeneratesMultiplePages() {
        // Generar 35 párrafos para superar intencionalmente la altura A4 de 880dp
        val paragraphs = (1..35).map { i ->
            Paragraph(listOf(TextRun("Párrafo número $i con texto suficiente para ocupar espacio en la hoja física A4.")))
        }
        val doc = Document(paragraphs = paragraphs)
        val pages = PageLayoutEngine.layout(doc)

        assertTrue(pages.size >= 2, "Debe generar al menos 2 páginas con 35 párrafos")
        assertEquals(pages.size, pages[0].totalPages)
        assertEquals(pages.size, pages[1].totalPages)

        // Verificar numeración secuencial
        pages.forEachIndexed { index, page ->
            assertEquals(index + 1, page.pageNumber)
        }

        // Verificar que todos los párrafos están asignados sin perder ninguno
        val allItems = pages.flatMap { it.items }
        assertEquals(35, allItems.size)
    }

    @Test
    fun testLargeFontIncreasesParagraphHeight() {
        val normalParagraph = Paragraph(listOf(TextRun("Texto regular", Style(fontSizeSp = 16f))))
        val titleParagraph = Paragraph(listOf(TextRun("Título Gigante", Style(fontSizeSp = 48f))))

        val normalHeight = PageLayoutEngine.estimateParagraphHeight(normalParagraph)
        val titleHeight = PageLayoutEngine.estimateParagraphHeight(titleParagraph)

        assertTrue(titleHeight > normalHeight * 2, "La altura con fuente 48sp debe ser más del doble que con 16sp")
    }

    @Test
    fun testFindPageForParagraph() {
        val paragraphs = (0..29).map { i ->
            Paragraph(listOf(TextRun("Párrafo $i que ocupa espacio en la hoja física para forzar páginas.")))
        }
        val doc = Document(paragraphs = paragraphs)
        val pages = PageLayoutEngine.layout(doc)

        // El primer párrafo siempre está en la página 1
        assertEquals(1, PageLayoutEngine.findPageForParagraph(pages, 0))

        // El último párrafo debe estar en la última página
        assertEquals(pages.size, PageLayoutEngine.findPageForParagraph(pages, 29))
    }
}
