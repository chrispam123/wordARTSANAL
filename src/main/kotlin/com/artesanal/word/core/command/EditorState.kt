package com.artesanal.word.core.command

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Style
import com.artesanal.word.core.model.TextPosition

/**
 * Estado reactivo del editor conectado con Compose.
 * Administra el Documento actual, la posición del Cursor, el Estilo Activo y el Historial.
 */
class EditorState(
    initialDocument: Document = Document()
) {
    var document by mutableStateOf(initialDocument)
        private set

    var cursor by mutableStateOf(TextPosition(0, 0))
        private set

    var activeStyle by mutableStateOf(Style(fontSizeSp = 16f))
        private set

    private val history = EditorHistory()

    var canUndo by mutableStateOf(false)
        private set

    var canRedo by mutableStateOf(false)
        private set

    private fun updateHistoryFlags() {
        canUndo = history.canUndo
        canRedo = history.canRedo
    }

    fun executeCommand(command: DocumentCommand) {
        val result = command.execute(document, cursor)
        document = result.document
        cursor = result.cursor
        history.pushExecuted(command)
        updateHistoryFlags()
    }

    fun undo() {
        val cmd = history.popUndo() ?: return
        val result = cmd.undo(document)
        document = result.document
        cursor = result.cursor
        updateHistoryFlags()
    }

    fun redo() {
        val cmd = history.popRedo() ?: return
        val result = cmd.execute(document, cursor)
        document = result.document
        cursor = result.cursor
        updateHistoryFlags()
    }

    fun typeText(text: String) {
        executeCommand(InsertTextCommand(text, activeStyle))
    }

    fun deleteBackwards() {
        executeCommand(DeleteBackwardsCommand())
    }

    fun insertNewLine() {
        executeCommand(InsertParagraphCommand())
    }

    fun toggleBold() {
        activeStyle = activeStyle.toggleBold()
    }

    fun toggleItalic() {
        activeStyle = activeStyle.toggleItalic()
    }

    fun setFontSize(size: Float) {
        activeStyle = activeStyle.withFontSize(size)
    }

    fun moveCursor(paragraphIndex: Int, offset: Int) {
        val validP = paragraphIndex.coerceIn(0, (document.paragraphs.size - 1).coerceAtLeast(0))
        val maxOffset = if (document.paragraphs.isNotEmpty()) document.paragraphs[validP].length else 0
        cursor = TextPosition(validP, offset.coerceIn(0, maxOffset))
    }

    fun moveCursorLeft() {
        if (cursor.offset > 0) {
            cursor = cursor.copy(offset = cursor.offset - 1)
        } else if (cursor.paragraphIndex > 0) {
            val prevP = cursor.paragraphIndex - 1
            cursor = TextPosition(prevP, document.paragraphs[prevP].length)
        }
    }

    fun moveCursorRight() {
        val currentP = document.paragraphs[cursor.paragraphIndex]
        if (cursor.offset < currentP.length) {
            cursor = cursor.copy(offset = cursor.offset + 1)
        } else if (cursor.paragraphIndex < document.paragraphs.size - 1) {
            cursor = TextPosition(cursor.paragraphIndex + 1, 0)
        }
    }

    fun moveCursorUp() {
        if (cursor.paragraphIndex > 0) {
            val targetP = cursor.paragraphIndex - 1
            val targetLen = document.paragraphs[targetP].length
            cursor = TextPosition(targetP, cursor.offset.coerceAtMost(targetLen))
        }
    }

    fun moveCursorDown() {
        if (cursor.paragraphIndex < document.paragraphs.size - 1) {
            val targetP = cursor.paragraphIndex + 1
            val targetLen = document.paragraphs[targetP].length
            cursor = TextPosition(targetP, cursor.offset.coerceAtMost(targetLen))
        }
    }
}
