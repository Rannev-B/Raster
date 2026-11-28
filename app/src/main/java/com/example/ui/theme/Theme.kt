package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ClockStyle
import com.example.model.GridPattern
import com.example.model.IconStyle
import com.example.model.LauncherConfig
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.resolveStrings

@Immutable
data class SwissStyleTokens(
  val colors: SwissPaletteColors,
  val cornerRadius: Dp,
  val borderWidth: Dp,
  val gridGap: Dp,
  val cellAspectRatio: Float,
  val shadowOffset: Dp,
  val minimalMasthead: Boolean,
  val showSearchBar: Boolean,
  val showDockLabels: Boolean,
  val uppercaseUi: Boolean,
  val gridPattern: GridPattern,
  val iconStyle: IconStyle,
  val clockStyle: ClockStyle,
  val showGridCoordinates: Boolean,
  val use24Hour: Boolean,
  val showSeconds: Boolean,
  val wallpaperUri: String?,
  val wallpaperOpacity: Float,
)

val LocalSwissTokens =
  staticCompositionLocalOf {
    SwissStyleTokens(
      colors = paletteFor(SwissPaletteId.SWISS_MONO_DARK),
      cornerRadius = 0.dp,
      borderWidth = 1.dp,
      gridGap = 8.dp,
      cellAspectRatio = 0.94f,
      shadowOffset = 0.dp,
      minimalMasthead = false,
      showSearchBar = true,
      showDockLabels = true,
      uppercaseUi = true,
      gridPattern = GridPattern.CROSSHAIR,
      iconStyle = IconStyle.MONOCHROME,
      clockStyle = ClockStyle.GROTESK,
      showGridCoordinates = true,
      use24Hour = true,
      showSeconds = true,
      wallpaperUri = null,
      wallpaperOpacity = 0.25f,
    )
  }

@Composable
fun RasterTheme(
  config: LauncherConfig = LauncherConfig(),
  content: @Composable () -> Unit,
) {
  val palette = paletteFor(config.paletteId)
  val strings = resolveStrings(config.appLanguage)
  val colorScheme =
    if (palette.isDark) {
      darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        secondary = palette.secondaryAccent,
        onSecondary = palette.onSecondaryAccent,
        background = palette.canvas,
        onBackground = palette.onCanvas,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceAlt,
        onSurfaceVariant = palette.onSurfaceMuted,
        outline = palette.border,
      )
    } else {
      lightColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        secondary = palette.secondaryAccent,
        onSecondary = palette.onSecondaryAccent,
        background = palette.canvas,
        onBackground = palette.onCanvas,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceAlt,
        onSurfaceVariant = palette.onSurfaceMuted,
        outline = palette.border,
      )
    }

  val tokens =
    SwissStyleTokens(
      colors = palette,
      cornerRadius = config.cornerRadiusDp.dp,
      borderWidth = config.borderWidthDp.dp,
      gridGap = config.gridGapDp.dp,
      cellAspectRatio = config.cellAspectRatio,
      shadowOffset = if (config.hardShadowEnabled) 3.dp else 0.dp,
      minimalMasthead = config.minimalMasthead,
      showSearchBar = config.showSearchBar,
      showDockLabels = config.showDockLabels,
      uppercaseUi = config.uppercaseUi,
      gridPattern = config.gridPattern,
      iconStyle = config.iconStyle,
      clockStyle = config.clockStyle,
      showGridCoordinates = config.showGridCoordinates,
      use24Hour = config.use24Hour,
      showSeconds = config.showSeconds,
      wallpaperUri = config.wallpaperUri,
      wallpaperOpacity = config.wallpaperOpacity,
    )

  CompositionLocalProvider(
    LocalSwissTokens provides tokens,
    LocalStrings provides strings,
  ) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
