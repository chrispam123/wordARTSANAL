package com.artesanal.word.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Modelo cromático de un "Mundo Artístico" completo para el editor artesanal.
 */
data class ArtisticWorld(
    val id: Int,
    val name: String,
    val concept: String,
    // Fondo de la mesa de trabajo
    val workspaceBackground: Color,
    // Papel de escritura
    val paperBackground: Color,
    val ruledLineColor: Color,
    val marginLineColor: Color,
    // Barra Ticket
    val ticketBackground: Color,
    val ticketBorder: Color,
    val inkPrimary: Color,
    val inkMuted: Color,
    val buttonBorder: Color,
    val buttonBackground: Color,
    val pressedTint: Color,
    val stampDirtyText: Color,
    val stampDirtyBg: Color,
    val stampDirtyBorder: Color,
    val stampSavedText: Color,
    val stampSavedBg: Color,
    val stampSavedBorder: Color,
    val perforationColor: Color,
    val shadowColor: Color,
    // Panel Tipográfico Cubista (Picasso)
    val panelBg: Color,
    val panelBorder: Color,
    val lapelBg: Color,
    val lapelBorder: Color,
    val lapelText: Color,
    val buttonRingOuter: Color,
    val buttonRingInner: Color,
    val buttonActiveBg: Color,
    val buttonActiveRing: Color,
    val buttonActiveText: Color,
    val buttonInactiveBg: Color,
    val buttonInactiveText: Color
)

object ArtisticWorlds {

    /**
     * MUNDO 1: Taller Ferroviario & Manila Tostado
     * Inspirado en la etiqueta aérea filipina y el billete de tren británico.
     */
    val Mundo1_Ferroviario = ArtisticWorld(
        id = 1,
        name = "1. Taller Ferroviario",
        concept = "Cartulina Manila Tostada · Ocre Ámbar · Sello Lacre Carmín · Mesa Lino Crudo",
        workspaceBackground = Color(0xFFE5DFD2),
        paperBackground = Color(0xFFFFFDF8),
        ruledLineColor = Color(0x181C1917),
        marginLineColor = Color(0x40A0423A),
        ticketBackground = Color(0xFFF7E6B5),
        ticketBorder = Color(0xFFCDB57B),
        inkPrimary = Color(0xFF1E1B18),
        inkMuted = Color(0xFF7E6F54),
        buttonBorder = Color(0xFFBFA76F),
        buttonBackground = Color(0x30FFFFFF),
        pressedTint = Color(0x1F000000),
        stampDirtyText = Color(0xFFB83226),
        stampDirtyBg = Color(0x18B83226),
        stampDirtyBorder = Color(0xFFB83226),
        stampSavedText = Color(0xFF286D48),
        stampSavedBg = Color(0x14286D48),
        stampSavedBorder = Color(0xFF286D48),
        perforationColor = Color(0xFFBAA375),
        shadowColor = Color(0x28000000),
        // Panel Cubista
        panelBg = Color(0xFFF5EEDB),
        panelBorder = Color(0xFF1E1B18),
        lapelBg = Color(0xFFE8D397),
        lapelBorder = Color(0xFF1E1B18),
        lapelText = Color(0xFF1E1B18),
        buttonRingOuter = Color(0xFFB8A066),
        buttonRingInner = Color(0xFF8A723D),
        buttonActiveBg = Color(0xFFB83226),
        buttonActiveRing = Color(0xFFFFFDF8),
        buttonActiveText = Color(0xFFFFFDF8),
        buttonInactiveBg = Color(0x40E8D397),
        buttonInactiveText = Color(0xFF1E1B18)
    )

