package com.artesanal.word.core.command

import com.artesanal.word.core.model.Document
import com.artesanal.word.core.model.TextPosition

data class CommandResult(
    val document: Document,
    val cursor: TextPosition
)

/**
 * Patrón Command para asegurar que toda mutación sea reversible (Undo/Redo).
 */
interface DocumentCommand {
    fun execute(document: Document, cursor: TextPosition): CommandResult
    fun undo(document: Document): CommandResult
}
