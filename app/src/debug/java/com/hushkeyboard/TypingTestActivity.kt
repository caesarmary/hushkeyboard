package com.hushkeyboard

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.FrameLayout

/**
 * Debug-build only. One multi-line text field that grabs focus so the keyboard opens.
 * Used by the KeyboardScreenshotTour device test; not part of release or hardened builds.
 */
class TypingTestActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val field = EditText(this).apply {
            id = R.id.typing_test_field
            hint = "Type here"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            gravity = Gravity.TOP or Gravity.START
            textSize = 18f
        }
        val root = FrameLayout(this).apply {
            fitsSystemWindows = true
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            addView(field, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        setContentView(root)
        field.requestFocus()
    }
}
