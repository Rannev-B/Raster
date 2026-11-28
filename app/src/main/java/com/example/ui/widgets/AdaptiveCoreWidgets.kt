package com.example.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import com.example.model.DeviceTelemetry
import com.example.model.FocusTimerState
import com.example.model.LauncherWidget
import com.example.ui.components.SwissCard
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
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AdaptiveWidgetShell(
  placement: BentoPlacement,
  isEditMode: Boolean,
  onLongPressWidget: () -> Unit,
  onCycleSpan: () -> Unit,
  onCycleTone: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable (ToneColors) -> Unit,
) {
  val widget = placement.widget
  SwissCard(
    modifier = modifier.testTag("widget_${widget.id}"),
    tone = widget.tone,
    coordinateTag = if (isEditMode) null else placement.coordinateTag,
    contentPadding = PaddingValues(12.dp),
    onLongClick = onLongPressWidget,
  ) { toneColors ->
    Box(modifier = Modifier.fillMaxSize()) {
      content(toneColors)

      if (isEditMode) {
        EditOverlayBar(
          widget = widget,
          toneColors = toneColors,
          onCycleSpan = onCycleSpan,
          onCycleTone = onCycleTone,
          onMoveUp = onMoveUp,
          onMoveDown = onMoveDown,
          onRemove = onRemove,
        )
      }
    }
  }
}

