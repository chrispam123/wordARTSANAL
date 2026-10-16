package com.artesanal.word.core.model

enum class TextAlignment {
    LEFT,
    CENTER,
    RIGHT,
    JUSTIFY
}

/**
 * Paragraph representa un bloque de texto que termina con un salto de línea (Enter).
 * Contiene una lista de TextRuns y atributos de bloque como la alineación.
 */
data class Paragraph(
    val runs: List<TextRun> = listOf(TextRun("")),
    val alignment: TextAlignment = TextAlignment.LEFT,
    val lineSpacingMultiplier: Float = 1.35f
) {
    /**
     * Texto plano completo del párrafo.
     */
    val plainText: String
        get() = runs.joinToString(separator = "") { it.text }

    /**
     * Longitud total de caracteres en este párrafo.
     */
    val length: Int
        get() = runs.sumOf { it.length }

    /**
     * Cuenta de palabras en este párrafo.
     */
    val wordCount: Int
        get() {
            val text = plainText.trim()
            if (text.isEmpty()) return 0
            return text.split("\\s+".toRegex()).count { it.isNotEmpty() }
        }
}
