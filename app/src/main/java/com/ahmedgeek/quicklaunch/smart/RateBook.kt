package com.ahmedgeek.quicklaunch.smart

import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode

internal const val DAY_MS = 86_400_000L

internal data class RateBook(
    val base: String,
    val rates: Map<String, BigDecimal>,
    val updatedAt: Long,
    val fetchedAt: Long,
    val nextUpdate: Long,
) {
    fun isStale(now: Long): Boolean = now >= updatedAt + DAY_MS

    fun convert(query: CurrencyQueries.Query): BigDecimal? {
        val sourceRate = rates[query.source] ?: return null
        val targetRate = rates[query.target] ?: return null
        return query.amount.multiply(targetRate)
            .divide(sourceRate, CurrencyQueries.fractionDigits(query.target), RoundingMode.HALF_UP)
    }

    fun needsRefresh(now: Long): Boolean = now < fetchedAt || now - fetchedAt >= DAY_MS ||
        (now >= nextUpdate && nextUpdate > fetchedAt)

    fun encodeCache(raw: String): String =
        JSONObject().put("schema", 1).put("fetchedAt", fetchedAt).put("dataset", raw).toString()

    companion object {
        fun decodeCache(raw: String, now: Long): RateBook {
            val payload = JSONObject(raw)
            require(payload.getInt("schema") == 1)
            return decode(payload.getString("dataset"), payload.getLong("fetchedAt"), now)
        }

        const val PROVIDER = "https://www.exchangerate-api.com"
        const val ENDPOINT = "https://open.er-api.com/v6/latest/USD"
        const val MAX_BYTES = 65_536
        private val nonFiat = setOf("CLF", "XDR", "XAU", "XAG", "XPT", "XPD", "BTC", "ETH", "XBT")
        private val currencyCode = Regex("[A-Z]{3}")

        fun decode(raw: String, fetchedAt: Long, now: Long): RateBook {
            val payload = JSONObject(raw)
            require(payload.getString("result") == "success" && payload.getString("provider") == PROVIDER)
            val base = payload.getString("base_code")
            require(base == "USD")
            val updated = Math.multiplyExact(payload.getLong("time_last_update_unix"), 1_000)
            val next = Math.multiplyExact(payload.getLong("time_next_update_unix"), 1_000)
            require(updated >= 1_577_836_800_000L && updated <= now + 300_000)
            require(next > updated && next <= updated + 2 * DAY_MS)
            require(fetchedAt >= updated - 300_000 && fetchedAt <= now + 300_000)
            val table = payload.getJSONObject("rates")
            require(table.length() in CurrencyQueries.initialCodes.size..300)
            val rates = buildMap {
                for (code in table.keys()) {
                    require(currencyCode.matches(code))
                    val token = table.get(code)
                    require(token is Number)
                    val rate = token.toString().toBigDecimal()
                    require(rate.signum() > 0 && rate.precision() <= 34 && rate.scale() in -12..18)
                    if (code !in nonFiat) {
                        put(code, rate)
                    }
                }
            }
            require(rates.keys.containsAll(CurrencyQueries.initialCodes))
            require(rates.getValue(base).compareTo(BigDecimal.ONE) == 0)
            return RateBook(base, rates, updated, fetchedAt, next)
        }
    }
}
