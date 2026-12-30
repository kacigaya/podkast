#!/bin/sh
set -eu
app=io.github.kacigaya.podkast
adb install -r -g "$1"
adb logcat -c
adb shell am start -W -n "$app/app.podkast.AppActivity"
sleep 20
adb exec-out screencap -p > smoke.png
adb logcat -d -b crash > smoke.log
adb logcat -d >> smoke.log
if grep -E "Process: $app|WM-WorkerFactory.*Could not" smoke.log; then exit 1; fi
adb shell pidof "$app"
adb shell dumpsys activity activities | grep -E "ResumedActivity.*$app"