@Composable
private fun EditOverlayBar(
  widget: LauncherWidget,
  toneColors: ToneColors,
  onCycleSpan: () -> Unit,
  onCycleTone: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onRemove: () -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val chipShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(4.dp))
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(toneColors.background.copy(alpha = 0.88f))
        .padding(2.dp)
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SwissTag(
          text = widget.type.code,
          backgroundColor = toneColors.foreground,
          contentColor = toneColors.background,
        )
        Box(
          modifier =
            Modifier.size(30.dp)
              .clip(chipShape)
              .background(toneColors.highlight)
              .clickable(onClick = onRemove)
              .testTag("remove_widget_${widget.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Remove widget",
            tint = toneColors.onHighlight,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(32.dp)
              .clip(chipShape)
              .background(toneColors.foreground)
              .clickable(onClick = onCycleSpan)
              .testTag("resize_widget_${widget.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = widget.span.label,
            style = MaterialTheme.typography.labelMedium,
            color = toneColors.background,
          )
        }
        Box(
          modifier =
            Modifier.size(32.dp)
              .clip(chipShape)
              .border(1.dp, toneColors.border, chipShape)
              .clickable(onClick = onCycleTone)
              .testTag("tone_widget_${widget.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = "Cycle tone",
            tint = toneColors.foreground,
            modifier = Modifier.size(15.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(30.dp)
              .clip(chipShape)
              .border(1.dp, toneColors.border, chipShape)
              .clickable(onClick = onMoveUp),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.ArrowUpward,
            contentDescription = "Move up",
            tint = toneColors.foreground,
            modifier = Modifier.size(15.dp),
          )
        }
        Box(
          modifier =
            Modifier.weight(1f)
              .height(30.dp)
              .clip(chipShape)
              .border(1.dp, toneColors.border, chipShape)
              .clickable(onClick = onMoveDown),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.ArrowDownward,
            contentDescription = "Move down",
            tint = toneColors.foreground,
            modifier = Modifier.size(15.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ClockChronoWidget(
  colSpan: Int,
  rowSpan: Int,
  nowMillis: Long,
  toneColors: ToneColors,
) {
  val tokens = LocalSwissTokens.current
  val strings = LocalStrings.current
  val loc = strings.locale
  val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
  val pattern = if (tokens.use24Hour) "HH:mm" else "hh:mm"
  val timeStr = SimpleDateFormat(pattern, loc).format(Date(nowMillis))
  val secStr = String.format(Locale.US, "%02d", cal.get(Calendar.SECOND))
  val amPm = if (!tokens.use24Hour) SimpleDateFormat("a", loc).format(Date(nowMillis)) else ""
  val dayStr = SimpleDateFormat("EEE dd MMM", loc).format(Date(nowMillis)).uppercase(loc)
  val weekNum = cal.get(Calendar.WEEK_OF_YEAR)
  val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

  val timeFont =
    if (tokens.clockStyle == ClockStyle.MONO) JetBrainsMonoFamily else SpaceGroteskFamily

  if (tokens.clockStyle == ClockStyle.ANALOG) {
    // Adaptive Swiss Railway Analog Clock
    if (colSpan == 1 && rowSpan == 1) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = dayStr.take(6),
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted,
          modifier = Modifier.align(Alignment.Start),
        )
        SwissAnalogDial(
          cal = cal,
          showSeconds = tokens.showSeconds,
          dialColor = toneColors.foreground,
          accentColor = toneColors.highlight,
          modifier = Modifier.size(76.dp),
        )
        Text(
          text = "W$weekNum",
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted,
          modifier = Modifier.align(Alignment.End),
        )
      }
    } else {
      Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        SwissAnalogDial(
          cal = cal,
          showSeconds = tokens.showSeconds,
          dialColor = toneColors.foreground,
          accentColor = toneColors.highlight,
          modifier = Modifier.fillMaxHeight(0.88f).aspectRatio(1f),
        )
        Spacer(Modifier.width(12.dp))
        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.End,
        ) {
          SwissTag(
            text = "W$weekNum // D$dayOfYear",
            backgroundColor = toneColors.highlight,
            contentColor = toneColors.onHighlight,
          )
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = timeStr,
              fontFamily = timeFont,
              fontWeight = FontWeight.Bold,
              fontSize = if (rowSpan >= 2) 34.sp else 28.sp,
              color = toneColors.foreground,
            )
            Text(
              text = dayStr,
              style = MaterialTheme.typography.labelMedium,
              color = toneColors.muted,
            )
          }
        }
      }
    }
    return
  }

  // Editorial / Telemetry Digital Clock
  when {
    colSpan == 1 && rowSpan == 1 -> {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "W$weekNum",
            style = MaterialTheme.typography.labelSmall,
            color = toneColors.highlight,
          )
        }
        Column {
          Text(
            text = timeStr,
            fontFamily = timeFont,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 32.sp,
            color = toneColors.foreground,
          )
          if (tokens.showSeconds) {
            Text(
              text = ":$secStr $amPm".trim(),
              style = MaterialTheme.typography.labelMedium,
              color = toneColors.highlight,
            )
          }
        }
        Text(
          text = dayStr,
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    colSpan == 1 && rowSpan >= 2 -> {
      val hourStr = SimpleDateFormat(if (tokens.use24Hour) "HH" else "hh", Locale.getDefault()).format(Date(nowMillis))
      val minStr = SimpleDateFormat("mm", Locale.getDefault()).format(Date(nowMillis))
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        SwissTag(
          text = "CHRONO // W$weekNum",
          backgroundColor = toneColors.highlight,
          contentColor = toneColors.onHighlight,
        )
        Column {
          Text(
            text = hourStr,
            fontFamily = timeFont,
            fontWeight = FontWeight.Bold,
            fontSize = 50.sp,
            lineHeight = 48.sp,
            color = toneColors.foreground,
          )
          Text(
            text = minStr,
            fontFamily = timeFont,
            fontWeight = FontWeight.Bold,
            fontSize = 50.sp,
            lineHeight = 48.sp,
            color = toneColors.highlight,
          )
          if (tokens.showSeconds) {
            Text(
              text = "SEC $secStr",
              style = MaterialTheme.typography.labelMedium,
              color = toneColors.muted,
            )
          }
        }
        Text(
          text = "$dayStr\nDAY $dayOfYear",
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted,
        )
      }
    }

    else -> {
      // 2x1 or 2x2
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
            text = dayStr,
            style = MaterialTheme.typography.labelMedium,
            color = toneColors.muted,
          )
          SwissTag(
            text = "W$weekNum · D$dayOfYear",
            backgroundColor = toneColors.highlight,
            contentColor = toneColors.onHighlight,
          )
        }

        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = timeStr,
            fontFamily = timeFont,
            fontWeight = FontWeight.Bold,
            fontSize = if (rowSpan >= 2) 56.sp else 44.sp,
            lineHeight = if (rowSpan >= 2) 56.sp else 44.sp,
            letterSpacing = (-2).sp,
            color = toneColors.foreground,
          )
          Column(modifier = Modifier.padding(bottom = 6.dp)) {
            if (tokens.showSeconds) {
              Text(
                text = ":$secStr",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = toneColors.highlight,
              )
            }
            if (amPm.isNotEmpty()) {
              Text(
                text = amPm,
                style = MaterialTheme.typography.labelSmall,
                color = toneColors.muted,
              )
            }
          }
        }

        if (rowSpan >= 2) {
          // 60-second Swiss progress ticks
          val sec = cal.get(Calendar.SECOND)
          SwissHatchedBar(
            progress = sec / 59f,
            fillColor = toneColors.foreground,
            capColor = toneColors.highlight,
            trackColor = LocalSwissTokens.current.colors.hatchTrack,
            borderColor = toneColors.border,
            vertical = false,
            modifier = Modifier.fillMaxWidth().height(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SwissAnalogDial(
  cal: Calendar,
  showSeconds: Boolean,
  dialColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)

    drawCircle(
      color = dialColor,
      radius = radius - 2.dp.toPx(),
      center = center,
      style = Stroke(width = 2.dp.toPx()),
    )

    // 12 Swiss hour ticks
    for (i in 0 until 12) {
      val angle = Math.toRadians((i * 30 - 90).toDouble())
      val isCardinal = i % 3 == 0
      val inner = radius * (if (isCardinal) 0.72f else 0.82f)
      val outer = radius * 0.92f
      drawLine(
        color = dialColor,
        start =
          Offset(
            center.x + (inner * cos(angle)).toFloat(),
            center.y + (inner * sin(angle)).toFloat(),
          ),
        end =
          Offset(
            center.x + (outer * cos(angle)).toFloat(),
            center.y + (outer * sin(angle)).toFloat(),
          ),
        strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.2.dp.toPx(),
      )
    }

    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE) + sec / 60f
    val hour = (cal.get(Calendar.HOUR) % 12) + min / 60f

    // Hour hand
    val hourAngle = Math.toRadians((hour * 30 - 90).toDouble())
    drawLine(
      color = dialColor,
      start = center,
      end =
        Offset(
          center.x + (radius * 0.50f * cos(hourAngle)).toFloat(),
          center.y + (radius * 0.50f * sin(hourAngle)).toFloat(),
        ),
      strokeWidth = 3.5.dp.toPx(),
      cap = StrokeCap.Square,
    )

    // Minute hand
    val minAngle = Math.toRadians((min * 6 - 90).toDouble())
    drawLine(
      color = dialColor,
      start = center,
      end =
        Offset(
          center.x + (radius * 0.74f * cos(minAngle)).toFloat(),
          center.y + (radius * 0.74f * sin(minAngle)).toFloat(),
        ),
      strokeWidth = 2.2.dp.toPx(),
      cap = StrokeCap.Square,
    )

    if (showSeconds) {
      val secAngle = Math.toRadians((sec * 6 - 90).toDouble())
      drawLine(
        color = accentColor,
        start = center,
        end =
          Offset(
            center.x + (radius * 0.82f * cos(secAngle)).toFloat(),
            center.y + (radius * 0.82f * sin(secAngle)).toFloat(),
          ),
        strokeWidth = 1.5.dp.toPx(),
      )
      drawCircle(
        color = accentColor,
        radius = 3.dp.toPx(),
        center = center,
      )
    }
  }
}

