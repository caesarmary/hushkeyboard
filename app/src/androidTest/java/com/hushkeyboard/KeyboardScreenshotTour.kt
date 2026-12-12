package com.hushkeyboard

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Screenshot tour of the real keyboard, run on an emulator by the "Screenshots" GitHub
 * workflow so changes can be reviewed visually without a phone. It is deliberately tolerant:
 * a missing element is logged and the tour carries on, so one broken step still leaves the
 * other screenshots to look at. It asserts nothing about behaviour; the unit tests do that.
 *
 * Run alone: am instrument -w -e class com.hushkeyboard.KeyboardScreenshotTour ...
 */
@RunWith(AndroidJUnit4::class)
class KeyboardScreenshotTour {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val context = instrumentation.targetContext
    private val pkg = context.packageName
    private val outDir = File(context.getExternalFilesDir(null), "screenshots")

    @Test
    fun tour() {
        outDir.mkdirs()
        outDir.listFiles()?.forEach { it.delete() }
        device.executeShellCommand("ime enable $pkg/.HushKeyboardService")
        device.executeShellCommand("ime set $pkg/.HushKeyboardService")

        for (mode in listOf("light", "dark")) {
            device.executeShellCommand("cmd uimode night ${if (mode == "dark") "yes" else "no"}")
            device.waitForIdle()
            Thread.sleep(1500)

            // 1. Letters, hide button off (the default).
            setHideButton(false)
            openTypingScreen()
            waitFor("key_q")
            shot("01_letters_$mode")

            // 2. Emoji panel. On the first pass recents are empty, so it opens on smileys.
            click("key_emoji")
            waitFor("emoji_grid")
            tabByDescription("Smileys & people")?.click()
            Thread.sleep(500)
            shot("02_emoji_smileys_$mode")
            tabByDescription("Flags")?.click()
            Thread.sleep(500)
            shot("02b_emoji_flags_$mode")

            // 3. Pick a few emoji, then look at the "recently used" tab.
            val grid = device.findObject(By.res(pkg, "emoji_grid"))
            val cells = grid?.children.orEmpty()
            listOf(0, 9, 22).forEach { i -> cells.getOrNull(i)?.click(); Thread.sleep(300) }
            tabByDescription("Food & drink")?.click()
            Thread.sleep(400)
            device.findObject(By.res(pkg, "emoji_grid"))?.children?.getOrNull(3)?.click()
            Thread.sleep(800)
            tabByDescription("Recently used")?.click()
            Thread.sleep(500)
            shot("03_emoji_recents_$mode")

            // 4. Back to letters with the hide button turned on.
            click("key_abc_emoji")
            setHideButton(true)
            openTypingScreen()
            waitFor("suggestion_hide")
            shot("04_hide_button_on_$mode")

            // 5. Tap it: the keyboard should close.
            click("suggestion_hide")
            device.wait(Until.gone(By.res(pkg, "key_q")), 3000)
            Thread.sleep(500)
            shot("05_after_hide_tap_$mode")

            setHideButton(false)
        }
        device.executeShellCommand("cmd uimode night no")
    }

    private fun setHideButton(on: Boolean) {
        context.getSharedPreferences("hush_settings", 0).edit()
            .putBoolean("hide_keyboard_button_enabled", on).commit()
    }

    // System "isn't responding" dialogs on a slow emulator steal focus and close the keyboard.
    private fun dismissSystemDialogs() {
        for (label in listOf("Wait", "Close app", "OK")) {
            device.findObject(By.text(label))?.let {
                println("SCREENSHOT-TOUR: dismissing system dialog via '$label'")
                it.click()
                device.waitForIdle()
            }
        }
    }

    private fun openTypingScreen() {
        dismissSystemDialogs()
        val intent = Intent().setClassName(pkg, "$pkg.TypingTestActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
        device.waitForIdle()
        Thread.sleep(1500)
        dismissSystemDialogs()
        // If the keyboard did not open by itself, tap the text field.
        if (!device.wait(Until.hasObject(By.res(pkg, "key_q")), 4000)) {
            device.findObject(By.res(pkg, "typing_test_field"))?.click()
            Thread.sleep(1500)
            val shown = device.executeShellCommand("dumpsys input_method").lines()
                .filter { it.contains("mInputShown") || it.contains("mCurMethodId") || it.contains("mImeWindowVis") }
                .joinToString(" | ") { it.trim() }
            println("SCREENSHOT-TOUR: ime state: $shown")
        }
    }

    private fun waitFor(id: String): UiObject2? {
        val found = device.wait(Until.findObject(By.res(pkg, id)), 10_000)
        if (found == null) println("SCREENSHOT-TOUR: element not found: $id")
        return found
    }

    private fun click(id: String) {
        val target = waitFor(id) ?: return
        target.click()
        device.waitForIdle()
        Thread.sleep(500)
    }

    private fun tabByDescription(description: String): UiObject2? {
        val tab = device.findObject(By.desc(description))
        if (tab == null) println("SCREENSHOT-TOUR: tab not found: $description")
        return tab
    }

    private fun shot(name: String) {
        device.waitForIdle()
        val ok = device.takeScreenshot(File(outDir, "$name.png"))
        println("SCREENSHOT-TOUR: $name saved=$ok")
    }
}
