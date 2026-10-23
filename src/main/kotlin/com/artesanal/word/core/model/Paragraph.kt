package com.artesanal.word.core.model

import kotlinx.serialization.Serializable

@Serializable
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
@Serializable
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

    /**
     * Devuelve el rango [inicio, fin] de la palabra que contiene el offset dado.
     */
    fun getWordBoundariesAt(offset: Int): Pair<Int, Int> {
        val text = plainText
        if (text.isEmpty()) return Pair(0, 0)
        val clamped = offset.coerceIn(0, text.length)

        var start = if (clamped < text.length && text[clamped].isWhitespace() && clamped > 0) clamped - 1 else clamped
        while (start > 0 && !text[start - 1].isWhitespace()) {
            start--
        }

        var end = clamped
        while (end < text.length && !text[end].isWhitespace()) {
            end++
        }

        return Pair(start, end)
    }
}
