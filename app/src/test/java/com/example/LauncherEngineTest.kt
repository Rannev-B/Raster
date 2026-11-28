package com.example

import com.example.model.LauncherWidget
import com.example.model.WidgetSpan
import com.example.model.WidgetType
import com.example.model.defaultWidgets
import com.example.ui.widgets.computeBentoPlacements
import com.example.util.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherEngineTest {
  @Test
  fun bentoPacking_hasNoOverlapsAcrossColumnCounts() {
    val widgets = defaultWidgets() + LauncherWidget("extra", WidgetType.FOCUS_TIMER, WidgetSpan.SPAN_1X2)
    for (cols in listOf(2, 3, 4)) {
      val (placements, totalRows) = computeBentoPlacements(widgets, cols)
      assertEquals(widgets.size, placements.size)
      assertTrue(totalRows > 0)

      val occupied = mutableSetOf<Pair<Int, Int>>()
      for (p in placements) {
        assertTrue(p.col >= 0)
        assertTrue(p.col + p.colSpan <= cols)
        assertTrue(p.row + p.rowSpan <= totalRows)
        for (r in p.row until p.row + p.rowSpan) {
          for (c in p.col until p.col + p.colSpan) {
            val cell = c to r
            assertTrue("Overlap at $cell for cols=$cols", occupied.add(cell))
          }
        }
      }
    }
  }

  @Test
  fun mathEvaluator_respectsPrecedenceAndInvalidInputs() {
    assertEquals("34", MathEvaluator.evaluateOrNull("10 + 4 * 6"))
    assertEquals("84", MathEvaluator.evaluateOrNull("(10 + 4) * 6"))
    assertEquals("2.5", MathEvaluator.evaluateOrNull("5 / 2"))
    assertNull(MathEvaluator.evaluateOrNull("chrome"))
    assertNull(MathEvaluator.evaluateOrNull("42/0"))
  }
}
