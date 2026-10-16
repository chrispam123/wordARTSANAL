package com.artesanal.word.core.command

import java.util.ArrayDeque

/**
 * Gestor de historial con pilas independientes de Undo y Redo.
 */
class EditorHistory(private val maxHistorySize: Int = 100) {
    private val undoStack = ArrayDeque<DocumentCommand>()
    private val redoStack = ArrayDeque<DocumentCommand>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun pushExecuted(command: DocumentCommand) {
        undoStack.push(command)
        if (undoStack.size > maxHistorySize) {
            undoStack.removeLast()
        }
        // Cualquier nueva acción limpia el árbol de rehacer
        redoStack.clear()
    }

    fun popUndo(): DocumentCommand? {
        if (undoStack.isEmpty()) return null
        val cmd = undoStack.pop()
        redoStack.push(cmd)
        return cmd
    }

    fun popRedo(): DocumentCommand? {
        if (redoStack.isEmpty()) return null
        val cmd = redoStack.pop()
        undoStack.push(cmd)
        return cmd
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
