#!/usr/bin/env bash
# Installs the demo on the emulator, walks through a few screens and saves screenshots in screens/.
set -x
APK="$1"
PKG=com.littlewitch.gogo
mkdir -p screens
adb install -r "$APK"
adb shell pm grant $PKG android.permission.ACTIVITY_RECOGNITION || true
adb shell appops set $PKG GET_USAGE_STATS allow || true
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
adb shell am start -n $PKG/.MainActivity
sleep 12

shot() { adb exec-out screencap -p > "screens/$1.png"; }

# Taps the centre of the first view whose text contains $1.
tap() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb pull /sdcard/ui.xml ui.xml >/dev/null
  python3 - "$1" <<'PY'
import re, sys, subprocess
xml = open("ui.xml", encoding="utf-8").read()
for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
    if sys.argv[1] in m.group(1):
        x1, y1, x2, y2 = map(int, m.groups()[1:])
        subprocess.run(["adb", "shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2)])
        print("tapped", m.group(1))
        break
else:
    print("not found:", sys.argv[1])
PY
}

shot 01-welcome
tap "Let's go"
sleep 4
shot 02-atelier-studying
tap "Settings"
sleep 2
shot 03-settings
tap "Out exploring"
sleep 1
tap "✕"
sleep 3
shot 04-teleport-out
sleep 10
shot 05-outdoors-exploring
sleep 8
shot 06-outdoors-walking
tap "Settings"
sleep 2
tap "Auto"
sleep 1
tap "✕"
sleep 4
shot 07-teleport-in
sleep 10
shot 08-back-indoors
exit 0
