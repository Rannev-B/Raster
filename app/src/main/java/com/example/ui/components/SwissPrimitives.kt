package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.LauncherAppsRepository
import com.example.model.GridPattern
import com.example.model.IconStyle
import com.example.model.InstalledApp
import com.example.model.WidgetTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily

@Immutable
data class ToneColors(
  val background: Color,
  val foreground: Color,
  val muted: Color,
  val highlight: Color,
  val onHighlight: Color,
  val border: Color,
)

@Composable
fun resolveToneColors(tone: WidgetTone): ToneColors {
  val palette = LocalSwissTokens.current.colors
  return when (tone) {
    WidgetTone.SURFACE ->
      ToneColors(
        background = palette.surface,
        foreground = palette.onSurface,
        muted = palette.onSurfaceMuted,
        highlight = palette.accent,
        onHighlight = palette.onAccent,
        border = palette.border,
      )
    WidgetTone.INVERSE ->
      ToneColors(
        background = palette.inverseSurface,
        foreground = palette.onInverse,
        muted = palette.onInverse.copy(alpha = 0.65f),
        highlight = palette.accent,
        onHighlight = palette.onAccent,
        border = palette.border,
      )
    WidgetTone.ACCENT ->
      ToneColors(
        background = palette.accent,
        foreground = palette.onAccent,
        muted = palette.onAccent.copy(alpha = 0.72f),
        highlight = palette.inverseSurface,
        onHighlight = palette.onInverse,
        border = palette.border,
      )
    WidgetTone.SECONDARY ->
      ToneColors(
        background = palette.secondaryAccent,
        foreground = palette.onSecondaryAccent,
        muted = palette.onSecondaryAccent.copy(alpha = 0.72f),
        highlight = palette.accent,
        onHighlight = palette.onAccent,
        border = palette.border,
      )
  }
}

@Composable
fun SwissCanvasBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val palette = tokens.colors

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(palette.canvas)
        .drawBehind {
          val lineColor = palette.gridLine
          val stepPx = 32.dp.toPx()
          when (tokens.gridPattern) {
            GridPattern.SOLID -> Unit
            GridPattern.CROSSHAIR -> {
              val arm = 4.dp.toPx()
              val stroke = 1.dp.toPx()
              var x = stepPx
              while (x < size.width) {
                var y = stepPx
                while (y < size.height) {
                  drawLine(lineColor, Offset(x - arm, y), Offset(x + arm, y), stroke)
                  drawLine(lineColor, Offset(x, y - arm), Offset(x, y + arm), stroke)
                  y += stepPx
                }
                x += stepPx
              }
            }
            GridPattern.DOT_MATRIX -> {
              val dotRadius = 1.3.dp.toPx()
              var x = stepPx / 2f
              while (x < size.width) {
                var y = stepPx / 2f
                while (y < size.height) {
                  drawCircle(lineColor, radius = dotRadius, center = Offset(x, y))
                  y += stepPx
                }
                x += stepPx
              }
            }
            GridPattern.BLUEPRINT -> {
              val stroke = 0.8.dp.toPx()
              var x = 0f
              while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), stroke)
                x += stepPx
              }
              var y = 0f
              while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), stroke)
                y += stepPx
              }
            }
          }
        }
  ) {
    if (!tokens.wallpaperUri.isNullOrBlank()) {
      AsyncImage(
        model = tokens.wallpaperUri,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(tokens.wallpaperOpacity),
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) }),
      )
    }
    content()
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwissCard(
  modifier: Modifier = Modifier,
  tone: WidgetTone = WidgetTone.SURFACE,
  coordinateTag: String? = null,
  contentPadding: PaddingValues = PaddingValues(12.dp),
  onClick: (() -> Unit)? = null,
  onLongClick: (() -> Unit)? = null,
  content: @Composable BoxScope.(ToneColors) -> Unit,
) {
  val tokens = LocalSwissTokens.current
  val toneColors = resolveToneColors(tone)
  val shape = RoundedCornerShape(tokens.cornerRadius)
  val shadowDp = tokens.shadowOffset

  Box(modifier = modifier) {
    if (shadowDp > 0.dp) {
      Box(
        modifier =
          Modifier.matchParentSize()
            .offset(x = shadowDp, y = shadowDp)
            .clip(shape)
            .background(tokens.colors.shadow)
      )
    }

    val surfaceModifier =
      Modifier.fillMaxSize()
        .clip(shape)
        .background(toneColors.background)
        .then(
          if (tokens.borderWidth > 0.dp) {
            Modifier.border(tokens.borderWidth, toneColors.border, shape)
          } else {
            Modifier
          }
        )
        .then(
          if (onClick != null || onLongClick != null) {
            Modifier.combinedClickable(
              onClick = { onClick?.invoke() },
              onLongClick = onLongClick,
            )
          } else {
            Modifier
          }
        )
        .padding(contentPadding)

    Box(modifier = surfaceModifier) {
      content(toneColors)
      if (tokens.showGridCoordinates && !coordinateTag.isNullOrBlank()) {
        Text(
          text = coordinateTag,
          style = MaterialTheme.typography.labelSmall,
          color = toneColors.muted.copy(alpha = 0.7f),
          modifier = Modifier.align(Alignment.TopEnd),
        )
      }
    }
  }
}

