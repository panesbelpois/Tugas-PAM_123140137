package org.example.project.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// === Pink Pastel Palette ===
val PinkPrimary        = Color(0xFFF48FB1)   // medium pink
val PinkLight          = Color(0xFFFCE4EC)   // lightest blush
val PinkMedium         = Color(0xFFF8BBD9)   // soft pink
val PinkDeep           = Color(0xFFEC407A)   // accent deep pink
val PinkOnPrimary      = Color(0xFF6D1B3E)   // dark text on pink

val RoseSurface        = Color(0xFFFFF0F5)   // rose-tinted surface
val LavenderSecondary  = Color(0xFFCE93D8)   // complementary lavender
val LavenderLight      = Color(0xFFF3E5F5)   // light lavender
val PeachTertiary      = Color(0xFFFFCCBC)   // warm peach accent

val TextDark           = Color(0xFF3E2027)   // dark rose-brown for text
val TextMedium         = Color(0xFF8C4A60)   // medium for secondary text
val TextLight          = Color(0xFFB07490)   // light muted text

val NeutralWhite       = Color(0xFFFFFFFF)
val NeutralCard        = Color(0xFFFFF8FA)   // slightly pink-tinted card bg

private val AppColorScheme = lightColorScheme(
    primary            = PinkPrimary,
    onPrimary          = NeutralWhite,
    primaryContainer   = PinkLight,
    onPrimaryContainer = PinkOnPrimary,

    secondary          = LavenderSecondary,
    onSecondary        = NeutralWhite,
    secondaryContainer = LavenderLight,
    onSecondaryContainer = Color(0xFF4A148C),

    tertiary           = PeachTertiary,
    onTertiary         = Color(0xFF5D2D1A),
    tertiaryContainer  = Color(0xFFFFE0D0),
    onTertiaryContainer = Color(0xFF5D2D1A),

    background         = RoseSurface,
    onBackground       = TextDark,
    surface            = NeutralCard,
    onSurface          = TextDark,
    surfaceVariant     = PinkLight,
    onSurfaceVariant   = TextMedium,

    outline            = Color(0xFFD4A0B5),
    outlineVariant     = Color(0xFFEDD0DC),
)

@Composable
fun NotesAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}