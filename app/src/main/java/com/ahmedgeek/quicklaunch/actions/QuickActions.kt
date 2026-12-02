package com.ahmedgeek.quicklaunch.actions

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.icu.text.ListFormatter
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.Settings
import com.ahmedgeek.quicklaunch.R
import com.ahmedgeek.quicklaunch.actions.ActionQuery.LinkKind
import com.ahmedgeek.quicklaunch.actions.ActionQuery.Setting
import com.ahmedgeek.quicklaunch.smart.SmartResult
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle

/** Presentation and dispatch for parsed, explicitly confirmed actions. */
internal object QuickActions {
    internal data class Destination(val label: Int, val intent: Intent)

    fun resolve(context: Context, raw: String): SmartResult? {
        val query = ActionQuery.parse(raw) ?: return null
        if (query is Setting) {
            val destination = settingsDestination(query) { intent ->
                val handler = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                    .map { it.activityInfo }
                    .firstOrNull { info ->
                        info.exported && info.applicationInfo.flags and
                            (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 &&
                            (info.permission == null || context.checkSelfPermission(info.permission) == PackageManager.PERMISSION_GRANTED)
                    }
                if (handler != null) intent.component = ComponentName(handler.packageName, handler.name)
                handler != null
            } ?: return null
            return result(context, destination.label, "", R.drawable.ic_action_settings, listOf(destination.intent))
        }
        if (query is ActionQuery.Link) {
            val label = when (query.kind) {
                LinkKind.GOOGLE -> R.string.action_google
                LinkKind.YOUTUBE -> R.string.action_youtube
                LinkKind.MAPS -> R.string.action_maps
                LinkKind.GITHUB -> R.string.action_github
                LinkKind.WHATSAPP -> R.string.action_whatsapp
                LinkKind.DIAL -> R.string.action_dial
                LinkKind.MAIL -> R.string.action_mail
            }
            val detail = if (query.kind == LinkKind.WHATSAPP) "+${query.payload}" else query.payload
            val appSearchPayload = when (query.kind) {
                LinkKind.GOOGLE, LinkKind.YOUTUBE, LinkKind.MAPS, LinkKind.GITHUB -> query.payload
                LinkKind.WHATSAPP, LinkKind.DIAL, LinkKind.MAIL -> null
            }
            return SmartResult(context.getString(label), detail, copy = null, icon = R.drawable.ic_link,
                actionIntents = intents(query), appSearchPayload = appSearchPayload)
        }
        val locale = context.resources.configuration.locales[0]
        return when (query) {
            is ActionQuery.Timer -> {
                val pieces = listOf(
                    R.plurals.action_hours to query.seconds / 3600,
                    R.plurals.action_minutes to query.seconds % 3600 / 60,
                    R.plurals.action_seconds to query.seconds % 60,
                ).filter { it.second > 0 }.map { (id, n) -> context.resources.getQuantityString(id, n, n) }
                result(context, R.string.action_timer, ListFormatter.getInstance(locale).format(pieces),
                    R.drawable.ic_smart_duration, intents(query))
            }
            is ActionQuery.Alarm -> {
                val format = DateTimeFormatter.ofPattern("HH:mm", locale).withDecimalStyle(DecimalStyle.of(locale))
                result(context, R.string.action_alarm, query.time.format(format), R.drawable.ic_smart_duration, intents(query))
            }
            else -> null
        }
    }

    private fun result(context: Context, label: Int, detail: String, icon: Int, intents: List<Intent>) =
        SmartResult(context.getString(label), detail, copy = null, icon = icon, actionIntents = intents)

    internal fun settingsDestination(setting: Setting, available: (Intent) -> Boolean): Destination? {
        val candidates = when (setting) {
            Setting.WIFI -> listOf(R.string.action_wifi to Settings.ACTION_WIFI_SETTINGS)
            Setting.BLUETOOTH -> listOf(R.string.action_bluetooth to Settings.ACTION_BLUETOOTH_SETTINGS)
            Setting.BATTERY -> listOf(R.string.action_battery to Intent.ACTION_POWER_USAGE_SUMMARY,
                R.string.action_battery_saver to Settings.ACTION_BATTERY_SAVER_SETTINGS)
            Setting.DISPLAY -> listOf(R.string.action_display to Settings.ACTION_DISPLAY_SETTINGS)
            Setting.HOTSPOT -> listOf(R.string.action_network to Settings.ACTION_WIRELESS_SETTINGS)
            Setting.VPN -> listOf(R.string.action_vpn to Settings.ACTION_VPN_SETTINGS)
            Setting.STORAGE -> listOf(R.string.action_storage to Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            Setting.SOUND -> listOf(R.string.action_sound to Settings.ACTION_SOUND_SETTINGS)
            Setting.NOTIFICATIONS -> buildList {
                if (Build.VERSION.SDK_INT >= 33) add(R.string.action_notifications to Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS)
                add(R.string.action_apps to Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
            }
            Setting.APPS -> listOf(R.string.action_apps to Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,
                R.string.action_apps to Settings.ACTION_APPLICATION_SETTINGS)
            Setting.ACCESSIBILITY -> listOf(R.string.action_accessibility to Settings.ACTION_ACCESSIBILITY_SETTINGS)
            Setting.LOCATION -> listOf(R.string.action_location to Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            Setting.AIRPLANE -> listOf(R.string.action_airplane to Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                R.string.action_network to Settings.ACTION_WIRELESS_SETTINGS)
            Setting.DATE_TIME -> listOf(R.string.action_date_time to Settings.ACTION_DATE_SETTINGS)
            Setting.LANGUAGE -> listOf(R.string.action_language to Settings.ACTION_LOCALE_SETTINGS)
        }
        for ((label, action) in candidates) {
            val intent = Intent(action)
            if (available(intent)) return Destination(label, intent)
        }
        return null
    }

    internal fun intents(query: ActionQuery): List<Intent> = when (query) {
        is ActionQuery.Timer -> listOf(Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, query.seconds)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true))
        is ActionQuery.Alarm -> listOf(Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, query.time.hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, query.time.minute)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true))
        is ActionQuery.Link -> linkIntents(query)
        is Setting -> emptyList()
    }

