package com.aslam.neonkeyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class NeonKeyboardService : InputMethodService() {

    private var shift = false
    private var symbols = false
    private lateinit var root: LinearLayout

    private val bg = Color.parseColor("#0B0B14")
    private val keyBg = Color.parseColor("#17172A")
    private val neon = Color.parseColor("#00F0FF")
    private val pink = Color.parseColor("#FF2BD6")

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(3), dp(4), dp(3), dp(6))
        }
        drawKeys()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shift = false
        symbols = false
        if (::root.isInitialized) drawKeys()
    }

    private fun drawKeys() {
        root.removeAllViews()
        val rows = if (symbols) listOf(
            "1234567890".map { it.toString() },
            "@#\$_&-+()/".map { it.toString() },
            listOf("*", "\"", "'", ":", ";", "!", "?", "⌫")
        ) else listOf(
            "qwertyuiop".map { it.toString() },
            "asdfghjkl".map { it.toString() },
            listOf("⇧") + "zxcvbnm".map { it.toString() } + listOf("⌫")
        )
        for (r in rows) root.addView(makeRow(r))
        root.addView(makeRow(listOf(if (symbols) "ABC" else "?123", ",", "space", ".", "↵")))
    }

    private fun makeRow(keys: List<String>): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        for (k in keys) {
            val special = k.length > 1 || k in listOf("⇧", "⌫", "↵")
            val label = if (!symbols && !special && shift) k.uppercase() else k
            val tv = TextView(this).apply {
                text = label
                gravity = Gravity.CENTER
                textSize = if (special) 15f else 20f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (k == "↵") bg else if (k == "⇧" && shift) pink else neon)
                background = GradientDrawable().apply {
                    cornerRadius = dp(8).toFloat()
                    setColor(if (k == "↵") pink else keyBg)
                    setStroke(dp(1), if (k == "↵") pink else Color.parseColor("#2A2A4A"))
                }
                setOnClickListener { onKey(k) }
            }
            val weight = when (k) {
                "space" -> 4f
                "⇧", "⌫", "↵", "?123", "ABC" -> 1.5f
                else -> 1f
            }
            val lp = LinearLayout.LayoutParams(0, dp(48), weight)
            lp.setMargins(dp(3), dp(3), dp(3), dp(3))
            row.addView(tv, lp)
        }
        return row
    }

    private fun onKey(k: String) {
        val ic = currentInputConnection ?: return
        when (k) {
            "⇧" -> { shift = !shift; drawKeys() }
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "space" -> ic.commitText(" ", 1)
            "↵" -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "?123", "ABC" -> { symbols = !symbols; shift = false; drawKeys() }
            else -> {
                ic.commitText(if (!symbols && shift) k.uppercase() else k, 1)
                if (shift) { shift = false; drawKeys() }
            }
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
