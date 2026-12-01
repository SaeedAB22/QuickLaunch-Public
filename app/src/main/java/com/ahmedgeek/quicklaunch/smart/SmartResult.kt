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
) {
    companion object {
        private val currencySymbols = "$€£¥₹₩₽₺﷼"

        fun resolve(raw: String, context: Context, store: RateStore, targetOverride: String?): SmartResult? {
            if (raw.isBlank() || raw.none(Char::isDigit)) return null
            Calculator.evaluate(raw)?.let {
                return SmartResult(it, context.getString(R.string.smart_calculator), it)
            }
            if (raw.none { it.isLetter() || it in currencySymbols }) return null
            val parsed = CurrencyQueries.parse(raw, store.defaultCurrency, store.codes) ?: return null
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
                return SmartResult(context.getString(state), source, null, query.target)
            }
            val amount = result.toPlainString()
            val details = if (book.isStale(System.currentTimeMillis())) {
                context.getString(R.string.smart_source_stale, source)
            } else source
            return SmartResult(amount, details, "$amount ${query.target}", query.target)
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
