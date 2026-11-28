package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherAppsRepository
import com.example.model.InstalledApp
import com.example.model.WidgetType
import com.example.ui.components.SwissAppIcon
import com.example.ui.components.SwissDashedBox
import com.example.ui.components.SwissTag
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.widgets.AdaptiveWidgetShell
import com.example.ui.widgets.BentoGridLayout
import com.example.ui.widgets.CalendarMatrixWidget
import com.example.ui.widgets.ClockChronoWidget
import com.example.ui.widgets.FocusTimerWidget
import com.example.ui.widgets.GeminiPromptWidget
import com.example.ui.widgets.HabitCounterWidget
import com.example.ui.widgets.HardwareDeckWidget
import com.example.ui.widgets.PinnedClusterWidget
import com.example.ui.widgets.ScratchpadNotesWidget
import com.example.ui.widgets.SystemTelemetryWidget
import com.example.ui.widgets.computeBentoPlacements
import com.example.viewmodel.LauncherUiState

@Composable
fun HomeScreen(
  state: LauncherUiState,
  appsRepository: LauncherAppsRepository,
  onOpenDrawer: (Boolean) -> Unit,
  onOpenStudio: () -> Unit,
  onOpenGemini: (String?) -> Unit,
  onToggleEditMode: () -> Unit,
  onOpenWidgetCatalog: () -> Unit,
  onResetWidgets: () -> Unit,
  onCycleSpan: (String) -> Unit,
  onCycleTone: (String) -> Unit,
  onMoveWidget: (String, Int) -> Unit,
  onRemoveWidget: (String) -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onAppLongPress: (InstalledApp) -> Unit,
  onToggleTorch: () -> Unit,
  onStepVolume: (Int) -> Unit,
  onOpenNetwork: () -> Unit,
  onOpenSound: () -> Unit,
  onToggleFocus: () -> Unit,
  onResetFocus: () -> Unit,
  onSwitchFocusMode: () -> Unit,
  onToggleMemo: (String) -> Unit,
  onDeleteMemo: (String) -> Unit,
  onAddMemo: (String) -> Unit,
  onIncrementHabit: (String, Int) -> Unit,
  onAddHabit: (String, Int, String) -> Unit,
  onSelectCalendarDayOffset: (Int) -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  var showAddMemoDialog by remember { mutableStateOf(false) }
  var showAddHabitDialog by remember { mutableStateOf(false) }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
  ) {
    val autoColumns =
      when {
        maxWidth >= 820.dp -> 4
        maxWidth >= 520.dp -> 3
        else -> 2
      }
    val columns =
      if (state.config.gridColumnsOverride in 2..4) state.config.gridColumnsOverride
      else autoColumns

    val (placements, totalRows) =
      remember(state.config.widgets, columns) {
        computeBentoPlacements(state.config.widgets, columns)
      }

    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
        Spacer(Modifier.height(6.dp))

        SwissMasthead(
          minimal = tokens.minimalMasthead,
          isEditMode = state.isEditMode,
          paletteCode = state.config.paletteId.code,
          batteryPercent = state.telemetry.batteryPercent,
          networkLabel = state.telemetry.networkStatus.label,
          onToggleEditMode = onToggleEditMode,
          onOpenGemini = { onOpenGemini(null) },
          onOpenStudio = onOpenStudio,
        )

        if (tokens.showSearchBar) {
          Spacer(Modifier.height(10.dp))
          val barShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp))
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .height(46.dp)
                .clip(barShape)
                .background(palette.surface)
                .border(tokens.borderWidth.coerceAtLeast(0.75.dp), palette.border, barShape)
                .clickable { onOpenDrawer(true) }
                .padding(horizontal = 12.dp)
                .testTag("home_search_bar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = strings.searchPlaceholder,
                tint = palette.onSurface,
                modifier = Modifier.size(17.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = strings.searchPlaceholder,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(Modifier.width(6.dp))
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                  .background(palette.inverseSurface)
                  .clickable { onOpenGemini(null) }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("home_gemini_pill"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = "Gemini",
                  tint = palette.onInverse,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = "GEMINI",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.onInverse,
                )
              }
            }
          }
        }

        AnimatedVisibility(visible = state.isEditMode) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(top = 10.dp)
                .background(palette.inverseSurface, RoundedCornerShape(tokens.cornerRadius))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${strings.gridEditPrefix} · ${columns}C",
              style = MaterialTheme.typography.labelMedium,
              color = palette.onInverse,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = strings.resetBtn,
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
                modifier = Modifier.clickable(onClick = onResetWidgets).padding(4.dp),
              )
              Text(
                text = strings.doneBtn,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onInverse,
                modifier = Modifier.clickable(onClick = onToggleEditMode).padding(4.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        // Scrollable Bento Grid Canvas
        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .verticalScroll(rememberScrollState()),
        ) {
          BentoGridLayout(
            placements = placements,
            columns = columns,
            totalRows = totalRows,
            gap = tokens.gridGap,
            cellAspectRatio = tokens.cellAspectRatio,
            modifier =
              Modifier.fillMaxWidth()
                .padding(end = if (tokens.shadowOffset > 0.dp) 3.dp else 0.dp),
          ) { placement ->
            AdaptiveWidgetShell(
              placement = placement,
              isEditMode = state.isEditMode,
              onLongPressWidget = onToggleEditMode,
              onCycleSpan = { onCycleSpan(placement.widget.id) },
              onCycleTone = { onCycleTone(placement.widget.id) },
              onMoveUp = { onMoveWidget(placement.widget.id, -1) },
              onMoveDown = { onMoveWidget(placement.widget.id, 1) },
              onRemove = { onRemoveWidget(placement.widget.id) },
            ) { toneColors ->
              when (placement.widget.type) {
                WidgetType.CLOCK_CHRONO ->
                  ClockChronoWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    nowMillis = state.nowMillis,
                    toneColors = toneColors,
                  )
                WidgetType.GEMINI_PROMPT ->
                  GeminiPromptWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    messages = state.geminiMessages,
                    geminiUiState = state.geminiUiState,
                    toneColors = toneColors,
                    onOpenConsole = onOpenGemini,
                  )
                WidgetType.SYSTEM_TELEMETRY ->
                  SystemTelemetryWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    telemetry = state.telemetry,
                    toneColors = toneColors,
                    onOpenNetwork = onOpenNetwork,
                  )
                WidgetType.FOCUS_TIMER ->
                  FocusTimerWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    state = state.focusTimer,
                    toneColors = toneColors,
                    onToggleRun = onToggleFocus,
                    onReset = onResetFocus,
                    onSwitchMode = onSwitchFocusMode,
                  )
                WidgetType.HARDWARE_DECK ->
                  HardwareDeckWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    telemetry = state.telemetry,
                    toneColors = toneColors,
                    onToggleTorch = onToggleTorch,
                    onStepVolume = onStepVolume,
                    onOpenNetwork = onOpenNetwork,
                    onOpenSound = onOpenSound,
                  )
                WidgetType.SCRATCHPAD_NOTES ->
                  ScratchpadNotesWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    memos = state.memos,
                    toneColors = toneColors,
                    onToggleMemo = onToggleMemo,
                    onDeleteMemo = onDeleteMemo,
                    onRequestAddMemo = { showAddMemoDialog = true },
                  )
                WidgetType.CALENDAR_MATRIX ->
                  CalendarMatrixWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    nowMillis = state.nowMillis,
                    selectedDayOffset = state.selectedCalendarDayOffset,
                    memos = state.memos,
                    toneColors = toneColors,
                    onSelectDayOffset = onSelectCalendarDayOffset,
                  )
                WidgetType.HABIT_COUNTER ->
                  HabitCounterWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    habits = state.habits,
                    toneColors = toneColors,
                    onIncrement = onIncrementHabit,
                    onRequestAddHabit = { showAddHabitDialog = true },
                  )
                WidgetType.PINNED_CLUSTER ->
                  PinnedClusterWidget(
                    colSpan = placement.colSpan,
                    rowSpan = placement.rowSpan,
                    pinnedPackages = placement.widget.pinnedPackages,
                    installedApps = state.installedApps,
                    appsRepository = appsRepository,
                    toneColors = toneColors,
                    onLaunchApp = onLaunchApp,
                    onOpenDrawer = { onOpenDrawer(false) },
                  )
              }
            }
          }

          Spacer(Modifier.height(12.dp))

          SwissDashedBox(
            color = palette.border.copy(alpha = if (state.isEditMode) 0.9f else 0.4f),
            cornerRadius = tokens.cornerRadius,
            onClick = onOpenWidgetCatalog,
            modifier = Modifier.fillMaxWidth().testTag("add_widget_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.addModuleBtn,
                tint = palette.onCanvas,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.addModuleBtn,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onCanvas,
              )
            }
          }

          Spacer(Modifier.height(14.dp))
        }

        SwissQuickDock(
          dockApps = state.dockApps,
          showLabels = tokens.showDockLabels,
          appsRepository = appsRepository,
          onLaunchApp = onLaunchApp,
          onLongPressApp = onAppLongPress,
          onOpenDrawer = { onOpenDrawer(false) },
        )
        Spacer(Modifier.height(8.dp))
      }
    }
  }

  if (showAddMemoDialog) {
    AddMemoDialog(
      onDismiss = { showAddMemoDialog = false },
      onConfirm = { text ->
        onAddMemo(text)
        showAddMemoDialog = false
      },
    )
  }

  if (showAddHabitDialog) {
    AddHabitDialog(
      onDismiss = { showAddHabitDialog = false },
      onConfirm = { label, target, unit ->
        onAddHabit(label, target, unit)
        showAddHabitDialog = false
      },
    )
  }
}

