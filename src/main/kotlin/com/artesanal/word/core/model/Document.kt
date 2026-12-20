package com.artesanal.word.core.model

import kotlinx.serialization.Serializable

/**
 * Representa las dimensiones físicas y márgenes de la hoja de papel.
 */
@Serializable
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
@Serializable
data class Document(
    val title: String = "Documento Artesanal",
    val paragraphs: List<Paragraph> = listOf(
        Paragraph(listOf(TextRun("")))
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
