package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun

/**
 * Comando para borrar el carácter inmediatamente posterior al cursor (tecla Delete / Supr o Fn+Backspace).
 * Soporta fusión con el párrafo siguiente si el cursor está al final de un párrafo.
 */
class DeleteForwardCommand : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        if (document.paragraphs.isEmpty()) {
            return CommandResult(document, cursor)
        }

        val pIndex = cursor.paragraphIndex.coerceIn(0, document.paragraphs.lastIndex)
        val paragraph = document.paragraphs[pIndex]

        if (cursor.offset < paragraph.length) {
            // Borrado dentro del mismo párrafo en la posición del cursor
            val newRuns = deleteSingleCharFromRuns(paragraph.runs, cursor.offset)
            val newParagraph = paragraph.copy(runs = newRuns)
            val newParagraphs = document.paragraphs.toMutableList()
            newParagraphs[pIndex] = newParagraph
            return CommandResult(document.copy(paragraphs = newParagraphs), cursor)
        } else if (pIndex < document.paragraphs.lastIndex) {
            // cursor.offset == paragraph.length: fusionar el párrafo siguiente al actual
            val nextParagraph = document.paragraphs[pIndex + 1]
            val mergedRuns = mergeAdjacentRuns(paragraph.runs + nextParagraph.runs)
            val mergedParagraph = paragraph.copy(runs = mergedRuns)

            val newParagraphs = document.paragraphs.toMutableList()
            newParagraphs[pIndex] = mergedParagraph
            newParagraphs.removeAt(pIndex + 1)

            return CommandResult(document.copy(paragraphs = newParagraphs), cursor)
        }

        return CommandResult(document, cursor)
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

    private fun mergeAdjacentRuns(runs: List<TextRun>): List<TextRun> {
        val nonEmpty = runs.filter { it.text.isNotEmpty() }
        if (nonEmpty.isEmpty()) return listOf(TextRun(""))
        val merged = mutableListOf(nonEmpty.first())
        for (i in 1 until nonEmpty.size) {
            val next = nonEmpty[i]
            val prev = merged.last()
            if (prev.style == next.style) {
                merged[merged.lastIndex] = prev.copy(text = prev.text + next.text)
            } else {
                merged.add(next)
            }
        }
        return merged
    }
}
