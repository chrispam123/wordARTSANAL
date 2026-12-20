package com.artesanal.word.core.model

/**
 * Posición lógica dentro de un documento.
 * @param paragraphIndex Índice del párrafo (0..N-1).
 * @param offset Posición del carácter dentro del texto plano del párrafo (0..párrafo.length).
 */
data class TextPosition(
    val paragraphIndex: Int = 0,
    val offset: Int = 0
) : Comparable<TextPosition> {
    override fun compareTo(other: TextPosition): Int {
        val pComp = paragraphIndex.compareTo(other.paragraphIndex)
        return if (pComp != 0) pComp else offset.compareTo(other.offset)
    }
}

/**
 * Representa una selección de texto entre dos posiciones lógicas.
 */
data class TextSelection(
    val start: TextPosition,
    val end: TextPosition
) {
    val isCollapsed: Boolean
        get() = start == end

    val normalizedStart: TextPosition
        get() = if (start <= end) start else end

    val normalizedEnd: TextPosition
        get() = if (start <= end) end else start

    /**
     * Devuelve el rango [fromOffset, toOffset] afectado en un párrafo específico,
     * o null si este párrafo no forma parte de la selección.
     */
    fun getParagraphRange(pIndex: Int, pLength: Int): Pair<Int, Int>? {
        if (isCollapsed) return null
        val nStart = normalizedStart
        val nEnd = normalizedEnd

        if (pIndex < nStart.paragraphIndex || pIndex > nEnd.paragraphIndex) {
            return null
        }

        val from = if (pIndex == nStart.paragraphIndex) nStart.offset else 0
        val to = if (pIndex == nEnd.paragraphIndex) nEnd.offset else pLength

        return if (from <= to) Pair(from, to) else null
    }
}
