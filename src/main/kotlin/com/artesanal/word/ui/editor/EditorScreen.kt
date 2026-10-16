package com.artesanal.word.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.ui.components.ArtesanalToolbar
import com.artesanal.word.ui.components.PaperSheet
import com.artesanal.word.ui.theme.ArtesanalColors

@Composable
fun EditorScreen(
    editorState: EditorState,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    // Solicitar foco al inicio para capturar el teclado de inmediato
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArtesanalColors.WorkspaceBackground)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    handleKeyEvent(event, editorState)
                } else if (event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.Tab)) {
                    true
                } else {
                    false
                }
            }
    ) {
        // Área central de lectura y escritura (Scrollable)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 90.dp, bottom = 64.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PaperSheet(editorState = editorState)
        }

        // Barra de herramientas artesanal flotante superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            ArtesanalToolbar(editorState = editorState)
        }

        // Barra de estado inferior artesanal
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(ArtesanalColors.ToolbarBackground)
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val selectionInfo = if (editorState.hasSelection) {
                    "  [TEXTO SELECCIONADO]"
                } else {
                    ""
                }

                Text(
                    text = "Párrafo: ${editorState.cursor.paragraphIndex + 1}  ·  Col: ${editorState.cursor.offset}$selectionInfo  |  Palabras: ${editorState.document.totalWords}  ·  Caracteres: ${editorState.document.totalCharacters}",
                    fontSize = 12.sp,
                    color = if (editorState.hasSelection) ArtesanalColors.AccentBrown else ArtesanalColors.InkSecondary,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "wordARTESANAL v1.1 — [Shift+Flechas: Seleccionar | Ctrl+A: Todo | Ctrl+B: Negrita]",
                    fontSize = 12.sp,
                    color = ArtesanalColors.AccentBrown,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun handleKeyEvent(event: KeyEvent, state: EditorState): Boolean {
    val isCtrl = event.isCtrlPressed
    val isShift = event.isShiftPressed

    return when {
        // Seleccionar todo
        isCtrl && event.key == Key.A -> {
            state.selectAll()
            true
        }

        // Atajos con Ctrl
        isCtrl && event.key == Key.Z -> {
            state.undo()
            true
        }
        isCtrl && (event.key == Key.Y || (isShift && event.key == Key.Z)) -> {
            state.redo()
            true
        }
        isCtrl && event.key == Key.B -> {
            state.toggleBold()
            true
        }
        isCtrl && event.key == Key.I -> {
            state.toggleItalic()
            true
        }

        // Navegación con flechas (con o sin Shift para selección)
        event.key == Key.DirectionLeft -> {
            state.moveCursorLeft(expandSelection = isShift)
            true
        }
        event.key == Key.DirectionRight -> {
            state.moveCursorRight(expandSelection = isShift)
            true
        }
        event.key == Key.DirectionUp -> {
            state.moveCursorUp(expandSelection = isShift)
            true
        }
        event.key == Key.DirectionDown -> {
            state.moveCursorDown(expandSelection = isShift)
            true
        }

        // Escape: limpiar selección
        event.key == Key.Escape -> {
            state.clearSelection()
            true
        }

        // Acciones estructurales
        event.key == Key.Backspace -> {
            state.deleteBackwards()
            true
        }
        event.key == Key.Enter -> {
            state.insertNewLine()
            true
        }

        // Caracteres imprimibles regulares
        event.utf16CodePoint != 0 && !isCtrl -> {
            val char = event.utf16CodePoint.toChar()
            if (char.isDefined() && !char.isISOControl()) {
                state.typeText(char.toString())
                true
            } else {
                false
            }
        }

        else -> false
    }
}
