package com.artesanal.word.core.model

import kotlinx.serialization.Serializable

/**
 * TextRun representa una secuencia contigua de caracteres que comparten exactamente el mismo estilo.
 * Es la unidad atómica de texto estilizado en el documento.
 */
@Serializable
data class TextRun(
    val text: String,
    val style: Style = Style()
) {
    val length: Int get() = text.length
}
