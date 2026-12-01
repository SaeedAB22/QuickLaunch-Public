package com.ahmedgeek.quicklaunch.smart

import java.math.BigDecimal
import java.math.MathContext

internal fun normalizeNumbers(input: String): String = buildString(input.length) {
    for (c in input) append(when (c) {
        in '٠'..'٩' -> '0' + (c - '٠')
        in '۰'..'۹' -> '0' + (c - '۰')
        '٫' -> '.'
        '−', '﹣', '－' -> '-'
        '×', '∙' -> '*'
        '÷', '∕' -> '/'
        '\u200e', '\u200f', '\u061c' -> continue
        else -> if (c.isWhitespace()) ' ' else c
    })
}

internal object Calculator {
    private val math = MathContext.DECIMAL128
    private const val MAX_LENGTH = 160

    fun evaluate(raw: String): String? {
        if (raw.length > MAX_LENGTH || raw.none { it in "+-−﹣－*×∙/÷∕(" }) return null
        val input = normalizeNumbers(raw)
        if (input.any { it !in "0123456789. +-*/()" }) return null
        return try {
            Parser(input).parse().stripTrailingZeros().toPlainString()
        } catch (_: ArithmeticException) {
            null
        } catch (_: InvalidExpression) {
            null
        }
    }

    private class InvalidExpression : RuntimeException()

    private class Parser(private val input: String) {
        private var position = 0

        fun parse(): BigDecimal {
            val value = expression(0)
            spaces()
            if (position != input.length) throw InvalidExpression()
            return value
        }

        private fun expression(depth: Int): BigDecimal {
            var left = term(depth)
            while (true) {
                left = when {
                    take('+') -> left.add(term(depth), math)
                    take('-') -> left.subtract(term(depth), math)
                    else -> return left
                }
            }
        }

        private fun term(depth: Int): BigDecimal {
            var left = operand(depth)
            while (true) {
                left = when {
                    take('*') -> left.multiply(operand(depth), math)
                    take('/') -> left.divide(operand(depth), math)
                    else -> return left
                }
            }
        }

        private fun operand(depth: Int): BigDecimal {
            if (depth > 24) throw InvalidExpression()
            return when {
                take('+') -> operand(depth + 1)
                take('-') -> operand(depth + 1).negate(math)
                take('(') -> expression(depth + 1).also { if (!take(')')) throw InvalidExpression() }
                else -> number()
            }
        }

        private fun number(): BigDecimal {
            spaces()
            val start = position
            while (position < input.length && (input[position] in '0'..'9' || input[position] == '.')) position++
            val token = input.substring(start, position)
            if (token.length > 34 || token.endsWith('.')) throw InvalidExpression()
            return token.toBigDecimalOrNull() ?: throw InvalidExpression()
        }

        private fun take(char: Char): Boolean {
            spaces()
            if (input.getOrNull(position) != char) return false
            position++
            return true
        }

        private fun spaces() {
            while (input.getOrNull(position) == ' ') position++
        }
    }
}
