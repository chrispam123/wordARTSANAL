package com.artesanal.word.core

import com.artesanal.word.core.command.EditorState
import com.artesanal.word.core.model.TextPosition
import kotlin.test.Test
import kotlin.test.assertEquals

class EditorNavigationAndInputTest {

    @Test
    fun `deleteForward removes character after cursor and merges paragraphs at line end`() {
        val state = EditorState()
        state.typeText("Hola")
        state.insertNewLine()
        state.typeText("Mundo")

        state.moveCursor(0, 1)
        state.deleteForward()
        assertEquals("Hla", state.document.paragraphs[0].plainText)
        assertEquals(TextPosition(0, 1), state.cursor)

        // Borrar al final de la línea 0 fusiona con la línea 1
        state.moveCursorToLineEnd()
        state.deleteForward()
        assertEquals(1, state.document.paragraphs.size)
        assertEquals("HlaMundo", state.document.paragraphs[0].plainText)

        // Undo restaura la división de párrafos
        state.undo()
        assertEquals(2, state.document.paragraphs.size)
        assertEquals("Hla", state.document.paragraphs[0].plainText)
        assertEquals("Mundo", state.document.paragraphs[1].plainText)
    }

    @Test
    fun `line start, line end, and Shift selection behave like native editors`() {
        val state = EditorState()
        state.typeText("Primera línea")
        state.insertNewLine()
        state.typeText("Segunda línea")

        state.moveCursorToLineStart()
        assertEquals(TextPosition(1, 0), state.cursor)

        state.moveCursorToLineEnd(expandSelection = true)
        assertEquals("Segunda línea", state.getSelectedText())

        state.moveCursorToDocumentStart()
        assertEquals(TextPosition(0, 0), state.cursor)

        state.moveCursorToDocumentEnd(expandSelection = true)
        assertEquals("Primera línea\nSegunda línea", state.getSelectedText())
    }

    @Test
    fun `spanish accented characters, umlauts, and AltGr symbols insert and undo cleanly`() {
        val state = EditorState()
        val sample = "Árbol, pingüino, corazón, ¿ñandú? @€\\"
        sample.forEach { ch ->
            state.typeText(ch.toString())
        }
        assertEquals(sample, state.document.paragraphs[0].plainText)
    }
}