@Composable
fun SwissHatchedBar(
  progress: Float,
  fillColor: Color,
  capColor: Color,
  trackColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
  vertical: Boolean = true,
) {
  val clamped = progress.coerceIn(0f, 1f)
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawRect(color = trackColor, size = size)

    // Hatched texture inside track
    val step = 6.dp.toPx()
    var i = -h
    while (i < w + h) {
      drawLine(
        color = borderColor.copy(alpha = 0.14f),
        start = Offset(i, 0f),
        end = Offset(i + h, h),
        strokeWidth = 1.dp.toPx(),
      )
      i += step
    }

    if (vertical) {
      val fillH = h * clamped
      val topY = h - fillH
      if (fillH > 0f) {
        drawRect(color = fillColor, topLeft = Offset(0f, topY), size = Size(w, fillH))
        val capH = 4.dp.toPx().coerceAtMost(fillH)
        drawRect(color = capColor, topLeft = Offset(0f, topY), size = Size(w, capH))
      }
    } else {
      val fillW = w * clamped
      if (fillW > 0f) {
        drawRect(color = fillColor, topLeft = Offset.Zero, size = Size(fillW, h))
        val capW = 4.dp.toPx().coerceAtMost(fillW)
        drawRect(color = capColor, topLeft = Offset(fillW - capW, 0f), size = Size(capW, h))
      }
    }

    drawRect(
      color = borderColor,
      style = Stroke(width = 1.dp.toPx()),
      size = size,
    )
  }
}

@Composable
fun SwissTag(
  text: String,
  backgroundColor: Color,
  contentColor: Color,
  borderColor: Color = Color.Transparent,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(LocalSwissTokens.current.cornerRadius.coerceAtMost(4.dp))
  Box(
    modifier =
      modifier
        .clip(shape)
        .background(backgroundColor)
        .then(
          if (borderColor != Color.Transparent) {
            Modifier.border(1.dp, borderColor, shape)
          } else Modifier
        )
        .padding(horizontal = 6.dp, vertical = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      maxLines = 1,
    )
  }
}

@Composable
fun SwissDiagonalArrowButton(
  onClick: () -> Unit,
  contentDescription: String,
  backgroundColor: Color,
  iconColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .clip(CircleShape)
        .background(backgroundColor)
        .border(1.5.dp, borderColor, CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
      contentDescription = contentDescription,
      tint = iconColor,
      modifier = Modifier.size(18.dp).rotate(-45f),
    )
  }
}

@Composable
fun SwissDashedBox(
  color: Color,
  cornerRadius: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(cornerRadius))
        .drawBehind {
          drawRoundRect(
            color = color,
            style =
              Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
              ),
          )
        }
        .clickable(onClick = onClick)
        .padding(16.dp),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

@Composable
fun SwissAppIcon(
  app: InstalledApp,
  appsRepository: LauncherAppsRepository,
  iconStyle: IconStyle,
  foregroundColor: Color,
  surfaceColor: Color,
  borderColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
  indexNumber: Int? = null,
) {
  val tokens = LocalSwissTokens.current
  val shape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(8.dp))

  if (iconStyle == IconStyle.TYPOGRAPHIC) {
    val monogram =
      app.label
        .split(" ", "-", "_")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { app.label.take(2).uppercase() }

    Box(
      modifier =
        modifier
          .size(size)
          .clip(shape)
          .background(surfaceColor)
          .border(1.5.dp, borderColor, shape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = monogram,
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (size.value * 0.36f).sp,
        color = foregroundColor,
      )
    }
    return
  }

  val iconBitmap: ImageBitmap? by
    produceState<ImageBitmap?>(initialValue = null, key1 = app.key) {
      value = appsRepository.loadAppIcon(app.packageName, app.activityName)
    }

  val colorFilter =
    if (iconStyle == IconStyle.MONOCHROME) {
      ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    } else null

  Box(
    modifier =
      modifier
        .size(size)
        .clip(shape)
        .then(
          if (iconStyle == IconStyle.FRAMED) {
            Modifier.background(surfaceColor).border(1.5.dp, borderColor, shape).padding(4.dp)
          } else Modifier
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (iconBitmap != null) {
      Image(
        bitmap = iconBitmap!!,
        contentDescription = app.label,
        colorFilter = colorFilter,
        modifier = Modifier.fillMaxSize().clip(shape),
      )
    } else {
      Box(
        modifier = Modifier.fillMaxSize().background(accentColor.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = app.label.take(1).uppercase(),
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          color = foregroundColor,
        )
      }
    }

    if (iconStyle == IconStyle.FRAMED && indexNumber != null) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .background(borderColor)
            .padding(horizontal = 2.dp),
      ) {
        Text(
          text = indexNumber.toString().padStart(2, '0'),
          fontFamily = JetBrainsMonoFamily,
          fontSize = 8.sp,
          color = surfaceColor,
        )
      }
    }
  }
}
