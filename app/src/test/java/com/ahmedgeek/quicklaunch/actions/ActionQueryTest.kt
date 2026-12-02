package com.ahmedgeek.quicklaunch.actions

import com.ahmedgeek.quicklaunch.actions.ActionQuery.Alarm
import com.ahmedgeek.quicklaunch.actions.ActionQuery.Link
import com.ahmedgeek.quicklaunch.actions.ActionQuery.LinkKind
import com.ahmedgeek.quicklaunch.actions.ActionQuery.Setting
import com.ahmedgeek.quicklaunch.actions.ActionQuery.Timer
import com.ahmedgeek.quicklaunch.smart.Calculator
import com.ahmedgeek.quicklaunch.smart.UtilityQueries
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalTime

class ActionQueryTest {
    @Test fun englishSettingsAliasesAreCaseInsensitiveWholeQueries() {
        val english = listOf("wifi", "bluetooth", "battery", "display", "hotspot", "vpn", "storage", "sound",
            "notifications", "apps", "accessibility", "location", "airplane mode", "date and time", "language")
        for ((index, setting) in Setting.entries.withIndex()) {
            assertEquals(setting, ActionQuery.parse("  ${english[index].uppercase(java.util.Locale.ROOT)}  "))
        }
        assertEquals(Setting.WIFI, ActionQuery.parse("WI  FI"))
        assertEquals(Setting.AIRPLANE, ActionQuery.parse("flight mode"))
        assertEquals(Setting.DATE_TIME, ActionQuery.parse("DATE & TIME"))
        assertNull(ActionQuery.parse("bluetooth manager"))
        assertNull(ActionQuery.parse("youtube wifi"))
    }

    @Test fun linkPrefixesPreservePayloadAndRequireBoundary() {
        assertEquals(Link(LinkKind.GOOGLE, "Kotlin  coroutines"), ActionQuery.parse(" g\tKotlin  coroutines "))
        assertEquals(Link(LinkKind.GOOGLE, "أفضل شاشة OLED"), ActionQuery.parse("G أفضل شاشة OLED"))
        assertEquals(Link(LinkKind.YOUTUBE, "#بودكاست + 100%"), ActionQuery.parse("YT #بودكاست + 100%"))
        assertEquals(Link(LinkKind.YOUTUBE, "podcast"), ActionQuery.parse("yt podcast"))
        assertEquals(Link(LinkKind.MAPS, "مطار الدمام"), ActionQuery.parse("M مطار الدمام"))
        assertEquals(Link(LinkKind.GITHUB, "QuickLaunch"), ActionQuery.parse("gh QuickLaunch"))
        for (raw in listOf("", "   ", "g", "g ", "GitHub", "YouTube", "ytpodcast", "g:Kotlin",
                "45g", "45lb", "التقويم", "https://example.com", "g foo\nbar")) {
            assertNull(raw, ActionQuery.parse(raw))
        }
    }

    @Test fun phoneRejectsAmbiguousNumbersAndPreservesDialFormatting() {
        val wa = Link(LinkKind.WHATSAPP, "966512345678")
        for (raw in listOf("wa +966512345678", "wa 00966512345678", "WA ٠٥١٢٣٤٥٦٧٨", "wa ۰۵۱-۲۳۴-۵۶۷۸")) {
            assertEquals(raw, wa, ActionQuery.parse(raw))
        }
        assertEquals(Link(LinkKind.DIAL, "05 1234-5678"), ActionQuery.parse("TEL ٠٥ ١٢٣٤-٥٦٧٨"))
        assertEquals(Link(LinkKind.DIAL, "+1 (415) 555-0123"), ActionQuery.parse("tel +1 (415) 555-0123"))
        for (raw in listOf("wa 512345678", "wa 055123", "wa 966512345678", "wa +000000000",
                "wa +1234567890123456", "tel 123,45", "tel *123#", "tel 555;123", "tel (123", "tel +++123")) {
            assertNull(raw, ActionQuery.parse(raw))
        }
    }

    @Test fun mailAcceptsOneMailboxAndRejectsHeadersAndInvalidAddresses() {
        assertEquals(Link(LinkKind.MAIL, "test+tag@example.com"), ActionQuery.parse("MAIL test+tag@example.com"))
        assertEquals(Link(LinkKind.MAIL, "test@xn--caf-dma.example"), ActionQuery.parse("mail test@café.example"))
        for (raw in listOf("mail a@b", "mail a@b.example?subject=hi", "mail a@b.example\r\nBcc:x",
                "mail a@@b.example", "mail a..b@example.com", "mail .a@example.com",
                "mail a@example.com,b@example.com", "mail a@-example.com")) {
            assertNull(raw, ActionQuery.parse(raw))
        }
    }

