package com.hushkeyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiRecentsTest {

    @Test
    fun `newest emoji comes first`() {
        val r = EmojiRecents()
        r.record("😀"); r.record("🍕")
        assertEquals(listOf("🍕", "😀"), r.list())
    }

    @Test
    fun `re-recording moves an emoji to the front without duplicating it`() {
        val r = EmojiRecents()
        r.record("😀"); r.record("🍕"); r.record("😀")
        assertEquals(listOf("😀", "🍕"), r.list())
    }

    @Test
    fun `recording the current front emoji reports no change`() {
        val r = EmojiRecents()
        assertTrue(r.record("😀"))
        assertFalse(r.record("😀"))
    }

    @Test
    fun `list is capped and the oldest falls off`() {
        val r = EmojiRecents(maxSize = 3)
        listOf("1️⃣", "2️⃣", "3️⃣", "4️⃣").forEach { r.record(it) }
        assertEquals(listOf("4️⃣", "3️⃣", "2️⃣"), r.list())
    }

    @Test
    fun `empty or multi-line input is rejected`() {
        val r = EmojiRecents()
        assertFalse(r.record(""))
        assertFalse(r.record("😀\n😃"))
        assertTrue(r.list().isEmpty())
    }

    @Test
    fun `serialize and deserialize round-trip including multi-char emoji`() {
        val list = listOf("👨‍👩‍👧", "❤️", "🇮🇹", "👍🏽")
        assertEquals(list, EmojiRecents.deserialize(EmojiRecents.serialize(list)))
    }

    @Test
    fun `replaceAll drops blanks and duplicates and respects the cap`() {
        val r = EmojiRecents(maxSize = 2)
        r.replaceAll(listOf("😀", "", "😀", "🍕", "🐻"))
        assertEquals(listOf("😀", "🍕"), r.list())
    }

    @Test
    fun `clear empties the list`() {
        val r = EmojiRecents()
        r.record("😀")
        r.clear()
        assertTrue(r.list().isEmpty())
    }
}
