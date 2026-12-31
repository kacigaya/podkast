#!/bin/sh
set -eu
app=io.github.kacigaya.podkast
adb install -r -g "$1"
adb logcat -c
launcher=$(adb shell cmd package resolve-activity --brief "$app" | tail -n 1 | tr -d '\r')
[ "$launcher" = "$app/app.podkast.Default" ] || { echo "Unexpected launcher icon: $launcher"; exit 1; }
adb shell am start -W -n "$launcher"

shown=
for _ in $(seq 20); do
  sleep 3
  if adb exec-out uiautomator dump /dev/tty | grep -q "package=\"$app\"[^>]*content-desc=\"Podkast\""; then shown=1; break; fi
done

adb exec-out screencap -p > smoke.png
adb logcat -d -b crash > smoke.log
adb logcat -d >> smoke.log
if grep -E "Process: $app|WM-WorkerFactory.*Could not" smoke.log; then exit 1; fi
adb shell pidof "$app"
[ -n "$shown" ] || { echo "The home page did not appear."; exit 1; }
