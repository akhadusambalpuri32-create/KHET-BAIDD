package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage

private val KhetBaidLightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = Color.White,
    primaryContainer = MintMist,
    onPrimaryContainer = ForestEmerald,
    secondary = HarvestAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmMarigoldBg,
    onSecondaryContainer = Color(0xFF7A4100),
    tertiary = LeafGreen,
    onTertiary = Color.White,
    background = SunlitCanvas,
    onBackground = ForestInk,
    surface = CardWhite,
    onSurface = ForestInk,
    surfaceVariant = SoftCreamSurface,
    onSurfaceVariant = MutedMossText,
    outline = SoftSageBorder,
    outlineVariant = DividerSage,
    error = TerracottaAlert,
    onError = Color.White,
    errorContainer = AlertBlushBg,
    onErrorContainer = TerracottaAlert
)

private val KhetBaidShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KhetBaidTheme(
    language: AppLanguage = AppLanguage.SAMBALPURI,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KhetBaidLightColorScheme,
        typography = typographyForLanguage(language),
        shapes = KhetBaidShapes,
        content = content
    )
}
