package com.artesanal.word.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import com.artesanal.word.core.model.ArtesanalFont
import com.artesanal.word.core.model.FontCategory
import com.artesanal.word.ui.theme.ArtesanalColors
import com.artesanal.word.ui.theme.FontRegistry

/**
 * Panel lateral artesanal ultra-compacto.
 * Tipografía unificada a 12px, lista desplegable continua sin espacios y tamaño reducido.
 */
@Composable
fun TypographyPanel(
    editorState: EditorState,
    modifier: Modifier = Modifier
) {
    val currentFont = editorState.activeStyle.font
    val currentSize = editorState.activeStyle.fontSizeSp
    val isBold = editorState.activeStyle.isBold
    val isItalic = editorState.activeStyle.isItalic

    Column(
        modifier = modifier
            .width(208.dp)
            .shadow(elevation = 5.dp, shape = RoundedCornerShape(12.dp), spotColor = ArtesanalColors.PaperShadow)
            .clip(RoundedCornerShape(12.dp))
            .background(ArtesanalColors.ToolbarBackground)
            .border(1.dp, ArtesanalColors.ToolbarBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Cabecera minimalista
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "✒",
                fontSize = 12.sp,
                color = ArtesanalColors.AccentBrown
            )
            Text(
                text = "TIPOGRAFÍA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = ArtesanalColors.AccentBrown
            )
        }

        // 1. FAMILIA TIPOGRÁFICA
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "FAMILIA",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = ArtesanalColors.InkSecondary
            )

            FontSelectorCard(
                currentFont = currentFont,
                onFontSelected = { editorState.setFont(it) }
            )
        }

        // 2. TAMAÑO DE LETRA (12px, incremento de 1 en 1 pt)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "TAMAÑO",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = ArtesanalColors.InkSecondary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ArtesanalColors.PaperWhite)
                    .border(1.dp, ArtesanalColors.ToolbarBorder, RoundedCornerShape(6.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepButton(
                    label = "A-",
                    enabled = currentSize > 8f,
                    onClick = { editorState.decreaseFontSize(1f) }
                )

                Text(
                    text = "${currentSize.toInt()} pt",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArtesanalColors.InkPrimary
                )

                StepButton(
                    label = "A+",
                    enabled = currentSize < 96f,
                    onClick = { editorState.increaseFontSize(1f) }
                )
            }
        }

        // 3. ESTILO & ÉNFASIS (12px)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "ESTILO & ÉNFASIS",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = ArtesanalColors.InkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                StyleToggleButton(
                    label = "B",
                    sublabel = "Negrita",
                    isActive = isBold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    onClick = { editorState.toggleBold() }
                )

                StyleToggleButton(
                    label = "I",
                    sublabel = "Cursiva",
                    isActive = isItalic,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.weight(1f),
                    onClick = { editorState.toggleItalic() }
                )
            }
        }
    }
}

@Composable
private fun FontSelectorCard(
    currentFont: ArtesanalFont,
    onFontSelected: (ArtesanalFont) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ArtesanalColors.PaperWhite)
                .border(1.dp, ArtesanalColors.ToolbarBorder, RoundedCornerShape(6.dp))
                .pointerInput(Unit) {
                    detectTapGestures { expanded = !expanded }
                }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = currentFont.displayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontRegistry.getFontFamily(currentFont),
                color = ArtesanalColors.InkPrimary
            )
            Text(
                text = "▾",
                fontSize = 10.sp,
                color = ArtesanalColors.AccentBrown
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(ArtesanalColors.PaperWhite)
                .border(1.dp, ArtesanalColors.ToolbarBorder, RoundedCornerShape(6.dp))
                .width(208.dp)
        ) {
            FontCategory.entries.forEach { category ->
                val fontsInCategory = ArtesanalFont.entries.filter { it.category == category }
                if (fontsInCategory.isNotEmpty()) {
                    // Cabecera compacta de categoría sin espacios
                    Text(
                        text = category.label.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArtesanalColors.AccentBrown,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 1.dp)
                    )

                    fontsInCategory.forEach { font ->
                        val isSelected = font == currentFont
                        CompactFontItem(
                            font = font,
                            isSelected = isSelected,
                            onClick = {
                                onFontSelected(font)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFontItem(
    font: ArtesanalFont,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) ArtesanalColors.SelectionHighlight else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(bg)
            .pointerInput(Unit) {
                detectTapGestures { onClick() }
            }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = font.displayName,
            fontSize = 12.sp,
            fontFamily = FontRegistry.getFontFamily(font),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) ArtesanalColors.AccentBrown else ArtesanalColors.InkPrimary
        )
        if (isSelected) {
            Text(
                text = "✓",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ArtesanalColors.AccentBrown
            )
        }
    }
}

@Composable
private fun StepButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (enabled) ArtesanalColors.SelectionHighlight.copy(alpha = 0.25f) else Color.Transparent)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures { onClick() }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) ArtesanalColors.InkPrimary else ArtesanalColors.InkMuted
        )
    }
}

@Composable
private fun StyleToggleButton(
    label: String,
    sublabel: String,
    isActive: Boolean,
    fontWeight: FontWeight = FontWeight.Normal,
    fontStyle: FontStyle = FontStyle.Normal,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (isActive) ArtesanalColors.AccentBrown else ArtesanalColors.PaperWhite
    val contentColor = if (isActive) Color.White else ArtesanalColors.InkPrimary
    val sublabelColor = if (isActive) Color.White.copy(alpha = 0.85f) else ArtesanalColors.InkMuted
    val borderColor = if (isActive) ArtesanalColors.AccentBrown else ArtesanalColors.ToolbarBorder

    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .pointerInput(Unit) {
                detectTapGestures { onClick() }
            }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            color = contentColor
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = sublabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = sublabelColor
        )
    }
}
