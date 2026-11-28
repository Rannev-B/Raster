package com.example.ui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.LauncherWidget
import kotlin.math.min
import kotlin.math.roundToInt

data class BentoPlacement(
  val widget: LauncherWidget,
  val col: Int,
  val row: Int,
  val colSpan: Int,
  val rowSpan: Int,
) {
  val coordinateTag: String
    get() {
      val colLetter = ('A' + col)
      val rowNum = row + 1
      return "$colLetter$rowNum"
    }
}

fun computeBentoPlacements(
  widgets: List<LauncherWidget>,
  columns: Int,
): Pair<List<BentoPlacement>, Int> {
  val safeCols = columns.coerceAtLeast(1)
  val occupied = mutableListOf<BooleanArray>()

  fun ensureRows(neededRows: Int) {
    while (occupied.size < neededRows) {
      occupied.add(BooleanArray(safeCols))
    }
  }

  fun canFit(col: Int, row: Int, cSpan: Int, rSpan: Int): Boolean {
    if (col + cSpan > safeCols) return false
    ensureRows(row + rSpan)
    for (r in row until row + rSpan) {
      for (c in col until col + cSpan) {
        if (occupied[r][c]) return false
      }
    }
    return true
  }

  fun occupy(col: Int, row: Int, cSpan: Int, rSpan: Int) {
    ensureRows(row + rSpan)
    for (r in row until row + rSpan) {
      for (c in col until col + cSpan) {
        occupied[r][c] = true
      }
    }
  }

  val placements = mutableListOf<BentoPlacement>()
  for (widget in widgets) {
    val cSpan = min(widget.span.cols, safeCols)
    val rSpan = widget.span.rows
    var placed = false
    var r = 0
    while (!placed) {
      for (c in 0 until safeCols) {
        if (canFit(c, r, cSpan, rSpan)) {
          occupy(c, r, cSpan, rSpan)
          placements.add(BentoPlacement(widget, c, r, cSpan, rSpan))
          placed = true
          break
        }
      }
      r++
    }
  }

  val totalRows =
    placements.maxOfOrNull { it.row + it.rowSpan } ?: 0
  return placements to totalRows
}

@Composable
fun BentoGridLayout(
  placements: List<BentoPlacement>,
  columns: Int,
  totalRows: Int,
  gap: Dp = 10.dp,
  cellAspectRatio: Float = 0.92f, // slightly taller than square for editorial balance
  modifier: Modifier = Modifier,
  itemContent: @Composable (BentoPlacement) -> Unit,
) {
  Layout(
    content = {
      placements.forEach { placement -> itemContent(placement) }
    },
    modifier = modifier,
  ) { measurables, constraints ->
    val safeCols = columns.coerceAtLeast(1)
    val gapPx = gap.roundToPx()
    val totalWidth = constraints.maxWidth
    val cellWidth =
      ((totalWidth - gapPx * (safeCols - 1)).coerceAtLeast(0)) / safeCols.toFloat()
    val cellHeight = (cellWidth / cellAspectRatio).roundToInt().coerceAtLeast(120)

    val placeables =
      measurables.mapIndexed { index, measurable ->
        val p = placements[index]
        val w = (cellWidth * p.colSpan + gapPx * (p.colSpan - 1)).roundToInt().coerceAtLeast(1)
        val h = (cellHeight * p.rowSpan + gapPx * (p.rowSpan - 1)).coerceAtLeast(1)
        measurable.measure(Constraints.fixed(w, h))
      }

    val totalHeight =
      if (totalRows <= 0) 0
      else totalRows * cellHeight + (totalRows - 1) * gapPx

    layout(totalWidth, totalHeight) {
      placeables.forEachIndexed { index, placeable ->
        val p = placements[index]
        val x = (p.col * (cellWidth + gapPx)).roundToInt()
        val y = p.row * (cellHeight + gapPx)
        placeable.placeRelative(x, y)
      }
    }
  }
}
