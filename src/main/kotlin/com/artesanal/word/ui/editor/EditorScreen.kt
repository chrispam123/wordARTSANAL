@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.artesanal.word.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.io.DocumentPrinter
import com.artesanal.word.ui.components.ArtesanalContextMenu
import com.artesanal.word.ui.components.ArtesanalPrintDialog
import com.artesanal.word.ui.components.FloatingOrbShader
import com.artesanal.word.ui.components.PaperSheet
import com.artesanal.word.ui.components.PicassoTypographyPanel
import com.artesanal.word.ui.components.TicketTopBar
import com.artesanal.word.ui.components.WindowControlButtons
import com.artesanal.word.ui.components.WindowTitleBadge
import com.artesanal.word.ui.io.ClipboardManager
import com.artesanal.word.ui.theme.ArtisticWorlds

@Composable
fun EditorScreen(
    editorState: EditorState,
    onNewDocument: () -> Unit = {},
    onOpenDocument: () -> Unit = {},
    onSaveDocument: () -> Unit = {},
    onPrintDocument: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    isWindowMaximized: Boolean = false,
    onMinimizeWindow: () -> Unit = {},
    onToggleMaximizeWindow: () -> Unit = {},
    onCloseWindow: () -> Unit = {},
    windowDragStrip: @Composable (Modifier) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    // Mundo artístico activo (conmutable mediante las 3 muestras de pigmento)
    var currentWorld by remember { mutableStateOf(ArtisticWorlds.Mundo1_Ferroviario) }

    // Visibilidad de barras controlada exclusivamente por el usuario (Orbe: 1 clic oculta, doble clic o Esc muestra)
    var areToolbarsVisible by remember { mutableStateOf(true) }

    // Estado del Orbe: despierto o contraído en "gota dormida" (Click + Hold)
    var isOrbDormant by remember { mutableStateOf(false) }

    // Visibilidad del diálogo propio "Orden de Imprenta"
    var isPrintDialogOpen by remember { mutableStateOf(false) }

    // Menú contextual artesanal de clic derecho sobre el papel
    var contextMenuAnchor by remember { mutableStateOf<Offset?>(null) }
    var containerSize by remember { mutableStateOf(IntSize(1280, 880)) }

    val animatedWorkspaceBg by animateColorAsState(
        targetValue = currentWorld.workspaceBackground,
        animationSpec = tween(400)
    )

    // Solicitar foco al inicio para capturar el teclado de inmediato
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val windowBorderColor = if (currentWorld.id == ArtisticWorlds.Mundo2_Sastreria.id) {
        Color(0xFF342E32)
    } else {
        Color(0xFFC5BCAE)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(animatedWorkspaceBg)
            .then(
                if (!isWindowMaximized) {
                    Modifier.border(1.dp, windowBorderColor)
                } else {
                    Modifier
                }
            )
            .onSizeChanged { containerSize = it }
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val awtEvent = event.awtEventOrNull

                // 1. KEY_TYPED: Windows entrega aquí el carácter exacto según el idioma/layout activo
                // (incluyendo tildes compuestas áéíóúü, ñ, AltGr @€\, o teclas directas en inglés US).
                if (awtEvent != null && awtEvent.id == java.awt.event.KeyEvent.KEY_TYPED) {
                    if (isPrintDialogOpen) return@onPreviewKeyEvent false
                    val ch = awtEvent.keyChar
                    val isPureCtrl = awtEvent.isControlDown && !awtEvent.isAltDown && !awtEvent.isAltGraphDown
                    if (!isPureCtrl && ch != java.awt.event.KeyEvent.CHAR_UNDEFINED && !ch.isISOControl() && ch != '\u007F') {
                        if (contextMenuAnchor != null) {
                            contextMenuAnchor = null
                        }
                        editorState.typeText(ch.toString())
                        return@onPreviewKeyEvent true
                    }
                    return@onPreviewKeyEvent false
                }

                // 2. KeyDown: comandos Ctrl, navegación (flechas, Fn+Home/End/PageUp/Down/Delete) y Enter/Backspace.
                if (event.type == KeyEventType.KeyDown) {
                    if (contextMenuAnchor != null) {
                        contextMenuAnchor = null
                    }
                    if (isPrintDialogOpen && event.key != Key.Escape) {
                        return@onPreviewKeyEvent false
                    }
                    handleKeyEvent(
                        event = event,
                        state = editorState,
                        onNew = onNewDocument,
                        onOpen = onOpenDocument,
                        onSave = onSaveDocument,
                        onShowUi = {
                            if (isPrintDialogOpen) {
                                isPrintDialogOpen = false
                            } else {
                                areToolbarsVisible = true
                            }
                        }
                    )
                } else if (event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.Tab)) {
                    true
                } else {
                    false
                }
            }
            .pointerInput(Unit) {
                detectTapGestures {
                    focusRequester.requestFocus()
                }
            }
    ) {
        // 1. Área central de lectura y escritura (la hoja respira hasta el borde inferior)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 96.dp, bottom = 80.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusRequester.requestFocus()
                    }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            PaperSheet(
                editorState = editorState,
                paperBackground = currentWorld.paperBackground,
                ruledLineColor = currentWorld.ruledLineColor,
                marginLineColor = currentWorld.marginLineColor,
                shadowColor = currentWorld.shadowColor,
                onRequestFocus = { focusRequester.requestFocus() },
                onContextMenuRequest = { anchor -> contextMenuAnchor = anchor },
                onDismissContextMenu = { contextMenuAnchor = null }
            )
        }

        // 2. Orbe 3D Flotante (Control diegético Zen: 1 clic oculta, doble clic muestra, sostener duerme)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 45.dp)
        ) {
            FloatingOrbShader(
                isDormant = isOrbDormant,
                onHideToolbars = { areToolbarsVisible = false },
                onShowToolbars = { areToolbarsVisible = true },
                onDormantChange = { dormant -> isOrbDormant = dormant }
            )
        }

        // 3. Panel Lateral Derecho: Matriz Tipográfica Cubista (Picasso)
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 95.dp, end = 26.dp)
        ) {
            PicassoTypographyPanel(
                editorState = editorState,
                world = currentWorld
            )
        }

        // 4. Franja superior arrastrable fundida con la mesa (permite mover la ventana y doble clic para maximizar)
        windowDragStrip(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.TopCenter)
        )

        // 4a. Emblema y nombre del archivo en la esquina superior izquierda
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 15.dp, start = 18.dp)
        ) {
            WindowTitleBadge(
                fileName = editorState.currentFile?.name ?: "Sin título.art",
                isDirty = editorState.isDirty,
                world = currentWorld
            )
        }

        // 4b. Barra Superior: Billete / Ticket de Autor
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TicketTopBar(
                    world = currentWorld,
                    isDirty = editorState.isDirty,
                    canUndo = editorState.canUndo,
                    canRedo = editorState.canRedo,
                    onNew = onNewDocument,
                    onOpen = onOpenDocument,
                    onSave = onSaveDocument,
                    onUndo = { editorState.undo() },
                    onRedo = { editorState.redo() },
                    onPrint = { isPrintDialogOpen = true },
                    onExportPdf = onExportPdf
                )
            }
        }

        // 4c. Controles minimalistas de ventana (— □ ×) siempre accesibles
        WindowControlButtons(
            world = currentWorld,
            isMaximized = isWindowMaximized,
            isZenMode = !areToolbarsVisible,
            onMinimize = onMinimizeWindow,
            onToggleMaximize = onToggleMaximizeWindow,
            onClose = onCloseWindow,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 14.dp)
        )

        // 5. Muestras de Pigmento (Selector minimalista de Mundos Artísticos abajo a la derecha)
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 28.dp, bottom = 24.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArtisticWorlds.allWorlds.forEach { world ->
                    val isSelected = world.id == currentWorld.id
                    WorldPigmentSwatch(
                        swatchColor = world.ticketBackground,
                        ringColor = if (currentWorld.id == ArtisticWorlds.Mundo2_Sastreria.id) {
                            Color(0xFFF5EFE6)
                        } else {
                            Color(0xFF1E1B18)
                        },
                        isSelected = isSelected,
                        onClick = { currentWorld = world }
                    )
                }
            }
        }

        // 6. Modal propio "Orden de Imprenta" (sustituye el diálogo de Windows 98)
        if (isPrintDialogOpen) {
            ArtesanalPrintDialog(
                document = editorState.document,
                world = currentWorld,
                onDismiss = {
                    isPrintDialogOpen = false
                    focusRequester.requestFocus()
                },
                onConfirmPrint = { printer, copies, fromPage, toPage, showPageNumbers ->
                    isPrintDialogOpen = false
                    focusRequester.requestFocus()
                    DocumentPrinter.printDirect(
                        document = editorState.document,
                        printService = printer,
                        copies = copies,
                        fromPage = fromPage,
                        toPage = toPage,
                        showPageNumbers = showPageNumbers
                    )
                }
            )
        }

        // 7. Menú Contextual Artesanal traslúcido (Clic derecho sobre el papel)
        val anchor = contextMenuAnchor
        if (anchor != null) {
            val clipboardHasText = remember(anchor) {
                !ClipboardManager.getPlainText().isNullOrEmpty()
            }
            ArtesanalContextMenu(
                anchorOffset = anchor,
                containerSize = containerSize,
                world = currentWorld,
                hasSelection = editorState.hasSelection,
                canPaste = clipboardHasText,
                onCut = {
                    val text = editorState.cutSelection()
                    if (text != null) ClipboardManager.setPlainText(text)
                    focusRequester.requestFocus()
                },
                onCopy = {
                    val text = editorState.copySelection()
                    if (text != null) ClipboardManager.setPlainText(text)
                    focusRequester.requestFocus()
                },
                onPaste = {
                    val text = ClipboardManager.getPlainText()
                    if (!text.isNullOrEmpty()) editorState.pasteText(text)
                    focusRequester.requestFocus()
                },
                onSelectAll = {
                    editorState.selectAll()
                    focusRequester.requestFocus()
                },
                onDismiss = {
                    contextMenuAnchor = null
                    focusRequester.requestFocus()
                }
            )
        }
    }
}

