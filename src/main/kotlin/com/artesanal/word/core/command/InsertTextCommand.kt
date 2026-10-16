package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.Style
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun

/**
 * Comando para insertar una cadena de texto en la posición del cursor con un estilo dado.
 */
class InsertTextCommand(
    private val textToInsert: String,
    private val activeStyle: Style
) : DocumentCommand {
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousCursor = cursor
        val pIndex = cursor.paragraphIndex.coerceIn(0, (document.paragraphs.size - 1).coerceAtLeast(0))
        val currentParagraph = if (document.paragraphs.isNotEmpty()) document.paragraphs[pIndex] else Paragraph()

        // Insertar en el párrafo actual
        val updatedRuns = insertIntoRuns(currentParagraph.runs, cursor.offset, textToInsert, activeStyle)
        val updatedParagraph = currentParagraph.copy(runs = updatedRuns)

        val newParagraphs = document.paragraphs.toMutableList()
        if (newParagraphs.isEmpty()) {
            newParagraphs.add(updatedParagraph)
        } else {
            newParagraphs[pIndex] = updatedParagraph
        }

        executedCursor = TextPosition(pIndex, cursor.offset + textToInsert.length)
        return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
    }

    override fun undo(document: Document): CommandResult {
        // Para deshacer la inserción, borramos el rango que insertamos
        val pIndex = executedCursor.paragraphIndex
        val currentParagraph = document.paragraphs[pIndex]
        val updatedRuns = deleteFromRuns(currentParagraph.runs, previousCursor.offset, executedCursor.offset)
        val updatedParagraph = currentParagraph.copy(runs = updatedRuns)

        val newParagraphs = document.paragraphs.toMutableList()
        newParagraphs[pIndex] = updatedParagraph

        return CommandResult(document.copy(paragraphs = newParagraphs), previousCursor)
    }

    private fun insertIntoRuns(runs: List<TextRun>, offset: Int, text: String, style: Style): List<TextRun> {
        if (runs.isEmpty()) return listOf(TextRun(text, style))

        val result = mutableListOf<TextRun>()
        var currentOffset = 0
        var inserted = false

        for (run in runs) {
            val runEnd = currentOffset + run.length
            if (!inserted && offset in currentOffset..runEnd) {
                val splitPoint = offset - currentOffset
                val before = run.text.substring(0, splitPoint)
                val after = run.text.substring(splitPoint)

                if (before.isNotEmpty()) result.add(run.copy(text = before))
                result.add(TextRun(text, style))
                if (after.isNotEmpty()) result.add(run.copy(text = after))

                inserted = true
            } else {
                result.add(run)
            }
            currentOffset = runEnd
        }

        if (!inserted) {
            result.add(TextRun(text, style))
        }

        return mergeAdjacentRuns(result)
    }

    private fun deleteFromRuns(runs: List<TextRun>, from: Int, to: Int): List<TextRun> {
        val result = mutableListOf<TextRun>()
        var currentOffset = 0

        for (run in runs) {
            val runEnd = currentOffset + run.length
            if (to <= currentOffset || from >= runEnd) {
                // Totalmente fuera del rango borrado
                result.add(run)
            } else {
                // Parcial o totalmente solapado
                val startKeep = (from - currentOffset).coerceAtLeast(0)
                val endKeep = (to - currentOffset).coerceIn(0, run.length)

                val before = run.text.substring(0, startKeep)
                val after = run.text.substring(endKeep)
                val remainingText = before + after
                if (remainingText.isNotEmpty()) {
                    result.add(run.copy(text = remainingText))
                }
            }
            currentOffset = runEnd
        }

        if (result.isEmpty()) result.add(TextRun(""))
        return mergeAdjacentRuns(result)
    }

    private fun mergeAdjacentRuns(runs: List<TextRun>): List<TextRun> {
        if (runs.size <= 1) return runs
        val merged = mutableListOf<TextRun>()
        var current = runs.first()

        for (i in 1 until runs.size) {
            val next = runs[i]
            if (current.style == next.style) {
                current = current.copy(text = current.text + next.text)
            } else {
                merged.add(current)
                current = next
            }
        }
        merged.add(current)
        return merged
    }
}
