package com.artesanal.word.core

import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClipboardCommandTest {

    @Test
    fun testCopySelectionSingleParagraph() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Manuscrito Artesanal de Prueba")))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar "Artesanal" (offset 11 a 20)
        state.setSelectionRange(TextPosition(0, 11), TextPosition(0, 20))
        val copied = state.copySelection()

        assertEquals("Artesanal", copied)
        // El documento debe permanecer intacto
        assertEquals("Manuscrito Artesanal de Prueba", state.document.paragraphs[0].plainText)
    }

    @Test
    fun testCopySelectionMultiParagraph() {
        val doc = Document(
            paragraphs = listOf(
                Paragraph(listOf(TextRun("Primer párrafo largo."))),
                Paragraph(listOf(TextRun("Segundo párrafo del autor."))),
                Paragraph(listOf(TextRun("Tercer párrafo final.")))
            )
        )
        val state = EditorState(initialDocument = doc)

        // Seleccionar desde "largo." hasta "Tercer"
        state.setSelectionRange(TextPosition(0, 15), TextPosition(2, 6))
        val copied = state.copySelection()

        assertEquals("largo.\nSegundo párrafo del autor.\nTercer", copied)
    }

    @Test
    fun testCutSelectionAndUndo() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Hola Hermoso Mundo")))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar " Hermoso" (offset 4 a 12)
        state.setSelectionRange(TextPosition(0, 4), TextPosition(0, 12))
        val cut = state.cutSelection()

        assertEquals(" Hermoso", cut)
        assertEquals("Hola Mundo", state.document.paragraphs[0].plainText)
        assertNull(state.selection)

        // Undo debe restaurar el texto original
        state.undo()
        assertEquals("Hola Hermoso Mundo", state.document.paragraphs[0].plainText)

        // Redo debe cortar de nuevo
        state.redo()
        assertEquals("Hola Mundo", state.document.paragraphs[0].plainText)
    }

    @Test
    fun testPasteSingleLineTextAndUndo() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Editor .")))))
        val state = EditorState(initialDocument = doc)
        state.moveCursor(0, 7) // entre "Editor " y "."

        state.pasteText("Artesanal")

        assertEquals("Editor Artesanal.", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 16), state.cursor)

        // Undo debe retirar todo el texto pegado en un solo paso
        state.undo()
        assertEquals("Editor .", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 7), state.cursor)

        // Redo vuelve a pegar
        state.redo()
        assertEquals("Editor Artesanal.", state.document.paragraphs[0].plainText)
    }

    @Test
    fun testPasteMultiLineTextCreatesParagraphsAndUndoesAtomically() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("Inicio Fin")))))
        val state = EditorState(initialDocument = doc)
        state.moveCursor(0, 7) // después de "Inicio "

        val textToPaste = "Línea Uno\r\nLínea Dos\nLínea Tres"
        state.pasteText(textToPaste)

        // Debe haber 3 párrafos ahora:
        // Párrafo 0: "Inicio Línea Uno"
        // Párrafo 1: "Línea Dos"
        // Párrafo 2: "Línea TresFin"
        assertEquals(3, state.document.paragraphs.size)
        assertEquals("Inicio Línea Uno", state.document.paragraphs[0].plainText)
        assertEquals("Línea Dos", state.document.paragraphs[1].plainText)
        assertEquals("Línea TresFin", state.document.paragraphs[2].plainText)
        assertEquals(TextPosition(2, "Línea Tres".length), state.cursor)

        // Undo atómico: revierte todo a un único párrafo original
        state.undo()
        assertEquals(1, state.document.paragraphs.size)
        assertEquals("Inicio Fin", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 7), state.cursor)

        // Redo vuelve a reconstruir los 3 párrafos
        state.redo()
        assertEquals(3, state.document.paragraphs.size)
        assertEquals("Inicio Línea Uno", state.document.paragraphs[0].plainText)
        assertEquals("Línea Dos", state.document.paragraphs[1].plainText)
        assertEquals("Línea TresFin", state.document.paragraphs[2].plainText)
    }

    @Test
    fun testPasteReplacingSelection() {
        val doc = Document(paragraphs = listOf(Paragraph(listOf(TextRun("El texto VIEJO se va")))))
        val state = EditorState(initialDocument = doc)

        // Seleccionar "VIEJO"
        state.setSelectionRange(TextPosition(0, 9), TextPosition(0, 14))
        state.pasteText("NUEVO")

        assertEquals("El texto NUEVO se va", state.document.paragraphs[0].plainText)
        assertNull(state.selection)

        // Undo
        state.undo()
        assertEquals("El texto VIEJO se va", state.document.paragraphs[0].plainText)
    }
}
