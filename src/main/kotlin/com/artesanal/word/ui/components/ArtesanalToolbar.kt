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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artesanal.word.core.command.EditorState
import com.artesanal.word.ui.theme.ArtesanalColors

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
            .padding(horizontal = 12.dp, vertical = 6.dp),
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

        // Deshacer (Undo)
        ToolbarIconButton(
            label = "↶",
            tooltip = "Deshacer (Ctrl+Z)",
            enabled = editorState.canUndo,
            onClick = { editorState.undo() }
        )

        // Rehacer (Redo)
        ToolbarIconButton(
            label = "↷",
            tooltip = "Rehacer (Ctrl+Y)",
            enabled = editorState.canRedo,
            onClick = { editorState.redo() }
        )

        ToolbarDivider()

        // Negrita (Bold)
        ToolbarToggleButton(
            label = "B",
            isActive = editorState.activeStyle.isBold,
            fontWeight = FontWeight.Bold,
            onClick = { editorState.toggleBold() }
        )

        // Cursiva (Italic)
        ToolbarToggleButton(
            label = "I",
            isActive = editorState.activeStyle.isItalic,
            fontStyle = FontStyle.Italic,
            onClick = { editorState.toggleItalic() }
        )

        ToolbarDivider()

        // Selector de tamaño de fuente
        ToolbarIconButton(
            label = "A-",
            enabled = editorState.activeStyle.fontSizeSp > 8f,
            onClick = { editorState.decreaseFontSize() }
        )

        Text(
            text = "${editorState.activeStyle.fontSizeSp.toInt()} pt",
            fontSize = 13.sp,
            color = ArtesanalColors.InkPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        ToolbarIconButton(
            label = "A+",
            enabled = editorState.activeStyle.fontSizeSp < 96f,
            onClick = { editorState.increaseFontSize() }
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
private fun ToolbarToggleButton(
    label: String,
    isActive: Boolean,
    fontWeight: FontWeight = FontWeight.Normal,
    fontStyle: FontStyle = FontStyle.Normal,
    onClick: () -> Unit
) {
    val bg = if (isActive) ArtesanalColors.AccentBrown else Color.Transparent
    val contentColor = if (isActive) Color.White else ArtesanalColors.InkPrimary

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .pointerInput(Unit) {
                detectTapGestures { onClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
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