    @Test fun timerRejectsOverflowUnsupportedUnitsAndNonWholeSeconds() {
        val cases = mapOf("timer 15m" to 900, "timer 30s" to 30, "timer 2h" to 7200,
            "timer 2h 30m" to 9000, "timer 1h 20m 15s" to 4815, "timer 1.5 minutes" to 90,
            "T 15 دقيقة" to 900, "t ٣٠ ثانية" to 30, "t ساعتين" to 7200,
            "t ساعتين ونصف" to 9000, "timer 24h" to 86400)
        for ((raw, seconds) in cases) assertEquals(raw, Timer(seconds), ActionQuery.parse(raw))
        for (raw in listOf("timer 0m", "timer 9999999999999999999h", "timer -1m", "timer 1h - 20m",
                "timer 0.1s", "timer 24h 1s", "timer 10ms", "timer 2w", "timer 10", "timer 10m?")) {
            assertNull(raw, ActionQuery.parse(raw))
        }
    }

    @Test fun alarmRecognizesUnambiguousTimesOnly() {
        val cases = mapOf("alarm 06:00" to 6, "alarm 18:30" to 18, "alarm 6am" to 6,
            "alarm 6:30pm" to 18, "A ٦:٠٠" to 6, "a ٦ صباحًا" to 6, "a ٦ مساءً" to 18,
            "alarm 12am" to 0, "alarm 12pm" to 12)
        for ((raw, hour) in cases) assertEquals(raw, Alarm(LocalTime.of(hour, if ("30" in raw) 30 else 0)), ActionQuery.parse(raw))
        for (raw in listOf("alarm 6", "alarm 06:1", "alarm 18pm", "alarm 25:00", "alarm 06:60",
                "alarm 00am", "alarm 1 pm and 2 pm", "alarm tomorrow")) {
            assertNull(raw, ActionQuery.parse(raw))
        }
    }

    @Test fun canonicalShortcutsAndEnglishCompatibilityAliasesAgree() {
        assertEquals(Link(LinkKind.MAPS, "Dammam"), ActionQuery.parse(" m Dammam  "))
        assertEquals(ActionQuery.parse("m Dammam"), ActionQuery.parse("MAPS Dammam"))
        assertEquals(Timer(900), ActionQuery.parse("T 15m"))
        assertEquals(Timer(9000), ActionQuery.parse("t 2h 30m"))
        assertEquals(ActionQuery.parse("t 15m"), ActionQuery.parse("TIMER 15m"))
        assertEquals(Alarm(LocalTime.of(6, 0)), ActionQuery.parse("A 06:00"))
        assertEquals(ActionQuery.parse("a 06:00"), ActionQuery.parse("ALARM 06:00"))
    }

    @Test fun missingSeparatorsOrInvalidPayloadsDoNotProduceActions() {
        for (token in listOf("g", "yt", "m", "gh", "wa", "tel", "mail", "t", "a", "maps", "timer", "alarm")) {
            for (query in listOf(token, "$token ", " $token\t", "$token\u00a0", "${token}:x")) {
                assertNull(query, ActionQuery.parse(query))
            }
        }
        for (query in listOf("a 25:00", "a 06:", "t 0m", "t 2h 3", "wa +966", "tel (123", "mail name@",
            "Telegram", "a06:00", "t15m", "m/Dammam", "ğ Dammam", "g\u0301 Samsung")) {
            assertNull(query, ActionQuery.parse(query))
        }
        assertEquals(Link(LinkKind.YOUTUBE, "بودكاست"), ActionQuery.parse("yt\u00a0بودكاست"))
        assertEquals(Link(LinkKind.GOOGLE, "Samsung"), ActionQuery.parse("g Samsung"))
    }

    @Test fun removedArabicAliasesRemainOrdinaryQueries() {
        val queries = listOf(
            "واي فاي", "الواي فاي", "بلوتوث", "البلوتوث", "البطارية", "بطارية", "الشاشة", "شاشة",
            "نقطة اتصال", "نقطة الاتصال", "شبكة خاصة افتراضية", "التخزين", "تخزين", "الصوت", "صوت",
            "الإشعارات", "إشعارات", "التطبيقات", "تطبيقات", "إمكانية الوصول", "الموقع", "موقع",
            "وضع الطيران", "التاريخ والوقت", "اللغة", "لغة", "قوقل سامسونج", "جوجل سامسونج", "يوتيوب بودكاست",
            "خرائط الدمام", "جيتهاب QuickLaunch", "واتساب ٠٥١٢٣٤٥٦٧٨", "اتصال ٠٥١٢٣٤٥٦٧٨",
            "بريد name@example.com", "مؤقت ساعتين", "منبه ٦ صباحًا",
        )
        for (query in queries) assertNull(query, ActionQuery.parse(query))
    }

    @Test fun actionRoutingPreservesUtilities() {
        for (raw in listOf("45g", "45m", "45lb", "25 psi to bar", "2h 30m", "٢ ساعة")) {
            assertNull(ActionQuery.parse(raw))
            assertNotNull(raw, UtilityQueries.conversion(raw))
        }
        assertNull(ActionQuery.parse("18:00 to 06:00"))
        assertTrue(UtilityQueries.elapsed("18:00 to 06:00")!!.overnight)
        assertNull(ActionQuery.parse("25*4+10"))
        assertEquals("110", Calculator.evaluate("25*4+10"))
        assertNull(ActionQuery.parse("100 USD to SAR"))
    }
}
