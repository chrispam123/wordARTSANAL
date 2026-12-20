package com.artesanal.word.core.command

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.artesanal.word.core.model.*
import java.io.File

/**
 * Estado reactivo del editor conectado con Compose.
 * Administra el Documento actual, archivo asociado, estado de guardado,
 * la posición del Cursor, el Rango de Selección, el Estilo Activo y el Historial.
 */
class EditorState(
    initialDocument: Document = Document(),
    initialFile: File? = null
) {
    var document by mutableStateOf(initialDocument)
        private set

    var currentFile by mutableStateOf<File?>(initialFile)
        private set

    var isDirty by mutableStateOf(false)
        private set

    var cursor by mutableStateOf(TextPosition(0, 0))
        private set

    var selection by mutableStateOf<TextSelection?>(null)
        private set

    val hasSelection: Boolean
        get() = selection != null && !selection!!.isCollapsed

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
        isDirty = true
        history.pushExecuted(command)
        updateHistoryFlags()
    }

    fun undo() {
        val cmd = history.popUndo() ?: return
        val result = cmd.undo(document)
        document = result.document
        cursor = result.cursor
        selection = null
        isDirty = true
        updateHistoryFlags()
    }

    fun redo() {
        val cmd = history.popRedo() ?: return
        val result = cmd.execute(document, cursor)
        document = result.document
        cursor = result.cursor
        selection = null
        isDirty = true
        updateHistoryFlags()
    }

    fun markSaved(file: File) {
        currentFile = file
        isDirty = false
        document = document.copy(title = file.nameWithoutExtension)
    }

    fun openDocument(newDocument: Document, file: File?) {
        document = newDocument
        currentFile = file
        cursor = TextPosition(0, 0)
        selection = null
        history.clear()
        isDirty = false
        updateHistoryFlags()
    }

    fun newDocument() {
        document = Document()
        currentFile = null
        cursor = TextPosition(0, 0)
        selection = null
        history.clear()
        isDirty = false
        updateHistoryFlags()
    }

    fun setSelectionRange(start: TextPosition, end: TextPosition) {
        selection = TextSelection(start, end)
        cursor = end
    }

    fun selectAll() {
        val lastP = (document.paragraphs.size - 1).coerceAtLeast(0)
        val lastLen = if (document.paragraphs.isNotEmpty()) document.paragraphs[lastP].length else 0
        setSelectionRange(TextPosition(0, 0), TextPosition(lastP, lastLen))
    }

    fun clearSelection() {
        selection = null
    }

    fun getSelectedText(): String? {
        val sel = selection ?: return null
        if (sel.isCollapsed) return null
        val nStart = sel.normalizedStart
        val nEnd = sel.normalizedEnd

        if (nStart.paragraphIndex == nEnd.paragraphIndex) {
            val p = document.paragraphs.getOrNull(nStart.paragraphIndex) ?: return null
            val s = nStart.offset.coerceIn(0, p.length)
            val e = nEnd.offset.coerceIn(0, p.length)
            return p.plainText.substring(s, e)
        } else {
            val sb = StringBuilder()
            val firstP = document.paragraphs.getOrNull(nStart.paragraphIndex)
            if (firstP != null) {
                sb.append(firstP.plainText.substring(nStart.offset.coerceIn(0, firstP.length)))
            }
            for (i in (nStart.paragraphIndex + 1) until nEnd.paragraphIndex) {
                sb.append("\n")
                sb.append(document.paragraphs[i].plainText)
            }
            val lastP = document.paragraphs.getOrNull(nEnd.paragraphIndex)
            if (lastP != null) {
                sb.append("\n")
                sb.append(lastP.plainText.substring(0, nEnd.offset.coerceIn(0, lastP.length)))
            }
            return sb.toString()
        }
    }

    fun copySelection(): String? {
        return getSelectedText()
    }

    fun cutSelection(): String? {
        val text = getSelectedText() ?: return null
        if (hasSelection) {
            executeCommand(DeleteSelectionCommand(selection!!))
            clearSelection()
        }
        return text
    }

    fun pasteText(text: String) {
        if (text.isEmpty()) return
        executeCommand(PasteTextCommand(text, activeStyle, selection))
        clearSelection()
    }

    fun typeText(text: String) {
        if (hasSelection) {
            executeCommand(DeleteSelectionCommand(selection!!))
            clearSelection()
        }
        executeCommand(InsertTextCommand(text, activeStyle))
    }

    fun deleteBackwards() {
        if (hasSelection) {
            executeCommand(DeleteSelectionCommand(selection!!))
            clearSelection()
        } else {
            executeCommand(DeleteBackwardsCommand())
        }
    }

    fun deleteForward() {
        if (hasSelection) {
            executeCommand(DeleteSelectionCommand(selection!!))
            clearSelection()
        } else {
            executeCommand(DeleteForwardCommand())
        }
    }

    fun insertNewLine() {
        if (hasSelection) {
            executeCommand(DeleteSelectionCommand(selection!!))
            clearSelection()
        }
        executeCommand(InsertParagraphCommand())
    }

    fun toggleBold() {
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, toggleBold = true))
        } else {
            activeStyle = activeStyle.toggleBold()
        }
    }

    fun toggleItalic() {
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, toggleItalic = true))
        } else {
            activeStyle = activeStyle.toggleItalic()
        }
    }

    fun toggleUnderline() {
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, toggleUnderline = true))
        } else {
            activeStyle = activeStyle.toggleUnderline()
        }
    }

    val currentParagraphAlignment: TextAlignment
        get() = document.paragraphs.getOrNull(cursor.paragraphIndex)?.alignment ?: TextAlignment.LEFT

    fun setParagraphAlignment(alignment: TextAlignment) {
        executeCommand(SetParagraphAlignmentCommand(alignment, selection))
    }

    fun cycleParagraphAlignment() {
        val next = when (currentParagraphAlignment) {
            TextAlignment.LEFT -> TextAlignment.CENTER
            TextAlignment.CENTER -> TextAlignment.RIGHT
            TextAlignment.RIGHT, TextAlignment.JUSTIFY -> TextAlignment.LEFT
        }
        setParagraphAlignment(next)
    }

    fun increaseFontSize(delta: Float = 1f) {
        val newSize = (activeStyle.fontSizeSp + delta).coerceIn(8f, 96f)
        activeStyle = activeStyle.withFontSize(newSize)
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, newFontSize = newSize))
        }
    }

    fun decreaseFontSize(delta: Float = 1f) {
        val newSize = (activeStyle.fontSizeSp - delta).coerceIn(8f, 96f)
        activeStyle = activeStyle.withFontSize(newSize)
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, newFontSize = newSize))
        }
    }

    fun setFontSize(size: Float) {
        val validSize = size.coerceIn(8f, 96f)
        activeStyle = activeStyle.withFontSize(validSize)
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, newFontSize = validSize))
        }
    }

    fun setFont(newFont: ArtesanalFont) {
        activeStyle = activeStyle.withFont(newFont)
        if (hasSelection) {
            executeCommand(ApplyStyleRangeCommand(selection!!, newFont = newFont))
        }
    }

    fun moveCursor(paragraphIndex: Int, offset: Int, expandSelection: Boolean = false) {
        val validP = paragraphIndex.coerceIn(0, (document.paragraphs.size - 1).coerceAtLeast(0))
        val maxOffset = if (document.paragraphs.isNotEmpty()) document.paragraphs[validP].length else 0
        val targetPos = TextPosition(validP, offset.coerceIn(0, maxOffset))

        if (expandSelection) {
            val anchor = selection?.start ?: cursor
            cursor = targetPos
            selection = TextSelection(anchor, targetPos)
        } else {
            cursor = targetPos
            selection = null
        }
    }

    fun moveCursorLeft(expandSelection: Boolean = false) {
        val targetPos = if (cursor.offset > 0) {
            cursor.copy(offset = cursor.offset - 1)
        } else if (cursor.paragraphIndex > 0) {
            val prevP = cursor.paragraphIndex - 1
            TextPosition(prevP, document.paragraphs[prevP].length)
        } else {
            cursor
        }
        updateCursorMovement(targetPos, expandSelection, isBackward = true)
    }

    fun moveCursorRight(expandSelection: Boolean = false) {
        val currentP = document.paragraphs[cursor.paragraphIndex]
        val targetPos = if (cursor.offset < currentP.length) {
            cursor.copy(offset = cursor.offset + 1)
        } else if (cursor.paragraphIndex < document.paragraphs.size - 1) {
            TextPosition(cursor.paragraphIndex + 1, 0)
        } else {
            cursor
        }
        updateCursorMovement(targetPos, expandSelection, isBackward = false)
    }

    fun moveCursorUp(expandSelection: Boolean = false) {
        val targetPos = if (cursor.paragraphIndex > 0) {
            val targetP = cursor.paragraphIndex - 1
            val targetLen = document.paragraphs[targetP].length
            TextPosition(targetP, cursor.offset.coerceAtMost(targetLen))
        } else {
            TextPosition(0, 0)
        }
        updateCursorMovement(targetPos, expandSelection, isBackward = true)
    }

    fun moveCursorDown(expandSelection: Boolean = false) {
        val targetPos = if (cursor.paragraphIndex < document.paragraphs.size - 1) {
            val targetP = cursor.paragraphIndex + 1
            val targetLen = document.paragraphs[targetP].length
            TextPosition(targetP, cursor.offset.coerceAtMost(targetLen))
        } else {
            val lastP = document.paragraphs.size - 1
            TextPosition(lastP, document.paragraphs[lastP].length)
        }
        updateCursorMovement(targetPos, expandSelection, isBackward = false)
    }

    fun moveCursorToLineStart(expandSelection: Boolean = false) {
        moveCursor(cursor.paragraphIndex, 0, expandSelection)
    }

    fun moveCursorToLineEnd(expandSelection: Boolean = false) {
        val currentLen = document.paragraphs.getOrNull(cursor.paragraphIndex)?.length ?: 0
        moveCursor(cursor.paragraphIndex, currentLen, expandSelection)
    }

    fun moveCursorToDocumentStart(expandSelection: Boolean = false) {
        moveCursor(0, 0, expandSelection)
    }

    fun moveCursorToDocumentEnd(expandSelection: Boolean = false) {
        val lastP = (document.paragraphs.size - 1).coerceAtLeast(0)
        val lastLen = document.paragraphs.getOrNull(lastP)?.length ?: 0
        moveCursor(lastP, lastLen, expandSelection)
    }

    fun moveCursorPageUp(expandSelection: Boolean = false) {
        val targetP = (cursor.paragraphIndex - 12).coerceAtLeast(0)
        val targetLen = document.paragraphs.getOrNull(targetP)?.length ?: 0
        moveCursor(targetP, cursor.offset.coerceAtMost(targetLen), expandSelection)
    }

    fun moveCursorPageDown(expandSelection: Boolean = false) {
        val lastP = (document.paragraphs.size - 1).coerceAtLeast(0)
        val targetP = (cursor.paragraphIndex + 12).coerceAtMost(lastP)
        val targetLen = document.paragraphs.getOrNull(targetP)?.length ?: 0
        moveCursor(targetP, cursor.offset.coerceAtMost(targetLen), expandSelection)
    }

    private fun updateCursorMovement(targetPos: TextPosition, expandSelection: Boolean, isBackward: Boolean) {
        if (expandSelection) {
            val anchor = selection?.start ?: cursor
            cursor = targetPos
            selection = TextSelection(anchor, targetPos)
        } else {
            if (hasSelection) {
                // Si había selección y se presiona una flecha sin Shift, colapsar al borde correspondiente
                cursor = if (isBackward) selection!!.normalizedStart else selection!!.normalizedEnd
                selection = null
            } else {
                cursor = targetPos
            }
        }
    }
}
