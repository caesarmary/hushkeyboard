#!/usr/bin/env bash
# Runs inside the emulator step of the Screenshots workflow. Deliberately no `set -e`:
# if one step fails we still want whatever screenshots exist.
set -x
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
# Slow software-rendered emulators often show "Pixel Launcher isn't responding" right after
# boot, which steals focus from the test screen. Hide those dialogs and let the launcher settle.
adb shell settings put global hide_error_dialogs 1
adb shell 'while [ "$(getprop sys.boot_completed)" != "1" ]; do sleep 2; done'
sleep 45
adb shell input keyevent KEYCODE_HOME
# 3-button navigation bar, like the phone the bottom-row overlap was first seen on.
adb shell cmd overlay enable com.android.internal.systemui.navbar.threebutton
sleep 3
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell ime enable com.hushkeyboard/.HushKeyboardService
adb shell ime set com.hushkeyboard/.HushKeyboardService
echo "default IME: $(adb shell settings get secure default_input_method)"
adb shell am instrument -w -e class com.hushkeyboard.KeyboardScreenshotTour \
  com.hushkeyboard.test/androidx.test.runner.AndroidJUnitRunner | tee instrument.log
mkdir -p screenshots
adb pull /sdcard/Android/data/com.hushkeyboard/files/screenshots/. screenshots/
adb logcat -d -s AndroidRuntime:E TestRunner:* System.out:I InputMethodManagerService:* ActivityManager:E > logcat.txt
ls -la screenshots
exit 0
