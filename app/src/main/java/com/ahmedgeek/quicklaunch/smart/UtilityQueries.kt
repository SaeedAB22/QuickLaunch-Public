package com.ahmedgeek.quicklaunch.smart

import java.math.BigDecimal
import java.time.Clock
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.Locale

internal object UtilityQueries {
    data class Conversion(val amount: BigDecimal, val source: Units.UnitDef, val target: Units.UnitDef?)

    private const val NUMBER = "[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)"
    private const val SEP = "(?:\\s+(?:to|in|إلى|الى)\\s+|\\s*[=→]\\s*)"
    private val separator = Regex(SEP, RegexOption.IGNORE_CASE)
    private val quantity = Regex("^($NUMBER)\\s*(.+)$")
    private val part = Regex("($NUMBER)\\s*([\\p{L}]+)")
    private val dualHours = Regex("^ساعتين(?=\\s|$)")
    private val tokens = mapOf("m" to "min")
    private val whitespace = Regex("\\s+")
    private val timerPart = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*([\\p{L}]+)")
    private val timerMarks = Regex("[\\p{M}ـ]")

    fun normalize(raw: String) = normalizeNumbers(raw).trim().replace(whitespace, " ")

    /** Clock intents accept whole seconds in the inclusive range 1–86400. */
    fun timerSeconds(raw: String): Int? {
        if (raw.length !in 1..80) return null
        val normalized = normalize(raw).replace(timerMarks, "")
        val text = when (normalized) {
            "ساعتين", "ساعتان" -> "2 h"
            "ساعتين ونصف", "ساعتان ونصف" -> "2.5 h"
            else -> normalized
        }
        var end = 0
        var total = BigDecimal.ZERO
        var previousScale = BigDecimal.valueOf(Long.MAX_VALUE)
        for (match in timerPart.findAll(text)) {
            if (text.substring(end, match.range.first).any { !it.isWhitespace() }) return null
            val (amount, token) = match.destructured
            val unit = Units.find(tokens[token.lowercase(Locale.ROOT)] ?: token) ?: return null
            if (unit.code != "h" && unit.code != "min" && unit.code != "s") return null
            if (unit.scale >= previousScale) return null
            previousScale = unit.scale
            total += amount.toBigDecimal().multiply(unit.scale)
            end = match.range.last + 1
        }
        if (end != text.length || total < BigDecimal.ONE || total > BigDecimal.valueOf(86400)) return null
        return try { total.intValueExact() } catch (_: ArithmeticException) { null }
    }

    fun conversion(raw: String): Conversion? {
        if (raw.length !in 2..160) return null
        val text = normalize(raw).replaceFirst(dualHours, "2 ساعة")
        val sides = text.split(separator, limit = 2)
        val left = sides[0]
        val target = if (sides.size == 2) Units.find(sides[1]) ?: return null else null
        val single = quantity.matchEntire(left)
        val source = single?.let { Units.find(it.groupValues[2]) }
        if (source != null) {
            val value = single.groupValues[1].toBigDecimalOrNull() ?: return null
            if (target != null && target.dimension != source.dimension) return null
            return Conversion(value, source, target)
        }
        val duration = durationSum(left) ?: return null
        if (target != null && target.dimension != Units.Dimension.DURATION) return null
        return Conversion(duration, Units.id("s")!!, target ?: Units.id("min"))
    }

    private fun durationSum(text: String): BigDecimal? {
        var end = 0
        var count = 0
        var total = BigDecimal.ZERO
        for (match in part.findAll(text)) {
            val gap = text.substring(end, match.range.first).trim()
            if (gap !in setOf("", "+", "-") || (count == 0 && gap.isNotEmpty())) return null
            val token = match.groupValues[2]
            val unit = Units.find(tokens[token.lowercase(Locale.ROOT)] ?: token) ?: return null
            if (unit.dimension != Units.Dimension.DURATION) return null
            val value = match.groupValues[1].toBigDecimalOrNull() ?: return null
            if (value.precision() > 30 || value.scale() > 30) return null
            if (gap.isNotEmpty() && match.groupValues[1].startsWith('-')) return null
            val amount = if (gap == "-") value.negate() else value
            total = total.add(amount.multiply(unit.scale))
            end = match.range.last + 1
            count++
        }
        return total.takeIf { count >= 2 && end == text.length }
    }

