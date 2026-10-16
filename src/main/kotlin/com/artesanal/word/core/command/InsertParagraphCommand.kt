package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.Paragraph
import com.artesanal.word.core.model.TextPosition
import com.artesanal.word.core.model.TextRun

/**
 * Divide el párrafo actual en dos en la posición del cursor (tecla Enter).
 */
class InsertParagraphCommand : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor

        val pIndex = cursor.paragraphIndex.coerceIn(0, (document.paragraphs.size - 1).coerceAtLeast(0))
        val currentParagraph = document.paragraphs[pIndex]

        val (firstHalfRuns, secondHalfRuns) = splitRunsAt(currentParagraph.runs, cursor.offset)

        val firstParagraph = currentParagraph.copy(runs = if (firstHalfRuns.isEmpty()) listOf(TextRun("")) else firstHalfRuns)
        val secondParagraph = currentParagraph.copy(runs = if (secondHalfRuns.isEmpty()) listOf(TextRun("")) else secondHalfRuns)

        val newParagraphs = document.paragraphs.toMutableList()
        newParagraphs[pIndex] = firstParagraph
        newParagraphs.add(pIndex + 1, secondParagraph)

        executedCursor = TextPosition(pIndex + 1, 0)
        return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
    }

    override fun undo(document: Document): CommandResult {
        return CommandResult(previousDocument, previousCursor)
    }

    private fun splitRunsAt(runs: List<TextRun>, offset: Int): Pair<List<TextRun>, List<TextRun>> {
        val firstHalf = mutableListOf<TextRun>()
        val secondHalf = mutableListOf<TextRun>()
        var currentOffset = 0

        for (run in runs) {
            val runEnd = currentOffset + run.length
            when {
                offset <= currentOffset -> {
                    secondHalf.add(run)
                }
                offset >= runEnd -> {
                    firstHalf.add(run)
                }
                else -> {
                    val splitPoint = offset - currentOffset
                    val before = run.text.substring(0, splitPoint)
                    val after = run.text.substring(splitPoint)
                    if (before.isNotEmpty()) firstHalf.add(run.copy(text = before))
                    if (after.isNotEmpty()) secondHalf.add(run.copy(text = after))
                }
            }
            currentOffset = runEnd
        }

        return Pair(firstHalf, secondHalf)
    }
}
