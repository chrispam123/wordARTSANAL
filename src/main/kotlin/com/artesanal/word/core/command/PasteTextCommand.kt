package com.artesanal.word.core.command

import com.artesanal.word.core.model.*

/**
 * Comando para pegar texto desde el portapapeles.
 * Inserta texto (monolínea o multilínea con saltos de párrafo) de forma atómica,
 * reemplazando cualquier selección previa y permitiendo un Undo/Redo instantáneo.
 */
class PasteTextCommand(
    private val textToPaste: String,
    private val activeStyle: Style,
    private val existingSelection: TextSelection? = null
) : DocumentCommand {

    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        if (textToPaste.isEmpty()) {
            executedCursor = cursor
            return CommandResult(document, cursor)
        }

        // 1. Si hay selección activa, primero eliminar el rango seleccionado
        val (docAfterDelete, insertCursor) = if (existingSelection != null && !existingSelection.isCollapsed) {
            val deleteCmd = DeleteSelectionCommand(existingSelection)
            val res = deleteCmd.execute(document, cursor)
            Pair(res.document, res.cursor)
        } else {
            Pair(document, cursor)
        }

        // 2. Normalizar saltos de línea (CRLF o CR a LF)
        val normalizedText = textToPaste.replace("\r\n", "\n").replace("\r", "\n")
        val lines = normalizedText.split("\n")

        val pIndex = insertCursor.paragraphIndex.coerceIn(0, (docAfterDelete.paragraphs.size - 1).coerceAtLeast(0))
        val currentParagraph = if (docAfterDelete.paragraphs.isNotEmpty()) {
            docAfterDelete.paragraphs[pIndex]
        } else {
            Paragraph()
        }

        val splitOffset = insertCursor.offset.coerceIn(0, currentParagraph.length)
        val runsBefore = sliceRuns(currentParagraph.runs, 0, splitOffset)
        val runsAfter = sliceRuns(currentParagraph.runs, splitOffset, currentParagraph.length)

        val newParagraphs = mutableListOf<Paragraph>()

        // Agregar párrafos anteriores intactos
        for (i in 0 until pIndex) {
            newParagraphs.add(docAfterDelete.paragraphs[i])
        }

        if (lines.size == 1) {
            // Caso monolínea: se inserta dentro del párrafo actual
            val insertedRun = TextRun(lines[0], activeStyle)
            val combinedRuns = mergeAdjacentRuns(runsBefore + insertedRun + runsAfter)
            newParagraphs.add(currentParagraph.copy(runs = combinedRuns))

            // Agregar párrafos posteriores intactos
            for (i in (pIndex + 1) until docAfterDelete.paragraphs.size) {
                newParagraphs.add(docAfterDelete.paragraphs[i])
            }

            executedCursor = TextPosition(pIndex, splitOffset + lines[0].length)
        } else {
            // Caso multilínea: divide el párrafo y genera nuevos párrafos intermedios
            val firstPRuns = mergeAdjacentRuns(runsBefore + TextRun(lines.first(), activeStyle))
            newParagraphs.add(currentParagraph.copy(runs = if (firstPRuns.isEmpty()) listOf(TextRun("")) else firstPRuns))

            // Párrafos intermedios
            for (i in 1 until lines.size - 1) {
                val midRun = listOf(TextRun(lines[i], activeStyle))
                newParagraphs.add(Paragraph(runs = midRun))
            }

            // Último párrafo nuevo
            val lastPRuns = mergeAdjacentRuns(listOf(TextRun(lines.last(), activeStyle)) + runsAfter)
            newParagraphs.add(Paragraph(runs = if (lastPRuns.isEmpty()) listOf(TextRun("")) else lastPRuns))

            // Agregar párrafos posteriores intactos
            for (i in (pIndex + 1) until docAfterDelete.paragraphs.size) {
                newParagraphs.add(docAfterDelete.paragraphs[i])
            }

            val finalPIndex = pIndex + lines.size - 1
            executedCursor = TextPosition(finalPIndex, lines.last().length)
        }

        return CommandResult(docAfterDelete.copy(paragraphs = newParagraphs), executedCursor)
    }

    override fun undo(document: Document): CommandResult {
        return CommandResult(previousDocument, previousCursor)
    }

    private fun sliceRuns(runs: List<TextRun>, start: Int, end: Int): List<TextRun> {
        if (start >= end) return emptyList()
        val result = mutableListOf<TextRun>()
        var offset = 0

        for (run in runs) {
            val runEnd = offset + run.length
            if (end <= offset || start >= runEnd) {
                // Fuera de rango
            } else {
                val s = (start - offset).coerceIn(0, run.length)
                val e = (end - offset).coerceIn(0, run.length)
                val sub = run.text.substring(s, e)
                if (sub.isNotEmpty()) {
                    result.add(run.copy(text = sub))
                }
            }
            offset = runEnd
        }
        return result
    }

    private fun mergeAdjacentRuns(runs: List<TextRun>): List<TextRun> {
        if (runs.size <= 1) return if (runs.isEmpty()) listOf(TextRun("")) else runs
        val merged = mutableListOf<TextRun>()
        var current = runs.first()

        for (i in 1 until runs.size) {
            val next = runs[i]
            if (current.style == next.style) {
                current = current.copy(text = current.text + next.text)
            } else {
                if (current.text.isNotEmpty()) merged.add(current)
                current = next
            }
        }
        if (current.text.isNotEmpty() || merged.isEmpty()) {
            merged.add(current)
        }
        return if (merged.isEmpty()) listOf(TextRun("")) else merged
    }
}