@Composable
fun SystemTelemetryWidget(
  colSpan: Int,
  rowSpan: Int,
  telemetry: DeviceTelemetry,
  toneColors: ToneColors,
  onOpenNetwork: () -> Unit,
) {
  val palette = LocalSwissTokens.current.colors
  val strings = LocalStrings.current
  val ramPct =
    if (telemetry.ramTotalGb > 0f) (telemetry.ramUsedGb / telemetry.ramTotalGb).coerceIn(0f, 1f)
    else 0f
  val storUsedGb = (telemetry.storageTotalGb - telemetry.storageFreeGb).coerceAtLeast(0f)
  val storPct =
    if (telemetry.storageTotalGb > 0f) (storUsedGb / telemetry.storageTotalGb).coerceIn(0f, 1f)
    else 0f
  val battPct = telemetry.batteryPercent / 100f

  when {
    colSpan == 1 && rowSpan == 1 -> {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("PWR", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
          if (telemetry.isCharging) {
            Icon(
              imageVector = Icons.Rounded.Bolt,
              contentDescription = "Charging",
              tint = toneColors.highlight,
              modifier = Modifier.size(14.dp),
            )
          }
        }
        Text(
          text = "${telemetry.batteryPercent}%",
          fontFamily = SpaceGroteskFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 30.sp,
          color = toneColors.foreground,
        )
        SwissHatchedBar(
          progress = battPct,
          fillColor = toneColors.foreground,
          capColor = toneColors.highlight,
          trackColor = palette.hatchTrack,
          borderColor = toneColors.border,
          vertical = false,
          modifier = Modifier.fillMaxWidth().height(12.dp),
        )
      }
    }

    colSpan >= 2 && rowSpan == 1 -> {
      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("SYS // TELEMETRY", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
          Text(
            text = "${telemetry.batteryPercent}%",
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            color = toneColors.foreground,
          )
          Text(
            text = String.format(Locale.US, "%.1f°C · %s", telemetry.batteryTempC, telemetry.networkStatus.label),
            style = MaterialTheme.typography.labelSmall,
            color = toneColors.muted,
          )
        }
        Row(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BAT", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
            Spacer(Modifier.height(4.dp))
            SwissHatchedBar(
              progress = battPct,
              fillColor = toneColors.foreground,
              capColor = toneColors.highlight,
              trackColor = palette.hatchTrack,
              borderColor = toneColors.border,
              modifier = Modifier.fillMaxWidth().weight(1f),
            )
          }
          Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("RAM", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
            Spacer(Modifier.height(4.dp))
            SwissHatchedBar(
              progress = ramPct,
              fillColor = toneColors.foreground,
              capColor = toneColors.highlight,
              trackColor = palette.hatchTrack,
              borderColor = toneColors.border,
              modifier = Modifier.fillMaxWidth().weight(1f),
            )
          }
          Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("DSK", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
            Spacer(Modifier.height(4.dp))
            SwissHatchedBar(
              progress = storPct,
              fillColor = toneColors.foreground,
              capColor = toneColors.highlight,
              trackColor = palette.hatchTrack,
              borderColor = toneColors.border,
              modifier = Modifier.fillMaxWidth().weight(1f),
            )
          }
        }
      }
    }

    else -> {
      // 1x2 or 2x2 full hatched matrix inspired by reference image 2!
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
        Column {
            Text(
              text = strings.widgetSystemMatrix,
              style = MaterialTheme.typography.labelSmall,
              color = toneColors.muted,
            )
            Text(
              text = "${telemetry.batteryPercent}%",
              fontFamily = SpaceGroteskFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (colSpan >= 2) 28.sp else 20.sp,
              color = toneColors.foreground,
            )
          }
          SwissTag(
            text = telemetry.networkStatus.label,
            backgroundColor = toneColors.highlight,
            contentColor = toneColors.onHighlight,
            modifier = Modifier.clickable(onClick = onOpenNetwork),
          )
        }

        Spacer(Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MetricHatchedColumn(
            label = strings.widgetBattery,
            value = "${telemetry.batteryPercent}%",
            sub = if (telemetry.isCharging) "CHG" else String.format(Locale.US, "%.0f°C", telemetry.batteryTempC),
            progress = battPct,
            toneColors = toneColors,
            hatchTrack = palette.hatchTrack,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
          MetricHatchedColumn(
            label = strings.widgetMemory,
            value = String.format(Locale.US, "%.1fG", telemetry.ramUsedGb),
            sub = String.format(Locale.US, "/%.0fG", telemetry.ramTotalGb),
            progress = ramPct,
            toneColors = toneColors,
            hatchTrack = palette.hatchTrack,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
          if (colSpan >= 2) {
            MetricHatchedColumn(
              label = strings.widgetStorage,
              value = String.format(Locale.US, "%.0fG", telemetry.storageFreeGb),
              sub = strings.widgetFree,
              progress = storPct,
              toneColors = toneColors,
              hatchTrack = palette.hatchTrack,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetricHatchedColumn(
  label: String,
  value: String,
  sub: String,
  progress: Float,
  toneColors: ToneColors,
  hatchTrack: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = toneColors.muted, maxLines = 1)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom,
    ) {
      Text(
        text = value,
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = toneColors.foreground,
      )
      Text(text = sub, style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
    }
    Spacer(Modifier.height(4.dp))
    SwissHatchedBar(
      progress = progress,
      fillColor = toneColors.foreground,
      capColor = toneColors.highlight,
      trackColor = hatchTrack,
      borderColor = toneColors.border,
      modifier = Modifier.fillMaxWidth().weight(1f),
    )
  }
}

@Composable
fun FocusTimerWidget(
  colSpan: Int,
  rowSpan: Int,
  state: FocusTimerState,
  toneColors: ToneColors,
  onToggleRun: () -> Unit,
  onReset: () -> Unit,
  onSwitchMode: () -> Unit,
) {
  val strings = LocalStrings.current
  val mins = state.remainingSeconds / 60
  val secs = state.remainingSeconds % 60
  val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
  val progress =
    if (state.totalSeconds > 0) 1f - (state.remainingSeconds / state.totalSeconds.toFloat())
    else 0f
  val modeLabel = if (state.isBreakMode) strings.widgetBreak else strings.widgetFocus

  if (colSpan == 1 && rowSpan == 1) {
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
          text = modeLabel,
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.foreground,
          modifier = Modifier.clickable(onClick = onSwitchMode),
        )
      }
      Text(
        text = formatted,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = toneColors.foreground,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(34.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(toneColors.foreground)
              .clickable(onClick = onToggleRun)
              .testTag("focus_toggle_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = "Toggle focus timer",
            tint = toneColors.background,
            modifier = Modifier.size(18.dp),
          )
        }
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(RoundedCornerShape(2.dp))
              .border(1.dp, toneColors.border, RoundedCornerShape(2.dp))
              .clickable(onClick = onReset),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Reset focus timer",
            tint = toneColors.foreground,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  } else {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SwissTag(
          text = "CHRONO // $modeLabel",
          backgroundColor = toneColors.foreground,
          contentColor = toneColors.background,
          modifier = Modifier.clickable(onClick = onSwitchMode),
        )
        Text(
          text = "TAP TAG TO SWITCH",
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = formatted,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (rowSpan >= 2) 44.sp else 34.sp,
          color = toneColors.foreground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(toneColors.foreground)
                .clickable(onClick = onToggleRun)
                .testTag("focus_toggle_btn"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = "Toggle focus timer",
              tint = toneColors.background,
            )
          }
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .border(1.5.dp, toneColors.border, CircleShape)
                .clickable(onClick = onReset),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Reset timer",
              tint = toneColors.foreground,
            )
          }
        }
      }

      SwissHatchedBar(
        progress = progress,
        fillColor = toneColors.foreground,
        capColor = toneColors.highlight,
        trackColor = toneColors.background.copy(alpha = 0.4f),
        borderColor = toneColors.border,
        vertical = false,
        modifier = Modifier.fillMaxWidth().height(12.dp),
      )
    }
  }
}

