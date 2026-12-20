package com.artesanal.word.mockup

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
import com.artesanal.word.ui.components.PaperSheet
import com.artesanal.word.ui.editor.handleKeyEvent

/**
 * Pantalla interactiva con conmutador de Mundos Artísticos en muestras de pigmento,
 * Orbe 3D SkSL diegético y captura de teclado real.
 */
@Composable
fun MockupScreen(
    onExitMockup: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }

    // Selector de Mundo Artístico activo
    var currentWorld by remember { mutableStateOf(ArtisticWorlds.Mundo1_Ferroviario) }

    // Visibilidad de todas las barras y controles (controlada por el Orbe: 1 clic oculta, doble clic muestra)
    var areToolbarsVisible by remember { mutableStateOf(true) }

    // Estado del Orbe: despierto o contraído en "gota dormida" (Click + Hold)
    var isOrbDormant by remember { mutableStateOf(false) }

    // Estado del editor interactivo con texto inicial
    val sampleEditorState = remember {
        EditorState().apply {
            newDocument()
            typeText("El billete de ferrocarril reposa sobre el papel secante.\n")
            typeText("Cada palabra impresa tiene peso, tacto y olor a tinta tipográfica.\n")
            typeText("Aquí se escribe con lentitud, oficio y alma artesanal.")
        }
    }

    val animatedWorkspaceBg by animateColorAsState(
        targetValue = currentWorld.workspaceBackground,
        animationSpec = tween(400)
    )

    // Solicitar foco del teclado de inmediato
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedWorkspaceBg)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    handleKeyEvent(
                        event = event,
                        state = sampleEditorState,
                        onNew = { sampleEditorState.newDocument() },
                        onOpen = {},
                        onSave = { sampleEditorState.markSaved(sampleEditorState.currentFile ?: java.io.File("muestra.art")) },
                        onTyping = {},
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
        // =========================================================================
        // 1. CUADERNO DE FONDO (Respira libremente hasta el borde inferior)
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 100.dp, bottom = 80.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusRequester.requestFocus()
                    }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            PaperSheet(
                editorState = sampleEditorState,
                paperBackground = currentWorld.paperBackground,
                ruledLineColor = currentWorld.ruledLineColor,
                marginLineColor = currentWorld.marginLineColor,
                shadowColor = currentWorld.shadowColor
            )
        }

        // =========================================================================
        // 2. ORBE 3D FLOTANTE (Control diegético Zen: 1 clic oculta, doble clic muestra, sostener duerme)
        // =========================================================================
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

        // =========================================================================
        // 3. PANEL TIPOGRÁFICO CUBISTA (Picasso - Derecha)
        // =========================================================================
        AnimatedVisibility(
            visible = areToolbarsVisible,
            enter = fadeIn(animationSpec = tween(350)),
            exit = fadeOut(animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 95.dp, end = 26.dp)
        ) {
            PicassoTypographyPanel(
                editorState = sampleEditorState,
                world = currentWorld
            )
        }

        // =========================================================================
        // 4. BARRA SUPERIOR: TICKET DE AUTOR CONECTADO AL ESTADO REAL
        // =========================================================================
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
                MockupTopBar(
                    world = currentWorld,
                    isDirty = sampleEditorState.isDirty,
                    canUndo = sampleEditorState.canUndo,
                    canRedo = sampleEditorState.canRedo,
                    onNew = { sampleEditorState.newDocument() },
                    onOpen = {},
                    onSave = {
                        sampleEditorState.markSaved(sampleEditorState.currentFile ?: java.io.File("muestra.art"))
                    },
                    onUndo = { sampleEditorState.undo() },
                    onRedo = { sampleEditorState.redo() }
                )
            }
        }

        // =========================================================================
        // 5. MUESTRAS DE PIGMENTO (Selector minimalista de Skins abajo a la derecha)
        // =========================================================================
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

/**
 * Muestra circular de pigmento/tela para alternar entre los 3 Mundos Artísticos.
 * Usa pointerInput para nunca robar el foco del teclado.
 */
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