    private fun linkIntents(query: ActionQuery.Link): List<Intent> {
        val payload = query.payload
        return when (query.kind) {
            LinkKind.GOOGLE -> listOf(web("www.google.com", "search", "q" to payload))
            LinkKind.YOUTUBE -> {
                val intent = web("www.youtube.com", "results", "search_query" to payload)
                listOf(Intent(intent).setPackage("com.google.android.youtube"), intent)
            }
            LinkKind.MAPS -> listOf(
                Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(payload))),
                web("www.google.com", "maps/search/", "api" to "1", "query" to payload),
            )
            LinkKind.GITHUB -> listOf(web("github.com", "search", "q" to payload))
            LinkKind.WHATSAPP -> {
                val intent = web("wa.me", payload)
                listOf(Intent(intent).setPackage("com.whatsapp"), Intent(intent).setPackage("com.whatsapp.w4b"), intent)
            }
            LinkKind.DIAL -> listOf(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", payload, null)))
            LinkKind.MAIL -> listOf(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", payload, null)))
        }
    }

    private fun web(host: String, path: String, vararg parameters: Pair<String, String>): Intent {
        val url = Uri.Builder().scheme("https").authority(host).path(path)
        for ((name, value) in parameters) url.appendQueryParameter(name, value)
        return Intent(Intent.ACTION_VIEW, url.build()).addCategory(Intent.CATEGORY_BROWSABLE)
    }

    /** Only try a fallback after a synchronous rejection. Clock intents have no fallback or retry. */
    internal fun dispatch(context: Context, intents: List<Intent>): Boolean {
        for (candidate in intents) {
            try {
                context.startActivity(Intent(candidate).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return true
            } catch (_: ActivityNotFoundException) {
                // No installed handler for this destination.
            } catch (_: SecurityException) {
                // The selected handler rejected this caller.
            }
        }
        return false
    }
}
