// 역할: Bibata-Warm-Ivory 단일 라이트 테마 및 시스템 바 테마 제공
package com.example.deckphonephone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BibataLightColorScheme = lightColorScheme(
    primary = BibataAccent,
    secondary = BibataAccentPressed,
    tertiary = BibataSurfaceSoft,
    surface = BibataSurface,
    background = BibataAppBackground,
    surfaceVariant = BibataSurfaceSoft,
    primaryContainer = BibataSurfaceSoft,
    error = BibataError,
    outline = BibataBorder,
    outlineVariant = BibataBorder,
    onPrimary = BibataTextPrimary,
    onSecondary = BibataTextPrimary,
    onTertiary = BibataTextPrimary,
    onPrimaryContainer = BibataTextPrimary,
    onSurface = BibataTextPrimary,
    onBackground = BibataTextPrimary,
    onSurfaceVariant = BibataTextSecondary,
)

@Composable
fun DeckphonephoneTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BibataLightColorScheme,
        typography = Typography,
        content = content,
    )
}

fun systemBarSurfaceColor(): Color {
    return BibataAppBackground
}
