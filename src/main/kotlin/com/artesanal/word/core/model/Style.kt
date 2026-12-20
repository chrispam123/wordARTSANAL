package com.artesanal.word.core.model

import kotlinx.serialization.Serializable

/**
 * Representa los atributos tipográficos de un fragmento de texto.
 * Es inmutable para garantizar la previsibilidad en el modelo de datos.
 */
@Serializable
data class Style(
    val font: ArtesanalFont = ArtesanalFont.INTER,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val fontSizeSp: Float = 16f,
    val fontColorHex: String = "#1F2328"
) {
    fun toggleBold(): Style = copy(isBold = !isBold)
    fun toggleItalic(): Style = copy(isItalic = !isItalic)
    fun toggleUnderline(): Style = copy(isUnderline = !isUnderline)
    fun withFontSize(size: Float): Style = copy(fontSizeSp = size)
    fun withFont(newFont: ArtesanalFont): Style = copy(font = newFont)
}
