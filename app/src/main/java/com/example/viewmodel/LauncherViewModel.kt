package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceTelemetryRepository
import com.example.data.GeminiAssistantRepository
import com.example.data.LauncherAppsRepository
import com.example.data.LauncherConfigRepository
import com.example.model.AppLanguage
import com.example.model.AppUsageStat
import com.example.model.ClockStyle
import com.example.model.DeviceTelemetry
import com.example.model.FocusTimerState
import com.example.model.GeminiMessage
import com.example.model.GeminiModelTier
import com.example.model.GeminiUiState
import com.example.model.GridPattern
import com.example.model.HabitCounter
import com.example.model.IconStyle
import com.example.model.InstalledApp
import com.example.model.LauncherConfig
import com.example.model.LauncherWidget
import com.example.model.MemoTask
import com.example.model.WidgetSpan
import com.example.model.WidgetTone
import com.example.model.WidgetType
import com.example.model.defaultWidgets
import com.example.ui.theme.SwissPaletteId
import com.example.util.MathEvaluator
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "LauncherViewModel"

enum class DrawerFilter(val label: String) {
  ALL("ALL"),
  FREQUENT("FREQ"),
  RECENT("RECENT"),
  SYSTEM("SYS"),
}

data class LauncherUiState(
  val config: LauncherConfig = LauncherConfig(),
  val installedApps: List<InstalledApp> = emptyList(),
  val dockApps: List<InstalledApp> = emptyList(),
  val telemetry: DeviceTelemetry = DeviceTelemetry(),
  val memos: List<MemoTask> = emptyList(),
  val habits: List<HabitCounter> = emptyList(),
  val focusTimer: FocusTimerState = FocusTimerState(),
  val nowMillis: Long = System.currentTimeMillis(),
  val isEditMode: Boolean = false,
  val isDrawerOpen: Boolean = false,
  val isStudioOpen: Boolean = false,
  val isWidgetCatalogOpen: Boolean = false,
  val isGeminiOpen: Boolean = false,
  val drawerFilter: DrawerFilter = DrawerFilter.ALL,
  val isDrawerListMode: Boolean = true,
  val searchQuery: String = "",
  val mathResult: String? = null,
  val selectedAppForActions: InstalledApp? = null,
  val selectedCalendarDayOffset: Int = 0,
  val geminiMessages: List<GeminiMessage> = emptyList(),
  val geminiUiState: GeminiUiState = GeminiUiState.Idle,
  val geminiAttachedImageUri: String? = null,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
  val appsRepository = LauncherAppsRepository(application)
  private val telemetryRepository = DeviceTelemetryRepository(application, appsRepository)
  private val configRepository = LauncherConfigRepository(application)
  private val geminiRepository = GeminiAssistantRepository(application)

  private val rawAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())
  private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())
  private val focusTimerFlow = MutableStateFlow(FocusTimerState())
  private val uiFlagsFlow = MutableStateFlow(UiFlags())
  private val geminiBundleFlow = MutableStateFlow(GeminiBundle())
  private var geminiJob: Job? = null

  private data class UiFlags(
    val isEditMode: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val isStudioOpen: Boolean = false,
    val isWidgetCatalogOpen: Boolean = false,
    val isGeminiOpen: Boolean = false,
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val isDrawerListMode: Boolean = true,
    val searchQuery: String = "",
    val selectedAppForActions: InstalledApp? = null,
    val selectedCalendarDayOffset: Int = 0,
  )

  private data class GeminiBundle(
    val messages: List<GeminiMessage> = emptyList(),
    val uiState: GeminiUiState = GeminiUiState.Idle,
    val attachedImageUri: String? = null,
  )

  private val coreDataFlow =
    combine(
      configRepository.configFlow,
      rawAppsFlow,
      configRepository.usageFlow,
      telemetryRepository.observeTelemetry(),
      configRepository.memosFlow,
    ) { config, apps, usage, telemetry, memos ->
      CoreBundle(config, apps, usage, telemetry, memos)
    }

  private val secondaryDataFlow =
    combine(
      configRepository.habitsFlow,
      focusTimerFlow,
      nowMillisFlow,
      uiFlagsFlow,
      geminiBundleFlow,
    ) { habits, timer, nowMillis, flags, gemini ->
      SecondaryBundle(habits, timer, nowMillis, flags, gemini)
    }

  val uiState: StateFlow<LauncherUiState> =
    combine(coreDataFlow, secondaryDataFlow) { core, sec ->
        val mergedApps =
          core.apps.map { app ->
            val stat = core.usage[app.packageName]
            if (stat != null) {
              app.copy(launchCount = stat.launchCount, lastLaunchedAt = stat.lastLaunchedAt)
            } else app
          }

        val dockResolved =
          if (core.config.dockPackages.isNotEmpty()) {
            core.config.dockPackages.mapNotNull { pkg ->
              mergedApps.firstOrNull { it.packageName == pkg }
            }
          } else {
            pickDefaultDockApps(mergedApps)
          }

        LauncherUiState(
          config = core.config,
          installedApps = mergedApps,
          dockApps = dockResolved,
          telemetry = core.telemetry,
          memos = core.memos,
          habits = sec.habits,
          focusTimer = sec.timer,
          nowMillis = sec.nowMillis,
          isEditMode = sec.flags.isEditMode,
          isDrawerOpen = sec.flags.isDrawerOpen,
          isStudioOpen = sec.flags.isStudioOpen,
          isWidgetCatalogOpen = sec.flags.isWidgetCatalogOpen,
          isGeminiOpen = sec.flags.isGeminiOpen,
          drawerFilter = sec.flags.drawerFilter,
          isDrawerListMode = sec.flags.isDrawerListMode,
          searchQuery = sec.flags.searchQuery,
          mathResult = MathEvaluator.evaluateOrNull(sec.flags.searchQuery),
          selectedAppForActions = sec.flags.selectedAppForActions,
          selectedCalendarDayOffset = sec.flags.selectedCalendarDayOffset,
          geminiMessages = sec.gemini.messages,
          geminiUiState = sec.gemini.uiState,
          geminiAttachedImageUri = sec.gemini.attachedImageUri,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LauncherUiState(),
      )

  init {
    refreshInstalledApps()
    startClockAndTimerTicker()
  }

  fun refreshInstalledApps() {
    viewModelScope.launch {
      val apps = appsRepository.loadInstalledApps(emptyMap())
      rawAppsFlow.value = apps
    }
  }

  private fun startClockAndTimerTicker() {
    viewModelScope.launch {
      while (isActive) {
        delay(1000L)
        nowMillisFlow.value = System.currentTimeMillis()
        val currentTimer = focusTimerFlow.value
        if (currentTimer.isRunning && currentTimer.remainingSeconds > 0) {
          val nextSec = currentTimer.remainingSeconds - 1
          focusTimerFlow.value =
            if (nextSec == 0) {
              val nextBreak = !currentTimer.isBreakMode
              val nextTotal = if (nextBreak) 5 * 60 else 25 * 60
              currentTimer.copy(
                isRunning = false,
                isBreakMode = nextBreak,
                remainingSeconds = nextTotal,
                totalSeconds = nextTotal,
              )
            } else {
              currentTimer.copy(remainingSeconds = nextSec)
            }
        }
      }
    }
  }

  private fun pickDefaultDockApps(apps: List<InstalledApp>): List<InstalledApp> {
    val preferredKeywords =
      listOf("dialer", "phone", "messaging", "messages", "chrome", "browser", "camera", "settings")
    val picked = mutableListOf<InstalledApp>()
    for (kw in preferredKeywords) {
      val match =
        apps.firstOrNull { app ->
          app !in picked &&
            (app.packageName.contains(kw, ignoreCase = true) ||
              app.label.contains(kw, ignoreCase = true))
        }
      if (match != null) picked.add(match)
      if (picked.size == 4) break
    }
    if (picked.size < 4) {
      for (app in apps) {
        if (app !in picked) picked.add(app)
        if (picked.size == 4) break
      }
    }
    return picked
  }

  fun launchApp(app: InstalledApp) {
    val launched = appsRepository.launchApp(app.packageName, app.activityName)
    if (launched) {
      viewModelScope.launch { configRepository.recordAppLaunch(app.packageName) }
      closeAllOverlays()
    }
  }

  fun launchWebSearch(query: String) {
    if (query.isNotBlank()) {
      appsRepository.launchWebSearch(query)
    }
  }

  fun openAppInfo(app: InstalledApp) {
    appsRepository.openAppInfo(app.packageName)
    dismissAppActions()
  }

  fun uninstallApp(app: InstalledApp) {
    appsRepository.requestUninstall(app.packageName)
    dismissAppActions()
  }

  fun togglePinToDock(app: InstalledApp) {
    updateConfig { cfg ->
      val currentDock =
        if (cfg.dockPackages.isNotEmpty()) cfg.dockPackages
        else uiState.value.dockApps.map { it.packageName }
      val nextDock =
        if (app.packageName in currentDock) {
          currentDock.filterNot { it == app.packageName }
        } else {
          (currentDock + app.packageName).takeLast(4)
        }
      cfg.copy(dockPackages = nextDock)
    }
    dismissAppActions()
  }

  fun addAppToClusterWidget(app: InstalledApp) {
    updateConfig { cfg ->
      val existingCluster = cfg.widgets.firstOrNull { it.type == WidgetType.PINNED_CLUSTER }
      if (existingCluster != null) {
        val updatedPins =
          if (app.packageName in existingCluster.pinnedPackages) {
            existingCluster.pinnedPackages.filterNot { it == app.packageName }
          } else {
            (existingCluster.pinnedPackages + app.packageName).take(6)
          }
        cfg.copy(
          widgets =
            cfg.widgets.map {
              if (it.id == existingCluster.id) it.copy(pinnedPackages = updatedPins) else it
            }
        )
      } else {
        val newWidget =
          LauncherWidget(
            id = "w_${UUID.randomUUID().toString().take(6)}",
            type = WidgetType.PINNED_CLUSTER,
            span = WidgetSpan.SPAN_2X1,
            pinnedPackages = listOf(app.packageName),
          )
        cfg.copy(widgets = cfg.widgets + newWidget)
      }
    }
    dismissAppActions()
  }

  // Navigation & Overlays
  fun openDrawer(focusSearch: Boolean = false) {
    uiFlagsFlow.update {
      it.copy(
        isDrawerOpen = true,
        isStudioOpen = false,
        isWidgetCatalogOpen = false,
        isGeminiOpen = false,
        isEditMode = false,
        searchQuery = if (focusSearch) it.searchQuery else "",
      )
    }
  }

  fun closeDrawer() {
    uiFlagsFlow.update { it.copy(isDrawerOpen = false, searchQuery = "") }
  }

  fun openStudio() {
    uiFlagsFlow.update {
      it.copy(
        isStudioOpen = true,
        isDrawerOpen = false,
        isWidgetCatalogOpen = false,
        isGeminiOpen = false,
        isEditMode = false,
      )
    }
  }

  fun closeStudio() {
    uiFlagsFlow.update { it.copy(isStudioOpen = false) }
  }

  fun openWidgetCatalog() {
    uiFlagsFlow.update { it.copy(isWidgetCatalogOpen = true) }
  }

  fun closeWidgetCatalog() {
    uiFlagsFlow.update { it.copy(isWidgetCatalogOpen = false) }
  }

  fun openGemini(initialPrompt: String? = null) {
    uiFlagsFlow.update {
      it.copy(
        isGeminiOpen = true,
        isDrawerOpen = false,
        isStudioOpen = false,
        isWidgetCatalogOpen = false,
        isEditMode = false,
      )
    }
    if (!initialPrompt.isNullOrBlank()) {
      sendGeminiPrompt(initialPrompt)
    }
  }

  fun closeGemini() {
    uiFlagsFlow.update { it.copy(isGeminiOpen = false) }
  }

  fun toggleEditMode() {
    uiFlagsFlow.update { it.copy(isEditMode = !it.isEditMode) }
  }

  fun closeAllOverlays() {
    uiFlagsFlow.update {
      it.copy(
        isDrawerOpen = false,
        isStudioOpen = false,
        isWidgetCatalogOpen = false,
        isGeminiOpen = false,
        isEditMode = false,
        selectedAppForActions = null,
        searchQuery = "",
      )
    }
  }

  fun setSearchQuery(query: String) {
    uiFlagsFlow.update { it.copy(searchQuery = query) }
  }

  fun setDrawerFilter(filter: DrawerFilter) {
    uiFlagsFlow.update { it.copy(drawerFilter = filter) }
  }

  fun toggleDrawerListMode() {
    uiFlagsFlow.update { it.copy(isDrawerListMode = !it.isDrawerListMode) }
  }

  fun showAppActions(app: InstalledApp) {
    uiFlagsFlow.update { it.copy(selectedAppForActions = app) }
  }

  fun dismissAppActions() {
    uiFlagsFlow.update { it.copy(selectedAppForActions = null) }
  }

  fun selectCalendarDayOffset(offset: Int) {
    uiFlagsFlow.update { it.copy(selectedCalendarDayOffset = offset) }
  }

  // Direct Gemini Launcher Integration
  fun attachGeminiImage(uri: String?) {
    geminiBundleFlow.update { it.copy(attachedImageUri = uri) }
  }

  fun clearGeminiChat() {
    geminiJob?.cancel()
    geminiBundleFlow.value = GeminiBundle()
  }

  fun sendGeminiPrompt(rawPrompt: String) {
    val cleanPrompt = rawPrompt.trim().removePrefix("?").trim()
    if (cleanPrompt.isEmpty()) return

    val priorHistory = geminiBundleFlow.value.messages
    val imageUri = geminiBundleFlow.value.attachedImageUri
    val userMessage =
      GeminiMessage(
        id = UUID.randomUUID().toString().take(8),
        isUser = true,
        text = cleanPrompt,
        hasImage = imageUri != null,
      )

    geminiJob?.cancel()
    geminiBundleFlow.update {
      it.copy(
        messages = priorHistory + userMessage,
        uiState = GeminiUiState.Loading,
        attachedImageUri = null,
      )
    }

    val tier = uiState.value.config.geminiModelTier
    geminiJob =
      viewModelScope.launch {
        var latestText = ""
        try {
          geminiRepository
            .streamReply(
              prompt = cleanPrompt,
              history = priorHistory,
              imageUri = imageUri,
              tier = tier,
            )
            .collect { partial ->
              latestText = partial
              geminiBundleFlow.update {
                it.copy(uiState = GeminiUiState.Streaming(partial))
              }
            }
          val modelMessage =
            GeminiMessage(
              id = UUID.randomUUID().toString().take(8),
              isUser = false,
              text = latestText,
            )
          geminiBundleFlow.update {
            it.copy(
              messages = it.messages + modelMessage,
              uiState = GeminiUiState.Success(latestText),
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "Gemini chat error", e)
          geminiBundleFlow.update {
            it.copy(
              uiState =
                GeminiUiState.Error(
                  e.localizedMessage ?: "Gemini request failed."
                )
            )
          }
        }
      }
  }

  // Hardware actions
  fun toggleTorch() {
    telemetryRepository.toggleTorch()
  }

  fun stepVolume(delta: Int) {
    telemetryRepository.stepMediaVolume(delta)
  }

  fun openConnectivityPanel() = telemetryRepository.openConnectivityPanel()

  fun openSoundSettings() = telemetryRepository.openSoundSettings()

  fun buildDefaultLauncherIntent(): Intent = appsRepository.buildDefaultLauncherIntent()

  // Focus Timer
  fun toggleFocusTimer() {
    focusTimerFlow.update { it.copy(isRunning = !it.isRunning) }
  }

  fun resetFocusTimer() {
    focusTimerFlow.update {
      val total = if (it.isBreakMode) 5 * 60 else 25 * 60
      it.copy(isRunning = false, remainingSeconds = total, totalSeconds = total)
    }
  }

  fun switchFocusMode() {
    focusTimerFlow.update {
      val nextBreak = !it.isBreakMode
      val total = if (nextBreak) 5 * 60 else 25 * 60
      FocusTimerState(
        isRunning = false,
        isBreakMode = nextBreak,
        remainingSeconds = total,
        totalSeconds = total,
      )
    }
  }

  // Memos
  fun addMemo(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val current = uiState.value.memos
      val next =
        listOf(MemoTask(id = UUID.randomUUID().toString().take(8), text = clean)) + current
      configRepository.saveMemos(next)
    }
  }

  fun toggleMemo(id: String) {
    viewModelScope.launch {
      val next =
        uiState.value.memos.map { if (it.id == id) it.copy(isDone = !it.isDone) else it }
      configRepository.saveMemos(next)
    }
  }

  fun deleteMemo(id: String) {
    viewModelScope.launch {
      val next = uiState.value.memos.filterNot { it.id == id }
      configRepository.saveMemos(next)
    }
  }

  // Habits
  fun incrementHabit(id: String, delta: Int) {
    viewModelScope.launch {
      val next =
        uiState.value.habits.map { h ->
          if (h.id == id) h.copy(count = (h.count + delta).coerceIn(0, 99)) else h
        }
      configRepository.saveHabits(next)
    }
  }

  fun addHabit(label: String, target: Int, unit: String) {
    val cleanLabel = label.trim().uppercase()
    if (cleanLabel.isEmpty()) return
    viewModelScope.launch {
      val next =
        uiState.value.habits +
          HabitCounter(
            id = UUID.randomUUID().toString().take(6),
            label = cleanLabel.take(14),
            count = 0,
            target = target.coerceIn(1, 50),
            unit = unit.trim().uppercase().ifEmpty { "PTS" }.take(4),
          )
      configRepository.saveHabits(next)
    }
  }

  // Widget Layout Engine Actions
  fun cycleWidgetSpan(widgetId: String) {
    updateConfig { cfg ->
      cfg.copy(
        widgets =
          cfg.widgets.map { w -> if (w.id == widgetId) w.copy(span = w.span.next()) else w }
      )
    }
  }

  fun cycleWidgetTone(widgetId: String) {
    updateConfig { cfg ->
      cfg.copy(
        widgets =
          cfg.widgets.map { w -> if (w.id == widgetId) w.copy(tone = w.tone.next()) else w }
      )
    }
  }

  fun moveWidget(widgetId: String, direction: Int) {
    updateConfig { cfg ->
      val list = cfg.widgets.toMutableList()
      val idx = list.indexOfFirst { it.id == widgetId }
      if (idx == -1) return@updateConfig cfg
      val target = (idx + direction).coerceIn(0, list.lastIndex)
      if (idx == target) return@updateConfig cfg
      val item = list.removeAt(idx)
      list.add(target, item)
      cfg.copy(widgets = list)
    }
  }

  fun removeWidget(widgetId: String) {
    updateConfig { cfg -> cfg.copy(widgets = cfg.widgets.filterNot { it.id == widgetId }) }
  }

  fun addWidget(type: WidgetType, span: WidgetSpan) {
    updateConfig { cfg ->
      val defaultPins =
        if (type == WidgetType.PINNED_CLUSTER) {
          uiState.value.dockApps.map { it.packageName }
        } else emptyList()
      val tone =
        when (type) {
          WidgetType.CLOCK_CHRONO -> WidgetTone.INVERSE
          WidgetType.FOCUS_TIMER -> WidgetTone.ACCENT
          WidgetType.HARDWARE_DECK -> WidgetTone.SECONDARY
          else -> WidgetTone.SURFACE
        }
      val widget =
        LauncherWidget(
          id = "w_${UUID.randomUUID().toString().take(6)}",
          type = type,
          span = span,
          tone = tone,
          pinnedPackages = defaultPins,
        )
      cfg.copy(widgets = cfg.widgets + widget)
    }
    closeWidgetCatalog()
  }

  fun resetDefaultWidgets() {
    updateConfig { it.copy(widgets = defaultWidgets()) }
  }

  // Customization Studio Settings
  fun setPalette(paletteId: SwissPaletteId) = updateConfig { it.copy(paletteId = paletteId) }

  fun setAppLanguage(language: AppLanguage) = updateConfig { it.copy(appLanguage = language) }

  fun setCornerRadius(dp: Float) = updateConfig { it.copy(cornerRadiusDp = dp) }

  fun setBorderWidth(dp: Float) = updateConfig { it.copy(borderWidthDp = dp) }

  fun setGridGap(dp: Float) = updateConfig { it.copy(gridGapDp = dp) }

  fun setCellAspectRatio(ratio: Float) = updateConfig { it.copy(cellAspectRatio = ratio) }

  fun setHardShadow(enabled: Boolean) = updateConfig { it.copy(hardShadowEnabled = enabled) }

  fun setMinimalMasthead(enabled: Boolean) = updateConfig { it.copy(minimalMasthead = enabled) }

  fun setShowSearchBar(show: Boolean) = updateConfig { it.copy(showSearchBar = show) }

  fun setShowDockLabels(show: Boolean) = updateConfig { it.copy(showDockLabels = show) }

  fun setUppercaseUi(uppercase: Boolean) = updateConfig { it.copy(uppercaseUi = uppercase) }

  fun setGridPattern(pattern: GridPattern) = updateConfig { it.copy(gridPattern = pattern) }

  fun setIconStyle(style: IconStyle) = updateConfig { it.copy(iconStyle = style) }

  fun setClockStyle(style: ClockStyle) = updateConfig { it.copy(clockStyle = style) }

  fun setGridColumnsOverride(cols: Int) = updateConfig { it.copy(gridColumnsOverride = cols) }

  fun setShowSeconds(show: Boolean) = updateConfig { it.copy(showSeconds = show) }

  fun setUse24Hour(use24: Boolean) = updateConfig { it.copy(use24Hour = use24) }

  fun setShowGridCoordinates(show: Boolean) =
    updateConfig { it.copy(showGridCoordinates = show) }

  fun setGeminiModelTier(tier: GeminiModelTier) =
    updateConfig { it.copy(geminiModelTier = tier) }

  fun setWallpaperUri(uri: String?) = updateConfig { it.copy(wallpaperUri = uri) }

  fun setWallpaperOpacity(opacity: Float) =
    updateConfig { it.copy(wallpaperOpacity = opacity.coerceIn(0.05f, 0.85f)) }

  private fun updateConfig(transform: (LauncherConfig) -> LauncherConfig) {
    viewModelScope.launch {
      val current = uiState.value.config
      configRepository.saveConfig(transform(current))
    }
  }

  private data class CoreBundle(
    val config: LauncherConfig,
    val apps: List<InstalledApp>,
    val usage: Map<String, AppUsageStat>,
    val telemetry: DeviceTelemetry,
    val memos: List<MemoTask>,
  )

  private data class SecondaryBundle(
    val habits: List<HabitCounter>,
    val timer: FocusTimerState,
    val nowMillis: Long,
    val flags: UiFlags,
    val gemini: GeminiBundle,
  )
}
