package com.artesanal.word.core

import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.ArtesanalFont
import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.Style
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EditorCoreTest {

    @Test
    fun testInsertTextAndUndoRedo() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("")))))
        val state = EditorState(initialDocument = doc)

        // Escribir "Hola"
        state.typeText("Hola")
        assertEquals("Hola", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 4), state.cursor)
        assertTrue(state.canUndo)

        // Deshacer (Undo)
        state.undo()
        assertEquals("", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 0), state.cursor)
        assertTrue(state.canRedo)

        // Rehacer (Redo)
        state.redo()
        assertEquals("Hola", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 4), state.cursor)
    }

    @Test
    fun testInsertNewLineAndMergeBackwards() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Linea 1")))))
        val state = EditorState(initialDocument = doc)
        state.moveCursor(0, 7) // Al final de "Linea 1"

        // Presionar Enter
        state.insertNewLine()
        assertEquals(2, state.document.paragraphCount)
        assertEquals(TextPosition(1, 0), state.cursor)

        // Escribir en la nueva línea
        state.typeText("Linea 2")
        assertEquals("Linea 2", state.document.paragraphs[1].plainText)

        // Mover cursor al inicio de linea 2 y borrar hacia atrás (fusionar párrafos)
        state.moveCursor(1, 0)
        state.deleteBackwards()
        assertEquals(1, state.document.paragraphCount)
        assertEquals("Linea 1Linea 2", state.document.paragraphs[0].plainText)
    }

    @Test
    fun testApplyStyleToSelection() {
        // Texto: "Palabra Uno Dos"
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Palabra Uno Dos")))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar "Uno" (offset 8 a 11)
        state.setSelectionRange(TextPosition(0, 8), TextPosition(0, 11))
        assertTrue(state.hasSelection)

        // Aplicar Negrita a la selección
        state.toggleBold()

        val runs = state.document.paragraphs[0].runs
        // Debe haberse dividido en 3 runs: "Palabra " (normal), "Uno" (negrita), " Dos" (normal)
        assertEquals(3, runs.size)
        assertEquals("Palabra ", runs[0].text)
        assertFalse(runs[0].style.isBold)

        assertEquals("Uno", runs[1].text)
        assertTrue(runs[1].style.isBold)

        assertEquals(" Dos", runs[2].text)
        assertFalse(runs[2].style.isBold)

        // Probar Undo de formato
        state.undo()
        assertEquals(1, state.document.paragraphs[0].runs.size)
        assertFalse(state.document.paragraphs[0].runs[0].style.isBold)
    }

    @Test
    fun testDeleteSelectionAndReplace() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Hola Mundo Hermoso")))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar " Mundo" (offset 4 a 10)
        state.setSelectionRange(TextPosition(0, 4), TextPosition(0, 10))

        // Escribir " Planeta" reemplazando la selección
        state.typeText(" Planeta")

        assertEquals("Hola Planeta Hermoso", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 12), state.cursor)
    }

    @Test
    fun testWordCount() {
        val doc = Document(
            paragraphs = listOf(
                Paragraph(listOf(TextRun("El software artesanal "))),
                Paragraph(listOf(TextRun("requiere cuidado y detalle.")))
            )
        )
        assertEquals(7, doc.totalWords)
    }

    @Test
    fun testTypingWithActiveStyleAndSpaces() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("")))))
        val state = EditorState(initialDocument = doc)

        // Activar negrita antes de escribir
        state.toggleBold()
        assertTrue(state.activeStyle.isBold)

        // Escribir palabra
        state.typeText("hola")
        assertTrue(state.activeStyle.isBold)

        // Escribir espacio
        state.typeText(" ")
        assertTrue(state.activeStyle.isBold)

        // Escribir segunda palabra
        state.typeText("mundo")
        assertTrue(state.activeStyle.isBold)

        assertEquals("hola mundo", state.document.paragraphs[0].plainText)
        val runs = state.document.paragraphs[0].runs
        assertEquals(1, runs.size)
        assertEquals("hola mundo", runs[0].text)
        assertTrue(runs[0].style.isBold)
    }

    @Test
    fun testApplyFontToSelectionAndUndo() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Título de Manuscrito", Style(font = ArtesanalFont.INTER))))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar "Título" (offset 0 a 6)
        state.setSelectionRange(TextPosition(0, 0), TextPosition(0, 6))

        // Aplicar fuente monumental TRAJAN a la selección
        state.setFont(ArtesanalFont.TRAJAN)

        val runs = state.document.paragraphs[0].runs
        assertEquals(2, runs.size)
        assertEquals("Título", runs[0].text)
        assertEquals(ArtesanalFont.TRAJAN, runs[0].style.font)

        assertEquals(" de Manuscrito", runs[1].text)
        assertEquals(ArtesanalFont.INTER, runs[1].style.font)

        // Deshacer (Undo) debe restaurar la fuente original
        state.undo()
        assertEquals(1, state.document.paragraphs[0].runs.size)
        assertEquals(ArtesanalFont.INTER, state.document.paragraphs[0].runs[0].style.font)
    }
}
