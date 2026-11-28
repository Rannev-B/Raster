package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherAppsRepository
import com.example.model.InstalledApp
import com.example.ui.components.SwissAppIcon
import com.example.ui.components.SwissDiagonalArrowButton
import com.example.ui.components.SwissTag
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.viewmodel.DrawerFilter
import com.example.viewmodel.LauncherUiState
import kotlinx.coroutines.launch

@Composable
fun AppDrawerOverlay(
  state: LauncherUiState,
  appsRepository: LauncherAppsRepository,
  onClose: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onFilterChange: (DrawerFilter) -> Unit,
  onToggleViewMode: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onLaunchWebSearch: (String) -> Unit,
  onAskGemini: (String) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
) {
  BackHandler(onBack = onClose)

  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  val scope = rememberCoroutineScope()

  val filteredApps =
    remember(state.installedApps, state.searchQuery, state.drawerFilter) {
      val base =
        when (state.drawerFilter) {
          DrawerFilter.ALL -> state.installedApps
          DrawerFilter.FREQUENT ->
            state.installedApps.sortedByDescending { it.launchCount }
          DrawerFilter.RECENT ->
            state.installedApps.sortedByDescending { it.lastLaunchedAt }
          DrawerFilter.SYSTEM ->
            state.installedApps.filter { it.isSystemApp }
        }
      val q = state.searchQuery.trim()
      if (q.isEmpty()) base
      else base.filter {
        it.label.contains(q, ignoreCase = true) ||
          it.packageName.contains(q, ignoreCase = true)
      }
    }

  val indexLetters =
    remember(filteredApps) {
      filteredApps.map { it.indexLetter }.distinct()
    }

  val listState = rememberLazyListState()
  val gridState = rememberLazyGridState()

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(palette.canvas)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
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
            text = strings.appIndexTitle,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = palette.onCanvas,
          )
          Text(
            text = "${filteredApps.size} ${strings.packagesReadySuffix}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.onCanvas.copy(alpha = 0.65f),
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(42.dp)
                .clip(shape)
                .background(palette.surface)
                .border(1.dp, palette.border, shape)
                .clickable(onClick = onToggleViewMode)
                .testTag("drawer_view_toggle"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (state.isDrawerListMode) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ViewList,
              contentDescription = null,
              tint = palette.onSurface,
              modifier = Modifier.size(18.dp),
            )
          }

          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(42.dp)
                .clip(shape)
                .background(palette.inverseSurface)
                .border(1.dp, palette.border, shape)
                .clickable(onClick = onClose)
                .testTag("close_drawer_button"),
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
      }

      Spacer(Modifier.height(10.dp))

      val searchShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .clip(searchShape)
            .background(palette.surface)
            .border(1.dp, palette.border, searchShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = palette.onSurface,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        BasicTextField(
          value = state.searchQuery,
          onValueChange = onSearchQueryChange,
          singleLine = true,
          cursorBrush = SolidColor(palette.accent),
          textStyle =
            TextStyle(
              fontFamily = JetBrainsMonoFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = palette.onSurface,
            ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
          keyboardActions =
            KeyboardActions(
              onGo = {
                val q = state.searchQuery.trim()
                if (q.startsWith("?")) {
                  onAskGemini(q.removePrefix("?").trim())
                } else {
                  val top = filteredApps.firstOrNull()
                  if (top != null) onLaunchApp(top)
                  else if (q.isNotEmpty()) onAskGemini(q)
                }
              }
            ),
          decorationBox = { inner ->
            if (state.searchQuery.isEmpty()) {
              Text(
                text = strings.drawerSearchPlaceholder,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            inner()
          },
          modifier = Modifier.weight(1f).testTag("drawer_search_input"),
        )
        if (state.searchQuery.isNotBlank()) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                .background(palette.inverseSurface)
                .clickable { onAskGemini(state.searchQuery.trim()) }
                .padding(horizontal = 8.dp, vertical = 5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = strings.askGeminiBtn,
              tint = palette.onInverse,
              modifier = Modifier.size(14.dp),
            )
          }
          Spacer(Modifier.width(8.dp))
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.clearBtn,
            tint = palette.onSurface,
            modifier = Modifier.size(18.dp).clickable { onSearchQueryChange("") },
          )
        }
      }

      if (state.mathResult != null) {
        Spacer(Modifier.height(8.dp))
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(searchShape)
              .background(palette.accent)
              .border(1.dp, palette.border, searchShape)
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "CALC // ${state.searchQuery}",
            style = MaterialTheme.typography.labelMedium,
            color = palette.onAccent,
          )
          Text(
            text = "= ${state.mathResult}",
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = palette.onAccent,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        DrawerFilter.entries.forEach { filter ->
          val active = state.drawerFilter == filter
          val filterText =
            when (filter) {
              DrawerFilter.ALL -> strings.filterAll
              DrawerFilter.FREQUENT -> strings.filterFreq
              DrawerFilter.RECENT -> strings.filterRecent
              DrawerFilter.SYSTEM -> strings.filterSys
            }
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                .background(if (active) palette.inverseSurface else palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                .clickable { onFilterChange(filter) }
                .padding(horizontal = 12.dp, vertical = 7.dp),
          ) {
            Text(
              text = filterText,
              style = MaterialTheme.typography.labelMedium,
              color = if (active) palette.onInverse else palette.onSurface,
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (filteredApps.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxSize().padding(top = 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = strings.noPackageMatch,
                style = MaterialTheme.typography.labelLarge,
                color = palette.onCanvas,
              )
              if (state.searchQuery.isNotBlank()) {
                Row(
                  modifier =
                    Modifier.clip(searchShape)
                      .background(palette.inverseSurface)
                      .clickable { onAskGemini(state.searchQuery.trim()) }
                      .padding(horizontal = 16.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.AutoAwesome, null, tint = palette.onInverse, modifier = Modifier.size(18.dp))
                  Text(
                    text = "${strings.askGeminiBtn}: \"${state.searchQuery.take(18)}\"",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onInverse,
                  )
                }
                Row(
                  modifier =
                    Modifier.clip(searchShape)
                      .background(palette.surface)
                      .border(1.dp, palette.border, searchShape)
                      .clickable { onLaunchWebSearch(state.searchQuery) }
                      .padding(horizontal = 16.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.Public, null, tint = palette.onSurface, modifier = Modifier.size(18.dp))
                  Text(
                    text = strings.searchWebPrefix,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSurface,
                  )
                }
              }
            }
          } else if (state.isDrawerListMode) {
            LazyColumn(
              state = listState,
              contentPadding = PaddingValues(bottom = 16.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              itemsIndexed(filteredApps, key = { _, app -> app.key }) { index, app ->
                SwissAppListRow(
                  index = index + 1,
                  app = app,
                  appsRepository = appsRepository,
                  onClick = { onLaunchApp(app) },
                  onLongClick = { onLongPressApp(app) },
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.25f), thickness = 1.dp)
              }
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Adaptive(minSize = 96.dp),
              state = gridState,
              verticalArrangement = Arrangement.spacedBy(10.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              contentPadding = PaddingValues(bottom = 16.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              itemsIndexed(filteredApps, key = { _, app -> app.key }) { index, app ->
                SwissAppGridTile(
                  index = index + 1,
                  app = app,
                  appsRepository = appsRepository,
                  onClick = { onLaunchApp(app) },
                  onLongClick = { onLongPressApp(app) },
                )
              }
            }
          }
        }

        if (state.drawerFilter == DrawerFilter.ALL && indexLetters.size > 3) {
          Spacer(Modifier.width(6.dp))
          Column(
            modifier =
              Modifier.width(24.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(palette.surface.copy(alpha = 0.7f))
                .border(1.dp, palette.border.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                .pointerInput(indexLetters, filteredApps) {
                  detectVerticalDragGestures { change, _ ->
                    val frac = (change.position.y / size.height).coerceIn(0f, 0.999f)
                    val letterIdx = (frac * indexLetters.size).toInt().coerceIn(0, indexLetters.lastIndex)
                    val targetLetter = indexLetters[letterIdx]
                    val targetAppIndex = filteredApps.indexOfFirst { it.indexLetter == targetLetter }
                    if (targetAppIndex >= 0) {
                      scope.launch {
                        if (state.isDrawerListMode) listState.scrollToItem(targetAppIndex)
                        else gridState.scrollToItem(targetAppIndex)
                      }
                    }
                  }
                }
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            indexLetters.forEach { letter ->
              Text(
                text = letter,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = palette.onSurface,
                modifier =
                  Modifier.clickable {
                    val targetIdx = filteredApps.indexOfFirst { it.indexLetter == letter }
                    if (targetIdx >= 0) {
                      scope.launch {
                        if (state.isDrawerListMode) listState.scrollToItem(targetIdx)
                        else gridState.scrollToItem(targetIdx)
                      }
                    }
                  },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AppActionsDialog(
  targetApp: InstalledApp,
  isInDock: Boolean,
  onLaunchApp: (InstalledApp) -> Unit,
  onPinDock: (InstalledApp) -> Unit,
  onPinCluster: (InstalledApp) -> Unit,
  onOpenAppInfo: (InstalledApp) -> Unit,
  onUninstallApp: (InstalledApp) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalStrings.current
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(targetApp.label.uppercase(), style = MaterialTheme.typography.titleLarge)
        Text(targetApp.packageName, style = MaterialTheme.typography.labelSmall)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { onLaunchApp(targetApp) }, modifier = Modifier.fillMaxWidth()) {
          Text(strings.actionLaunch, modifier = Modifier.fillMaxWidth())
        }
        TextButton(onClick = { onPinDock(targetApp) }, modifier = Modifier.fillMaxWidth()) {
          Text(
            if (isInDock) strings.actionUnpinDock else strings.actionPinDock,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        TextButton(onClick = { onPinCluster(targetApp) }, modifier = Modifier.fillMaxWidth()) {
          Text(strings.actionToggleCluster, modifier = Modifier.fillMaxWidth())
        }
        TextButton(onClick = { onOpenAppInfo(targetApp) }, modifier = Modifier.fillMaxWidth()) {
          Text(strings.actionAppInfo, modifier = Modifier.fillMaxWidth())
        }
        if (!targetApp.isSystemApp) {
          TextButton(onClick = { onUninstallApp(targetApp) }, modifier = Modifier.fillMaxWidth()) {
            Text(strings.actionUninstall, modifier = Modifier.fillMaxWidth())
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.closeBtn) }
    },
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwissAppListRow(
  index: Int,
  app: InstalledApp,
  appsRepository: LauncherAppsRepository,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        .padding(vertical = 10.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = index.toString().padStart(2, '0'),
      fontFamily = JetBrainsMonoFamily,
      fontSize = 11.sp,
      color = palette.onCanvas.copy(alpha = 0.55f),
      modifier = Modifier.width(28.dp),
    )
    SwissAppIcon(
      app = app,
      appsRepository = appsRepository,
      iconStyle = tokens.iconStyle,
      foregroundColor = palette.onCanvas,
      surfaceColor = palette.surface,
      borderColor = palette.border,
      accentColor = palette.accent,
      size = 36.dp,
      indexNumber = index,
    )
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = app.label,
        style = MaterialTheme.typography.titleMedium,
        color = palette.onCanvas,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (app.launchCount > 0) {
        Text(
          text = "RUNS ${app.launchCount}",
          style = MaterialTheme.typography.labelSmall,
          color = palette.onCanvas.copy(alpha = 0.5f),
        )
      }
    }
    SwissDiagonalArrowButton(
      onClick = onClick,
      contentDescription = app.label,
      backgroundColor = palette.surface,
      iconColor = palette.onSurface,
      borderColor = palette.border,
      size = 34.dp,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwissAppGridTile(
  index: Int,
  app: InstalledApp,
  appsRepository: LauncherAppsRepository,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp))
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(shape)
        .background(palette.surface)
        .border(1.dp, palette.border, shape)
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        .padding(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(
        text = index.toString().padStart(2, '0'),
        style = MaterialTheme.typography.labelSmall,
        color = palette.onSurfaceMuted,
      )
      if (app.launchCount > 0) {
        SwissTag(
          text = "${app.launchCount}×",
          backgroundColor = palette.accent,
          contentColor = palette.onAccent,
        )
      }
    }
    Spacer(Modifier.height(8.dp))
    SwissAppIcon(
      app = app,
      appsRepository = appsRepository,
      iconStyle = tokens.iconStyle,
      foregroundColor = palette.onSurface,
      surfaceColor = palette.surfaceAlt,
      borderColor = palette.border,
      accentColor = palette.accent,
      size = 44.dp,
      indexNumber = index,
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = app.label,
      style = MaterialTheme.typography.labelMedium,
      color = palette.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
