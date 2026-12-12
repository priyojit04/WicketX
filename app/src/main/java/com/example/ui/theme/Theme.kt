package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object WicketXThemeTokens {
  val colors: WicketXExtendedColors
    @Composable @ReadOnlyComposable get() = LocalWicketXColors.current
}

@Composable
fun WicketXTheme(content: @Composable () -> Unit) {
  val extendedColors = WicketXExtendedColors()
  CompositionLocalProvider(LocalWicketXColors provides extendedColors) {
    MaterialTheme(
      colorScheme = WicketXDarkColorScheme,
      typography = WicketXTypography,
      shapes = WicketXShapes,
      content = content,
    )
  }
}
