package com.artesanal.word.io

import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.*
import java.io.File
import kotlin.test.*

class ArtDocumentStorageTest {

    @Test
    fun testSerializeAndDeserializeArtFormat() {
        val originalDoc = Document(
            title = "Mi Manuscrito",
            paragraphs = listOf(
                Paragraph(
                    runs = listOf(
                        TextRun("Capítulo 1: ", Style(font = ArtesanalFont.TRAJAN, isBold = true, fontSizeSp = 22f)),
                        TextRun("El inicio del viaje artesanal.", Style(font = ArtesanalFont.OLIVETTI, isItalic = true, fontSizeSp = 18f))
                    ),
                    alignment = TextAlignment.CENTER
                ),
                Paragraph(
                    runs = listOf(
                        TextRun("Este es el cuerpo del texto con fuente estándar.")
                    ),
                    alignment = TextAlignment.LEFT
                )
            ),
            pageFormat = PageFormat(widthMm = 210f, heightMm = 297f)
        )

        // 1. Serializar a formato .art (JSON)
        val json = ArtDocumentStorage.serialize(originalDoc)
        assertTrue(json.contains("Mi Manuscrito"))
        assertTrue(json.contains("Capítulo 1: "))
        assertTrue(json.contains("CENTER"))

        // 2. Deserializar
        val restoredDoc = ArtDocumentStorage.deserialize(json)

        // 3. Verificación de fidelidad 100%
        assertEquals(originalDoc.title, restoredDoc.title)
        assertEquals(2, restoredDoc.paragraphs.size)
        assertEquals(TextAlignment.CENTER, restoredDoc.paragraphs[0].alignment)

        val run1 = restoredDoc.paragraphs[0].runs[0]
        assertEquals("Capítulo 1: ", run1.text)
        assertEquals(ArtesanalFont.TRAJAN, run1.style.font)
        assertTrue(run1.style.isBold)
        assertEquals(22f, run1.style.fontSizeSp)

        val run2 = restoredDoc.paragraphs[0].runs[1]
        assertEquals("El inicio del viaje artesanal.", run2.text)
        assertEquals(ArtesanalFont.OLIVETTI, run2.style.font)
        assertTrue(run2.style.isItalic)
        assertEquals(18f, run2.style.fontSizeSp)
    }

    @Test
    fun testSaveAndLoadFile() {
        val tempDir = File(System.getProperty("java.io.tmpdir"), "word_art_tests")
        tempDir.mkdirs()
        val tempFile = File(tempDir, "prueba_guardado")

        try {
            val doc = Document(
                title = "Prueba Guardado",
                paragraphs = listOf(
                    Paragraph(listOf(TextRun("Texto guardado en disco con formato .art")))
                )
            )

            // Guardar asegurando extensión .art
            val savedFile = ArtDocumentStorage.saveToFile(doc, tempFile)
            assertTrue(savedFile.name.endsWith(".art"))
            assertTrue(savedFile.exists())

            // Cargar archivo
            val loadedDoc = ArtDocumentStorage.loadFromFile(savedFile)
            assertEquals("prueba_guardado", loadedDoc.title)
            assertEquals(1, loadedDoc.paragraphs.size)
            assertEquals("Texto guardado en disco con formato .art", loadedDoc.paragraphs[0].plainText)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun testImportPlainText() {
        val tempFile = File.createTempFile("nota_rapida", ".txt")
        try {
            tempFile.writeText("Primera línea de nota\nSegunda línea de nota\nTercera línea de nota")

            val doc = ArtDocumentStorage.loadFromFile(tempFile)
            assertEquals(3, doc.paragraphs.size)
            assertEquals("Primera línea de nota", doc.paragraphs[0].plainText)
            assertEquals("Segunda línea de nota", doc.paragraphs[1].plainText)
            assertEquals("Tercera línea de nota", doc.paragraphs[2].plainText)
        } finally {
            tempFile.delete()
        }
    }

    @Test
    fun testEditorStateDirtyTracking() {
        val state = EditorState()
        assertFalse(state.isDirty)
        assertNull(state.currentFile)

        // Escribir texto activa isDirty = true
        state.typeText("Letras de prueba")
        assertTrue(state.isDirty)

        // Guardar marca isDirty = false
        val dummyFile = File("prueba.art")
        state.markSaved(dummyFile)
        assertFalse(state.isDirty)
        assertEquals(dummyFile, state.currentFile)

        // Nuevo cambio activa isDirty = true
        state.deleteBackwards()
        assertTrue(state.isDirty)

        // Deshacer también mantiene isDirty
        state.undo()
        assertTrue(state.isDirty)
    }
}
