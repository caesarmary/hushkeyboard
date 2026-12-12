package com.hushkeyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EmojiCatalogTest {

    @Test
    fun `parses categories in file order and skips comments and blanks`() {
        val lines = sequenceOf("# comment", "", "smileys\t😀 😃", "food\t🍔")
        val catalog = EmojiCatalog.parse(lines)
        assertEquals(listOf(EmojiCategory.SMILEYS, EmojiCategory.FOOD), catalog.keys.toList())
        assertEquals(listOf("😀", "😃"), catalog[EmojiCategory.SMILEYS])
        assertEquals(listOf("🍔"), catalog[EmojiCategory.FOOD])
    }

    @Test
    fun `unknown categories, recents and malformed lines are ignored`() {
        val lines = sequenceOf("future\t🦄", "recents\t😀", "no tab here", "\t😀", "flags\t🏁")
        val catalog = EmojiCatalog.parse(lines)
        assertEquals(setOf(EmojiCategory.FLAGS), catalog.keys)
    }

    @Test
    fun `unrenderable emoji are filtered out, order preserved`() {
        val lines = sequenceOf("symbols\t❤️ 🫨 ✅")
        val catalog = EmojiCatalog.parse(lines) { it != "🫨" }
        assertEquals(listOf("❤️", "✅"), catalog[EmojiCategory.SYMBOLS])
    }

    @Test
    fun `double spaces do not produce empty entries`() {
        val catalog = EmojiCatalog.parse(sequenceOf("food\t🍔  🍕 "))
        assertEquals(listOf("🍔", "🍕"), catalog[EmojiCategory.FOOD])
    }

    @Test
    fun `bundled asset parses into every category except recents`() {
        val asset = File("src/main/assets/emoji_en.txt")
        assertTrue("asset missing at ${asset.absolutePath}", asset.exists())
        val catalog = EmojiCatalog.parse(asset.readLines(Charsets.UTF_8).asSequence())
        val expected = EmojiCategory.entries.filter { it != EmojiCategory.RECENTS }.toSet()
        assertEquals(expected, catalog.keys)
        for ((category, emoji) in catalog) {
            assertTrue("$category is empty", emoji.isNotEmpty())
            assertFalse("$category has blanks", emoji.any { it.isBlank() })
        }
        assertTrue(catalog.getValue(EmojiCategory.SMILEYS).contains("😀"))
    }
}