    /**
     * MUNDO 2: Sastrería & Satén Coral
     * Inspirado en el satén rosa salmón drapeado sobre paño negro carbón.
     */
    val Mundo2_Sastreria = ArtisticWorld(
        id = 2,
        name = "2. Sastrería Satén Coral",
        concept = "Mesa Terciopelo Carbón Noche · Billete Satén Salmón Coral Vivo · Tinta Noche",
        workspaceBackground = Color(0xFF1B181A),
        paperBackground = Color(0xFFFAF7EE),
        ruledLineColor = Color(0x181C1917),
        marginLineColor = Color(0x40A0423A),
        ticketBackground = Color(0xFFDE675B),
        ticketBorder = Color(0xFFB9473D),
        inkPrimary = Color(0xFF1A1416),
        inkMuted = Color(0xFF6E2822),
        buttonBorder = Color(0xFFB5453B),
        buttonBackground = Color(0x24FFFFFF),
        pressedTint = Color(0x24000000),
        stampDirtyText = Color(0xFFFFF2EF),
        stampDirtyBg = Color(0xC08E2319),
        stampDirtyBorder = Color(0xFF8E2319),
        stampSavedText = Color(0xFF0F381F),
        stampSavedBg = Color(0x28FFFFFF),
        stampSavedBorder = Color(0xFF0F381F),
        perforationColor = Color(0xFFB5453B),
        shadowColor = Color(0x55000000),
        // Panel Cubista
        panelBg = Color(0xFF1E191C),
        panelBorder = Color(0xFFDE675B),
        lapelBg = Color(0xFFDE675B),
        lapelBorder = Color(0xFF1A1416),
        lapelText = Color(0xFF1A1416),
        buttonRingOuter = Color(0xFFDE675B),
        buttonRingInner = Color(0xFFFFA69B),
        buttonActiveBg = Color(0xFFDE675B),
        buttonActiveRing = Color(0xFFFFF0EE),
        buttonActiveText = Color(0xFF1A1416),
        buttonInactiveBg = Color(0x35DE675B),
        buttonInactiveText = Color(0xFFFAF2EF)
    )

    /**
     * MUNDO 3: Pase de Tránsito Europeo (RATP / Metro París)
     * Inspirado en los billetes franceses de transporte.
     */
    val Mundo3_TransitoEuropeo = ArtisticWorld(
        id = 3,
        name = "3. Tránsito Europeo",
        concept = "Billete Azul Cobalto Ultramar · Sellos Amarillo Sol y Carmín · Mesa Postal",
        workspaceBackground = Color(0xFFEDE6D8),
        paperBackground = Color(0xFFFFFDF9),
        ruledLineColor = Color(0x161C1917),
        marginLineColor = Color(0x3DB83226),
        ticketBackground = Color(0xFF1B5383),
        ticketBorder = Color(0xFF133F65),
        inkPrimary = Color(0xFFFFFFFF),
        inkMuted = Color(0xFFA5CCE6),
        buttonBorder = Color(0xFF3874A3),
        buttonBackground = Color(0x20000000),
        pressedTint = Color(0x2EFFFFFF),
        stampDirtyText = Color(0xFFFFA69E),
        stampDirtyBg = Color(0x28FFA69E),
        stampDirtyBorder = Color(0xFFFFA69E),
        stampSavedText = Color(0xFFF6C954),
        stampSavedBg = Color(0x24F6C954),
        stampSavedBorder = Color(0xFFF6C954),
        perforationColor = Color(0xFF5A91BA),
        shadowColor = Color(0x35000000),
        // Panel Cubista
        panelBg = Color(0xFF133E64),
        panelBorder = Color(0xFF0E2A44),
        lapelBg = Color(0xFFF6C954),
        lapelBorder = Color(0xFF0E2A44),
        lapelText = Color(0xFF0E2A44),
        buttonRingOuter = Color(0xFFF6C954),
        buttonRingInner = Color(0xFFFFFFFF),
        buttonActiveBg = Color(0xFFF6C954),
        buttonActiveRing = Color(0xFF133E64),
        buttonActiveText = Color(0xFF133E64),
        buttonInactiveBg = Color(0x30F6C954),
        buttonInactiveText = Color(0xFFFFFFFF)
    )

    val allWorlds = listOf(Mundo1_Ferroviario, Mundo2_Sastreria, Mundo3_TransitoEuropeo)
}
