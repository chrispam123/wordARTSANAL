package com.artesanal.word.io

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextRun
import kotlinx.serialization.json.Json
import java.io.File

object ArtDocumentStorage {
    const val FILE_EXTENSION = "art"
    const val EXTENSION_WITH_DOT = ".art"

    val jsonConfig = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Serializa un documento a formato JSON de archivo .art
     */
    fun serialize(document: Document): String {
        return jsonConfig.encodeToString(Document.serializer(), document)
    }

    /**
     * Reconstruye un documento desde el contenido JSON de un archivo .art
     */
    fun deserialize(jsonContent: String): Document {
        return jsonConfig.decodeFromString(Document.serializer(), jsonContent)
    }

    /**
     * Guarda el documento en disco asegurando la extensión .art
     */
    fun saveToFile(document: Document, file: File): File {
        val targetFile = if (file.name.endsWith(EXTENSION_WITH_DOT, ignoreCase = true)) {
            file
        } else {
            File(file.parentFile, "${file.name}$EXTENSION_WITH_DOT")
        }

        // Actualizar título con el nombre del archivo sin extensión
        val docToSave = document.copy(title = targetFile.nameWithoutExtension)
        val json = serialize(docToSave)
        targetFile.writeText(json, Charsets.UTF_8)
        return targetFile
    }

    /**
     * Carga un documento desde un archivo .art o importa un archivo .txt plano
     */
    fun loadFromFile(file: File): Document {
        require(file.exists()) { "El archivo ${file.absolutePath} no existe." }

        return if (file.extension.equals("txt", ignoreCase = true)) {
            loadFromPlainText(file)
        } else {
            val content = file.readText(Charsets.UTF_8)
            deserialize(content)
        }
    }

    /**
     * Importador de texto plano (.txt) convirtiendo cada línea en un Paragraph de wordARTESANAL
     */
    private fun loadFromPlainText(file: File): Document {
        val lines = file.readLines(Charsets.UTF_8)
        val paragraphs = if (lines.isEmpty()) {
            listOf(Paragraph(listOf(TextRun(""))))
        } else {
            lines.map { line ->
                Paragraph(listOf(TextRun(line)))
            }
        }
        return Document(
            title = file.nameWithoutExtension,
            paragraphs = paragraphs
        )
    }
}
