package com.artesanal.word.ui.io

import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection

/**
 * Gestor del portapapeles nativo del sistema operativo (Windows).
 * Permite copiar y recuperar texto plano de forma segura.
 */
object ClipboardManager {

    fun setPlainText(text: String) {
        if (text.isEmpty()) return
        try {
            val selection = StringSelection(text)
            Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
        } catch (e: Exception) {
            System.err.println("[ClipboardManager] Error al copiar al portapapeles: ${e.message}")
        }
    }

    fun getPlainText(): String? {
        return try {
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                clipboard.getData(DataFlavor.stringFlavor) as? String
            } else {
                null
            }
        } catch (e: Exception) {
            System.err.println("[ClipboardManager] Error al leer del portapapeles: ${e.message}")
            null
        }
    }
}
