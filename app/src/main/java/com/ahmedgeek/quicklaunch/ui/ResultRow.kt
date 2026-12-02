package com.ahmedgeek.quicklaunch.ui

import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ahmedgeek.quicklaunch.R
import com.ahmedgeek.quicklaunch.clipboard.LinkDetector
import com.ahmedgeek.quicklaunch.index.AppEntry
import com.ahmedgeek.quicklaunch.smart.SmartResult

/** View holder over row_result.xml. Binding does only setText/setImageBitmap; never decodes or draws. */
class ResultRow(val view: View, private val placeholder: Drawable) {
    private val icon: ImageView = view.findViewById(R.id.icon)
    private val label: TextView = view.findViewById(R.id.label)
    private val smartDetails: TextView = view.findViewById(R.id.smart_details)
    val target: TextView = view.findViewById(R.id.currency_target)
    private val attribution: TextView = view.findViewById(R.id.smart_attribution)
    private val normalHeight = view.layoutParams.height
    private val badge: TextView = view.findViewById(R.id.badge)
    private val enter: View = view.findViewById(R.id.enter)
    val pin: ImageView = view.findViewById(R.id.pin)
    private val pinFilled: Drawable = ContextCompat.getDrawable(view.context, R.drawable.ic_pin)!!
    private val pinOutline: Drawable = ContextCompat.getDrawable(view.context, R.drawable.ic_pin_outline)!!
    private var selected = false

    private val glyphPadding = (view.resources.displayMetrics.density * 9f + 0.5f).toInt()
    private val glyphTint = ColorStateList.valueOf(ContextCompat.getColor(view.context, R.color.text_secondary))

    var entry: AppEntry? = null
        private set

    /** The clipboard URL this row opens, when it is the link row rather than an app. */
    var link: String? = null
        private set

    internal var smart: SmartResult? = null
        private set

    init {
        attribution.setOnClickListener { SmartResult.openAttribution(view.context) }
    }

    fun bind(e: AppEntry, bitmap: Bitmap?) {
        clearSmart()
        entry = e
        link = null
        view.tag = e.key
        setGlyphMode(false)
        label.text = e.label
        label.alpha = if (e.paused) 0.45f else 1f
        if (e.isWork) {
            badge.text = if (e.paused) "work · paused" else "work"
            badge.visibility = View.VISIBLE
        } else {
            badge.visibility = View.GONE
        }
        setIcon(bitmap)
        applyPin()
        view.visibility = View.VISIBLE
    }

    /**
     * The pin button lives on the selected app row only. It is never hidden via visibility, so the
     * layout is stable; alpha and clickability flip together, and the drawable swap is draw-only.
     */
    private fun applyPin() {
        val e = entry
        val show = e != null && selected
        pin.alpha = if (show) 1f else 0f
        pin.isClickable = show // idle rows: taps fall through to the row and launch it
        if (e == null) return
        val pinned = e.pinOrder >= 0
        pin.setImageDrawable(if (pinned) pinFilled else pinOutline)
        pin.contentDescription = view.resources.getText(if (pinned) R.string.unpin else R.string.pin)
    }

    fun setIcon(bitmap: Bitmap?) {
        when {
            bitmap != null -> {
                setGlyphMode(false)
                icon.setImageBitmap(bitmap)
            }
            link != null -> {
                setGlyphMode(true)
                icon.setImageResource(R.drawable.ic_link)
            }
            else -> icon.setImageDrawable(placeholder)
        }
        icon.alpha = if (entry?.paused == true) 0.45f else 1f
    }

    /**
     * Clipboard link row: the handler app's icon when known (the default browser, usually), otherwise
     * a tinted link glyph in a placeholder tile; the URL as label, "Open link" as badge.
     */
    fun bindLink(url: String, bitmap: Bitmap?) {
        clearSmart()
        entry = null
        link = url
        view.tag = linkKey(url)
        setIcon(bitmap)
        label.text = LinkDetector.display(url)
        label.alpha = 1f
        badge.setText(R.string.link_open)
        badge.visibility = View.VISIBLE
        applyPin()
        view.visibility = View.VISIBLE
    }

    /** App icons are full-bleed bitmaps; glyphs sit tinted inside the placeholder tile like the setup rows. */
    private fun setGlyphMode(glyph: Boolean) {
        if (glyph) {
            icon.background = placeholder
            icon.imageTintList = glyphTint
            icon.setPadding(glyphPadding, glyphPadding, glyphPadding, glyphPadding)
        } else if (icon.background != null) {
            icon.background = null
            icon.imageTintList = null
            icon.setPadding(0, 0, 0, 0)
        }
    }

    internal fun bindSmart(result: SmartResult) {
        entry = null
        link = null
        smart = result
        view.tag = null
        if (view.layoutParams.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            view.layoutParams = view.layoutParams.apply { height = ViewGroup.LayoutParams.WRAP_CONTENT }
        }
        view.minimumHeight = normalHeight
        view.isClickable = result.canExecute
        setGlyphMode(true)
        icon.setImageResource(result.icon)
        icon.alpha = 1f
        label.text = result.label
        label.textSize = if (result.targetCode != null && result.copy != null) 21f else 16f
        target.visibility = if (result.targetCode == null) View.GONE else View.VISIBLE
        result.targetCode?.let { code ->
            target.text = view.resources.getString(R.string.smart_target_chip, code)
            target.contentDescription = view.resources.getString(if (result.unitDimension == null) R.string.smart_select_target else R.string.smart_select_unit, code)
        }
        label.textDirection = if (result.copy != null) View.TEXT_DIRECTION_LTR else View.TEXT_DIRECTION_LOCALE
        label.alpha = 1f
        label.maxLines = 3
        badge.visibility = View.GONE
        smartDetails.text = result.details
        smartDetails.visibility = if (result.details.isEmpty()) View.GONE else View.VISIBLE
        attribution.visibility = if (result.targetCode != null && result.unitDimension == null) View.VISIBLE else View.GONE
        pin.visibility = View.GONE
        enter.visibility = if (selected && result.canExecute) View.VISIBLE else View.INVISIBLE
        view.visibility = View.VISIBLE
        androidx.core.view.ViewCompat.replaceAccessibilityAction(
            view, androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK,
            if (result.copy != null) view.resources.getText(R.string.smart_copy) else null,
            if (result.copy != null) androidx.core.view.accessibility.AccessibilityViewCommand { _, _ -> view.performClick() } else null,
        )
    }

    private fun clearSmart() {
        if (smart == null) return
        smart = null
        view.layoutParams = view.layoutParams.apply { height = normalHeight }
        view.minimumHeight = 0
        view.isClickable = true
        label.maxLines = 1
        label.textSize = 16f
        target.visibility = View.GONE
        label.textDirection = View.TEXT_DIRECTION_INHERIT
        smartDetails.visibility = View.GONE
        attribution.visibility = View.GONE
        pin.visibility = View.VISIBLE
        androidx.core.view.ViewCompat.removeAccessibilityAction(view, androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK.id)
    }

    fun hide() {
        clearSmart()
        entry = null
        link = null
        view.tag = null
        view.visibility = View.GONE
        view.isSelected = false
        selected = false
        enter.visibility = View.INVISIBLE
        applyPin()
    }

    fun setSelected(selected: Boolean) {
        this.selected = selected
        view.isSelected = selected
        enter.visibility = if (selected && smart?.canExecute != false) View.VISIBLE else View.INVISIBLE
        applyPin()
    }

    companion object {
        /** Row tag and icon-cache key for a link. App keys start with a user serial, so no collision. */
        fun linkKey(url: String): String = "link|$url"
    }
}