@Composable
private fun WorldPigmentSwatch(
    swatchColor: Color,
    ringColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .then(
                if (isSelected) {
                    Modifier.border(1.5.dp, ringColor.copy(alpha = 0.85f), CircleShape)
                } else {
                    Modifier
                }
            )
            .pointerInput(Unit) {
                detectTapGestures { onClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 18.dp else 20.dp)
                .shadow(elevation = if (isSelected) 4.dp else 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(swatchColor)
                .border(
                    width = 1.dp,
                    color = ringColor.copy(alpha = if (isSelected) 0.45f else 0.25f),
                    shape = CircleShape
                )
        )
    }
}

internal fun handleKeyEvent(
    event: KeyEvent,
    state: EditorState,
    onNew: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onShowUi: () -> Unit
): Boolean {
    // En Windows en español, AltGr se reporta como Ctrl+Alt: ignorar atajos Ctrl cuando Alt está pulsado
    val isPureCtrl = event.isCtrlPressed && !event.isAltPressed
    val isShift = event.isShiftPressed

    return when {
        // Atajos de persistencia y archivo
        isPureCtrl && event.key == Key.S -> {
            onSave()
            true
        }
        isPureCtrl && event.key == Key.O -> {
            onOpen()
            true
        }
        isPureCtrl && event.key == Key.N -> {
            onNew()
            true
        }

        // Seleccionar todo
        isPureCtrl && event.key == Key.A -> {
            state.selectAll()
            true
        }

        // Portapapeles del sistema operativo (Copiar, Cortar, Pegar)
        isPureCtrl && event.key == Key.C -> {
            val text = state.copySelection()
            if (text != null) {
                ClipboardManager.setPlainText(text)
            }
            true
        }
        isPureCtrl && event.key == Key.X -> {
            val text = state.cutSelection()
            if (text != null) {
                ClipboardManager.setPlainText(text)
            }
            true
        }
        isPureCtrl && event.key == Key.V -> {
            val text = ClipboardManager.getPlainText()
            if (!text.isNullOrEmpty()) {
                state.pasteText(text)
            }
            true
        }

        // Atajos de edición
        isPureCtrl && event.key == Key.Z -> {
            state.undo()
            true
        }
        isPureCtrl && (event.key == Key.Y || (isShift && event.key == Key.Z)) -> {
            state.redo()
            true
        }
        isPureCtrl && event.key == Key.B -> {
            state.toggleBold()
            true
        }
        isPureCtrl && event.key == Key.I -> {
            state.toggleItalic()
            true
        }
        isPureCtrl && event.key == Key.U -> {
            state.toggleUnderline()
            true
        }

        // Navegación con flechas y teclas Fn (Inicio, Fin, RePág, AvPág, con o sin Shift/Ctrl)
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
        event.key == Key.MoveHome || event.key == Key.Home -> {
            if (isPureCtrl) state.moveCursorToDocumentStart(expandSelection = isShift)
            else state.moveCursorToLineStart(expandSelection = isShift)
            true
        }
        event.key == Key.MoveEnd -> {
            if (isPureCtrl) state.moveCursorToDocumentEnd(expandSelection = isShift)
            else state.moveCursorToLineEnd(expandSelection = isShift)
            true
        }
        event.key == Key.PageUp -> {
            state.moveCursorPageUp(expandSelection = isShift)
            true
        }
        event.key == Key.PageDown -> {
            state.moveCursorPageDown(expandSelection = isShift)
            true
        }

        // Escape: limpiar selección y restaurar barras / cerrar modal de inmediato
        event.key == Key.Escape -> {
            state.clearSelection()
            onShowUi()
            true
        }

        // Acciones estructurales de escritura (Backspace, Delete/Supr, Enter, Tab)
        event.key == Key.Backspace -> {
            state.deleteBackwards()
            true
        }
        event.key == Key.Delete -> {
            state.deleteForward()
            true
        }
        event.key == Key.Enter -> {
            state.insertNewLine()
            true
        }
        event.key == Key.Tab -> {
            state.typeText("    ")
            true
        }

        // Las teclas imprimibles (incluidos espacio y acentos compuestos) se procesan en KEY_TYPED
        // para respetar al 100 % el idioma/layout del sistema operativo Windows.
        else -> false
    }
}
