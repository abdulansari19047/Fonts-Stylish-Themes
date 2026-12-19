package com.aslam.neonkeyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B0B14"))
            setPadding(48, 48, 48, 48)
        }
        layout.addView(TextView(this).apply {
            text = "Neon Keyboard"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00F0FF"))
        })
        layout.addView(TextView(this).apply {
            text = "Step 1: Keyboard ON karein\nStep 2: Neon Keyboard chunein\nStep 3: Kisi app mein type karke dekhein"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 40, 0, 40)
        })
        layout.addView(Button(this).apply {
            text = "1. Keyboard ON karein"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "2. Keyboard chunein"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        })
        setContentView(layout)
    }
}
