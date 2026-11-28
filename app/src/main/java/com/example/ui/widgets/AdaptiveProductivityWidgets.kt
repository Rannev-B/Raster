package com.example.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherAppsRepository
import com.example.model.GeminiMessage
import com.example.model.GeminiUiState
import com.example.model.HabitCounter
import com.example.model.InstalledApp
import com.example.model.MemoTask
import com.example.ui.components.SwissAppIcon
import com.example.ui.components.SwissDiagonalArrowButton
import com.example.ui.components.SwissHatchedBar
import com.example.ui.components.SwissTag
import com.example.ui.components.ToneColors
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun GeminiPromptWidget(
  colSpan: Int,
  rowSpan: Int,
  messages: List<GeminiMessage>,
  geminiUiState: GeminiUiState,
  toneColors: ToneColors,
  onOpenConsole: (String?) -> Unit,
) {
  val strings = LocalStrings.current
  val tokens = LocalSwissTokens.current
  val lastReply =
    when (geminiUiState) {
      is GeminiUiState.Streaming -> geminiUiState.text
      is GeminiUiState.Error -> geminiUiState.message
      else -> messages.lastOrNull { !it.isUser }?.text
    }

  if (colSpan == 1 && rowSpan == 1) {
    Column(
      modifier = Modifier.fillMaxSize().clickable { onOpenConsole(null) },
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("AI", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = "Gemini",
          tint = toneColors.highlight,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = "GEMINI",
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = toneColors.foreground,
      )
      Text(
        text = strings.widgetGeminiTap,
        style = MaterialTheme.typography.labelSmall,
        color = toneColors.muted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  } else {
    Column(
      modifier = Modifier.fillMaxSize().clickable { onOpenConsole(null) },
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SwissTag(
            text = strings.widgetGeminiLabel,
            backgroundColor = toneColors.highlight,
            contentColor = toneColors.onHighlight,
          )
        }
        SwissDiagonalArrowButton(
          onClick = { onOpenConsole(null) },
          contentDescription = strings.widgetGeminiTap,
          backgroundColor = toneColors.foreground,
          iconColor = toneColors.background,
          borderColor = toneColors.border,
          size = 32.dp,
        )
      }

      Spacer(Modifier.height(6.dp))

      if (!lastReply.isNullOrBlank()) {
        Text(
          text = lastReply,
          style = MaterialTheme.typography.bodyMedium,
          color = toneColors.foreground,
          maxLines = if (rowSpan >= 2) 5 else 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      } else {
        Text(
          text = strings.geminiInputHint,
          fontFamily = SpaceGroteskFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 16.sp,
          color = toneColors.foreground,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (colSpan >= 2) {
        val quickChip = strings.geminiQuickPrompts.first()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                .border(1.dp, toneColors.border.copy(alpha = 0.45f), RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp)))
                .clickable { onOpenConsole(quickChip.second) }
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(
              text = "${quickChip.first} ↗",
              style = MaterialTheme.typography.labelSmall,
              color = toneColors.foreground,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ScratchpadNotesWidget(
  colSpan: Int,
  rowSpan: Int,
  memos: List<MemoTask>,
  toneColors: ToneColors,
  onToggleMemo: (String) -> Unit,
  onDeleteMemo: (String) -> Unit,
  onRequestAddMemo: () -> Unit,
) {
  val strings = LocalStrings.current
  val openCount = memos.count { !it.isDone }
  val maxVisible =
    when {
      colSpan == 1 && rowSpan == 1 -> 2
      rowSpan >= 2 -> 5
      else -> 3
    }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.widgetMemo, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
        SwissTag(
          text = openCount.toString().padStart(2, '0'),
          backgroundColor = toneColors.highlight,
          contentColor = toneColors.onHighlight,
        )
      }
      Box(
        modifier =
          Modifier.size(28.dp)
            .clip(CircleShape)
            .background(toneColors.foreground)
            .clickable(onClick = onRequestAddMemo)
            .testTag("memo_add_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = strings.addBtn,
          tint = toneColors.background,
          modifier = Modifier.size(16.dp),
        )
      }
    }

    Spacer(Modifier.height(6.dp))

    if (memos.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxWidth().weight(1f).clickable(onClick = onRequestAddMemo),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = strings.widgetEmptyMemo,
          style = MaterialTheme.typography.bodyMedium,
          color = toneColors.muted,
        )
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        memos.take(maxVisible).forEach { memo ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onToggleMemo(memo.id) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(16.dp)
                  .border(1.2.dp, toneColors.border, RoundedCornerShape(2.dp))
                  .background(
                    if (memo.isDone) toneColors.foreground else toneColors.background
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (memo.isDone) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = toneColors.background,
                  modifier = Modifier.size(11.dp),
                )
              }
            }
            Spacer(Modifier.width(8.dp))
            Text(
              text = memo.text,
              style = MaterialTheme.typography.bodyMedium,
              color = if (memo.isDone) toneColors.muted else toneColors.foreground,
              textDecoration = if (memo.isDone) TextDecoration.LineThrough else null,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            if (colSpan >= 2 && rowSpan >= 2) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = toneColors.muted,
                modifier =
                  Modifier.size(16.dp).clickable { onDeleteMemo(memo.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CalendarMatrixWidget(
  colSpan: Int,
  rowSpan: Int,
  nowMillis: Long,
  selectedDayOffset: Int,
  memos: List<MemoTask>,
  toneColors: ToneColors,
  onSelectDayOffset: (Int) -> Unit,
) {
  val strings = LocalStrings.current
  val loc = strings.locale
  val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
  val todayDom = cal.get(Calendar.DAY_OF_MONTH)
  val monthTitle = SimpleDateFormat("MMM yyyy", loc).format(Date(nowMillis)).uppercase(loc)
  val weekdayFull = SimpleDateFormat("EEEE", loc).format(Date(nowMillis)).uppercase(loc)

  if (colSpan == 1 && rowSpan == 1) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = SimpleDateFormat("MMM", loc).format(Date(nowMillis)).uppercase(loc),
        style = MaterialTheme.typography.labelSmall,
        color = toneColors.highlight,
      )
      Text(
        text = todayDom.toString().padStart(2, '0'),
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 44.sp,
        color = toneColors.foreground,
      )
      Text(
        text = SimpleDateFormat("EEE", loc).format(Date(nowMillis)).uppercase(loc),
        style = MaterialTheme.typography.labelMedium,
        color = toneColors.muted,
      )
    }
    return
  }

  if (rowSpan == 1 && colSpan >= 2) {
    val days = (-2..4).map { offset ->
      val c = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, offset)
      }
      Triple(
        offset,
        SimpleDateFormat("EE", loc).format(c.time).take(2).uppercase(loc),
        c.get(Calendar.DAY_OF_MONTH),
      )
    }
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(text = monthTitle, style = MaterialTheme.typography.labelMedium, color = toneColors.foreground)
        Text(text = weekdayFull, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        days.forEach { (offset, wd, dom) ->
          val isSelected = offset == selectedDayOffset
          val isToday = offset == 0
          Column(
            modifier =
              Modifier.clip(RoundedCornerShape(4.dp))
                .background(
                  when {
                    isSelected -> toneColors.foreground
                    isToday -> toneColors.highlight
                    else -> toneColors.background
                  }
                )
                .clickable { onSelectDayOffset(offset) }
                .padding(horizontal = 7.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = wd,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isSelected) toneColors.background
                else if (isToday) toneColors.onHighlight
                else toneColors.muted,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = dom.toString(),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color =
                if (isSelected) toneColors.background
                else if (isToday) toneColors.onHighlight
                else toneColors.foreground,
            )
          }
        }
      }
    }
    return
  }

  val monthCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
  val firstDow = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
  val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
  val cells = buildList {
    repeat(firstDow) { add(0) }
    for (d in 1..daysInMonth) add(d)
    while (size % 7 != 0) add(0)
  }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = monthTitle,
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (colSpan >= 2) 20.sp else 15.sp,
        color = toneColors.foreground,
      )
      SwissTag(
        text = "${memos.count { !it.isDone }} ${strings.widgetOpenSuffix}",
        backgroundColor = toneColors.highlight,
        contentColor = toneColors.onHighlight,
      )
    }

    val headers =
      if (strings.isRussian) listOf("В", "П", "В", "С", "Ч", "П", "С")
      else listOf("S", "M", "T", "W", "T", "F", "S")

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      headers.forEach { h ->
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
          Text(text = h, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      cells.chunked(7).take(6).forEach { week ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          week.forEach { day ->
            val isToday = day == todayDom
            val isSel = day != 0 && (day - todayDom) == selectedDayOffset
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(22.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      isToday -> toneColors.highlight
                      isSel -> toneColors.foreground
                      else -> toneColors.background.copy(alpha = 0f)
                    }
                  )
                  .then(
                    if (day != 0) Modifier.clickable { onSelectDayOffset(day - todayDom) }
                    else Modifier
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (day != 0) {
                Text(
                  text = day.toString(),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = if (isToday || isSel) FontWeight.Bold else FontWeight.Normal,
                  fontSize = 11.sp,
                  color =
                    when {
                      isToday -> toneColors.onHighlight
                      isSel -> toneColors.background
                      else -> toneColors.foreground
                    },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HabitCounterWidget(
  colSpan: Int,
  rowSpan: Int,
  habits: List<HabitCounter>,
  toneColors: ToneColors,
  onIncrement: (String, Int) -> Unit,
  onRequestAddHabit: () -> Unit,
) {
  val strings = LocalStrings.current
  val palette = LocalSwissTokens.current.colors
  val maxItems =
    when {
      colSpan == 1 && rowSpan == 1 -> 1
      rowSpan >= 2 -> 3
      else -> 2
    }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(strings.widgetMetrics, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
      Box(
        modifier =
          Modifier.size(26.dp)
            .clip(CircleShape)
            .border(1.dp, toneColors.border, CircleShape)
            .clickable(onClick = onRequestAddHabit),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.Add, strings.addBtn, tint = toneColors.foreground, modifier = Modifier.size(14.dp))
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      habits.take(maxItems).forEach { habit ->
        val progress = (habit.count / habit.target.toFloat()).coerceIn(0f, 1f)
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = habit.label,
              style = MaterialTheme.typography.labelSmall,
              color = toneColors.foreground,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "${habit.count}/${habit.target} ${habit.unit}",
                style = MaterialTheme.typography.labelSmall,
                color = toneColors.muted,
              )
              Box(
                modifier =
                  Modifier.size(22.dp)
                    .border(1.dp, toneColors.border, RoundedCornerShape(2.dp))
                    .clickable { onIncrement(habit.id, -1) },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Remove, null, tint = toneColors.foreground, modifier = Modifier.size(12.dp))
              }
              Box(
                modifier =
                  Modifier.size(22.dp)
                    .background(toneColors.foreground, RoundedCornerShape(2.dp))
                    .clickable { onIncrement(habit.id, 1) },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Add, null, tint = toneColors.background, modifier = Modifier.size(12.dp))
              }
            }
          }
          Spacer(Modifier.height(3.dp))
          SwissHatchedBar(
            progress = progress,
            fillColor = toneColors.foreground,
            capColor = toneColors.highlight,
            trackColor = palette.hatchTrack,
            borderColor = toneColors.border,
            vertical = false,
            modifier = Modifier.fillMaxWidth().height(8.dp),
          )
        }
      }
    }
  }
}

