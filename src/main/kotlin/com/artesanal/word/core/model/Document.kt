package com.artesanal.word.core.model

/**
 * Representa las dimensiones físicas y márgenes de la hoja de papel.
 */
data class PageFormat(
    val widthMm: Float = 210f,   // A4: 210mm
    val heightMm: Float = 297f,  // A4: 297mm
    val marginTopMm: Float = 25f,
    val marginBottomMm: Float = 25f,
    val marginLeftMm: Float = 25f,
    val marginRightMm: Float = 25f
)

/**
 * Raíz del modelo de documento. Es completamente inmutable.
 */
data class Document(
    val title: String = "Documento Artesanal",
    val paragraphs: List<Paragraph> = listOf(
        Paragraph(listOf(TextRun("Bienvenido a tu Procesador de Texto Artesanal."))),
        Paragraph(listOf(TextRun("Comienza a escribir con un diseño pensado para la concentración.")))
    ),
    val pageFormat: PageFormat = PageFormat()
) {
    val totalWords: Int
        get() = paragraphs.sumOf { it.wordCount }

    val totalCharacters: Int
        get() = paragraphs.sumOf { it.length }

    val paragraphCount: Int
        get() = paragraphs.size
}
