package com.ahmedgeek.quicklaunch.smart

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class RateBookTest {
    private val updated = 1_790_000_000_000L
    private val fetched = updated + 60_000L

    private fun fixture(): JSONObject {
        val rates = JSONObject()
        for (code in CurrencyQueries.initialCodes) rates.put(code, 1)
        rates.put("SAR", BigDecimal("3.75"))
        rates.put("EUR", BigDecimal("0.8"))
        rates.put("JPY", 150)
        rates.put("KWD", BigDecimal("0.306"))
        rates.put("CLF", BigDecimal("0.023"))
        rates.put("XDR", BigDecimal("0.72"))
        return JSONObject().put("result", "success").put("provider", RateBook.PROVIDER)
            .put("base_code", "USD").put("time_last_update_unix", updated / 1000)
            .put("time_next_update_unix", (updated + DAY_MS) / 1000).put("rates", rates)
    }

    @Test fun decimalCrossRatesAndMinorUnits() {
        val book = RateBook.decode(fixture().toString(), fetched, fetched)
        val conversions = mapOf(
            "100 USD SAR" to "375.00", "500 SAR USD" to "133.33",
            "50 EUR SAR" to "234.38", "0.01 EUR JPY" to "2",
            "1 EUR KWD" to "0.383", "0.125 USD USD" to "0.13", "-0.125 USD USD" to "-0.13",
        )
        for ((input, expected) in conversions) {
            val query = requireNotNull(CurrencyQueries.parse(input, "SAR"))
            assertEquals(input, expected, book.convert(query)?.toPlainString())
        }
        assertEquals(CurrencyQueries.initialCodes, book.rates.keys)
    }

    @Test fun freshnessAndOfflineCacheRoundTrip() {
        val original = RateBook.decode(fixture().toString(), fetched, fetched)
        assertFalse(original.isStale(updated + DAY_MS - 1))
        assertFalse(original.needsRefresh(fetched))
        assertTrue(original.needsRefresh(fetched - 1))
        assertTrue(original.isStale(updated + DAY_MS))
        assertTrue(original.needsRefresh(updated + DAY_MS))
        val saved = original.encodeCache(fixture().toString())
        val offline = RateBook.decodeCache(saved, fetched + 2 * DAY_MS)
        assertEquals(original, offline)
        val query = requireNotNull(CurrencyQueries.parse("100 USD", "SAR"))
        assertEquals("375.00", offline.convert(query)?.toPlainString())
        assertThrows(Exception::class.java) { RateBook.decodeCache(saved.dropLast(1), fetched) }
        assertThrows(Exception::class.java) { RateBook.decodeCache("""{"schema":0}""", fetched) }
    }

    @Test fun rejectsInvalidOrIncompleteProviderData() {
        val failures = listOf(
            fixture().put("result", "error"), fixture().put("provider", "unknown"),
            fixture().put("base_code", "EUR"), fixture().put("time_last_update_unix", Long.MAX_VALUE),
            fixture().put("time_next_update_unix", 0),
            fixture().apply { getJSONObject("rates").remove("SAR") },
            fixture().apply { getJSONObject("rates").put("USD", 2) },
            fixture().apply { getJSONObject("rates").put("EUR", 0) },
            fixture().apply { getJSONObject("rates").put("EUR", "0.8") },
            fixture().apply { getJSONObject("rates").put("EUR", -2) },
            fixture().apply { getJSONObject("rates").put("EU", 2) },
        )
        for (invalid in failures) {
            assertThrows(Exception::class.java) { RateBook.decode(invalid.toString(), fetched, fetched) }
        }
        assertThrows(Exception::class.java) { RateBook.decode("not json", fetched, fetched) }
    }
}
