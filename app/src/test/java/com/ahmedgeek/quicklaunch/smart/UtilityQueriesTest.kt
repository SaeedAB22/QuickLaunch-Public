package com.ahmedgeek.quicklaunch.smart

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class UtilityQueriesTest {
    private fun converted(raw: String): BigDecimal {
        val q = requireNotNull(UtilityQueries.conversion(raw)) { raw }
        return requireNotNull(Units.convert(q.amount, q.source, q.target ?: Units.default(q.source)))
    }

    @Test fun referenceConversions() {
        val cases = mapOf(
            "25 psi to bar" to "1.723689323", "100 bbl to L" to "15898.7294928",
            "10 ft to m" to "3.048", "100 F to C" to "37.7777778", "5 km to mi" to "3.10685596",
            "100 L to US gal" to "26.41720524", "0 C to K" to "273.15", "-40 C to F" to "-40",
            "32 F to C" to "0", "1 GiB to MiB" to "1024", "1 GB to MB" to "1000",
            "12 hours to minutes" to "720", "2h 30m to minutes" to "150",
            "3h + 45m" to "225", "8h - 30m" to "450", "50 gpm to bpm" to "1.19047619048",
            "100 لتر إلى جالون أمريكي" to "26.41720524", "10 متر الى قدم" to "32.80839895",
            "25 درجة مئوية إلى فهرنهايت" to "77", "ساعتين إلى دقائق" to "120",
            "١٢ ساعة إلى دقائق" to "720", "١٠٠ لتر → L" to "100",
            "1 bbl in US gal" to "42", "1 MMSCF = MCF" to "1000",
        )
        for ((query, expected) in cases) {
            assertEquals(query, expected.toDouble(), converted(query).toDouble(), 0.0000001)
        }
    }

    @Test fun roundTripEveryUnitAndDimension() {
        assertEquals(Units.Dimension.entries.toSet(), Units.definitions.map { it.dimension }.toSet())
        for (source in Units.definitions) for (target in Units.compatible(source.dimension)) {
            val start = "12.345".toBigDecimal()
            val forward = Units.convert(start, source, target)!!
            val reverse = Units.convert(forward, target, source)!!
            assertTrue("${source.code} → ${target.code}", (reverse - start).abs() < "1e-20".toBigDecimal())
        }
        assertEquals("kn", Units.find("kn")?.code)
        assertEquals("kN", Units.find("kN")?.code)
    }

    @Test fun invalidAndAmbiguousQueriesStayOutOfUtilities() {
        for (query in listOf("5 gal to L", "1 lb to N", "1 Nm to J", "1 SCF to ft3", "3 psig to bar",
            "1 mW to W", "1 Mb to MB", "1 nm to lb-ft", "1 oz to L", "100 USD to EUR",
            "2+2", "Firefox", "1e30 m to ft", "32 F to nonsense", "300  ft to GB")) {
            assertNull(query, UtilityQueries.conversion(query))
        }
        assertNull(Units.convert("-273.16".toBigDecimal(), Units.id("°C")!!, Units.id("K")!!))
        assertNull(Units.convert("-459.68".toBigDecimal(), Units.id("°F")!!, Units.id("K")!!))
        assertNull(Units.convert("1e40".toBigDecimal(), Units.id("m")!!, Units.id("ft")!!))
        assertEquals("4", Calculator.evaluate("2+2"))
        assertEquals("EUR", CurrencyQueries.parse("100 USD to EUR", "SAR")?.target)
    }

    @Test fun elapsedAndOvernight() {
        assertEquals(UtilityQueries.Elapsed(720, true), UtilityQueries.elapsed("18:00 to 06:00"))
        assertEquals(UtilityQueries.Elapsed(165, true), UtilityQueries.elapsed("22:30 to 01:15"))
        assertEquals(UtilityQueries.Elapsed(720, false), UtilityQueries.elapsed("٠٦:٠٠ إلى ١٨:٠٠"))
        assertNull(UtilityQueries.elapsed("25:00 to 09:00"))
    }

    @Test fun calendarUsesLocalCivilDatesAndCalendarArithmetic() {
        val clock = Clock.fixed(Instant.parse("2026-03-08T07:30:00Z"), ZoneId.of("America/Los_Angeles"))
        assertEquals(LocalDate.parse("2026-03-07"), UtilityQueries.calendar("اليوم", clock)?.date)
        assertEquals(LocalDate.parse("2026-03-09"), UtilityQueries.calendar("today + 2 days", clock)?.date)
        assertEquals(2L, UtilityQueries.calendar("days between 2026-03-07 and 2026-03-09", clock)?.days)
        assertEquals(31L, UtilityQueries.calendar("2026-12-01 to 2027-01-01", clock)?.days)
        assertEquals(LocalDate.parse("2024-02-29"), UtilityQueries.calendar("2024-01-31 + 1 month", clock)?.date)
        assertEquals(LocalDate.parse("2025-02-28"), UtilityQueries.calendar("2024-02-29 + 1 year", clock)?.date)
        assertEquals(UtilityQueries.DateKind.WEEKDAY, UtilityQueries.calendar("day of 2027-01-01", clock)?.kind)
        assertNull(UtilityQueries.calendar("2026-02-29", clock))
        assertNull(UtilityQueries.calendar("03/04/2027", clock))
    }
}
