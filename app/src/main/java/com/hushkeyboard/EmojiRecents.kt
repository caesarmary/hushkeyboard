package com.hushkeyboard

/**
 * The "recently used" emoji list: most recent first, no duplicates, capped at [maxSize].
 * Pure Kotlin, no Android imports (EmojiRecentsTest). Persistence and encryption live in
 * [EmojiRecentsStore]; this class only holds the list and its on-disk text format.
 *
 * Only emoji the user picked from the panel are ever recorded, never typed text.
 */
class EmojiRecents(private val maxSize: Int = DEFAULT_MAX_SIZE) {

    private val items = ArrayList<String>()

    /** Move [emoji] to the front. Returns true if the list changed (so the caller saves). */
    fun record(emoji: String): Boolean {
        if (emoji.isEmpty() || emoji.contains('\n')) return false
        if (items.firstOrNull() == emoji) return false
        items.remove(emoji)
        items.add(0, emoji)
        while (items.size > maxSize) items.removeAt(items.size - 1)
        return true
    }

    fun list(): List<String> = items.toList()

    fun replaceAll(emoji: List<String>) {
        items.clear()
        for (e in emoji) {
            if (e.isEmpty() || e.contains('\n') || items.contains(e)) continue
            items.add(e)
            if (items.size == maxSize) break
        }
    }

    fun clear() = items.clear()

    companion object {
        const val DEFAULT_MAX_SIZE = 32

        /** One emoji per line, UTF-8. */
        fun serialize(emoji: List<String>): ByteArray =
            emoji.joinToString("\n").toByteArray(Charsets.UTF_8)

        fun deserialize(bytes: ByteArray): List<String> =
            String(bytes, Charsets.UTF_8).split('\n').filter { it.isNotEmpty() }
    }
}
