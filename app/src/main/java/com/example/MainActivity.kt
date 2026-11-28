package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.ui.components.SwissCanvasBackground
import com.example.ui.screens.AppActionsDialog
import com.example.ui.screens.AppDrawerOverlay
import com.example.ui.screens.CustomizationStudioOverlay
import com.example.ui.screens.GeminiConsoleOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WidgetCatalogOverlay
import com.example.ui.theme.RasterTheme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: LauncherViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()

      BackHandler(enabled = state.isEditMode) {
        viewModel.toggleEditMode()
      }

      RasterTheme(config = state.config) {
        SwissCanvasBackground(modifier = Modifier.fillMaxSize()) {
          Box(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
              state = state,
              appsRepository = viewModel.appsRepository,
              onOpenDrawer = viewModel::openDrawer,
              onOpenStudio = viewModel::openStudio,
              onOpenGemini = viewModel::openGemini,
              onToggleEditMode = viewModel::toggleEditMode,
              onOpenWidgetCatalog = viewModel::openWidgetCatalog,
              onResetWidgets = viewModel::resetDefaultWidgets,
              onCycleSpan = viewModel::cycleWidgetSpan,
              onCycleTone = viewModel::cycleWidgetTone,
              onMoveWidget = viewModel::moveWidget,
              onRemoveWidget = viewModel::removeWidget,
              onLaunchApp = viewModel::launchApp,
              onAppLongPress = viewModel::showAppActions,
              onToggleTorch = viewModel::toggleTorch,
              onStepVolume = viewModel::stepVolume,
              onOpenNetwork = viewModel::openConnectivityPanel,
              onOpenSound = viewModel::openSoundSettings,
              onToggleFocus = viewModel::toggleFocusTimer,
              onResetFocus = viewModel::resetFocusTimer,
              onSwitchFocusMode = viewModel::switchFocusMode,
              onToggleMemo = viewModel::toggleMemo,
              onDeleteMemo = viewModel::deleteMemo,
              onAddMemo = viewModel::addMemo,
              onIncrementHabit = viewModel::incrementHabit,
              onAddHabit = viewModel::addHabit,
              onSelectCalendarDayOffset = viewModel::selectCalendarDayOffset,
            )

            AnimatedVisibility(
              visible = state.isDrawerOpen,
              enter = fadeIn() + slideInVertically { it / 12 },
              exit = fadeOut() + slideOutVertically { it / 12 },
            ) {
              AppDrawerOverlay(
                state = state,
                appsRepository = viewModel.appsRepository,
                onClose = viewModel::closeDrawer,
                onSearchQueryChange = viewModel::setSearchQuery,
                onFilterChange = viewModel::setDrawerFilter,
                onToggleViewMode = viewModel::toggleDrawerListMode,
                onLaunchApp = viewModel::launchApp,
                onLaunchWebSearch = viewModel::launchWebSearch,
                onAskGemini = { prompt -> viewModel.openGemini(prompt) },
                onLongPressApp = viewModel::showAppActions,
              )
            }

            AnimatedVisibility(
              visible = state.isGeminiOpen,
              enter = fadeIn() + slideInVertically { it / 12 },
              exit = fadeOut() + slideOutVertically { it / 12 },
            ) {
              GeminiConsoleOverlay(
                state = state,
                onClose = viewModel::closeGemini,
                onSendPrompt = viewModel::sendGeminiPrompt,
                onClearChat = viewModel::clearGeminiChat,
                onAttachImage = viewModel::attachGeminiImage,
                onSelectModelTier = viewModel::setGeminiModelTier,
                onSaveToMemo = viewModel::addMemo,
              )
            }

            AnimatedVisibility(
              visible = state.isStudioOpen,
              enter = fadeIn() + slideInVertically { it / 12 },
              exit = fadeOut() + slideOutVertically { it / 12 },
            ) {
              CustomizationStudioOverlay(
                state = state,
                onClose = viewModel::closeStudio,
                onSelectPalette = viewModel::setPalette,
                onSelectLanguage = viewModel::setAppLanguage,
                onCornerRadiusChange = viewModel::setCornerRadius,
                onBorderWidthChange = viewModel::setBorderWidth,
                onGridGapChange = viewModel::setGridGap,
                onCellAspectRatioChange = viewModel::setCellAspectRatio,
                onHardShadowToggle = viewModel::setHardShadow,
                onMinimalMastheadToggle = viewModel::setMinimalMasthead,
                onShowSearchBarToggle = viewModel::setShowSearchBar,
                onShowDockLabelsToggle = viewModel::setShowDockLabels,
                onGridPatternChange = viewModel::setGridPattern,
                onIconStyleChange = viewModel::setIconStyle,
                onClockStyleChange = viewModel::setClockStyle,
                onGridColumnsChange = viewModel::setGridColumnsOverride,
                onShowSecondsToggle = viewModel::setShowSeconds,
                onUse24HourToggle = viewModel::setUse24Hour,
                onShowCoordinatesToggle = viewModel::setShowGridCoordinates,
                onWallpaperPicked = viewModel::setWallpaperUri,
                onWallpaperOpacityChange = viewModel::setWallpaperOpacity,
                onBuildDefaultLauncherIntent = viewModel::buildDefaultLauncherIntent,
              )
            }

            AnimatedVisibility(
              visible = state.isWidgetCatalogOpen,
              enter = fadeIn() + slideInVertically { it / 12 },
              exit = fadeOut() + slideOutVertically { it / 12 },
            ) {
              WidgetCatalogOverlay(
                onClose = viewModel::closeWidgetCatalog,
                onAddWidget = viewModel::addWidget,
              )
            }

            state.selectedAppForActions?.let { targetApp ->
              val isInDock = targetApp.packageName in state.dockApps.map { it.packageName }
              AppActionsDialog(
                targetApp = targetApp,
                isInDock = isInDock,
                onLaunchApp = viewModel::launchApp,
                onPinDock = viewModel::togglePinToDock,
                onPinCluster = viewModel::addAppToClusterWidget,
                onOpenAppInfo = viewModel::openAppInfo,
                onUninstallApp = viewModel::uninstallApp,
                onDismiss = viewModel::dismissAppActions,
              )
            }
          }
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshInstalledApps()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
      viewModel.closeAllOverlays()
    }
  }
}