@Composable
private fun SwissMasthead(
  minimal: Boolean,
  isEditMode: Boolean,
  paletteCode: String,
  batteryPercent: Int,
  networkLabel: String,
  onToggleEditMode: () -> Unit,
  onOpenGemini: () -> Unit,
  onOpenStudio: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  val btnShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))

  if (minimal) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "RASTER // $paletteCode · $networkLabel · $batteryPercent%",
          fontFamily = JetBrainsMonoFamily,
          fontSize = 11.sp,
          color = palette.onCanvas,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "AI",
            style = MaterialTheme.typography.labelMedium,
            color = palette.onCanvas,
            modifier = Modifier.clickable(onClick = onOpenGemini).padding(4.dp),
          )
          Text(
            text = if (isEditMode) strings.doneBtn else strings.gridBtn,
            style = MaterialTheme.typography.labelMedium,
            color = palette.onCanvas,
            modifier = Modifier.clickable(onClick = onToggleEditMode).padding(4.dp),
          )
          Text(
            text = strings.sysBtn,
            style = MaterialTheme.typography.labelMedium,
            color = palette.onCanvas,
            modifier = Modifier.clickable(onClick = onOpenStudio).padding(4.dp),
          )
        }
      }
      HorizontalDivider(color = palette.border, thickness = 1.dp)
    }
    return
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "RASTER",
          fontFamily = SpaceGroteskFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          letterSpacing = (-0.5).sp,
          color = palette.onCanvas,
        )
        SwissTag(
          text = paletteCode,
          backgroundColor = palette.accent,
          contentColor = palette.onAccent,
        )
      }
      Text(
        text = "$networkLabel · BAT $batteryPercent%",
        fontFamily = JetBrainsMonoFamily,
        fontSize = 10.sp,
        color = palette.onCanvas.copy(alpha = 0.65f),
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(btnShape)
            .background(palette.surface)
            .border(1.dp, palette.border, btnShape)
            .clickable(onClick = onOpenGemini)
            .padding(horizontal = 10.dp)
            .testTag("masthead_gemini_button"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = "Gemini",
          tint = palette.onSurface,
          modifier = Modifier.size(16.dp),
        )
      }

      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(btnShape)
            .background(if (isEditMode) palette.accent else palette.surface)
            .border(1.dp, palette.border, btnShape)
            .clickable(onClick = onToggleEditMode)
            .padding(horizontal = 10.dp)
            .testTag("edit_grid_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(
            imageVector = if (isEditMode) Icons.Rounded.Check else Icons.Rounded.Edit,
            contentDescription = strings.gridBtn,
            tint = if (isEditMode) palette.onAccent else palette.onSurface,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = if (isEditMode) strings.doneBtn else strings.gridBtn,
            style = MaterialTheme.typography.labelSmall,
            color = if (isEditMode) palette.onAccent else palette.onSurface,
          )
        }
      }

      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(40.dp)
            .clip(btnShape)
            .background(palette.inverseSurface)
            .border(1.dp, palette.border, btnShape)
            .clickable(onClick = onOpenStudio)
            .padding(horizontal = 10.dp)
            .testTag("open_studio_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = strings.sysBtn,
            tint = palette.onInverse,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = strings.sysBtn,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onInverse,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwissQuickDock(
  dockApps: List<InstalledApp>,
  showLabels: Boolean,
  appsRepository: LauncherAppsRepository,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenDrawer: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  val dockShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(14.dp))

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(dockShape)
        .background(palette.surface)
        .border(tokens.borderWidth.coerceAtLeast(1.dp), palette.border, dockShape)
        .padding(horizontal = 10.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      dockApps.take(4).forEachIndexed { idx, app ->
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .weight(1f)
              .clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp)))
              .combinedClickable(
                onClick = { onLaunchApp(app) },
                onLongClick = { onLongPressApp(app) },
              )
              .padding(vertical = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SwissAppIcon(
              app = app,
              appsRepository = appsRepository,
              iconStyle = tokens.iconStyle,
              foregroundColor = palette.onSurface,
              surfaceColor = palette.surfaceAlt,
              borderColor = palette.border,
              accentColor = palette.accent,
              size = 38.dp,
              indexNumber = idx + 1,
            )
            if (showLabels) {
              Spacer(Modifier.height(2.dp))
              Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    Spacer(Modifier.width(8.dp))

    Box(
      modifier =
        Modifier.minimumInteractiveComponentSize()
          .height(48.dp)
          .clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(10.dp)))
          .background(palette.inverseSurface)
          .clickable(onClick = onOpenDrawer)
          .padding(horizontal = 12.dp)
          .testTag("open_drawer_button"),
      contentAlignment = Alignment.Center,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
          imageVector = Icons.Rounded.Apps,
          contentDescription = strings.indexBtn,
          tint = palette.onInverse,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = strings.indexBtn,
          style = MaterialTheme.typography.labelSmall,
          color = palette.onInverse,
        )
      }
    }
  }
}

@Composable
private fun AddMemoDialog(
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  val strings = LocalStrings.current
  var text by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.newMemoTitle, style = MaterialTheme.typography.titleLarge) },
    text = {
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(strings.newMemoHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("memo_input_field"),
      )
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(text) }) { Text(strings.saveBtn) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
    },
  )
}

@Composable
private fun AddHabitDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, Int, String) -> Unit,
) {
  val strings = LocalStrings.current
  var label by remember { mutableStateOf("") }
  var target by remember { mutableStateOf("4") }
  var unit by remember { mutableStateOf("BLK") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.newHabitTitle, style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text(strings.newHabitLabelHint) },
          singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = target,
            onValueChange = { target = it.filter { ch -> ch.isDigit() } },
            label = { Text(strings.newHabitTargetHint) },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = unit,
            onValueChange = { unit = it },
            label = { Text(strings.newHabitUnitHint) },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(label, target.toIntOrNull() ?: 4, unit) }) {
        Text(strings.addBtn)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
    },
  )
}
