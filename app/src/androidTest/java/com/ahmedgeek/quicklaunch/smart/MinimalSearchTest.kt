package com.ahmedgeek.quicklaunch.smart

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ahmedgeek.quicklaunch.LaunchActivity
import com.ahmedgeek.quicklaunch.QuickLaunchApp
import com.ahmedgeek.quicklaunch.R
import com.ahmedgeek.quicklaunch.ui.LauncherPanel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class MinimalSearchTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test fun emptyWhitespaceTypingClearingAndRelaunchKeepTheInputAnchored() {
        var inputTop = -1
        var inputHeight = -1
        var inputWidth = -1
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
            var ready = false
            repeat(30) {
                if (!ready) {
                    scenario.onActivity { activity ->
                        ready = activity.hasWindowFocus() && activity.findViewById<View>(R.id.input).width > 0
                    }
                    if (!ready) Thread.sleep(100)
                }
            }
            assertTrue("Launcher input was laid out and focused", ready)
            scenario.onActivity {
                val input = it.findViewById<EditText>(R.id.input)
                val card = it.findViewById<View>(R.id.card)
                assertEmpty(card)
                inputTop = card.top + input.top
                inputHeight = input.measuredHeight
                inputWidth = input.measuredWidth
                assertTrue(input.hasFocus())
            }
            for (text in listOf("Settings", "", " \t  ", "2+2", "", "https://example.com", "", "25 psi to bar", " ")) {
                scenario.onActivity {
                    val input = it.findViewById<EditText>(R.id.input)
                    input.setText(text)
                }
                instrumentation.waitForIdleSync()
                scenario.onActivity {
                    val card = it.findViewById<View>(R.id.card)
                    val input = it.findViewById<EditText>(R.id.input)
                    assertEquals(inputTop, card.top + input.top)
                    assertEquals(inputHeight, input.measuredHeight)
                    assertEquals(inputWidth, input.measuredWidth)
                    assertTrue(input.hasFocus())
                    if (text.isBlank()) assertEmpty(card)
                    else {
                        assertEquals(View.VISIBLE, it.findViewById<View>(R.id.body).visibility)
                        val label = it.findViewById<TextView>(R.id.label).text.toString()
                        when (text) {
                            "Settings" -> assertEquals("Settings", label)
                            "2+2" -> assertEquals("4", label)
                            "https://example.com" -> assertEquals("example.com", label)
                            else -> assertTrue(label.startsWith("1.723"))
                        }
                    }
                }
            }
            scenario.onActivity { it.dismiss() }
        }
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
            scenario.onActivity { assertEmpty(it.findViewById(R.id.card)) }
        }
    }

    @Test fun configuredArabicEnglishAndDayNightUseTheSameInputOnlyLayout() {
        instrumentation.runOnMainSync {
            val app = QuickLaunchApp.get(instrumentation.targetContext)
            for (language in listOf("ar", "en")) for (night in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
                val config = Configuration(app.resources.configuration).apply {
                    setLocale(Locale.forLanguageTag(language))
                    uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
                }
                val context = ContextThemeWrapper(app.createConfigurationContext(config), R.style.Theme_QuickLaunch)
                val root = LayoutInflater.from(context).inflate(R.layout.activity_launch, null) as ViewGroup
                val panel = LauncherPanel(app, root, object : LauncherPanel.Host {
                    override fun dismiss() {}
                    override fun onDragStarted() {}
                    override fun onDragCancelled() {}
                })
                val card = root.findViewById<View>(R.id.card)
                assertEquals(if (language == "ar") View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR,
                    context.resources.configuration.layoutDirection)
                assertEquals(night, context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK)
                assertEmpty(card)
                panel.input.setText("١٠ ft to m")
                assertEquals("3.048", card.findViewById<TextView>(R.id.label).text.toString())
                panel.input.setText(" ")
                assertEmpty(card)
            }
        }
    }

    private fun assertEmpty(card: View) {
        assertEquals(View.GONE, card.findViewById<View>(R.id.divider).visibility)
        assertEquals(View.GONE, card.findViewById<View>(R.id.body).visibility)
        assertEquals(View.GONE, card.findViewById<View>(R.id.footer).visibility)
        val input = card.findViewById<EditText>(R.id.input)
        card.measure(
            View.MeasureSpec.makeMeasureSpec(card.width.takeIf { it > 0 } ?: 420, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )
        assertEquals(input.measuredHeight, card.measuredHeight)
        val rows = card.findViewById<ViewGroup>(R.id.results)
        for (i in 0 until rows.childCount) assertEquals(View.GONE, rows.getChildAt(i).visibility)
    }
}