@Composable
fun HardwareDeckWidget(
  colSpan: Int,
  rowSpan: Int,
  telemetry: DeviceTelemetry,
  toneColors: ToneColors,
  onToggleTorch: () -> Unit,
  onStepVolume: (Int) -> Unit,
  onOpenNetwork: () -> Unit,
  onOpenSound: () -> Unit,
) {
  val palette = LocalSwissTokens.current.colors
  val btnShape = RoundedCornerShape(LocalSwissTokens.current.cornerRadius.coerceAtMost(4.dp))

  if (colSpan == 1 && rowSpan == 1) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("IO // DECK", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(44.dp)
              .clip(btnShape)
              .background(if (telemetry.isTorchOn) toneColors.highlight else toneColors.background)
              .border(1.dp, toneColors.border, btnShape)
              .clickable(onClick = onToggleTorch)
              .testTag("torch_toggle_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (telemetry.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
            contentDescription = "Toggle flashlight",
            tint = if (telemetry.isTorchOn) toneColors.onHighlight else toneColors.foreground,
            modifier = Modifier.size(18.dp),
          )
        }
        Box(
          modifier =
            Modifier.weight(1f)
              .height(44.dp)
              .clip(btnShape)
              .border(1.dp, toneColors.border, btnShape)
              .clickable(onClick = onOpenNetwork)
              .testTag("network_panel_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Wifi,
            contentDescription = "Network settings",
            tint = toneColors.foreground,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "VOL ${telemetry.mediaVolumePercent}%",
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.foreground,
          modifier = Modifier.clickable(onClick = onOpenSound),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Box(
            modifier =
              Modifier.size(26.dp)
                .border(1.dp, toneColors.border, btnShape)
                .clickable { onStepVolume(-1) },
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Remove, "Volume down", tint = toneColors.foreground, modifier = Modifier.size(14.dp))
          }
          Box(
            modifier =
              Modifier.size(26.dp)
                .border(1.dp, toneColors.border, btnShape)
                .clickable { onStepVolume(1) },
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Add, "Volume up", tint = toneColors.foreground, modifier = Modifier.size(14.dp))
          }
        }
      }
    }
  } else {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("IO // HARDWARE", style = MaterialTheme.typography.labelSmall, color = toneColors.muted)
        SwissTag(
          text = telemetry.networkStatus.label,
          backgroundColor = toneColors.highlight,
          contentColor = toneColors.onHighlight,
          modifier = Modifier.clickable(onClick = onOpenNetwork),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.height(44.dp)
              .clip(btnShape)
              .background(if (telemetry.isTorchOn) toneColors.highlight else toneColors.background)
              .border(1.dp, toneColors.border, btnShape)
              .clickable(onClick = onToggleTorch)
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
              imageVector =
                if (telemetry.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
              contentDescription = "Torch",
              tint = if (telemetry.isTorchOn) toneColors.onHighlight else toneColors.foreground,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = if (telemetry.isTorchOn) "ON" else "TORCH",
              style = MaterialTheme.typography.labelMedium,
              color = if (telemetry.isTorchOn) toneColors.onHighlight else toneColors.foreground,
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable(onClick = onOpenSound),
            ) {
              Icon(
                Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Audio",
                tint = toneColors.foreground,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                "${telemetry.mediaVolumePercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = toneColors.foreground,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Box(
                modifier =
                  Modifier.size(28.dp)
                    .border(1.dp, toneColors.border, btnShape)
                    .clickable { onStepVolume(-1) },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Remove, "Volume down", tint = toneColors.foreground, modifier = Modifier.size(14.dp))
              }
              Box(
                modifier =
                  Modifier.size(28.dp)
                    .border(1.dp, toneColors.border, btnShape)
                    .clickable { onStepVolume(1) },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Add, "Volume up", tint = toneColors.foreground, modifier = Modifier.size(14.dp))
              }
            }
          }
          Spacer(Modifier.height(6.dp))
          SwissHatchedBar(
            progress = telemetry.mediaVolumePercent / 100f,
            fillColor = toneColors.foreground,
            capColor = toneColors.highlight,
            trackColor = palette.hatchTrack,
            borderColor = toneColors.border,
            vertical = false,
            modifier = Modifier.fillMaxWidth().height(12.dp),
          )
        }
      }
    }
  }
}
