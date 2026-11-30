package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val KitchenLightColorScheme =
  lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Danger,
    onError = OnDanger,
    errorContainer = DangerContainer,
    onErrorContainer = OnDangerContainer,
  )

val KitchenShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

val LocalKitchenSyncColors = staticCompositionLocalOf { KitchenSyncExtendedColors() }

object KitchenSyncTheme {
  val colors: KitchenSyncExtendedColors
    @Composable @ReadOnlyComposable get() = LocalKitchenSyncColors.current
}

@Composable
fun KitchenSyncTheme(
  extendedColors: KitchenSyncExtendedColors = KitchenSyncExtendedColors(),
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalKitchenSyncColors provides extendedColors) {
    MaterialTheme(
      colorScheme = KitchenLightColorScheme,
      typography = Typography,
      shapes = KitchenShapes,
      content = content,
    )
  }
}
