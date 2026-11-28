package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ClockStyle
import com.example.model.GridPattern
import com.example.model.IconStyle
import com.example.model.WidgetSpan
import com.example.model.WidgetTone
import com.example.model.WidgetType
import com.example.ui.components.SwissCard
import com.example.ui.components.SwissTag
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.SwissPaletteId
import com.example.ui.theme.paletteFor
import com.example.viewmodel.LauncherUiState

@Composable
fun CustomizationStudioOverlay(
  state: LauncherUiState,
  onClose: () -> Unit,
  onSelectPalette: (SwissPaletteId) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onCornerRadiusChange: (Float) -> Unit,
  onBorderWidthChange: (Float) -> Unit,
  onGridGapChange: (Float) -> Unit,
  onCellAspectRatioChange: (Float) -> Unit,
  onHardShadowToggle: (Boolean) -> Unit,
  onMinimalMastheadToggle: (Boolean) -> Unit,
  onShowSearchBarToggle: (Boolean) -> Unit,
  onShowDockLabelsToggle: (Boolean) -> Unit,
  onGridPatternChange: (GridPattern) -> Unit,
  onIconStyleChange: (IconStyle) -> Unit,
  onClockStyleChange: (ClockStyle) -> Unit,
  onGridColumnsChange: (Int) -> Unit,
  onShowSecondsToggle: (Boolean) -> Unit,
  onUse24HourToggle: (Boolean) -> Unit,
  onShowCoordinatesToggle: (Boolean) -> Unit,
  onWallpaperPicked: (String?) -> Unit,
  onWallpaperOpacityChange: (Float) -> Unit,
  onBuildDefaultLauncherIntent: () -> Intent,
) {
  BackHandler(onBack = onClose)

  val context = LocalContext.current
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current

  val photoPicker =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        onWallpaperPicked(uri.toString())
      }
    }

  val roleLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) { }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(palette.canvas)
        .statusBarsPadding()
        .navigationBarsPadding()
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
    ) {
      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = strings.studioTitle,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = palette.onCanvas,
          )
          Text(
            text = strings.studioSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onCanvas.copy(alpha = 0.65f),
          )
        }
        val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(42.dp)
              .clip(shape)
              .background(palette.inverseSurface)
              .border(1.dp, palette.border, shape)
              .clickable(onClick = onClose)
              .testTag("close_studio_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.closeBtn,
            tint = palette.onInverse,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Live Architectural Preview Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SwissCard(
          tone = WidgetTone.INVERSE,
          coordinateTag = "A1",
          modifier = Modifier.weight(1f).height(76.dp),
        ) { tc ->
          Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Text(state.config.paletteId.code, style = MaterialTheme.typography.labelSmall, color = tc.muted)
            Text(
              (if (strings.isRussian) state.config.paletteId.displayNameRu else state.config.paletteId.displayName).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              color = tc.foreground,
            )
          }
        }
        SwissCard(
          tone = WidgetTone.ACCENT,
          coordinateTag = "B1",
          modifier = Modifier.width(104.dp).height(76.dp),
        ) { tc ->
          Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Text("R=${state.config.cornerRadiusDp.toInt()} · G=${state.config.gridGapDp.toInt()}", style = MaterialTheme.typography.labelSmall, color = tc.foreground)
            Text("B=${state.config.borderWidthDp}", style = MaterialTheme.typography.labelMedium, color = tc.foreground)
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 1. Default Launcher Role
        StudioSection(strings.secRole) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text =
                  if (state.telemetry.isDefaultLauncher) strings.activeHomeLauncher
                  else strings.setAsDefaultHome,
                style = MaterialTheme.typography.titleMedium,
                color = palette.onSurface,
              )
              Text(
                text =
                  if (state.telemetry.isDefaultLauncher) strings.activeHomeDesc
                  else strings.bindHomeDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceMuted,
              )
            }
            val btnShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))
            Box(
              modifier =
                Modifier.clip(btnShape)
                  .background(
                    if (state.telemetry.isDefaultLauncher) palette.accent else palette.inverseSurface
                  )
                  .clickable {
                    runCatching { roleLauncher.launch(onBuildDefaultLauncherIntent()) }
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("set_default_launcher_btn"),
            ) {
              Text(
                text = if (state.telemetry.isDefaultLauncher) strings.activeTag else strings.configureTag,
                style = MaterialTheme.typography.labelMedium,
                color =
                  if (state.telemetry.isDefaultLauncher) palette.onAccent else palette.onInverse,
              )
            }
          }
        }

        // 2. Swiss Color Palettes (including Pure Dark Monochrome first!)
        StudioSection(strings.secPalettes) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SwissPaletteId.entries.forEach { pId ->
              val p = paletteFor(pId)
              val selected = state.config.paletteId == pId
              val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp))
              Column(
                modifier =
                  Modifier.width(128.dp)
                    .clip(shape)
                    .background(p.canvas)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) palette.accent else p.border,
                      shape = shape,
                    )
                    .clickable { onSelectPalette(pId) }
                    .padding(10.dp)
                    .testTag("palette_${pId.name}"),
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Box(Modifier.size(16.dp).background(p.surface).border(1.dp, p.border))
                  Box(Modifier.size(16.dp).background(p.inverseSurface))
                  Box(Modifier.size(16.dp).background(p.accent).border(1.dp, p.border))
                }
                Spacer(Modifier.height(8.dp))
                Text(pId.code, style = MaterialTheme.typography.labelSmall, color = p.onCanvas)
                Text(
                  if (strings.isRussian) pId.displayNameRu else pId.displayName,
                  style = MaterialTheme.typography.labelMedium,
                  color = p.onCanvas,
                  maxLines = 1,
                )
              }
            }
          }
        }

        // 3. Interface Language (AUTO / RU / EN)
        StudioSection(strings.secLanguage) {
          OptionChipRow(
            options =
              AppLanguage.entries.map {
                it to (if (strings.isRussian) it.labelRu else it.label)
              },
            selected = state.config.appLanguage,
            onSelect = onSelectLanguage,
          )
        }

        // 4. Structural Geometry
        StudioSection(strings.secGeometry) {
          Text("${strings.cornerRadiusLabel}: ${state.config.cornerRadiusDp.toInt()} DP", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options = listOf(0f to "0DP", 4f to "4DP", 12f to "12DP", 20f to "20DP"),
            selected = state.config.cornerRadiusDp,
            onSelect = onCornerRadiusChange,
          )

          Spacer(Modifier.height(10.dp))
          Text("${strings.borderWeightLabel}: ${state.config.borderWidthDp} DP", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options = listOf(0f to "0", 0.75f to "0.75DP", 1f to "1DP", 2f to "2DP"),
            selected = state.config.borderWidthDp,
            onSelect = onBorderWidthChange,
          )

          Spacer(Modifier.height(10.dp))
          Text("${strings.gridGapLabel}: ${state.config.gridGapDp.toInt()} DP", style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options = listOf(0f to "0DP", 6f to "6DP", 8f to "8DP", 14f to "14DP"),
            selected = state.config.gridGapDp,
            onSelect = onGridGapChange,
          )

          Spacer(Modifier.height(10.dp))
          Text(strings.cellRatioLabel, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options = listOf(1.12f to "COMPACT", 0.94f to "BALANCED", 0.78f to "TALL"),
            selected = state.config.cellAspectRatio,
            onSelect = onCellAspectRatioChange,
          )

          Spacer(Modifier.height(10.dp))
          Text(strings.gridColumnsLabel, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options = listOf(0 to "AUTO", 2 to "2 COL", 3 to "3 COL", 4 to "4 COL"),
            selected = state.config.gridColumnsOverride,
            onSelect = onGridColumnsChange,
          )

          Spacer(Modifier.height(10.dp))
          Text(strings.matrixTextureLabel, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options =
              GridPattern.entries.map {
                it to (if (strings.isRussian) it.labelRu else it.label).uppercase()
              },
            selected = state.config.gridPattern,
            onSelect = onGridPatternChange,
          )
        }

        // 5. Swiss Minimalism Toggles
        StudioSection(strings.secMinimalism) {
          StudioToggleRow(strings.minimalHeaderLabel, state.config.minimalMasthead, onMinimalMastheadToggle)
          StudioToggleRow(strings.showSearchBarLabel, state.config.showSearchBar, onShowSearchBarToggle)
          StudioToggleRow(strings.showDockLabelsLabel, state.config.showDockLabels, onShowDockLabelsToggle)
          StudioToggleRow(strings.hardShadowLabel, state.config.hardShadowEnabled, onHardShadowToggle)
          StudioToggleRow(strings.gridCoordsLabel, state.config.showGridCoordinates, onShowCoordinatesToggle)
        }

        // 6. Typography, Clock & Icons
        StudioSection(strings.secTypography) {
          Text(strings.clockModuleLabel, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options =
              ClockStyle.entries.map {
                it to (if (strings.isRussian) it.labelRu else it.label).uppercase()
              },
            selected = state.config.clockStyle,
            onSelect = onClockStyleChange,
          )

          Spacer(Modifier.height(10.dp))
          Text(strings.iconStyleLabel, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
          OptionChipRow(
            options =
              IconStyle.entries.map {
                it to (if (strings.isRussian) it.labelRu else it.label).uppercase()
              },
            selected = state.config.iconStyle,
            onSelect = onIconStyleChange,
          )

          Spacer(Modifier.height(8.dp))
          StudioToggleRow(strings.use24hLabel, state.config.use24Hour, onUse24HourToggle)
          StudioToggleRow(strings.showSecondsLabel, state.config.showSeconds, onShowSecondsToggle)
        }

        // 7. Monochrome Photo Backdrop
        StudioSection(strings.secBackdrop) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))
            Row(
              modifier =
                Modifier.weight(1f)
                  .clip(shape)
                  .background(palette.inverseSurface)
                  .clickable {
                    photoPicker.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  }
                  .padding(horizontal = 12.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Image, null, tint = palette.onInverse, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(strings.pickPhotoBtn, style = MaterialTheme.typography.labelMedium, color = palette.onInverse)
            }
            if (!state.config.wallpaperUri.isNullOrBlank()) {
              Box(
                modifier =
                  Modifier.clip(shape)
                    .border(1.dp, palette.border, shape)
                    .clickable { onWallpaperPicked(null) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
              ) {
                Text(strings.clearBtn, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
              }
            }
          }
          if (!state.config.wallpaperUri.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
              "${strings.backdropOpacityLabel}: ${(state.config.wallpaperOpacity * 100).toInt()}%",
              style = MaterialTheme.typography.labelSmall,
              color = palette.onSurfaceMuted,
            )
            Slider(
              value = state.config.wallpaperOpacity,
              onValueChange = onWallpaperOpacityChange,
              valueRange = 0.08f..0.80f,
            )
          }
        }

        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Composable
