package com.artesanal.word.ui.io

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

object NativeFileDialogs {

    /**
     * Muestra el diálogo nativo de Windows para Guardar archivo (.art)
     */
    fun showSaveDialog(parent: Frame? = null, suggestedName: String? = null): File? {
        val defaultName = if (suggestedName.isNullOrBlank()) {
            "documento.art"
        } else if (suggestedName.endsWith(".art", ignoreCase = true)) {
            suggestedName
        } else {
            "$suggestedName.art"
        }

        val dialog = FileDialog(parent, "Guardar Documento Artesanal (.art)", FileDialog.SAVE).apply {
            file = defaultName
            isVisible = true
        }

        val dir = dialog.directory ?: return null
        val chosenFile = dialog.file ?: return null

        val finalName = if (chosenFile.endsWith(".art", ignoreCase = true)) {
            chosenFile
        } else {
            "$chosenFile.art"
        }

        return File(dir, finalName)
    }

    /**
     * Muestra el diálogo nativo de Windows para Abrir archivo (.art o .txt)
     */
    fun showOpenDialog(parent: Frame? = null): File? {
        val dialog = FileDialog(parent, "Abrir Documento Artesanal (.art, .txt)", FileDialog.LOAD).apply {
            file = "*.art;*.txt"
            setFilenameFilter { _, name ->
                name.endsWith(".art", ignoreCase = true) || name.endsWith(".txt", ignoreCase = true)
            }
            isVisible = true
        }

        val dir = dialog.directory ?: return null
        val chosenFile = dialog.file ?: return null

        return File(dir, chosenFile)
    }

    /**
     * Muestra el diálogo nativo de Windows para Exportar como PDF (.pdf)
     */
    fun showExportPdfDialog(parent: Frame? = null, suggestedName: String? = null): File? {
        val baseName = suggestedName
            ?.removeSuffix(".art")
            ?.removeSuffix(".txt")
            ?.removeSuffix(".pdf")
            ?.takeIf { it.isNotBlank() }
            ?: "documento"

        val dialog = FileDialog(parent, "Exportar como PDF (.pdf)", FileDialog.SAVE).apply {
            file = "$baseName.pdf"
            isVisible = true
        }

        val dir = dialog.directory ?: return null
        val chosenFile = dialog.file ?: return null

        val finalName = if (chosenFile.endsWith(".pdf", ignoreCase = true)) {
            chosenFile
        } else {
            "$chosenFile.pdf"
        }

        return File(dir, finalName)
    }
}
