package com.artesanal.word.ui.theme

import com.artesanal.word.core.model.ArtesanalFont
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FontRegistryTest {

    @Test
    fun testAllCuratedFontsHavePhysicalFilesAndResolve() {
        for (font in ArtesanalFont.values()) {
            val hasFile = FontRegistry.hasPhysicalFontFile(font)
            val path = FontRegistry.getPhysicalFontPath(font)
            assertTrue(hasFile, "La fuente ${font.name} (${font.displayName}) debe tener un archivo fisico en disco. Ruta: $path")

            val family = FontRegistry.getFontFamily(font)
            assertNotNull(family, "La familia tipografica para ${font.name} no debe ser nula.")
            println("[Test] Fuente verificada con exito: ${font.displayName} -> $path")
        }
    }
}
