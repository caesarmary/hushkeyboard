package com.hushkeyboard

/**
 * Emoji panel categories, in tab order. [tabIcon] is the emoji shown on the category tab.
 * RECENTS is not in the bundled list; its contents come from [EmojiRecents].
 */
enum class EmojiCategory(val key: String, val tabIcon: String) {
    RECENTS("recents", "🕘"),
    SMILEYS("smileys", "😀"),
    ANIMALS("animals", "🐻"),
    FOOD("food", "🍔"),
    TRAVEL("travel", "🚗"),
    ACTIVITIES("activities", "⚽"),
    OBJECTS("objects", "💡"),
    SYMBOLS("symbols", "🔣"),
    FLAGS("flags", "🏁");

    companion object {
        fun fromKey(key: String): EmojiCategory? = entries.firstOrNull { it.key == key }
    }
}

/**
 * Parser for the bundled emoji list (assets/emoji_en.txt). Pure Kotlin, no Android imports, so
 * it is unit-tested on the JVM (EmojiCatalogTest).
 *
 * File format: lines starting with '#' are comments; every other non-blank line is
 * `<category key>TAB<emoji separated by single spaces>`. Unknown category keys and the
 * RECENTS key are ignored, so a malformed or future file can never crash the keyboard.
 *
 * [isRenderable] lets the Android side drop emoji the phone's font cannot draw (they would show
 * as empty boxes on older Android versions). Order within a category is preserved.
 */
object EmojiCatalog {

    fun parse(
        lines: Sequence<String>,
        isRenderable: (String) -> Boolean = { true },
    ): Map<EmojiCategory, List<String>> {
        val result = LinkedHashMap<EmojiCategory, List<String>>()
        for (line in lines) {
            if (line.isBlank() || line.startsWith("#")) continue
            val tab = line.indexOf('\t')
            if (tab <= 0) continue
            val category = EmojiCategory.fromKey(line.substring(0, tab).trim()) ?: continue
            if (category == EmojiCategory.RECENTS) continue
            val emoji = line.substring(tab + 1)
                .split(' ')
                .filter { it.isNotEmpty() && isRenderable(it) }
            result[category] = (result[category] ?: emptyList()) + emoji
        }
        return result
    }
}
