package com.artesanal.word

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.io.ArtDocumentStorage
import com.artesanal.word.mockup.MockupScreen
import com.artesanal.word.ui.editor.EditorScreen
import com.artesanal.word.ui.io.NativeFileDialogs

fun main(args: Array<String>) {
    // Evitar que el motor gráfico Skiko se congele en el swapchain de DirectX en Windows
    if (System.getProperty("skiko.renderApi") == null) {
        System.setProperty("skiko.renderApi", "OPENGL")
    }

    val isMockup = args.contains("--mockup") || 
                   System.getProperty("mockup") == "true" || 
                   System.getenv("WORD_ARTESANAL_MOCKUP") == "1"

    application {
        val windowState = rememberWindowState(
            size = DpSize(1200.dp, 880.dp),
            position = WindowPosition.PlatformDefault
        )

        val editorState = remember { EditorState() }

        val windowTitle = remember(editorState.currentFile, editorState.isDirty, isMockup) {
            if (isMockup) {
                "wordARTESANAL — [PROTOTIPO DIRECCIÓN ARTÍSTICA: TICKET TOP BAR]"
            } else {
                val fileLabel = editorState.currentFile?.name ?: "Sin título.art"
                val dirtyMarker = if (editorState.isDirty) " ●" else ""
                "wordARTESANAL — $fileLabel$dirtyMarker"
            }
        }

        Window(
            onCloseRequest = {
                exitApplication()
                kotlin.system.exitProcess(0)
            },
            state = windowState,
            title = windowTitle,
        ) {
            if (isMockup) {
                MockupScreen()
            } else {
                val awtWindow = this.window

                val saveAction = {
                    val targetFile = editorState.currentFile ?: NativeFileDialogs.showSaveDialog(
                        parent = awtWindow,
                        suggestedName = editorState.document.title
                    )
                    if (targetFile != null) {
                        val saved = ArtDocumentStorage.saveToFile(editorState.document, targetFile)
                        editorState.markSaved(saved)
                    }
                }

                val openAction = {
                    val file = NativeFileDialogs.showOpenDialog(parent = awtWindow)
                    if (file != null) {
                        val doc = ArtDocumentStorage.loadFromFile(file)
                        editorState.openDocument(doc, file)
                    }
                }

                val newAction = {
                    editorState.newDocument()
                }

                EditorScreen(
                    editorState = editorState,
                    onNewDocument = newAction,
                    onOpenDocument = openAction,
                    onSaveDocument = saveAction
                )
            }
        }
    }
}
