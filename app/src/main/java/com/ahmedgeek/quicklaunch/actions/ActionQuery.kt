package com.ahmedgeek.quicklaunch.actions

import com.ahmedgeek.quicklaunch.smart.UtilityQueries
import com.ahmedgeek.quicklaunch.smart.normalizeNumbers
import java.net.IDN
import java.time.LocalTime
import java.util.Locale

internal sealed interface ActionQuery {
    enum class LinkKind { GOOGLE, YOUTUBE, MAPS, GITHUB, WHATSAPP, DIAL, MAIL }
    enum class Setting : ActionQuery {
        WIFI, BLUETOOTH, BATTERY, DISPLAY, HOTSPOT, VPN, STORAGE, SOUND, NOTIFICATIONS,
        APPS, ACCESSIBILITY, LOCATION, AIRPLANE, DATE_TIME, LANGUAGE,
    }

    data class Link(val kind: LinkKind, val payload: String) : ActionQuery
    data class Timer(val seconds: Int) : ActionQuery
    data class Alarm(val time: LocalTime) : ActionQuery

    companion object {
        private val spaces = Regex("[\\s\\p{Zs}]+")
        private val marks = Regex("[\\p{M}ـ]")
        private val commands = mapOf(
            "g" to LinkKind.GOOGLE,
            "yt" to LinkKind.YOUTUBE,
            "m" to LinkKind.MAPS, "maps" to LinkKind.MAPS,
            "gh" to LinkKind.GITHUB,
            "wa" to LinkKind.WHATSAPP,
            "tel" to LinkKind.DIAL,
            "mail" to LinkKind.MAIL,
        )
        private val settings = buildMap {
            fun aliases(setting: Setting, vararg names: String) = names.forEach { put(it, setting) }
            aliases(Setting.WIFI, "wifi", "wi-fi", "wi fi")
            aliases(Setting.BLUETOOTH, "bluetooth")
            aliases(Setting.BATTERY, "battery")
            aliases(Setting.DISPLAY, "display", "screen")
            aliases(Setting.HOTSPOT, "hotspot", "mobile hotspot")
            aliases(Setting.VPN, "vpn")
            aliases(Setting.STORAGE, "storage")
            aliases(Setting.SOUND, "sound")
            aliases(Setting.NOTIFICATIONS, "notifications")
            aliases(Setting.APPS, "apps", "applications")
            aliases(Setting.ACCESSIBILITY, "accessibility")
            aliases(Setting.LOCATION, "location")
            aliases(Setting.AIRPLANE, "airplane mode", "flight mode")
            aliases(Setting.DATE_TIME, "date and time", "date & time")
            aliases(Setting.LANGUAGE, "language", "system language")
        }
        private val phone = Regex("""\+?(?:[0-9]+|\([0-9]+\))(?:[ -](?:[0-9]+|\([0-9]+\)))*""")
        private val international = Regex("[1-9][0-9]{6,14}")
        private val saudiMobile = Regex("05[0-9]{8}")
        private val localMail = Regex("[a-zA-Z0-9.!#\$%&'*+/=?^_`{|}~-]{1,64}")
        private val domainLabel = Regex("[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?")
        private val clock = Regex("""([0-9]{1,2})(?::([0-9]{2}))?\s*(am|pm|صباحا|مساء)?""")

        fun parse(raw: String): ActionQuery? {
            if (raw.length !in 1..1024 || raw.any { it.isISOControl() && it != '\t' }) return null
            val text = raw.trim()
            if (text.length <= 48) {
                settings[text.lowercase(Locale.ROOT).replace(spaces, " ")]?.let { return it }
            }
            val boundary = text.indexOfFirst(Char::isWhitespace)
            if (boundary < 1) return null
            val prefix = text.substring(0, boundary).lowercase(Locale.ROOT)
            val payload = text.substring(boundary).trim()
            if (payload.isEmpty()) return null
            return when (prefix) {
                "t", "timer" -> UtilityQueries.timerSeconds(payload)?.let(::Timer)
                "a", "alarm" -> alarmTime(payload)?.let(::Alarm)
                else -> {
                    val kind = commands[prefix] ?: return null
                    val validated = when (kind) {
                        LinkKind.WHATSAPP -> phoneNumber(payload, whatsapp = true)
                        LinkKind.DIAL -> phoneNumber(payload, whatsapp = false)
                        LinkKind.MAIL -> mailbox(payload)
                        else -> payload
                    }
                    validated?.let { Link(kind, it) }
                }
            }
        }

        private fun phoneNumber(raw: String, whatsapp: Boolean): String? {
            if (raw.length > 40) return null
            val display = normalizeNumbers(raw)
            if (!phone.matches(display)) return null
            val digits = display.filter { it in '0'..'9' }
            val explicit = display.startsWith('+') || display.startsWith("00")
            val national = if (display.startsWith("00")) digits.drop(2) else digits
            if (explicit && !international.matches(national)) return null
            if (!explicit && digits.length !in 3..15) return null
            if (!whatsapp) return display
            return when {
                explicit -> national
                saudiMobile.matches(digits) -> "966" + digits.drop(1)
                else -> null
            }
        }

        private fun mailbox(raw: String): String? {
            if (raw.length > 254 || raw.count { it == '@' } != 1) return null
            val local = raw.substringBefore('@')
            if (!localMail.matches(local) || local.startsWith('.') || local.endsWith('.') || ".." in local) return null
            val domain = try {
                IDN.toASCII(raw.substringAfter('@'), IDN.USE_STD3_ASCII_RULES)
            } catch (_: IllegalArgumentException) { return null }
            val parts = domain.split('.')
            if (parts.size < 2 || parts.any { !domainLabel.matches(it) } || parts.last().none(Char::isLetter)) return null
            return "$local@$domain".takeIf { it.length <= 254 }
        }

        private fun alarmTime(raw: String): LocalTime? {
            val text = normalizeNumbers(raw).lowercase(Locale.ROOT).replace(marks, "")
                .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ؤ', 'و').replace(spaces, " ")
            val match = clock.matchEntire(text) ?: return null
            val (_, hour, minute, period) = match.groupValues
            val h = hour.toInt()
            val m = minute.toIntOrNull() ?: 0
            if (m !in 0..59) return null
            val normalized = when (period) {
                "" -> h.takeIf { minute.isNotEmpty() && h in 0..23 }
                "am", "صباحا" -> (h % 12).takeIf { h in 1..12 }
                else -> (h % 12 + 12).takeIf { h in 1..12 }
            } ?: return null
            return LocalTime.of(normalized, m)
        }
    }
}
