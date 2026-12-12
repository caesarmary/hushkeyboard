package com.hushkeyboard

import java.text.BreakIterator

/**
 * How many UTF-16 chars a single backspace should remove so it deletes one whole visible
 * character. Emoji are often several chars long (surrogate pairs, skin tones, ❤️ with a
 * variation selector, flags, ZWJ families like 👨‍👩‍👧); deleting just one char leaves a broken
 * fragment behind. Pure Kotlin + java.text (GraphemeDeleteTest). On Android, java.text's
 * BreakIterator is backed by ICU.
 */
object GraphemeDelete {

    /** Chars to read before the cursor: enough for the longest emoji ZWJ sequences. */
    const val LOOKBEHIND_CHARS = 32

    /** Length in chars of the last user-perceived character of [textBeforeCursor] (0 if empty). */
    fun lastClusterLength(textBeforeCursor: CharSequence): Int {
        if (textBeforeCursor.isEmpty()) return 0
        val text = textBeforeCursor.toString()
        val it = BreakIterator.getCharacterInstance()
        it.setText(text)
        val end = it.last()
        val start = it.previous()
        val length = if (start == BreakIterator.DONE) end else end - start
        return length.coerceIn(1, text.length)
    }
}
