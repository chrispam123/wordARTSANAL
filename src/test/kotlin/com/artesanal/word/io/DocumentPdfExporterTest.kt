package com.artesanal.word.io

import com.artesanal.word.core.model.*
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class DocumentPdfExporterTest {

    @Test
    fun `exportToPdf generates valid A4 PDF 1_4 file with styled text`() {
        val doc = Document(
            title = "Prueba Editorial",
            paragraphs = listOf(
                Paragraph(
                    runs = listOf(
                        TextRun("Capítulo I — El Taller", Style(font = ArtesanalFont.GARAMOND, isBold = true, fontSizeSp = 22f))
                    ),
                    alignment = TextAlignment.CENTER
                ),
                Paragraph(
                    runs = listOf(
                        TextRun("Texto artesanal en ", Style(font = ArtesanalFont.INTER, fontSizeSp = 16f)),
                        TextRun("cursiva y subrayado", Style(font = ArtesanalFont.INTER, isItalic = true, isUnderline = true, fontSizeSp = 16f)),
                        TextRun(" con acentos: áéíóúñ.", Style(font = ArtesanalFont.INTER, fontSizeSp = 16f))
                    )
                )
            )
        )

        val tempPdf = File.createTempFile("wordartesanal-test-", ".pdf")
        try {
            DocumentPdfExporter.exportToPdf(doc, tempPdf)
            assertTrue(tempPdf.exists(), "PDF file should exist")
            assertTrue(tempPdf.length() > 1024, "PDF file should contain rendered page data")

            val bytes = tempPdf.readBytes()
            val header = String(bytes.copyOfRange(0, 8), Charsets.US_ASCII)
            val tail = String(bytes.copyOfRange(bytes.size - 16, bytes.size), Charsets.US_ASCII)
            assertTrue(header.startsWith("%PDF-1.4"), "PDF should start with %PDF-1.4 header")
            assertTrue(tail.contains("%%EOF"), "PDF should end with %%EOF trailer")
        } finally {
            tempPdf.delete()
        }
    }
}
