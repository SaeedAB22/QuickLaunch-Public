package com.ahmedgeek.quicklaunch.smart

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.text.BidiFormatter
import androidx.core.text.TextDirectionHeuristicsCompat
import com.ahmedgeek.quicklaunch.R

internal data class SmartResult(
    val label: String,
    val details: String,
    val copy: String?,
    val targetCode: String? = null,
    val unitDimension: Units.Dimension? = null,
    val icon: Int = R.drawable.ic_smart_calculator,
    val actionIntents: List<Intent> = emptyList(),
    val appSearchPayload: String? = null,
) {
    val canExecute: Boolean get() = copy != null || actionIntents.isNotEmpty()

    companion object {
        private val currencySymbols = "$€£¥₹₩₽₺﷼"

        fun resolve(
            raw: String, context: Context, store: RateStore, targetOverride: String?,
            preferredUnit: (Units.Dimension) -> String?,
        ): SmartResult? {
            if (raw.isBlank() || raw.length > 160) return null
            if (raw.any(Char::isLetter) || raw.contains(':') || raw.count { it == '-' } >= 2) {
                temporal(raw, context)?.let { return it }
            }
            if (raw.none(Char::isDigit)) return null
            Calculator.evaluate(raw)?.let {
                return SmartResult(it, context.getString(R.string.smart_calculator), it)
            }
            if (raw.none { it.isLetter() || it in currencySymbols || it in "°²³℃℉" }) return null
            val parsed = CurrencyQueries.parse(raw, store.defaultCurrency, store.codes)
                ?: return conversion(raw, context, targetOverride, preferredUnit)
            val query = if (targetOverride != null && targetOverride in store.codes) {
                parsed.copy(target = targetOverride)
            } else parsed
            val source = ltr(query.amount.stripTrailingZeros().toPlainString() + " " + query.source)
            val book = store.book
            val result = book?.convert(query)
            if (book == null || result == null) {
                val state = when {
                    !store.isOnline() -> R.string.smart_offline_unavailable
                    store.status == RateStore.Status.QUEUED || store.status == RateStore.Status.UPDATING -> R.string.smart_loading
                    else -> R.string.smart_unavailable
                }
                return SmartResult(context.getString(state), source, null, query.target, icon = R.drawable.ic_smart_currency)
            }
            val amount = result.toPlainString()
            val details = if (book.isStale(System.currentTimeMillis())) {
                context.getString(R.string.smart_source_stale, source)
            } else source
            return SmartResult(amount, details, "$amount ${query.target}", query.target, icon = R.drawable.ic_smart_currency)
        }

        private fun temporal(raw: String, context: Context): SmartResult? {
            val elapsed = UtilityQueries.elapsed(raw)
            if (elapsed != null) {
                val value = context.getString(R.string.smart_elapsed, elapsed.minutes / 60, elapsed.minutes % 60)
                val details = context.getString(if (elapsed.overnight) R.string.smart_overnight else R.string.smart_duration)
                return SmartResult(value, details, value, icon = R.drawable.ic_smart_duration)
            }
            val result = UtilityQueries.calendar(raw) ?: return null
            val locale = context.resources.configuration.locales[0]
            val value = when (result.kind) {
                UtilityQueries.DateKind.DATE -> result.date.toString()
                UtilityQueries.DateKind.WEEKDAY -> result.date!!.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
                UtilityQueries.DateKind.DAYS -> context.resources.getQuantityString(
                    R.plurals.smart_days, kotlin.math.abs(result.days!!).toInt(), result.days,
                )
            }
            val details = result.date?.let {
                if (result.kind == UtilityQueries.DateKind.DATE) it.format(
                    java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM).withLocale(locale)
                ) else it.toString()
            } ?: context.getString(R.string.smart_calendar)
            return SmartResult(value, details, value, icon = R.drawable.ic_smart_calendar)
        }

        private fun conversion(
            raw: String, context: Context, override: String?, preferred: (Units.Dimension) -> String?,
        ): SmartResult? {
            val query = UtilityQueries.conversion(raw) ?: return null
            val dimension = query.source.dimension
            val target = Units.id(override.orEmpty())?.takeIf { it.dimension == dimension }
                ?: query.target ?: Units.id(preferred(dimension).orEmpty())?.takeIf { it.dimension == dimension }
                ?: Units.default(query.source)
            val amount = Units.convert(query.amount, query.source, target)?.let(Units::format) ?: return null
            val duration = dimension == Units.Dimension.DURATION
            val details = if (duration) context.getString(R.string.smart_duration)
                else ltr("${Units.format(query.amount)} ${query.source.code}")
            return SmartResult(amount, details, "$amount ${target.code}", target.code, dimension,
                if (duration) R.drawable.ic_smart_duration else R.drawable.ic_smart_units)
        }

        private fun ltr(text: String): String = BidiFormatter.getInstance().unicodeWrap(text, TextDirectionHeuristicsCompat.LTR)

        fun openAttribution(context: Context) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RateBook.PROVIDER))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: android.content.ActivityNotFoundException) {
                android.widget.Toast.makeText(context, RateBook.PROVIDER, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}
