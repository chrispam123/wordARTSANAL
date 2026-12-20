package com.artesanal.word.core.command

import com.artesanal.word.core.model.*

/**
 * Comando para aplicar estilos a un rango seleccionado de texto (con soporte para Undo/Redo).
 */
class ApplyStyleRangeCommand(
    private val selection: TextSelection,
    private val toggleBold: Boolean = false,
    private val toggleItalic: Boolean = false,
    private val toggleUnderline: Boolean = false,
    private val newFontSize: Float? = null,
    private val newFont: ArtesanalFont? = null
) : DocumentCommand {
    private var previousDocument: Document = Document()
    private var previousCursor: TextPosition = TextPosition()
    private var executedCursor: TextPosition = TextPosition()

    override fun execute(document: Document, cursor: TextPosition): CommandResult {
        previousDocument = document
        previousCursor = cursor
        executedCursor = cursor

        if (selection.isCollapsed) {
            return CommandResult(document, cursor)
        }

        // Determinar si debemos activar o desactivar la propiedad (si todo está en negrita, se apaga; sino, se prende)
        val shouldBold = if (toggleBold) !isEntireSelectionBold(document, selection) else null
        val shouldItalic = if (toggleItalic) !isEntireSelectionItalic(document, selection) else null
        val shouldUnderline = if (toggleUnderline) !isEntireSelectionUnderline(document, selection) else null

        val newParagraphs = document.paragraphs.mapIndexed { pIndex, paragraph ->
            val range = selection.getParagraphRange(pIndex, paragraph.length)
            if (range == null || range.first == range.second) {
                paragraph
            } else {
                val updatedRuns = applyStyleToRuns(
                    runs = paragraph.runs,
                    from = range.first,
                    to = range.second,
                    bold = shouldBold,
                    italic = shouldItalic,
                    underline = shouldUnderline,
                    fontSize = newFontSize,
                    font = newFont
                )
                paragraph.copy(runs = updatedRuns)
            }
        }

        return CommandResult(document.copy(paragraphs = newParagraphs), executedCursor)
    }

    override fun undo(document: Document): CommandResult {
        return CommandResult(previousDocument, previousCursor)
    }

    private fun isEntireSelectionBold(doc: Document, sel: TextSelection): Boolean {
        for (pIndex in sel.normalizedStart.paragraphIndex..sel.normalizedEnd.paragraphIndex) {
            val p = doc.paragraphs[pIndex]
            val range = sel.getParagraphRange(pIndex, p.length) ?: continue
            var offset = 0
            for (run in p.runs) {
                val runEnd = offset + run.length
                if (offset < range.second && runEnd > range.first) {
                    if (!run.style.isBold && run.text.isNotBlank()) return false
                }
                offset = runEnd
            }
        }
        return true
    }

    private fun isEntireSelectionItalic(doc: Document, sel: TextSelection): Boolean {
        for (pIndex in sel.normalizedStart.paragraphIndex..sel.normalizedEnd.paragraphIndex) {
            val p = doc.paragraphs[pIndex]
            val range = sel.getParagraphRange(pIndex, p.length) ?: continue
            var offset = 0
            for (run in p.runs) {
                val runEnd = offset + run.length
                if (offset < range.second && runEnd > range.first) {
                    if (!run.style.isItalic && run.text.isNotBlank()) return false
                }
                offset = runEnd
            }
        }
        return true
    }

    private fun isEntireSelectionUnderline(doc: Document, sel: TextSelection): Boolean {
        for (pIndex in sel.normalizedStart.paragraphIndex..sel.normalizedEnd.paragraphIndex) {
            val p = doc.paragraphs[pIndex]
            val range = sel.getParagraphRange(pIndex, p.length) ?: continue
            var offset = 0
            for (run in p.runs) {
                val runEnd = offset + run.length
                if (offset < range.second && runEnd > range.first) {
                    if (!run.style.isUnderline && run.text.isNotBlank()) return false
                }
                offset = runEnd
            }
        }
        return true
    }

    private fun applyStyleToRuns(
        runs: List<TextRun>,
        from: Int,
        to: Int,
        bold: Boolean?,
        italic: Boolean?,
        underline: Boolean?,
        fontSize: Float?,
        font: ArtesanalFont?
    ): List<TextRun> {
        val result = mutableListOf<TextRun>()
        var offset = 0

        for (run in runs) {
            val runEnd = offset + run.length
            when {
                to <= offset || from >= runEnd -> {
                    // Fuera del rango de selección
                    result.add(run)
                }
                from <= offset && to >= runEnd -> {
                    // Completamente dentro de la selección
                    result.add(run.copy(style = transformStyle(run.style, bold, italic, underline, fontSize, font)))
                }
                else -> {
                    // Parcialmente solapado: cortar en hasta 3 partes
                    val sliceStart = (from - offset).coerceIn(0, run.length)
                    val sliceEnd = (to - offset).coerceIn(0, run.length)

                    val beforeText = run.text.substring(0, sliceStart)
                    val middleText = run.text.substring(sliceStart, sliceEnd)
                    val afterText = run.text.substring(sliceEnd)

                    if (beforeText.isNotEmpty()) {
                        result.add(run.copy(text = beforeText))
                    }
                    if (middleText.isNotEmpty()) {
                        result.add(TextRun(middleText, transformStyle(run.style, bold, italic, underline, fontSize, font)))
                    }
                    if (afterText.isNotEmpty()) {
                        result.add(run.copy(text = afterText))
                    }
                }
            }
            offset = runEnd
        }

        return mergeAdjacentRuns(result)
    }

    private fun transformStyle(
        base: Style,
        bold: Boolean?,
        italic: Boolean?,
        underline: Boolean?,
        fontSize: Float?,
        font: ArtesanalFont?
    ): Style {
        var s = base
        if (bold != null) s = s.copy(isBold = bold)
        if (italic != null) s = s.copy(isItalic = italic)
        if (underline != null) s = s.copy(isUnderline = underline)
        if (fontSize != null) s = s.copy(fontSizeSp = fontSize)
        if (font != null) s = s.copy(font = font)
        return s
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
