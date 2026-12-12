#!/usr/bin/env bash
# Runs inside the emulator step of the Screenshots workflow. Deliberately no `set -e`:
# if one step fails we still want whatever screenshots exist.
set -x
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
# 3-button navigation bar, like the phone the bottom-row overlap was first seen on.
adb shell cmd overlay enable com.android.internal.systemui.navbar.threebutton
sleep 3
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class com.hushkeyboard.KeyboardScreenshotTour \
  com.hushkeyboard.test/androidx.test.runner.AndroidJUnitRunner | tee instrument.log
mkdir -p screenshots
adb pull /sdcard/Android/data/com.hushkeyboard/files/screenshots/. screenshots/
adb logcat -d -s AndroidRuntime:E TestRunner:* System.out:I > logcat.txt
ls -la screenshots
exit 0
