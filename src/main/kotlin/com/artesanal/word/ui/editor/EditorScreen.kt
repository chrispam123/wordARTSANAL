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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.ui.components.FloatingOrbShader
import com.artesanal.word.ui.components.PaperSheet
import com.artesanal.word.ui.components.PicassoTypographyPanel
import com.artesanal.word.ui.components.TicketTopBar
import com.artesanal.word.ui.io.ClipboardManager
import com.artesanal.word.ui.theme.ArtisticWorlds

@Composable
fun EditorScreen(
    editorState: EditorState,
    onNewDocument: () -> Unit = {},
    onOpenDocument: () -> Unit = {},
    onSaveDocument: () -> Unit = {},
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

    val animatedWorkspaceBg by animateColorAsState(
        targetValue = currentWorld.workspaceBackground,
        animationSpec = tween(400)
    )

    // Solicitar foco al inicio para capturar el teclado de inmediato
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(animatedWorkspaceBg)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    handleKeyEvent(
                        event = event,
                        state = editorState,
                        onNew = onNewDocument,
                        onOpen = onOpenDocument,
                        onSave = onSaveDocument,
                        onShowUi = { areToolbarsVisible = true }
                    )
                } else if (event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.Tab || event.key == Key.Spacebar)) {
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
                onRequestFocus = { focusRequester.requestFocus() }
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

        // 4. Barra Superior: Billete / Ticket de Autor
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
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
                    onRedo = { editorState.redo() }
                )
            }
        }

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
    val isCtrl = event.isCtrlPressed
    val isShift = event.isShiftPressed

    return when {
        // Atajos de persistencia y archivo
        isCtrl && event.key == Key.S -> {
            onSave()
            true
        }
        isCtrl && event.key == Key.O -> {
            onOpen()
            true
        }
        isCtrl && event.key == Key.N -> {
            onNew()
            true
        }

        // Seleccionar todo
        isCtrl && event.key == Key.A -> {
            state.selectAll()
            true
        }

        // Portapapeles del sistema operativo (Copiar, Cortar, Pegar)
        isCtrl && event.key == Key.C -> {
            val text = state.copySelection()
            if (text != null) {
                ClipboardManager.setPlainText(text)
            }
            true
        }
        isCtrl && event.key == Key.X -> {
            val text = state.cutSelection()
            if (text != null) {
                ClipboardManager.setPlainText(text)
            }
            true
        }
        isCtrl && event.key == Key.V -> {
            val text = ClipboardManager.getPlainText()
            if (!text.isNullOrEmpty()) {
                state.pasteText(text)
            }
            true
        }

        // Atajos de edición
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
        isCtrl && event.key == Key.U -> {
            state.toggleUnderline()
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

        // Escape: limpiar selección y restaurar barras de inmediato
        event.key == Key.Escape -> {
            state.clearSelection()
            onShowUi()
            true
        }

        // Acciones estructurales de escritura
        event.key == Key.Backspace -> {
            state.deleteBackwards()
            true
        }
        event.key == Key.Enter -> {
            state.insertNewLine()
            true
        }
        event.key == Key.Spacebar -> {
            state.typeText(" ")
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
