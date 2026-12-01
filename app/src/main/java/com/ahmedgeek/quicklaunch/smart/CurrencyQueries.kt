package com.ahmedgeek.quicklaunch.smart

import java.math.BigDecimal
import java.util.Currency
import java.util.Locale

internal object CurrencyQueries {
    // Open Access currencies observed 2026-12-01. CLF (unit of account) and XDR (reserve asset) are excluded.
    val initialCodes = """
        AED AFN ALL AMD ANG AOA ARS AUD AWG AZN BAM BBD BDT BGN BHD BIF BMD BND BOB BRL BSD BTN BWP BYN BZD
        CAD CDF CHF CLP CNH CNY COP CRC CUP CVE CZK DJF DKK DOP DZD EGP ERN ETB EUR FJD FKP FOK GBP GEL GGP
        GHS GIP GMD GNF GTQ GYD HKD HNL HRK HTG HUF IDR ILS IMP INR IQD IRR ISK JEP JMD JOD JPY KES KGS KHR
        KID KMF KRW KWD KYD KZT LAK LBP LKR LRD LSL LYD MAD MDL MGA MKD MMK MNT MOP MRU MUR MVR MWK MXN MYR
        MZN NAD NGN NIO NOK NPR NZD OMR PAB PEN PGK PHP PKR PLN PYG QAR RON RSD RUB RWF SAR SBD SCR SDG SEK SGD
        SHP SLE SLL SOS SRD SSP STN SYP SZL THB TJS TMT TND TOP TRY TTD TVD TWD TZS UAH UGX USD UYU UZS VES
        VND VUV WST XAF XCD XCG XOF XPF YER ZAR ZMW ZWG ZWL
    """.trim().split(Regex("\\s+")).toSet()

    private val amountPattern = Regex("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)")
    private val whitespace = Regex("\\s+")
    private val delimiter = Regex("^(?:to\\s+|in\\s+|→\\s*|إلى\\s+|الى\\s+|بال)")
    private val symbols = mapOf("$" to "USD", "€" to "EUR", "£" to "GBP", "¥" to "JPY",
        "₹" to "INR", "₩" to "KRW", "₽" to "RUB", "₺" to "TRY", "﷼" to "SAR",
        "us$" to "USD", "ca$" to "CAD", "c$" to "CAD", "au$" to "AUD", "a$" to "AUD")
    private val aliases = buildMap {
        for ((code, names) in mapOf(
            "USD" to "dollar|dollars|us dollar|us dollars|american dollar|american dollars|دولار|دولارات|دولار أمريكي|دولار امريكي",
            "EUR" to "euro|euros|يورو|يوروهات",
            "SAR" to "riyal|riyals|saudi riyal|saudi riyals|ريال|ريالات|ريال سعودي|ريالات سعودية",
            "GBP" to "pound|pounds|pound sterling|british pounds|جنيه إسترليني|استرليني|إسترليني",
            "AED" to "dirham|dirhams|درهم|دراهم|درهم إماراتي|درهم اماراتي",
            "EGP" to "egyptian pounds|جنيه|جنيهات|جنيه مصري",
            "KWD" to "kuwaiti dinars|دينار كويتي",
            "JOD" to "دينار أردني",
            "BHD" to "دينار بحريني",
            "QAR" to "ريال قطري",
            "OMR" to "ريال عماني",
            "JPY" to "yen|ين|ين ياباني",
            "CNY" to "yuan|يوان|يوان صيني",
            "INR" to "rupee|rupees|روبية|روبية هندية",
            "CAD" to "canadian dollars|دولار كندي",
            "AUD" to "australian dollars|دولار أسترالي",
            "CHF" to "swiss francs|فرنك سويسري",
            "TRY" to "turkish liras|ليرة|ليرة تركية",
        )) for (name in names.split('|')) put(name, code)
    }

    data class Query(val amount: BigDecimal, val source: String, val target: String)

    fun localizedName(code: String, locale: Locale): String =
        runCatching { Currency.getInstance(code).getDisplayName(locale) }.getOrDefault(code)

    fun searchTerms(code: String): List<String> = listOf(
        code, localizedName(code, Locale.ENGLISH), localizedName(code, Locale.forLanguageTag("ar")),
    ) + aliases.filterValues { it == code }.keys

    private val arabicMarks = Regex("[\\u064B-\\u065F\\u0640]")

    fun searchKey(value: String): String = value.trim().lowercase(Locale.ROOT)
        .replace(arabicMarks, "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')

    fun fractionDigits(code: String): Int = when (code) {
        "CNH", "FOK", "GGP", "IMP", "JEP", "KID", "XCG", "ZWG" -> 2
        else -> runCatching { Currency.getInstance(code).defaultFractionDigits.coerceIn(0, 4) }.getOrDefault(2)
    }

    private val localizedAliases by lazy {
        buildMap {
            for (code in initialCodes.sorted()) {
                for (locale in listOf(Locale.ENGLISH, Locale.forLanguageTag("ar"))) {
                    val name = localizedName(code, locale).lowercase(Locale.ROOT)
                    if (name != code.lowercase(Locale.ROOT)) {
                        putIfAbsent(name, code)
                        if (locale == Locale.ENGLISH) putIfAbsent(name + "s", code)
                    }
                }
            }
        }
    }

    fun parse(raw: String, defaultTarget: String, codes: Set<String> = initialCodes): Query? {
        if (raw.length > 120 || raw.none(Char::isDigit)) return null
        val text = normalizeNumbers(raw).trim().lowercase(Locale.ROOT).replace(whitespace, " ")
        val amountMatch = amountPattern.find(text) ?: return null
        if (amountMatch.value.length > 34) return null
        val amount = amountMatch.value.toBigDecimalOrNull() ?: return null
        val prefix = text.substring(0, amountMatch.range.first).trim()
        val suffix = text.substring(amountMatch.range.last + 1).trim()
        if (prefix.isNotEmpty()) {
            val source = symbols[prefix]?.takeIf(codes::contains) ?: return null
            val target = if (suffix.isEmpty()) defaultTarget else resolve(suffix.replaceFirst(delimiter, ""), codes)
            return target?.takeIf(codes::contains)?.let { Query(amount, source, it) }
        }
        if (suffix.isEmpty()) return null
        resolve(suffix, codes)?.let { return Query(amount, it, defaultTarget) }
        for (index in suffix.indices.reversed()) {
            if (index == 0 || suffix[index] !in " →") continue
            val source = resolve(suffix.substring(0, index).trimEnd(), codes) ?: continue
            val target = resolve(suffix.substring(index).trimStart().replaceFirst(delimiter, ""), codes) ?: continue
            return Query(amount, source, target)
        }
        return null
    }

    private fun resolve(value: String, codes: Set<String>): String? {
        val iso = value.uppercase(Locale.ROOT)
        if (iso in codes) return iso
        val code = symbols[value] ?: aliases[value] ?: aliases[value.removePrefix("ال")]
            ?: localizedAliases[value]
        return code?.takeIf(codes::contains)
    }
}
