package com.example.model

import com.example.ui.theme.SwissPaletteId
import com.squareup.moshi.JsonClass

enum class AppLanguage(val label: String, val labelRu: String) {
  SYSTEM("AUTO", "АВТО"),
  RU("RU", "РУС"),
  EN("EN", "ENG"),
}

enum class GeminiModelTier(val modelName: String, val label: String) {
  FLASH("gemini-3.8-flash", "3.8 FLASH"),
  LITE("gemini-3.5-flash-lite", "3.5 LITE"),
}

enum class GridPattern(val label: String, val labelRu: String) {
  SOLID("Clean", "Чистый"),
  CROSSHAIR("Crosshair +", "Крестики +"),
  DOT_MATRIX("Dot Matrix", "Точки"),
  BLUEPRINT("Blueprint", "Чертёж"),
}

enum class IconStyle(val label: String, val labelRu: String) {
  MONOCHROME("Monochrome", "Монохром"),
  FRAMED("Framed Index", "В рамке"),
  TYPOGRAPHIC("Pure Type", "Типографика"),
  COLOR("Full Color", "Цветные"),
}

enum class ClockStyle(val label: String, val labelRu: String) {
  GROTESK("Editorial", "Гротеск"),
  MONO("Telemetry", "Моно"),
  ANALOG("Swiss Dial", "Циферблат"),
}

enum class WidgetType(
  val label: String,
  val labelRu: String,
  val code: String,
  val description: String,
  val descriptionRu: String,
  val defaultSpan: WidgetSpan,
) {
  CLOCK_CHRONO(
    label = "Chronometer",
    labelRu = "Хронометр",
    code = "CLK",
    description = "Adaptive editorial / analog Swiss dial with live seconds and ISO week.",
    descriptionRu = "Адаптивные цифровые или швейцарские стрелочные часы с неделей ISO.",
    defaultSpan = WidgetSpan.SPAN_2X1,
  ),
  GEMINI_PROMPT(
    label = "Gemini AI",
    labelRu = "Gemini AI",
    code = "GEM",
    description = "Direct Gemini assistant module with quick query launch and live reply.",
    descriptionRu = "Прямой модуль Gemini на рабочем столе с быстрым запуском и ответом.",
    defaultSpan = WidgetSpan.SPAN_2X1,
  ),
  SYSTEM_TELEMETRY(
    label = "System Matrix",
    labelRu = "Системная матрица",
    code = "SYS",
    description = "Live battery, RAM, and storage with hatched Swiss bar meters.",
    descriptionRu = "Живая телеметрия батареи, ОЗУ и памяти со швейцарскими шкалами.",
    defaultSpan = WidgetSpan.SPAN_2X2,
  ),
  FOCUS_TIMER(
    label = "Focus Timer",
    labelRu = "Фокус-таймер",
    code = "FOC",
    description = "Interactive 25m / 5m brutalist pomodoro chronometer.",
    descriptionRu = "Интерактивный таймер 25м / 5м для глубокой фокусировки.",
    defaultSpan = WidgetSpan.SPAN_1X1,
  ),
  HARDWARE_DECK(
    label = "IO Hardware",
    labelRu = "IO Пульт",
    code = "IO",
    description = "Torch toggle, live volume steppers, and system panel shortcuts.",
    descriptionRu = "Фонарик, точная регулировка громкости и быстрый доступ к сети.",
    defaultSpan = WidgetSpan.SPAN_1X1,
  ),
  SCRATCHPAD_NOTES(
    label = "Memo & Tasks",
    labelRu = "Заметки и задачи",
    code = "MEM",
    description = "Persistent home-screen checklist and quick engineering memos.",
    descriptionRu = "Чек-лист задач и заметок прямо на домашнем экране.",
    defaultSpan = WidgetSpan.SPAN_2X1,
  ),
  CALENDAR_MATRIX(
    label = "Calendar Grid",
    labelRu = "Календарь",
    code = "CAL",
    description = "Typographic monthly matrix with active date & agenda highlights.",
    descriptionRu = "Типографская календарная сетка с выбором дат.",
    defaultSpan = WidgetSpan.SPAN_2X2,
  ),
  HABIT_COUNTER(
    label = "Metric Counter",
    labelRu = "Счётчик метрик",
    code = "CNT",
    description = "Tap-to-increment daily habit & deep-work block trackers.",
    descriptionRu = "Счётчики привычек и ежедневных блоков работы в одно касание.",
    defaultSpan = WidgetSpan.SPAN_2X1,
  ),
  PINNED_CLUSTER(
    label = "App Cluster",
    labelRu = "Кластер приложений",
    code = "APP",
    description = "Adaptive bento group for your priority pinned apps.",
    descriptionRu = "Адаптивная группа закреплённых приложений.",
    defaultSpan = WidgetSpan.SPAN_2X1,
  ),
}

enum class WidgetSpan(val cols: Int, val rows: Int, val label: String) {
  SPAN_1X1(1, 1, "1×1"),
  SPAN_2X1(2, 1, "2×1"),
  SPAN_1X2(1, 2, "1×2"),
  SPAN_2X2(2, 2, "2×2");

  fun next(): WidgetSpan =
    when (this) {
      SPAN_1X1 -> SPAN_2X1
      SPAN_2X1 -> SPAN_1X2
      SPAN_1X2 -> SPAN_2X2
      SPAN_2X2 -> SPAN_1X1
    }
}

enum class WidgetTone(val label: String) {
  SURFACE("Paper"),
  INVERSE("Ink"),
  ACCENT("Accent"),
  SECONDARY("Secondary");

