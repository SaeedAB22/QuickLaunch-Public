package com.ahmedgeek.quicklaunch.smart

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ContextThemeWrapper
import android.view.KeyEvent
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ahmedgeek.quicklaunch.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class TargetPickerContrastTest {
    @Test fun selectedCurrenciesAndUnitsStayLegibleAndCheckedAfterFiltering() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        instrumentation.runOnMainSync {
            for (language in listOf("en", "ar")) {
                for (night in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
                    val config = Configuration(app.resources.configuration).apply {
                        setLocale(Locale.forLanguageTag(language))
                        uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
                    }
                    val context = ContextThemeWrapper(app.createConfigurationContext(config), R.style.Theme_QuickLaunch)
                    var selected: String? = null
                    val currency = TargetPicker(context, setOf("USD", "SAR"), emptyList(), "SAR",
                        { selected = it }, {})
                    val unit = TargetPicker(context, setOf("psi", "bar"), emptyList(), "bar",
                        { selected = it }, {}, { code, _ -> code }, { listOf(it) })
                    for ((picker, selection) in listOf(currency to "SAR", unit to "bar")) {
                        val list = picker.findViewById<ListView>(R.id.currency_picker_list)
                        picker.search.setText(selection)
                        picker.measure(View.MeasureSpec.makeMeasureSpec(420, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(450, View.MeasureSpec.EXACTLY))
                        picker.layout(0, 0, 420, 450)
                        assertEquals(0, list.checkedItemPosition)
                        val row = list.getChildAt(0) as TextView
                        assertTrue(row.isActivated)
                        val image = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                        val background = row.background
                        val previous = android.graphics.Rect(background.bounds)
                        background.setBounds(0, 0, 1, 1)
                        background.draw(Canvas(image))
                        background.bounds = previous
                        val card = context.getColor(R.color.card) or (0xff shl 24)
                        val highlighted = ColorUtils.compositeColors(image.getPixel(0, 0), card)
                        assertTrue("Selected option must be visibly highlighted", highlighted != card)
                        assertTrue("Selected option must meet text contrast", ColorUtils.calculateContrast(row.currentTextColor, highlighted) >= 4.5)
                        assertEquals(context.getColor(R.color.text_highlight), picker.search.highlightColor)
                        assertTrue(picker.search.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN)))
                        picker.selectFirst()
                        assertEquals(selection, selected)
                    }
                }
            }
        }
    }
}