fun WidgetCatalogOverlay(
  onClose: () -> Unit,
  onAddWidget: (WidgetType, WidgetSpan) -> Unit,
) {
  BackHandler(onBack = onClose)

  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  var selectedSpan by remember { mutableStateOf(WidgetSpan.SPAN_2X1) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(palette.canvas)
        .statusBarsPadding()
        .navigationBarsPadding()
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = strings.catalogTitle,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = palette.onCanvas,
          )
          Text(
            text = strings.catalogSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onCanvas.copy(alpha = 0.65f),
          )
        }
        val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(42.dp)
              .clip(shape)
              .background(palette.inverseSurface)
              .clickable(onClick = onClose),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Close, strings.closeBtn, tint = palette.onInverse, modifier = Modifier.size(18.dp))
        }
      }

      Spacer(Modifier.height(10.dp))

      OptionChipRow(
        options = WidgetSpan.entries.map { it to "${strings.spanPrefix} ${it.label}" },
        selected = selectedSpan,
        onSelect = { selectedSpan = it },
      )

      Spacer(Modifier.height(12.dp))

      Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        WidgetType.entries.forEach { type ->
          SwissCard(
            tone = WidgetTone.SURFACE,
            onClick = { onAddWidget(type, selectedSpan) },
            modifier = Modifier.fillMaxWidth(),
          ) { tc ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  SwissTag(
                    text = type.code,
                    backgroundColor = tc.highlight,
                    contentColor = tc.onHighlight,
                  )
                  Text(
                    text = (if (strings.isRussian) type.labelRu else type.label).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = tc.foreground,
                  )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                  text = if (strings.isRussian) type.descriptionRu else type.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = tc.muted,
                )
              }
              Spacer(Modifier.width(12.dp))
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .background(tc.foreground, RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Add, strings.addBtn, tint = tc.background, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun StudioSection(
  title: String,
  content: @Composable () -> Unit,
) {
  val palette = LocalSwissTokens.current.colors
  val tokens = LocalSwissTokens.current
  val shape = RoundedCornerShape(tokens.cornerRadius)
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(shape)
        .background(palette.surface)
        .border(tokens.borderWidth.coerceAtLeast(1.dp), palette.border, shape)
        .padding(14.dp),
  ) {
    Text(text = title, style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceMuted)
    Spacer(Modifier.height(10.dp))
    content()
  }
}

@Composable
private fun <T> OptionChipRow(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val chipShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp))
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    options.forEach { (value, label) ->
      val isSelected = value == selected
      Box(
        modifier =
          Modifier.clip(chipShape)
            .background(if (isSelected) palette.inverseSurface else palette.surfaceAlt)
            .border(1.dp, palette.border, chipShape)
            .clickable { onSelect(value) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = if (isSelected) palette.onInverse else palette.onSurface,
        )
      }
    }
  }
}

@Composable
private fun StudioToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val palette = LocalSwissTokens.current.colors
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.labelMedium, color = palette.onSurface)
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
