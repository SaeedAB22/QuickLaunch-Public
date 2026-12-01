package com.ahmedgeek.quicklaunch.smart

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyQueriesTest {
    @Test fun approvedEnglishAndArabicSyntax() {
        val cases = mapOf(
            "100 USD" to "100 USD SAR", "50 EUR" to "50 EUR SAR", "100 usd" to "100 USD SAR",
            "100 USD to SAR" to "100 USD SAR", "100 USD to EUR" to "100 USD EUR",
            "500 SAR to USD" to "500 SAR USD", "100 USD in SAR" to "100 USD SAR",
            "100 USD → EUR" to "100 USD EUR", "100 USD→EUR" to "100 USD EUR",
            "100 USD SAR" to "100 USD SAR", "100$" to "100 USD SAR", "$100" to "100 USD SAR",
            "€50" to "50 EUR SAR", "100 دولار" to "100 USD SAR", "100 يورو" to "100 EUR SAR",
            "100 دولار بالريال" to "100 USD SAR", "100 دولار إلى ريال" to "100 USD SAR",
            "500 ريال إلى دولار" to "500 SAR USD", "١٠٠ دولار" to "100 USD SAR",
            "  −۱۲٫۵ US Dollars to Japanese yen  " to "-12.5 USD JPY",
            "3 Saudi riyals in Canadian dollars" to "3 SAR CAD", "1 دولار كندي" to "1 CAD SAR",
            "$20 in EUR" to "20 USD EUR",
        )
        for ((input, expected) in cases) {
            val result = CurrencyQueries.parse(input, "SAR")
            assertEquals(input, expected, result?.let { "${it.amount.toPlainString()} ${it.source} ${it.target}" })
        }
    }

    @Test fun everyProviderCodeIsAcceptedAsSourceAndTarget() {
        assertEquals(164, CurrencyQueries.initialCodes.size)
        for (code in CurrencyQueries.initialCodes) {
            assertEquals(code, CurrencyQueries.parse("1 $code", "SAR")?.source)
            assertEquals(code, CurrencyQueries.parse("1 USD to $code", "SAR")?.target)
        }
    }

    @Test fun defaultAndExplicitTargets() {
        assertEquals("JPY", CurrencyQueries.parse("100 USD", "JPY")?.target)
        assertEquals("EUR", CurrencyQueries.parse("100 USD to EUR", "JPY")?.target)
        assertEquals("USD", CurrencyQueries.parse("10 usd to UsD", "SAR")?.target)
    }

    @Test fun normalSearchesAndAmbiguousAmountsDoNotConvert() {
        for (input in listOf("1Password", "7-Eleven", "3D Calculator", "Currency 100 Converter", "100 US",
            "100 USD to", "100 USD to AAA", "100 BTC", "100 XDR", "1,000 USD", "١٬٠٠٠ USD",
            "1 000 USD", "1.2.3 USD", "USD 100", "100 USD notes", "100", "USD")) {
            assertNull(input, CurrencyQueries.parse(input, "SAR"))
        }
    }
}
