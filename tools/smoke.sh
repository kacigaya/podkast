#!/bin/sh
set -eu
app=io.github.kacigaya.podkast
adb install -r -g "$1"
adb logcat -c
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p "$app"

shown=
for _ in $(seq 20); do
  sleep 3
  if adb exec-out uiautomator dump /dev/tty | grep -q 'text="Home"'; then shown=1; break; fi
done

adb exec-out screencap -p > smoke.png
adb logcat -d -b crash > smoke.log
adb logcat -d >> smoke.log
if grep -E "Process: $app|WM-WorkerFactory.*Could not" smoke.log; then exit 1; fi
adb shell pidof "$app"
[ -n "$shown" ] || { echo "The home page did not appear."; exit 1; }
