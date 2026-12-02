package com.ahmedgeek.quicklaunch.actions

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.provider.AlarmClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ahmedgeek.quicklaunch.LaunchActivity
import com.ahmedgeek.quicklaunch.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class QuickActionsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test fun encodingRoundTripsAndClockDialAndMailUseDocumentedIntents() {
        fun intents(raw: String) = QuickActions.intents(requireNotNull(ActionQuery.parse(raw)))
        val payload = "بودكاست #music & x+y 100% %2B"
        val youtube = intents("yt $payload")
        assertEquals("com.google.android.youtube", youtube.first().`package`)
        assertNull(youtube.last().`package`)
        assertEquals(payload, youtube.last().data!!.getQueryParameter("search_query"))
        assertEquals(payload, intents("g $payload").single().data!!.getQueryParameter("q"))
        assertEquals(payload, intents("gh $payload").single().data!!.getQueryParameter("q"))
        val maps = intents("maps $payload")
        assertEquals("geo", maps.first().data!!.scheme)
        assertEquals(payload, maps.last().data!!.getQueryParameter("query"))
        assertEquals("1", maps.last().data!!.getQueryParameter("api"))
        assertEquals("966512345678", intents("wa 0512345678").last().data!!.lastPathSegment)
        val dial = intents("tel +1 (415) 555-0123").single()
        assertEquals(Intent.ACTION_DIAL, dial.action)
        assertEquals("+1 (415) 555-0123", dial.data!!.schemeSpecificPart)
        val mail = intents("mail a+tag@example.com").single()
        assertEquals(Intent.ACTION_SENDTO, mail.action)
        assertEquals("mailto", mail.data!!.scheme)
        assertEquals("a+tag@example.com", mail.data!!.schemeSpecificPart)
        val timer = intents("t 2h 30m").single()
        assertEquals(AlarmClock.ACTION_SET_TIMER, timer.action)
        assertEquals(9000, timer.getIntExtra(AlarmClock.EXTRA_LENGTH, -1))
        assertTrue(timer.getBooleanExtra(AlarmClock.EXTRA_SKIP_UI, false))
        val alarm = intents("a ٦ مساءً").single()
        assertEquals(AlarmClock.ACTION_SET_ALARM, alarm.action)
        assertEquals(18, alarm.getIntExtra(AlarmClock.EXTRA_HOUR, -1))
        assertEquals(0, alarm.getIntExtra(AlarmClock.EXTRA_MINUTES, -1))
    }

    @Test fun unsupportedDestinationsAreSafeAndFallbacksHaveAccurateLabels() {
        val context = instrumentation.targetContext
        assertNull(QuickActions.settingsDestination(ActionQuery.Setting.WIFI) { false })
        assertFalse(QuickActions.dispatch(context, listOf(Intent("test.quicklaunch.NO_HANDLER"))))
        assertEquals(R.string.action_network, QuickActions.settingsDestination(ActionQuery.Setting.HOTSPOT) { true }!!.label)
        val fallback = QuickActions.settingsDestination(ActionQuery.Setting.AIRPLANE) {
            it.action == Settings.ACTION_WIRELESS_SETTINGS
        }!!
        assertEquals(R.string.action_network, fallback.label)
        assertEquals(Intent.ACTION_POWER_USAGE_SUMMARY,
            QuickActions.settingsDestination(ActionQuery.Setting.BATTERY) { true }!!.intent.action)
        assertEquals(R.string.action_battery_saver, QuickActions.settingsDestination(ActionQuery.Setting.BATTERY) {
            it.action == Settings.ACTION_BATTERY_SAVER_SETTINGS
        }!!.label)
        val wifi = requireNotNull(QuickActions.resolve(context, "wifi"))
        assertEquals(Settings.ACTION_WIFI_SETTINGS, wifi.actionIntents.single().action)
        assertNotNull(wifi.actionIntents.single().component)
        assertTrue(wifi.canExecute)
    }

    @Test fun typingNeverDispatchesAndTapConfirmsAnAction() = verifyConfirmation(useKeyboard = false)

    @Test fun typingNeverDispatchesAndEnterConfirmsAnAction() = verifyConfirmation(useKeyboard = true)

    @Test fun validOpenTextCommandsKeepApplicationMatchesAndIndependentSelection() {
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val input = activity.findViewById<EditText>(R.id.input)
                val results = activity.findViewById<ViewGroup>(R.id.results)
                for ((query, action) in listOf("g Settings" to "Search on Google", "m Settings" to "Search Maps",
                    "maps Settings" to "Search Maps")) {
                    input.setText(query)
                    val actionRow = results.getChildAt(0)
                    val appRow = results.getChildAt(1)
                    assertEquals(action, actionRow.findViewById<TextView>(R.id.label).text.toString())
                    assertEquals(View.VISIBLE, appRow.visibility)
                    assertEquals("Settings", appRow.findViewById<TextView>(R.id.label).text.toString())
                    assertEquals(1, (0 until results.childCount).map(results::getChildAt).count {
                        it.visibility == View.VISIBLE && it.findViewById<TextView>(R.id.label).text.toString() == "Settings"
                    })
                    assertTrue(actionRow.isSelected)
                    assertTrue(activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN)))
                    assertTrue(appRow.isSelected)
                    assertTrue(input.hasFocus())
                }
            }
        }
    }

    @Test fun englishTokensKeepArabicLabelsAndPayloads() {
        val context = instrumentation.targetContext
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag("ar")) }
        val arabic = context.createConfigurationContext(config)
        assertEquals(View.LAYOUT_DIRECTION_RTL, config.layoutDirection)
        val timer = requireNotNull(QuickActions.resolve(arabic, "t ساعتين ونصف"))
        assertEquals("بدء مؤقت", timer.label)
        assertEquals(9000, timer.actionIntents.single().getIntExtra(AlarmClock.EXTRA_LENGTH, -1))
        val youtube = requireNotNull(QuickActions.resolve(arabic, "yt بودكاست"))
        assertEquals("بحث في YouTube", youtube.label)
        assertEquals("بودكاست", youtube.details)
        assertEquals("إعدادات الواي فاي", requireNotNull(QuickActions.resolve(arabic, "wifi")).label)
        assertNull(QuickActions.resolve(arabic, "واي فاي"))
        assertNull(QuickActions.resolve(arabic, "مؤقت ساعتين"))
    }

    private fun verifyConfirmation(useKeyboard: Boolean) {
        val monitor = instrumentation.addMonitor(IntentFilter(Intent.ACTION_VIEW).apply {
            addDataScheme("https")
            addCategory(Intent.CATEGORY_BROWSABLE)
        }, Instrumentation.ActivityResult(Activity.RESULT_OK, null), true)
        try {
            ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
                scenario.onActivity { activity ->
                    val input = activity.findViewById<EditText>(R.id.input)
                    val results = activity.findViewById<ViewGroup>(R.id.results)
                    for (query in listOf(" ", "g", "a ", "t ", "m ", "a 25:00", "t 0m", "GitHub", "YouTube", "45g", "45m", "45lb", "25 psi to bar",
                        "2h 30m", "18:00 to 06:00", "25*4+10", "100 USD to SAR", "https://example.com", "")) {
                        input.setText(query)
                        assertEquals(0, monitor.hits)
                    }
                    assertEquals(View.GONE, activity.findViewById<View>(R.id.body).visibility)
                    input.setText("yt بودكاست")
                    assertEquals("Search on YouTube", results.getChildAt(0).findViewById<TextView>(R.id.label).text.toString())
                    assertEquals("بودكاست", results.getChildAt(0).findViewById<TextView>(R.id.smart_details).text.toString())
                    assertEquals(0, monitor.hits)
                    if (useKeyboard) {
                        activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    } else {
                        assertTrue(results.getChildAt(0).performClick())
                    }
                    assertEquals(1, monitor.hits)
                }
            }
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }
}
