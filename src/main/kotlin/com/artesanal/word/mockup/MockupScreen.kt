package com.artesanal.word.mockup

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.ui.components.PaperSheet
import com.artesanal.word.ui.editor.handleKeyEvent
import kotlinx.coroutines.delay

/**
 * Pantalla interactiva con conmutador en vivo de Mundos Artísticos, Orbe SkSL y captura de teclado real.
 */
@Composable
fun MockupScreen(
    onExitMockup: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }

    // Selector de Mundo Artístico activo
    var currentWorld by remember { mutableStateOf(ArtisticWorlds.Mundo1_Ferroviario) }

    // Selector de Shader Atmosférico vivo en la mesa
    var isOrbVisible by remember { mutableStateOf(true) }

    // Estado del editor interactivo con texto inicial
    val sampleEditorState = remember {
        EditorState().apply {
            newDocument()
            typeText("El billete de ferrocarril reposa sobre el papel secante.\n")
            typeText("Cada palabra impresa tiene peso, tacto y olor a tinta tipográfica.\n")
            typeText("Aquí se escribe con lentitud, oficio y alma artesanal.")
        }
    }

    var lastActionMessage by remember { mutableStateOf("Haz clic en la hoja para escribir libremente.") }

    val animatedWorkspaceBg by animateColorAsState(
        targetValue = currentWorld.workspaceBackground,
        animationSpec = tween(400)
    )

    // Solicitar foco del teclado de inmediato
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(lastActionMessage) {
        if (lastActionMessage.startsWith("Acción:")) {
            delay(4000L)
            lastActionMessage = currentWorld.concept
        }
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
                        onShowUi = {}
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
        // 1. ORBE 3D FLOTANTE (Marmoleado líquido shader1.jpg levitando en la mesa)
        // =========================================================================
        if (isOrbVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 45.dp)
            ) {
                FloatingOrbShader()
            }
        }

        // =========================================================================
        // 2. CUADERNO DE FONDO (Permite hacer clic para enfocar y escribir)
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 100.dp, bottom = 130.dp)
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
        // 3. PANEL TIPOGRÁFICO CUBISTA (Picasso - Derecha)
        // =========================================================================
        Box(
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            MockupTopBar(
                world = currentWorld,
                isDirty = sampleEditorState.isDirty,
                canUndo = sampleEditorState.canUndo,
                canRedo = sampleEditorState.canRedo,
                onNew = {
                    sampleEditorState.newDocument()
                    lastActionMessage = "Acción: [+ NUEVO] documento iniciado"
                },
                onOpen = {
                    lastActionMessage = "Acción: [↗ ABRIR] pulsado"
                },
                onSave = {
                    sampleEditorState.markSaved(sampleEditorState.currentFile ?: java.io.File("muestra.art"))
                    lastActionMessage = "Acción: [GUARDADO] cambios sellados en el archivo"
                },
                onUndo = {
                    sampleEditorState.undo()
                    lastActionMessage = "Acción: [↶ DESHACER] ejecutado"
                },
                onRedo = {
                    sampleEditorState.redo()
                    lastActionMessage = "Acción: [↷ REHACER] ejecutado"
                }
            )
        }

        // =========================================================================
        // 5. PANEL DE CONTROL INFERIOR: Conmutador de Mundos + Selector de Shaders
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(currentWorld.ticketBackground.copy(alpha = 0.95f))
                .border(width = 1.dp, color = currentWorld.ticketBorder)
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // FILA 1: Mundos Artísticos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONMUTADOR DE MUNDOS ARTÍSTICOS:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        color = currentWorld.inkPrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArtisticWorlds.allWorlds.forEach { world ->
                            val isSelected = world.id == currentWorld.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isSelected) world.inkPrimary else Color.Transparent)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) world.inkPrimary else currentWorld.buttonBorder,
                                        shape = RoundedCornerShape(3.dp)
                                    )
                                    .clickable {
                                        currentWorld = world
                                        lastActionMessage = world.concept
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = world.name,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) world.ticketBackground else currentWorld.inkPrimary
                                )
                            }
                        }
                    }
                }

                // FILA 2: Selector del Orbe Flotante
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ORBE DE ALQUIMIA:",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.8.sp,
                            color = currentWorld.inkMuted
                        )

                        ShaderPill(
                            label = "Orbe 3D Marmoleado (shader1)",
                            isActive = isOrbVisible,
                            world = currentWorld,
                            onClick = { isOrbVisible = true }
                        )

                        ShaderPill(
                            label = "Ocultar Orbe",
                            isActive = !isOrbVisible,
                            world = currentWorld,
                            onClick = { isOrbVisible = false }
                        )
                    }

                    // Estado del documento
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (sampleEditorState.isDirty) "ESTADO: CON CAMBIOS PENDIENTES ●" else "ESTADO: DOCUMENTO GUARDADO ✔",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (sampleEditorState.isDirty) currentWorld.stampDirtyText else currentWorld.stampSavedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShaderPill(
    label: String,
    isActive: Boolean,
    world: ArtisticWorld,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (isActive) world.buttonActiveBg else Color.Transparent)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) world.buttonActiveRing else world.buttonRingOuter.copy(alpha = 0.5f),
                shape = RoundedCornerShape(3.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) world.buttonActiveText else world.inkPrimary
        )
    }
}
