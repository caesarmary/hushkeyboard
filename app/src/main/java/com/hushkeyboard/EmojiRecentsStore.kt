package com.hushkeyboard

import android.content.Context
import java.io.File

/**
 * Persists the "recently used" emoji list. Thin Android glue around the pure [EmojiRecents],
 * following the same rules as [LearnedWordsStore] (SECURITY.md rule 5):
 *
 *   - Private internal storage ([Context.getFilesDir]), encrypted at rest with its own
 *     hardware-backed Keystore key (AES-256-GCM via [LearnedWordsCipher]).
 *   - Nothing is recorded from excluded fields ([LearnedWordsPolicy]: password/sensitive).
 *   - Cleared together with the learned words from Settings (one-action clear).
 *   - Hardened build ([persist] == false): the list lives in memory only for the life of the
 *     keyboard process, and any file a standard build wrote is deleted on [load].
 *   - Disposable cache: any read/decrypt failure discards the file and starts empty.
 *
 * Only emoji picked from the panel are recorded; this store never sees typed text.
 * Thread-safety: @Synchronized, because loads and saves run on a background executor while the
 * IME thread reads [list].
 */
class EmojiRecentsStore(
    context: Context,
    private val cipher: LearnedWordsCipher = LearnedWordsCipher(KEY_ALIAS),
    private val persist: Boolean = BuildConfig.LEARNED_WORDS_ENABLED,
) {
    private val filesDir: File = context.filesDir
    private val file = File(filesDir, FILE_NAME)
    private val recents = EmojiRecents()

    @Volatile private var snapshot: List<String> = emptyList()

    @Synchronized
    fun load() {
        recents.clear()
        if (!persist) {
            deleteFileQuietly()
        } else if (file.exists()) {
            try {
                recents.replaceAll(EmojiRecents.deserialize(cipher.decrypt(file.readBytes())))
            } catch (_: Throwable) {
                discardAndReset()
            }
        }
        snapshot = recents.list()
    }

    /** Lock-free read for the IME thread. */
    fun list(): List<String> = snapshot

    /** Record a picked emoji, unless the field is excluded. Saves when the list changed. */
    @Synchronized
    fun record(emoji: String, inputType: Int?) {
        if (LearnedWordsPolicy.isFieldExcludedFromLearning(inputType)) return
        if (!recents.record(emoji)) return
        snapshot = recents.list()
        if (persist) save()
    }

    @Synchronized
    fun clear() {
        recents.clear()
        snapshot = emptyList()
        deleteFileQuietly()
        try { cipher.deleteKey() } catch (_: Throwable) { }
    }

    private fun save() {
        try {
            val tmp = File(filesDir, "$FILE_NAME.tmp")
            tmp.writeBytes(cipher.encrypt(EmojiRecents.serialize(recents.list())))
            if (!tmp.renameTo(file)) {
                file.delete()
                tmp.renameTo(file)
            }
        } catch (_: Throwable) {
            // Saving recents is best-effort; the in-memory list keeps working.
        }
    }

    private fun discardAndReset() {
        deleteFileQuietly()
        try { cipher.deleteKey() } catch (_: Throwable) { }
        recents.clear()
    }

    private fun deleteFileQuietly() {
        try { file.delete() } catch (_: Throwable) { }
        try { File(filesDir, "$FILE_NAME.tmp").delete() } catch (_: Throwable) { }
    }

    companion object {
        const val FILE_NAME = "emoji_recents.bin"
        private const val KEY_ALIAS = "hushkeyboard_emoji_recents_key"

        @Volatile private var instance: EmojiRecentsStore? = null

        /** One shared instance so the keyboard and the Settings "clear" act on the same list. */
        fun getInstance(context: Context): EmojiRecentsStore =
            instance ?: synchronized(this) {
                instance ?: EmojiRecentsStore(context.applicationContext).also {
                    it.load()
                    instance = it
                }
            }
    }
}