  fun next(): WidgetTone =
    when (this) {
      SURFACE -> INVERSE
      INVERSE -> ACCENT
      ACCENT -> SECONDARY
      SECONDARY -> SURFACE
    }
}

@JsonClass(generateAdapter = true)
data class LauncherWidget(
  val id: String,
  val type: WidgetType,
  val span: WidgetSpan = type.defaultSpan,
  val tone: WidgetTone = WidgetTone.SURFACE,
  val pinnedPackages: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MemoTask(
  val id: String,
  val text: String,
  val isDone: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class HabitCounter(
  val id: String,
  val label: String,
  val count: Int,
  val target: Int,
  val unit: String,
)

@JsonClass(generateAdapter = true)
data class AppUsageStat(
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class LauncherConfig(
  val paletteId: SwissPaletteId = SwissPaletteId.SWISS_MONO_DARK,
  val appLanguage: AppLanguage = AppLanguage.SYSTEM,
  val cornerRadiusDp: Float = 0f,
  val borderWidthDp: Float = 1f,
  val gridGapDp: Float = 8f,
  val cellAspectRatio: Float = 0.94f,
  val hardShadowEnabled: Boolean = false,
  val minimalMasthead: Boolean = false,
  val showSearchBar: Boolean = true,
  val showDockLabels: Boolean = true,
  val uppercaseUi: Boolean = true,
  val gridPattern: GridPattern = GridPattern.CROSSHAIR,
  val iconStyle: IconStyle = IconStyle.MONOCHROME,
  val clockStyle: ClockStyle = ClockStyle.GROTESK,
  val gridColumnsOverride: Int = 0,
  val showSeconds: Boolean = true,
  val use24Hour: Boolean = true,
  val showGridCoordinates: Boolean = true,
  val geminiModelTier: GeminiModelTier = GeminiModelTier.FLASH,
  val dockPackages: List<String> = emptyList(),
  val wallpaperUri: String? = null,
  val wallpaperOpacity: Float = 0.25f,
  val widgets: List<LauncherWidget> = defaultWidgets(),
)

fun defaultWidgets(): List<LauncherWidget> =
  listOf(
    LauncherWidget(
      id = "w_clock",
      type = WidgetType.CLOCK_CHRONO,
      span = WidgetSpan.SPAN_2X1,
      tone = WidgetTone.INVERSE,
    ),
    LauncherWidget(
      id = "w_gemini",
      type = WidgetType.GEMINI_PROMPT,
      span = WidgetSpan.SPAN_2X1,
      tone = WidgetTone.SURFACE,
    ),
    LauncherWidget(
      id = "w_sys",
      type = WidgetType.SYSTEM_TELEMETRY,
      span = WidgetSpan.SPAN_2X2,
      tone = WidgetTone.SURFACE,
    ),
    LauncherWidget(
      id = "w_focus",
      type = WidgetType.FOCUS_TIMER,
      span = WidgetSpan.SPAN_1X1,
      tone = WidgetTone.ACCENT,
    ),
    LauncherWidget(
      id = "w_io",
      type = WidgetType.HARDWARE_DECK,
      span = WidgetSpan.SPAN_1X1,
      tone = WidgetTone.SECONDARY,
    ),
    LauncherWidget(
      id = "w_memo",
      type = WidgetType.SCRATCHPAD_NOTES,
      span = WidgetSpan.SPAN_2X1,
      tone = WidgetTone.SURFACE,
    ),
    LauncherWidget(
      id = "w_cal",
      type = WidgetType.CALENDAR_MATRIX,
      span = WidgetSpan.SPAN_2X2,
      tone = WidgetTone.SURFACE,
    ),
    LauncherWidget(
      id = "w_apps",
      type = WidgetType.PINNED_CLUSTER,
      span = WidgetSpan.SPAN_2X1,
      tone = WidgetTone.SURFACE,
    ),
  )

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val isSystemApp: Boolean,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
) {
  val key: String
    get() = "$packageName/$activityName"

  val indexLetter: String
    get() {
      val ch = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
      return if (ch in 'A'..'Z' || ch in 'А'..'Я') ch.toString() else "#"
    }
}

enum class NetworkStatus(val label: String) {
  WIFI("WIFI"),
  CELLULAR("CELL"),
  ETHERNET("ETH"),
  OFFLINE("OFFLINE"),
}

data class DeviceTelemetry(
  val batteryPercent: Int = 100,
  val isCharging: Boolean = false,
  val batteryTempC: Float = 28.0f,
  val batteryVoltageMv: Int = 4150,
  val ramUsedGb: Float = 0f,
  val ramTotalGb: Float = 0f,
  val storageFreeGb: Float = 0f,
  val storageTotalGb: Float = 0f,
  val networkStatus: NetworkStatus = NetworkStatus.WIFI,
  val isTorchOn: Boolean = false,
  val isTorchAvailable: Boolean = false,
  val mediaVolumePercent: Int = 50,
  val isRingerMuted: Boolean = false,
  val isDefaultLauncher: Boolean = false,
)

data class FocusTimerState(
  val isRunning: Boolean = false,
  val isBreakMode: Boolean = false,
  val remainingSeconds: Int = 25 * 60,
  val totalSeconds: Int = 25 * 60,
)

data class GeminiMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val hasImage: Boolean = false,
)

sealed interface GeminiUiState {
  data object Idle : GeminiUiState
  data object Loading : GeminiUiState
  data class Streaming(val text: String) : GeminiUiState
  data class Success(val text: String) : GeminiUiState
  data class Error(val message: String) : GeminiUiState
}
