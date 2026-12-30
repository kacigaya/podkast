#!/bin/sh
set -eu
app=io.github.kacigaya.podkast
adb install -r "$1"
adb logcat -c
adb shell am start -W -n "$app/app.podkast.AppActivity"
sleep 20
adb exec-out screencap -p > smoke.png
adb logcat -d -b crash | tee /dev/stderr | grep -q "$app" && exit 1
adb logcat -d | grep -E 'WM-WorkerFactory.*(Could not|Class not)' && exit 1
adb shell pidof "$app"
adb shell dumpsys activity activities | grep -E "ResumedActivity.*$app"
