package com.artesanal.word.core.command

import com.artesanal.word.core.model.*

/**
 * Comando para borrar el rango de texto seleccionado (tecla Backspace, Supr o al sobreescribir).
 */
class DeleteSelectionCommand(
    private val selection: TextSelection
) : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        if (selection.isCollapsed) {
            executedCursor = cursor
            return CommandResult(document, cursor)
        }

        val nStart = selection.normalizedStart
        val nEnd = selection.normalizedEnd
        val newParagraphs = mutableListOf<Paragraph>()

        // 1. Agregar párrafos antes de la selección intactos
        for (i in 0 until nStart.paragraphIndex) {
            newParagraphs.add(document.paragraphs[i])
        }

        if (nStart.paragraphIndex == nEnd.paragraphIndex) {
            // Caso A: Selección dentro del mismo párrafo
            val p = document.paragraphs[nStart.paragraphIndex]
            val runsBefore = sliceRuns(p.runs, 0, nStart.offset)
            val runsAfter = sliceRuns(p.runs, nEnd.offset, p.length)
            val mergedRuns = runsBefore + runsAfter
            newParagraphs.add(p.copy(runs = if (mergedRuns.isEmpty()) listOf(TextRun("")) else mergedRuns))
        } else {
            // Caso B: Selección que abarca múltiples párrafos
            val firstP = document.paragraphs[nStart.paragraphIndex]
            val lastP = document.paragraphs[nEnd.paragraphIndex]

            val runsBefore = sliceRuns(firstP.runs, 0, nStart.offset)
            val runsAfter = sliceRuns(lastP.runs, nEnd.offset, lastP.length)
            val mergedRuns = runsBefore + runsAfter

            newParagraphs.add(firstP.copy(runs = if (mergedRuns.isEmpty()) listOf(TextRun("")) else mergedRuns))
        }

        // 2. Agregar párrafos después de la selección intactos
        for (i in (nEnd.paragraphIndex + 1) until document.paragraphs.size) {
            newParagraphs.add(document.paragraphs[i])
        }

        if (newParagraphs.isEmpty()) {
            newParagraphs.add(Paragraph())
        }

        executedCursor = nStart
        return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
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
                // Fuera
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
}
