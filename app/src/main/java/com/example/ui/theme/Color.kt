package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class SwissPaletteId(val displayName: String, val displayNameRu: String, val code: String) {
  SWISS_MONO_DARK("Mono Noir", "Моно Ночь", "CH-00"),
  SWISS_MONO_LIGHT("Mono Paper", "Моно Бумага", "CH-06"),
  ZURICH_PAPER("Zürich Paper", "Цюрих", "CH-01"),
  CONCRETE_SAGE("Concrete Sage", "Бетон Шалфей", "CH-02"),
  BAUHAUS_OLIVE("Bauhaus Olive", "Баухаус", "DE-03"),
  MIDNIGHT_MONOLITH("Midnight Monolith", "Монолит", "VOID-04"),
  MINT_TERMINAL("Mint Terminal", "Терминал", "SYS-05"),
}

@Immutable
data class SwissPaletteColors(
  val id: SwissPaletteId,
  val isDark: Boolean,
  val canvas: Color,
  val surface: Color,
  val surfaceAlt: Color,
  val inverseSurface: Color,
  val onCanvas: Color,
  val onSurface: Color,
  val onSurfaceMuted: Color,
  val onInverse: Color,
  val accent: Color,
  val onAccent: Color,
  val secondaryAccent: Color,
  val onSecondaryAccent: Color,
  val border: Color,
  val gridLine: Color,
  val hatchTrack: Color,
  val shadow: Color,
)

