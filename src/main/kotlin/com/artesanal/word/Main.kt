package com.artesanal.word

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.io.ArtDocumentStorage
import com.artesanal.word.io.DocumentPdfExporter
import com.artesanal.word.ui.editor.EditorScreen
import com.artesanal.word.ui.io.NativeFileDialogs
import com.artesanal.word.ui.theme.AppIconPainter
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.Toolkit

/**
 * Calcula el área útil real del monitor actual descontando la barra de tareas de Windows.
 * Evita que una ventana undecorated maximizada se oculte detrás de la barra de tareas.
 */
private fun computeUsableScreenBounds(window: java.awt.Window): Rectangle {
    val gc = window.graphicsConfiguration
        ?: GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration
    val bounds = gc.bounds
    val insets = Toolkit.getDefaultToolkit().getScreenInsets(gc)
    return Rectangle(
        bounds.x + insets.left,
        bounds.y + insets.top,
        bounds.width - insets.left - insets.right,
        bounds.height - insets.top - insets.bottom
    )
}

fun main() {
    // Evitar que el motor gráfico Skiko se congele en el swapchain de DirectX en Windows
    if (System.getProperty("skiko.renderApi") == null) {
        System.setProperty("skiko.renderApi", "OPENGL")
    }

    application {
        val windowState = rememberWindowState(
            size = DpSize(1280.dp, 880.dp),
            position = WindowPosition.PlatformDefault
        )

        val editorState = remember { EditorState() }

        val windowTitle = remember(editorState.currentFile, editorState.isDirty) {
            val fileLabel = editorState.currentFile?.name ?: "Sin título.art"
            val dirtyMarker = if (editorState.isDirty) " ●" else ""
            "wordARTESANAL — $fileLabel$dirtyMarker"
        }

        val closeApp = {
            exitApplication()
            kotlin.system.exitProcess(0)
        }

        Window(
            onCloseRequest = closeApp,
            state = windowState,
            title = windowTitle,
            icon = AppIconPainter,
            undecorated = true,
            resizable = true
        ) {
            val awtWindow = this.window
            var isMaximized by remember { mutableStateOf(false) }
            var savedFloatingBounds by remember { mutableStateOf<Rectangle?>(null) }

            val toggleMaximize: () -> Unit = {
                if (isMaximized) {
                    val restore = savedFloatingBounds ?: Rectangle(100, 60, 1280, 880)
                    awtWindow.bounds = restore
                    isMaximized = false
                } else {
                    savedFloatingBounds = awtWindow.bounds
                    awtWindow.bounds = computeUsableScreenBounds(awtWindow)
                    isMaximized = true
                }
            }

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

            val exportPdfAction = {
                val suggested = editorState.currentFile?.name ?: editorState.document.title
                val targetFile = NativeFileDialogs.showExportPdfDialog(
                    parent = awtWindow,
                    suggestedName = suggested
                )
                if (targetFile != null) {
                    DocumentPdfExporter.exportToPdf(editorState.document, targetFile)
                }
            }

            EditorScreen(
                editorState = editorState,
                onNewDocument = newAction,
                onOpenDocument = openAction,
                onSaveDocument = saveAction,
                onExportPdf = exportPdfAction,
                isWindowMaximized = isMaximized,
                onMinimizeWindow = { windowState.isMinimized = true },
                onToggleMaximizeWindow = toggleMaximize,
                onCloseWindow = closeApp,
                windowDragStrip = { stripModifier ->
                    val currentToggle by rememberUpdatedState(toggleMaximize)
                    WindowDraggableArea(modifier = stripModifier) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onDoubleTap = { currentToggle() }
                                    )
                                }
                        )
                    }
                }
            )
        }
    }
}
