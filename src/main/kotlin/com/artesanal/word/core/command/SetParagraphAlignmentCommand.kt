package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.TextAlignment
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextSelection

/**
 * Comando reversible (Undo/Redo) para cambiar la alineación de uno o varios párrafos.
 */
class SetParagraphAlignmentCommand(
    private val targetAlignment: TextAlignment,
    private val selection: TextSelection? = null
) : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        if (document.paragraphs.isEmpty()) {
            return CommandResult(document, cursor)
        }

        val startP = if (selection != null && !selection.isCollapsed) {
            selection.normalizedStart.paragraphIndex
        } else {
            cursor.paragraphIndex
        }.coerceIn(0, document.paragraphs.lastIndex)

        val endP = if (selection != null && !selection.isCollapsed) {
            selection.normalizedEnd.paragraphIndex
        } else {
            cursor.paragraphIndex
        }.coerceIn(0, document.paragraphs.lastIndex)

        val updatedParagraphs = document.paragraphs.mapIndexed { index, paragraph ->
            if (index in startP..endP) {
                paragraph.copy(alignment = targetAlignment)
            } else {
                paragraph
            }
        }

        return CommandResult(document.copy(paragraphs = updatedParagraphs), cursor)
    }

    override fun undo(document: Document): CommandResult {
        return CommandResult(previousDocument, previousCursor)
    }
}