fun paletteFor(id: SwissPaletteId): SwissPaletteColors =
  when (id) {
    SwissPaletteId.SWISS_MONO_DARK ->
      SwissPaletteColors(
        id = id,
        isDark = true,
        canvas = Color(0xFF000000),
        surface = Color(0xFF0C0C0C),
        surfaceAlt = Color(0xFF171717),
        inverseSurface = Color(0xFFF5F5F5),
        onCanvas = Color(0xFFF5F5F5),
        onSurface = Color(0xFFF5F5F5),
        onSurfaceMuted = Color(0xFF8C8C8C),
        onInverse = Color(0xFF000000),
        accent = Color(0xFFFFFFFF),
        onAccent = Color(0xFF000000),
        secondaryAccent = Color(0xFF1E1E1E),
        onSecondaryAccent = Color(0xFFF5F5F5),
        border = Color(0xFF3A3A3A),
        gridLine = Color(0x1EFFFFFF),
        hatchTrack = Color(0xFF1B1B1B),
        shadow = Color(0xFF2E2E2E),
      )

    SwissPaletteId.SWISS_MONO_LIGHT ->
      SwissPaletteColors(
        id = id,
        isDark = false,
        canvas = Color(0xFFFFFFFF),
        surface = Color(0xFFF8F8F8),
        surfaceAlt = Color(0xFFEBEBEB),
        inverseSurface = Color(0xFF0A0A0A),
        onCanvas = Color(0xFF0A0A0A),
        onSurface = Color(0xFF0A0A0A),
        onSurfaceMuted = Color(0xFF666666),
        onInverse = Color(0xFFFFFFFF),
        accent = Color(0xFF0A0A0A),
        onAccent = Color(0xFFFFFFFF),
        secondaryAccent = Color(0xFFE5E5E5),
        onSecondaryAccent = Color(0xFF0A0A0A),
        border = Color(0xFF0A0A0A),
        gridLine = Color(0x18000000),
        hatchTrack = Color(0xFFE3E3E3),
        shadow = Color(0xFF0A0A0A),
      )

    SwissPaletteId.ZURICH_PAPER ->
      SwissPaletteColors(
        id = id,
        isDark = false,
        canvas = Color(0xFFF4F1EA),
        surface = Color(0xFFFFFFFF),
        surfaceAlt = Color(0xFFEBE6DC),
        inverseSurface = Color(0xFF0E0E0E),
        onCanvas = Color(0xFF0E0E0E),
        onSurface = Color(0xFF0E0E0E),
        onSurfaceMuted = Color(0xFF5D5A54),
        onInverse = Color(0xFFF4F1EA),
        accent = Color(0xFFE24E2B),
        onAccent = Color(0xFFFFFFFF),
        secondaryAccent = Color(0xFF1F2421),
        onSecondaryAccent = Color(0xFFF4F1EA),
        border = Color(0xFF141414),
        gridLine = Color(0x22141414),
        hatchTrack = Color(0xFFDCD6CA),
        shadow = Color(0xFF141414),
      )

    SwissPaletteId.CONCRETE_SAGE ->
      SwissPaletteColors(
        id = id,
        isDark = false,
        canvas = Color(0xFFCBD3CD),
        surface = Color(0xFFF7F8F6),
        surfaceAlt = Color(0xFFBFC8C1),
        inverseSurface = Color(0xFF111312),
        onCanvas = Color(0xFF111312),
        onSurface = Color(0xFF111312),
        onSurfaceMuted = Color(0xFF4F5752),
        onInverse = Color(0xFFF7F8F6),
        accent = Color(0xFFF4F066),
        onAccent = Color(0xFF111312),
        secondaryAccent = Color(0xFF28302C),
        onSecondaryAccent = Color(0xFFF4F066),
        border = Color(0xFF161917),
        gridLine = Color(0x26161917),
        hatchTrack = Color(0xFFB1BBB4),
        shadow = Color(0xFF111312),
      )

    SwissPaletteId.BAUHAUS_OLIVE ->
      SwissPaletteColors(
        id = id,
        isDark = false,
        canvas = Color(0xFFC8CBB9),
        surface = Color(0xFFFFFFFF),
        surfaceAlt = Color(0xFFECEEE6),
        inverseSurface = Color(0xFF151613),
        onCanvas = Color(0xFF151613),
        onSurface = Color(0xFF151613),
        onSurfaceMuted = Color(0xFF5C6053),
        onInverse = Color(0xFFFFFFFF),
        accent = Color(0xFF4B53EB),
        onAccent = Color(0xFFFFFFFF),
        secondaryAccent = Color(0xFFD96B43),
        onSecondaryAccent = Color(0xFFFFFFFF),
        border = Color(0xFF1C1E19),
        gridLine = Color(0x241C1E19),
        hatchTrack = Color(0xFFB2B6A3),
        shadow = Color(0xFF151613),
      )

    SwissPaletteId.MIDNIGHT_MONOLITH ->
      SwissPaletteColors(
        id = id,
        isDark = true,
        canvas = Color(0xFF0A0A0C),
        surface = Color(0xFF151519),
        surfaceAlt = Color(0xFF1E1E24),
        inverseSurface = Color(0xFFF4F4F0),
        onCanvas = Color(0xFFF4F4F0),
        onSurface = Color(0xFFF4F4F0),
        onSurfaceMuted = Color(0xFF9696A0),
        onInverse = Color(0xFF0A0A0C),
        accent = Color(0xFFFF4D29),
        onAccent = Color(0xFF0A0A0C),
        secondaryAccent = Color(0xFFE6E64C),
        onSecondaryAccent = Color(0xFF0A0A0C),
        border = Color(0xFF34343D),
        gridLine = Color(0x22FFFFFF),
        hatchTrack = Color(0xFF26262F),
        shadow = Color(0xFF000000),
      )

    SwissPaletteId.MINT_TERMINAL ->
      SwissPaletteColors(
        id = id,
        isDark = false,
        canvas = Color(0xFFF0F2F5),
        surface = Color(0xFFFFFFFF),
        surfaceAlt = Color(0xFFE3E6EC),
        inverseSurface = Color(0xFF101114),
        onCanvas = Color(0xFF101114),
        onSurface = Color(0xFF101114),
        onSurfaceMuted = Color(0xFF595E6A),
        onInverse = Color(0xFFFFFFFF),
        accent = Color(0xFF9BE68A),
        onAccent = Color(0xFF101114),
        secondaryAccent = Color(0xFF8688F2),
        onSecondaryAccent = Color(0xFFFFFFFF),
        border = Color(0xFF14161A),
        gridLine = Color(0x2014161A),
        hatchTrack = Color(0xFFD4D9E2),
        shadow = Color(0xFF101114),
      )
  }