@Composable
fun PinnedClusterWidget(
  colSpan: Int,
  rowSpan: Int,
  pinnedPackages: List<String>,
  installedApps: List<InstalledApp>,
  appsRepository: LauncherAppsRepository,
  toneColors: ToneColors,
  onLaunchApp: (InstalledApp) -> Unit,
  onOpenDrawer: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val strings = LocalStrings.current
  val resolved =
    if (pinnedPackages.isNotEmpty()) {
      pinnedPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    } else {
      installedApps.take(4)
    }

  val maxApps =
    when {
      colSpan == 1 && rowSpan == 1 -> 1
      colSpan >= 2 && rowSpan >= 2 -> 6
      colSpan >= 2 -> 4
      else -> 2
    }
  val displayApps = resolved.take(maxApps)

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(strings.widgetAppsPinned, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
      Text(
        text = strings.widgetAllArrow,
        style = MaterialTheme.typography.labelSmall,
        color = toneColors.highlight,
        modifier = Modifier.clickable(onClick = onOpenDrawer),
      )
    }

    if (displayApps.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().clickable(onClick = onOpenDrawer),
        contentAlignment = Alignment.Center,
      ) {
        Text(strings.indexBtn, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
      }
    } else if (colSpan == 1 && rowSpan == 1) {
      val app = displayApps.first()
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f).clickable { onLaunchApp(app) },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        SwissAppIcon(
          app = app,
          appsRepository = appsRepository,
          iconStyle = tokens.iconStyle,
          foregroundColor = toneColors.foreground,
          surfaceColor = toneColors.background,
          borderColor = toneColors.border,
          accentColor = toneColors.highlight,
          size = 44.dp,
          indexNumber = 1,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = app.label,
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.foreground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      val rows = displayApps.chunked(if (colSpan >= 2) 2 else 1)
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        rows.forEachIndexed { rIdx, rowApps ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowApps.forEachIndexed { cIdx, app ->
              val idx = rIdx * (if (colSpan >= 2) 2 else 1) + cIdx + 1
              Row(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp)))
                    .border(1.dp, toneColors.border.copy(alpha = 0.25f), RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp)))
                    .clickable { onLaunchApp(app) }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                SwissAppIcon(
                  app = app,
                  appsRepository = appsRepository,
                  iconStyle = tokens.iconStyle,
                  foregroundColor = toneColors.foreground,
                  surfaceColor = toneColors.background,
                  borderColor = toneColors.border,
                  accentColor = toneColors.highlight,
                  size = 30.dp,
                  indexNumber = idx,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = app.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = toneColors.foreground,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}
