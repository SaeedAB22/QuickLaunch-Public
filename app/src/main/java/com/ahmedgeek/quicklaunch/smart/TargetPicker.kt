package com.ahmedgeek.quicklaunch.smart

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.ahmedgeek.quicklaunch.R
import java.text.Collator
import java.util.Locale

internal class TargetPicker(
    context: Context,
    codes: Set<String>,
    recents: List<String>,
    private val selected: String,
    private val select: (String) -> Unit,
    close: () -> Unit,
    labelFor: (String, Locale) -> String = CurrencyQueries::localizedName,
    termsFor: (String) -> List<String> = CurrencyQueries::searchTerms,
    hint: Int = R.string.smart_picker_search,
) : LinearLayout(context) {
    private data class Option(val code: String, val label: String, val matches: List<String>)

    private val locale = resources.configuration.locales[0]
    private val collator = Collator.getInstance(locale)
    private val options = (recents.filter { it in codes } + selected + codes.sortedWith { a, b ->
        collator.compare(labelFor(a, locale), labelFor(b, locale))
    }).distinct().map { code ->
        val label = labelFor(code, locale)
        Option(code, "$code · $label", (termsFor(code) + label).map(CurrencyQueries::searchKey))
    }
    val search = EditText(context).apply {
        id = R.id.currency_picker_search
        setSingleLine()
        setHint(hint)
        imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
        setTextColor(context.getColor(R.color.text_primary))
        setHintTextColor(context.getColor(R.color.text_secondary))
        highlightColor = context.getColor(R.color.text_highlight)
    }
    private val list = ListView(context).apply {
        id = R.id.currency_picker_list
        selector = ColorDrawable(Color.TRANSPARENT)
    }
    private val adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
            (super.getView(position, convertView, parent) as TextView).apply {
                setTextColor(context.getColor(R.color.text_primary))
                setBackgroundResource(R.drawable.bg_picker_option)
            }
    }
    private var visible = options

    init {
        id = R.id.currency_picker
        orientation = VERTICAL
        val header = LinearLayout(context)
        header.addView(search, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        header.addView(TextView(context).apply {
            gravity = android.view.Gravity.CENTER
            val size = (48 * resources.displayMetrics.density).toInt()
            minimumWidth = size
            minimumHeight = size
            text = "×"
            contentDescription = context.getString(R.string.key_close)
            setTextColor(context.getColor(R.color.text_primary))
            setBackgroundResource(R.drawable.bg_dismiss)
            setOnClickListener { close() }
        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))
        addView(header)
        addView(list, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        list.adapter = adapter
        list.choiceMode = ListView.CHOICE_MODE_SINGLE
        list.setOnItemClickListener { _, _, position, _ -> visible.getOrNull(position)?.let { select(it.code) } }
        search.setOnKeyListener { _, code, event ->
            if (code == KeyEvent.KEYCODE_DPAD_DOWN && event.action == KeyEvent.ACTION_DOWN && visible.isNotEmpty()) {
                list.requestFocus()
                list.setSelection(0)
                true
            } else false
        }
        list.setOnKeyListener { _, code, event ->
            if (code == KeyEvent.KEYCODE_DPAD_UP && event.action == KeyEvent.ACTION_DOWN && list.selectedItemPosition <= 0) {
                search.requestFocus()
                true
            } else false
        }
        search.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { selectFirst(); true } else false
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = filter(s.toString())
            override fun afterTextChanged(s: Editable?) {}
        })
        filter("")
    }

    fun selectFirst() { visible.getOrNull(list.selectedItemPosition.coerceAtLeast(0))?.let { select(it.code) } }

    private fun filter(raw: String) {
        val term = CurrencyQueries.searchKey(raw)
        visible = options.filter { option -> option.matches.any { it.contains(term) } }
        list.clearChoices()
        adapter.setNotifyOnChange(false)
        adapter.clear()
        adapter.addAll(visible.map { it.label })
        adapter.notifyDataSetChanged()
        val checked = visible.indexOfFirst { it.code == selected }
        if (checked >= 0) list.setItemChecked(checked, true)
        list.setSelection(0)
    }
}
