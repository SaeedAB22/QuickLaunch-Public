package com.ahmedgeek.quicklaunch.smart

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ahmedgeek.quicklaunch.LaunchActivity
import com.ahmedgeek.quicklaunch.QuickLaunchApp
import com.ahmedgeek.quicklaunch.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class SmartSearchIntegrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = QuickLaunchApp.get(instrumentation.targetContext)

    @Test fun calculatorRendersAndCopiesInLauncherAndClearsForNormalSearch() {
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
                waitForWindowFocus(scenario)
                scenario.onActivity { activity ->
                    val input = activity.findViewById<EditText>(R.id.input)
                    val results = activity.findViewById<View>(R.id.results)
                    input.setText("١٥٠+٢٥")
                    val smart = results.findViewById<TextView>(R.id.smart_details)
                    assertEquals(View.VISIBLE, smart.visibility)
                    assertEquals(activity.getString(R.string.smart_calculator), smart.text.toString())
                    assertTrue((smart.parent.parent as View).performClick())
                }
                scenario.onActivity { activity ->
                    val clipboard = activity.getSystemService(ClipboardManager::class.java)
                    assertEquals("175", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
                    val input = activity.findViewById<EditText>(R.id.input)
                    input.setText("1Password")
                    val smart = activity.findViewById<View>(R.id.results).findViewById<View>(R.id.smart_details)
                    assertEquals(View.GONE, smart.visibility)
                }
        }
    }

    @Test fun pickerSearchSelectionAndExplicitQueriesPreserveFocus() {
        instrumentation.runOnMainSync { app.rates.selectCurrency("SAR") }
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
            waitForWindowFocus(scenario)
            scenario.onActivity { activity ->
                val input = activity.findViewById<EditText>(R.id.input)
                val target = activity.findViewById<TextView>(R.id.currency_target)
                input.setText("100 USD")
                assertTrue(target.text.toString().contains("SAR"))
                assertTrue(target.performClick())
                val search = activity.findViewById<EditText>(R.id.currency_picker_search)
                val list = activity.findViewById<ListView>(R.id.currency_picker_list)
                assertTrue(search.hasFocus())
                search.setText("يورو")
                assertEquals(1, list.count)
                search.onEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_DONE)
                assertTrue(input.hasFocus())
                assertEquals("100 USD", input.text.toString())
                assertTrue(target.text.toString().contains("EUR"))
                assertEquals("EUR", RateStore(app).defaultCurrency)
                input.setText("100 USD to JPY")
                assertTrue(target.text.toString().contains("JPY"))
                assertEquals("EUR", app.rates.defaultCurrency)
                input.setText("200 USD")
                assertTrue(target.text.toString().contains("EUR"))
            }
        }
    }

    @Test fun unitPickerFiltersByDimensionAndPersistsSelection() {
        val prefs = app.getSharedPreferences("ql", Context.MODE_PRIVATE)
        instrumentation.runOnMainSync { prefs.edit().remove("units_LENGTH").apply() }
        ActivityScenario.launch(LaunchActivity::class.java).use { scenario ->
            waitForWindowFocus(scenario)
            scenario.onActivity { activity ->
                val input = activity.findViewById<EditText>(R.id.input)
                val target = activity.findViewById<TextView>(R.id.currency_target)
                val result = activity.findViewById<TextView>(R.id.label)
                input.setText("10 ft")
                assertEquals("3.048", result.text.toString())
                assertTrue(target.performClick())
                val search = activity.findViewById<EditText>(R.id.currency_picker_search)
                val list = activity.findViewById<ListView>(R.id.currency_picker_list)
                search.setText("psi")
                assertEquals(0, list.count)
                search.setText("بوصة")
                assertEquals(1, list.count)
                search.onEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_DONE)
                assertTrue(target.text.toString().contains("in"))
                assertEquals("120", result.text.toString())
                assertTrue((result.parent.parent as View).performClick())
                val clipboard = activity.getSystemService(ClipboardManager::class.java)
                assertEquals("120 in", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
                assertEquals("in", prefs.getString("units_LENGTH", null))
                input.setText("2 ft to m")
                assertEquals("0.6096", result.text.toString())
                input.setText("2 ft")
                assertEquals("24", result.text.toString())
                input.setText("today")
                assertTrue(result.text.toString().matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")))
            }
        }
    }

    @Test fun legacyTargetSurvivesAndPeriodicJobRemainsUnique() {
        instrumentation.runOnMainSync {
            val prefs = app.getSharedPreferences("smart_search", Context.MODE_PRIVATE)
            prefs.edit().putString("target", "JPY").putBoolean("calculator", false)
                .putBoolean("currency", false).apply()
            val store = RateStore(app)
            assertEquals("JPY", store.defaultCurrency)
            store.selectCurrency("EUR")
            store.selectCurrency("JPY")
            store.selectCurrency("EUR")
            assertEquals(listOf("EUR", "JPY"), RateStore(app).recentCurrencies.take(2))
            app.rates.opened()
            app.rates.opened()
            val jobs = app.getSystemService(JobScheduler::class.java).allPendingJobs
            val periodic = jobs.single { it.isPeriodic && it.service.className == RateRefreshJob::class.java.name }
            assertEquals(DAY_MS, periodic.intervalMillis)
            assertTrue(periodic.isPersisted)
            assertEquals(JobInfo.NETWORK_TYPE_ANY, periodic.networkType)
        }
    }

    @Test fun independentDebugIdentityAndLocalizedPickerResources() {
        assertEquals("com.saeed.quicklaunch.debug", app.packageName)
        val ar = localized("ar")
        val en = localized("en")
        assertEquals(View.LAYOUT_DIRECTION_RTL, ar.resources.configuration.layoutDirection)
        assertEquals(View.LAYOUT_DIRECTION_LTR, en.resources.configuration.layoutDirection)
        assertEquals("ابحث عن عملة", ar.getString(R.string.smart_picker_search))
        assertEquals("Find a currency", en.getString(R.string.smart_picker_search))
    }

    private fun waitForWindowFocus(scenario: ActivityScenario<LaunchActivity>) {
        repeat(30) {
            var focused = false
            scenario.onActivity { focused = it.hasWindowFocus() }
            if (focused) return
            Thread.sleep(100)
        }
        error("Launcher window did not receive focus")
    }

    private fun localized(language: String): Context =
        app.createConfigurationContext(Configuration(app.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        })
}
