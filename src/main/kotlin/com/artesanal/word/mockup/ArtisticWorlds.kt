package com.artesanal.word.mockup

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
     * Inspirado en la etiqueta aérea filipina (formulario1) y el billete de tren británico (formulario2).
     */
    val Mundo1_Ferroviario = ArtisticWorld(
        id = 1,
        name = "1. Taller Ferroviario",
        concept = "Cartulina Manila Tostada · Ocre Ámbar · Sello Lacre Carmín · Mesa Lino Crudo",
        workspaceBackground = Color(0xFFE5DFD2), // Lino crudo de taller
        paperBackground = Color(0xFFFFFDF8),     // Algodón puro marfil
        ruledLineColor = Color(0x181C1917),
        marginLineColor = Color(0x40A0423A),
        ticketBackground = Color(0xFFF7E6B5),    // Amarillo manila tostado vibrante
        ticketBorder = Color(0xFFCDB57B),        // Borde ocre seco de imprenta
        inkPrimary = Color(0xFF1E1B18),          // Tinta carbón pura
        inkMuted = Color(0xFF7E6F54),            // Tinta de micro-etiqueta ocre
        buttonBorder = Color(0xFFBFA76F),
        buttonBackground = Color(0x30FFFFFF),    // Pátina traslúcida sobre el manila
        pressedTint = Color(0x1F000000),
        stampDirtyText = Color(0xFFB83226),      // Carmín lacre vivo
        stampDirtyBg = Color(0x18B83226),
        stampDirtyBorder = Color(0xFFB83226),
        stampSavedText = Color(0xFF286D48),      // Verde esmeralda de imprenta
        stampSavedBg = Color(0x14286D48),
        stampSavedBorder = Color(0xFF286D48),
        perforationColor = Color(0xFFBAA375),
        shadowColor = Color(0x28000000),
        // Panel Cubista
        panelBg = Color(0xFFF5EEDB),             // Cartulina manila gruesa
        panelBorder = Color(0xFF1E1B18),         // Trazo negro carbón nítido
        lapelBg = Color(0xFFE8D397),              // Solapa ocre tostado cálido
        lapelBorder = Color(0xFF1E1B18),
        lapelText = Color(0xFF1E1B18),
        buttonRingOuter = Color(0xFFB8A066),
        buttonRingInner = Color(0xFF8A723D),
        buttonActiveBg = Color(0xFFB83226),      // Rojo lacre encendido al activar
        buttonActiveRing = Color(0xFFFFFDF8),
        buttonActiveText = Color(0xFFFFFDF8),
        buttonInactiveBg = Color(0x40E8D397),
        buttonInactiveText = Color(0xFF1E1B18)
    )

    /**
     * MUNDO 2: Sastrería & Satén Coral
     * Inspirado exactamente en la referencia del satén rosa salmón drapeado sobre paño negro carbón.
     */
    val Mundo2_Sastreria = ArtisticWorld(
        id = 2,
        name = "2. Sastrería Satén Coral",
        concept = "Mesa Terciopelo Carbón Noche · Billete Satén Salmón Coral Vivo · Tinta Noche",
        workspaceBackground = Color(0xFF1B181A), // Paño carbón medianoche aterciopelado
        paperBackground = Color(0xFFFAF7EE),     // Papel iluminado en el centro del taller
        ruledLineColor = Color(0x181C1917),
        marginLineColor = Color(0x40A0423A),
        ticketBackground = Color(0xFFDE675B),    // Satén Rosa Salmón / Coral cálido y luminoso de la foto
        ticketBorder = Color(0xFFB9473D),        // Pespunte de dobladillo sastre
        inkPrimary = Color(0xFF1A1416),          // Tinta carbón noche profunda pura
        inkMuted = Color(0xFF6E2822),            // Tinta burdeos / pardo de sastre
        buttonBorder = Color(0xFFB5453B),
        buttonBackground = Color(0x24FFFFFF),    // Brillo satinado traslúcido sobre el coral
        pressedTint = Color(0x24000000),         // Hendidura de presión
        stampDirtyText = Color(0xFFFFF2EF),      // Blanco hueso sobre carmín intenso
        stampDirtyBg = Color(0xC08E2319),
        stampDirtyBorder = Color(0xFF8E2319),
        stampSavedText = Color(0xFF0F381F),      // Verde botella oscuro de alta sastrería
        stampSavedBg = Color(0x28FFFFFF),
        stampSavedBorder = Color(0xFF0F381F),
        perforationColor = Color(0xFFB5453B),
        shadowColor = Color(0x55000000),
        // Panel Cubista
        panelBg = Color(0xFF1E191C),             // Chaqueta terciopelo noche
        panelBorder = Color(0xFFDE675B),         // Borde en satén coral vivo
        lapelBg = Color(0xFFDE675B),              // Solapa en satén coral vivo
        lapelBorder = Color(0xFF1A1416),
        lapelText = Color(0xFF1A1416),
        buttonRingOuter = Color(0xFFDE675B),     // Halos de hilo coral dibujados
        buttonRingInner = Color(0xFFFFA69B),
        buttonActiveBg = Color(0xFFDE675B),      // Botón forrado en satén coral
        buttonActiveRing = Color(0xFFFFF0EE),
        buttonActiveText = Color(0xFF1A1416),
        buttonInactiveBg = Color(0x35DE675B),
        buttonInactiveText = Color(0xFFFAF2EF)
    )

    /**
     * MUNDO 3: Pase de Tránsito Europeo (RATP / Metro París)
     * Inspirado en los billetes franceses color-coded (formulario3.jpg).
     */
    val Mundo3_TransitoEuropeo = ArtisticWorld(
        id = 3,
        name = "3. Tránsito Europeo",
        concept = "Billete Azul Cobalto Ultramar · Sellos Amarillo Sol y Carmín · Mesa Postal",
        workspaceBackground = Color(0xFFEDE6D8), // Arena de imprenta postal
        paperBackground = Color(0xFFFFFDF9),     // Papel secante editorial
        ruledLineColor = Color(0x161C1917),
        marginLineColor = Color(0x3DB83226),
        ticketBackground = Color(0xFF1B5383),    // Azul Cobalto Ultramar de billete RATP
        ticketBorder = Color(0xFF133F65),        // Borde azul marino profundo
        inkPrimary = Color(0xFFFFFFFF),          // Blanco tipográfico puro
        inkMuted = Color(0xFFA5CCE6),            // Azul cielo técnico
        buttonBorder = Color(0xFF3874A3),
        buttonBackground = Color(0x20000000),
        pressedTint = Color(0x2EFFFFFF),
        stampDirtyText = Color(0xFFFFA69E),      // Carmín luminoso señalética
        stampDirtyBg = Color(0x28FFA69E),
        stampDirtyBorder = Color(0xFFFFA69E),
        stampSavedText = Color(0xFFF6C954),      // Amarillo sol dorado de billete
        stampSavedBg = Color(0x24F6C954),
        stampSavedBorder = Color(0xFFF6C954),
        perforationColor = Color(0xFF5A91BA),
        shadowColor = Color(0x35000000),
        // Panel Cubista
        panelBg = Color(0xFF133E64),             // Chaqueta azul marino marinera
        panelBorder = Color(0xFF0E2A44),
        lapelBg = Color(0xFFF6C954),              // Solapa amarillo sol dorado
        lapelBorder = Color(0xFF0E2A44),
        lapelText = Color(0xFF0E2A44),
        buttonRingOuter = Color(0xFFF6C954),     // Halos serigrafiados en oro sol
        buttonRingInner = Color(0xFFFFFFFF),
        buttonActiveBg = Color(0xFFF6C954),      // Botón amarillo sol brillante
        buttonActiveRing = Color(0xFF133E64),
        buttonActiveText = Color(0xFF133E64),
        buttonInactiveBg = Color(0x30F6C954),
        buttonInactiveText = Color(0xFFFFFFFF)
    )

    val allWorlds = listOf(Mundo1_Ferroviario, Mundo2_Sastreria, Mundo3_TransitoEuropeo)
}
