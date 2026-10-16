package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun

/**
 * Comando para borrar el carácter inmediatamente anterior al cursor (tecla Backspace).
 * Soporta fusión de párrafos si el cursor está al inicio de un párrafo (offset == 0).
 */
class DeleteBackwardsCommand : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        if (cursor.paragraphIndex == 0 && cursor.offset == 0) {
            // Nada que borrar al principio del documento
            executedCursor = cursor
            return CommandResult(document, cursor)
        }

        val pIndex = cursor.paragraphIndex

        if (cursor.offset > 0) {
            // Borrado dentro del mismo párrafo
            val paragraph = document.paragraphs[pIndex]
            val runs = paragraph.runs
            val newRuns = deleteSingleCharFromRuns(runs, cursor.offset - 1)
            val newParagraph = paragraph.copy(runs = newRuns)

            val newParagraphs = document.paragraphs.toMutableList()
            newParagraphs[pIndex] = newParagraph
            executedCursor = TextPosition(pIndex, cursor.offset - 1)
            return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
        } else {
            // cursor.offset == 0 y pIndex > 0: Fusionar con el párrafo anterior
            val prevParagraph = document.paragraphs[pIndex - 1]
            val currentParagraph = document.paragraphs[pIndex]
            val joinOffset = prevParagraph.length

            val mergedRuns = prevParagraph.runs + currentParagraph.runs
            val mergedParagraph = prevParagraph.copy(runs = mergedRuns)

            val newParagraphs = document.paragraphs.toMutableList()
            newParagraphs[pIndex - 1] = mergedParagraph
            newParagraphs.removeAt(pIndex)

            executedCursor = TextPosition(pIndex - 1, joinOffset)
            return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
        }
    }

    override fun undo(document: Document): CommandResult {
        return CommandResult(previousDocument, previousCursor)
    }

    private fun deleteSingleCharFromRuns(runs: List<TextRun>, indexToDelete: Int): List<TextRun> {
        val result = mutableListOf<TextRun>()
        var offset = 0
        var deleted = false

        for (run in runs) {
            val runEnd = offset + run.length
            if (!deleted && indexToDelete in offset until runEnd) {
                val localIdx = indexToDelete - offset
                val before = run.text.substring(0, localIdx)
                val after = run.text.substring(localIdx + 1)
                val combined = before + after
                if (combined.isNotEmpty()) {
                    result.add(run.copy(text = combined))
                }
                deleted = true
            } else {
                result.add(run)
            }
            offset = runEnd
        }

        if (result.isEmpty()) result.add(TextRun(""))
        return result
    }
}
