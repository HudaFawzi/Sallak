package com.sallak.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class Language(val code: String, val label: String)

val SupportedLanguages = listOf(
    Language(code = "en", label = "English"),
    Language(code = "ar", label = "العربية"),
)

@Composable
fun LanguageSelector(
    languages: List<Language>,
    selectedCode: String,
    onLanguageSelected: (Language) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        languages.forEach { lang ->
            LanguageChip(
                label = lang.label,
                selected = lang.code == selectedCode,
                onClick = { onLanguageSelected(lang) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.small
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        color = if (selected) primary else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else primary,
        shape = shape,
        modifier = modifier
            .clip(shape)
            .border(width = 1.5.dp, color = primary, shape = shape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}