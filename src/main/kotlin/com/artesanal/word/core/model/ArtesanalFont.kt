package com.artesanal.word.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class FontCategory(val label: String) {
    LITERATURA("Literatura & Clásica"),
    MODERNA("Modernismo & Estructura"),
    MAQUINA_ESCRIBIR("Máquina de Escribir (Enfoque)"),
    MONUMENTAL("Monumental & Epigráfica"),
    VANGUARDIA("Vanguardias Históricas"),
    ATMOSFERA("Atmósfera & Display")
}

@Serializable
enum class ArtesanalFont(
    val displayName: String,
    val resourceName: String,
    val category: FontCategory,
    val isMonospace: Boolean = false
) {
    // Literatura & Clásica
    GARAMOND("EB Garamond", "EBGaramond", FontCategory.LITERATURA),
    LORA("Lora", "Lora", FontCategory.LITERATURA),

    // Modernismo & Estructura
    INTER("Inter", "Inter", FontCategory.MODERNA),
    BAUHAUS("Bauhaus", "Bauhaus", FontCategory.MODERNA),

    // Máquina de Escribir (Enfoque de Autor)
    COURIER_PRIME("Courier Prime", "CourierPrime", FontCategory.MAQUINA_ESCRIBIR, isMonospace = true),
    OLIVETTI("Olivetti Neue", "OlivettiNeue", FontCategory.MAQUINA_ESCRIBIR, isMonospace = true),
    OLIVETTI_STUDIO("Olivetti Studio 21", "zai_Olivetti-UnderwoodStudio21Typewriter", FontCategory.MAQUINA_ESCRIBIR, isMonospace = true),
    ADLER("Adler Typewriter", "Adler", FontCategory.MAQUINA_ESCRIBIR, isMonospace = true),

    // Monumental & Epigráfica
    TRAJAN("Trajan Pro", "Trajan", FontCategory.MONUMENTAL),

    // Vanguardias Históricas
    PEIGNOT("Peignot", "Peignot", FontCategory.VANGUARDIA),
    BEHRENS("Behrens Schrift", "Behrens", FontCategory.VANGUARDIA),

    // Atmósfera & Display
    UKIYO_MIND("Ukiyo Mind", "UkiyoMind", FontCategory.ATMOSFERA),
    LUNATIX("Lunatix", "Lunatix", FontCategory.ATMOSFERA);

    companion object {
        val DEFAULT = INTER
    }
}
