package com.artesanal.word.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.ui.theme.ArtesanalColors

/**
 * Barra superior de herramientas artesanal.
 * Mantiene las acciones esenciales de documento e historial en un formato minimalista y elegante.
 */
@Composable
fun ArtesanalToolbar(
    editorState: EditorState,
    onNewDocument: () -> Unit = {},
    onOpenDocument: () -> Unit = {},
    onSaveDocument: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(14.dp), spotColor = ArtesanalColors.PaperShadow)
            .clip(RoundedCornerShape(14.dp))
            .background(ArtesanalColors.ToolbarBackground)
            .border(1.dp, ArtesanalColors.ToolbarBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Documentos: Nuevo, Abrir, Guardar
        ToolbarIconButton(
            label = "📄",
            tooltip = "Nuevo documento (Ctrl+N)",
            onClick = onNewDocument
        )

        ToolbarIconButton(
            label = "📂",
            tooltip = "Abrir documento .art (Ctrl+O)",
            onClick = onOpenDocument
        )

        ToolbarIconButton(
            label = if (editorState.isDirty) "💾●" else "💾",
            tooltip = if (editorState.isDirty) "Guardar cambios (Ctrl+S)" else "Guardado",
            highlight = editorState.isDirty,
            onClick = onSaveDocument
        )

        ToolbarDivider()

        // Historial: Deshacer (Undo) y Rehacer (Redo)
        ToolbarIconButton(
            label = "↶",
            tooltip = "Deshacer (Ctrl+Z)",
            enabled = editorState.canUndo,
            onClick = { editorState.undo() }
        )

        ToolbarIconButton(
            label = "↷",
            tooltip = "Rehacer (Ctrl+Y)",
            enabled = editorState.canRedo,
            onClick = { editorState.redo() }
        )
    }
}

@Composable
private fun ToolbarIconButton(
    label: String,
    tooltip: String = "",
    enabled: Boolean = true,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (highlight) ArtesanalColors.SelectionHighlight else Color.Transparent
    val contentColor = when {
        !enabled -> ArtesanalColors.InkMuted
        highlight -> ArtesanalColors.AccentBrown
        else -> ArtesanalColors.InkPrimary
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures { onClick() }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(20.dp)
            .background(ArtesanalColors.ToolbarBorder)
    )
}