    data class Elapsed(val minutes: Long, val overnight: Boolean)
    private val elapsedPattern = Regex("^(\\d{2}:\\d{2})$SEP(\\d{2}:\\d{2})$", RegexOption.IGNORE_CASE)

    fun elapsed(raw: String): Elapsed? {
        val m = elapsedPattern.matchEntire(normalize(raw)) ?: return null
        return try {
            val start = LocalTime.parse(m.groupValues[1])
            val end = LocalTime.parse(m.groupValues[2])
            val minutes = ChronoUnit.MINUTES.between(start, end)
            Elapsed(if (minutes < 0) minutes + 1440 else minutes, minutes < 0)
        } catch (_: DateTimeException) { null }
    }

    enum class DateKind { DATE, WEEKDAY, DAYS }
    data class CalendarResult(val kind: DateKind, val date: LocalDate? = null, val days: Long? = null)

    private const val DATE = "(?:[0-9]{4}-[0-9]{2}-[0-9]{2}|today|tomorrow|yesterday|اليوم|غدا|بكرة|أمس|امس)"
    private val dateOnly = Regex("^$DATE$")
    private val shift = Regex("^($DATE)\\s*([+-])\\s*(\\d{1,6})\\s*(days?|weeks?|months?|years?|يوم|أيام|ايام|أسبوع|اسبوع|أسابيع|اسابيع|شهر|أشهر|اشهر|شهور|سنة|سنوات)$")
    private val between = Regex("^(?:days between |كم يوم بين )($DATE)(?: and | و\\s*)($DATE)$")
    private val subtract = Regex("^($DATE)\\s*-\\s*($DATE)$")
    private val dateRange = Regex("^($DATE)$SEP($DATE)$")
    private val weekday = Regex("^(?:day of |يوم الأسبوع لـ?\\s*)($DATE)$")
    private val until = Regex("^(?:days (?:until|to) |كم يوم (?:إلى|الى) )($DATE)$")

    fun calendar(raw: String, clock: Clock = Clock.systemDefaultZone()): CalendarResult? {
        if (raw.length > 160) return null
        val text = normalize(raw).lowercase(Locale.ROOT)
        val today by lazy { LocalDate.now(clock) }
        fun date(s: String): LocalDate = when (s) {
            "today", "اليوم" -> today
            "tomorrow", "غدا", "بكرة" -> today.plusDays(1)
            "yesterday", "أمس", "امس" -> today.minusDays(1)
            else -> LocalDate.parse(s)
        }
        fun days(from: LocalDate, to: LocalDate) = CalendarResult(DateKind.DAYS, days = ChronoUnit.DAYS.between(from, to))
        return try {
            if (dateOnly.matches(text)) return CalendarResult(DateKind.DATE, date(text))
            shift.matchEntire(text)?.let {
                val (_, rawDate, sign, number, unit) = it.groupValues
                val n = number.toLong() * if (sign == "-") -1 else 1
                val base = date(rawDate)
                val result = when (unit) {
                    "day","days","يوم","أيام","ايام" -> base.plusDays(n)
                    "week","weeks","أسبوع","اسبوع","أسابيع","اسابيع" -> base.plusWeeks(n)
                    "month","months","شهر","أشهر","اشهر","شهور" -> base.plusMonths(n)
                    else -> base.plusYears(n)
                }
                if (result.year !in 1..9999) return null
                return CalendarResult(DateKind.DATE, result)
            }
            (between.matchEntire(text) ?: dateRange.matchEntire(text))?.let { return days(date(it.groupValues[1]), date(it.groupValues[2])) }
            subtract.matchEntire(text)?.let { return days(date(it.groupValues[2]), date(it.groupValues[1])) }
            weekday.matchEntire(text)?.let { return CalendarResult(DateKind.WEEKDAY, date(it.groupValues[1])) }
            until.matchEntire(text)?.let { return days(today, date(it.groupValues[1])) }
            null
        } catch (_: DateTimeException) { null }
    }
}
