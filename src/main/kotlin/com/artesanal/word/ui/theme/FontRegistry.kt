package com.artesanal.word.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import com.artesanal.word.core.model.ArtesanalFont
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Registro y resolución de familias tipográficas para Skia / Compose Desktop.
 * Carga archivos TTF / OTF reales desde:
 * 1. Carpeta local `fonts/` en la raíz del proyecto.
 * 2. Recursos empaquetados en `src/main/resources/fonts/`.
 * 3. Fallbacks armónicos editoriales si el archivo aún no ha sido provisto.
 */
object FontRegistry {

    private val fontCache = ConcurrentHashMap<ArtesanalFont, FontFamily>()

    fun getFontFamily(font: ArtesanalFont): FontFamily {
        return fontCache.computeIfAbsent(font) { resolveFont(it) }
    }

    /**
     * Limpia la caché para recargar si se agregan nuevos archivos tipográficos en caliente.
     */
    fun invalidateCache() {
        fontCache.clear()
    }

    /**
     * Comprueba si el archivo físico real de una fuente está disponible en disco.
     */
    fun hasPhysicalFontFile(font: ArtesanalFont): Boolean {
        return findLocalFontFile(font) != null
    }

    /**
     * Retorna la ruta del archivo físico de la fuente, si existe.
     */
    fun getPhysicalFontPath(font: ArtesanalFont): String? {
        return findLocalFontFile(font)?.absolutePath
    }

    private fun resolveFont(font: ArtesanalFont): FontFamily {
        // 1. Intentar cargar desde archivo físico en carpeta `fonts/` o `src/main/resources/fonts/`
        val physicalFile = findLocalFontFile(font)
        if (physicalFile != null && physicalFile.exists()) {
            try {
                return FontFamily(Font(physicalFile))
            } catch (e: Exception) {
                System.err.println("[FontRegistry] Error cargando archivo tipográfico ${physicalFile.name}: ${e.message}")
            }
        }

        // 2. Intentar cargar desde classpath resource
        val resourceFont = tryLoadFromResource(font)
        if (resourceFont != null) {
            return resourceFont
        }

        // 3. Fallback armónico editorial visible
        return when {
            font.isMonospace -> FontFamily.Monospace
            font == ArtesanalFont.INTER || font == ArtesanalFont.BAUHAUS || font == ArtesanalFont.PEIGNOT || font == ArtesanalFont.LUNATIX -> FontFamily.SansSerif
            else -> FontFamily.Serif
        }
    }

    private fun findLocalFontFile(font: ArtesanalFont): File? {
        val searchDirs = listOf(
            File("fonts"),
            File("src/main/resources/fonts")
        )

        val candidateKeywords = getCandidateKeywords(font)

        for (dir in searchDirs) {
            if (!dir.exists() || !dir.isDirectory) continue
            val files = dir.listFiles { f ->
                val name = f.name.lowercase()
                (name.endsWith(".ttf") || name.endsWith(".otf"))
            } ?: continue

            for (file in files) {
                val base = file.nameWithoutExtension.lowercase()
                    .replace("-", "")
                    .replace("_", "")
                    .replace(" ", "")
                    .replace(",", "")
                for (kw in candidateKeywords) {
                    val normalizedKw = kw.lowercase()
                        .replace("-", "")
                        .replace("_", "")
                        .replace(" ", "")
                    if (base.contains(normalizedKw)) {
                        return file
                    }
                }
            }
        }
        return null
    }

    private fun tryLoadFromResource(font: ArtesanalFont): FontFamily? {
        val candidateKeywords = getCandidateKeywords(font)
        val extensions = listOf(".ttf", ".otf", "-Regular.ttf", "-Regular.otf")

        val classLoader = Thread.currentThread().contextClassLoader ?: FontRegistry::class.java.classLoader

        for (kw in candidateKeywords) {
            for (ext in extensions) {
                val path = "fonts/$kw$ext"
                val url = classLoader.getResource(path)
                if (url != null) {
                    try {
                        return FontFamily(Font(path))
                    } catch (ignored: Exception) {
                    }
                }
            }
        }
        return null
    }

    private fun getCandidateKeywords(font: ArtesanalFont): List<String> {
        return when (font) {
            ArtesanalFont.GARAMOND -> listOf("ebgaramond", "garamond")
            ArtesanalFont.LORA -> listOf("lora")
            ArtesanalFont.INTER -> listOf("inter")
            ArtesanalFont.BAUHAUS -> listOf("bauhaus")
            ArtesanalFont.COURIER_PRIME -> listOf("courierprime", "courier")
            ArtesanalFont.OLIVETTI -> listOf("olivettineue")
            ArtesanalFont.OLIVETTI_STUDIO -> listOf("studio21", "underwood", "zai")
            ArtesanalFont.ADLER -> listOf("adler")
            ArtesanalFont.TRAJAN -> listOf("trajan")
            ArtesanalFont.PEIGNOT -> listOf("peignot")
            ArtesanalFont.BEHRENS -> listOf("behrens")
            ArtesanalFont.UKIYO_MIND -> listOf("ukiyomind", "ukiyo")
            ArtesanalFont.LUNATIX -> listOf("lunatix")
        }
    }
}
