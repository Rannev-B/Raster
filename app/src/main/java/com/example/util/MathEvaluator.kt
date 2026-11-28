package com.example.util

import kotlin.math.roundToLong

object MathEvaluator {
  fun evaluateOrNull(raw: String): String? {
    val expr = raw.replace(" ", "").replace("×", "*").replace("÷", "/")
    if (expr.length < 3) return null
    if (!expr.any { it in "+-*/%" }) return null
    if (expr.any { it !in "0123456789.+-*/%()" }) return null
    return runCatching {
        val parser = Parser(expr)
        val value = parser.parseExpression()
        if (!parser.isAtEnd() || value.isNaN() || value.isInfinite()) return null
        if (value == value.roundToLong().toDouble()) {
          value.roundToLong().toString()
        } else {
          String.format(java.util.Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
        }
      }
      .getOrNull()
  }

  private class Parser(private val input: String) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= input.length

    fun parseExpression(): Double {
      var x = parseTerm()
      while (pos < input.length) {
        when (input[pos]) {
          '+' -> {
            pos++
            x += parseTerm()
          }
          '-' -> {
            pos++
            x -= parseTerm()
          }
          else -> return x
        }
      }
      return x
    }

    private fun parseTerm(): Double {
      var x = parseFactor()
      while (pos < input.length) {
        when (input[pos]) {
          '*' -> {
            pos++
            x *= parseFactor()
          }
          '/' -> {
            pos++
            val denom = parseFactor()
            if (denom == 0.0) throw ArithmeticException("Division by zero")
            x /= denom
          }
          '%' -> {
            pos++
            val mod = parseFactor()
            if (mod == 0.0) throw ArithmeticException("Modulo by zero")
            x %= mod
          }
          else -> return x
        }
      }
      return x
    }

    private fun parseFactor(): Double {
      if (pos < input.length && input[pos] == '+') {
        pos++
        return parseFactor()
      }
      if (pos < input.length && input[pos] == '-') {
        pos++
        return -parseFactor()
      }
      if (pos < input.length && input[pos] == '(') {
        pos++
        val x = parseExpression()
        if (pos >= input.length || input[pos] != ')') {
          throw IllegalArgumentException("Missing closing parenthesis")
        }
        pos++
        return x
      }
      val start = pos
      while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
        pos++
      }
      if (start == pos) throw IllegalArgumentException("Unexpected character")
      return input.substring(start, pos).toDouble()
    }
  }
}
