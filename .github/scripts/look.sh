#!/usr/bin/env bash
# One-off look check of the star puzzle (branch only, never merged): DEV menu -> a rule's puzzle, then a puzzle that solves itself.
set -x
APK="$1"; PKG=com.littlewitch.gogo; OUT=storyout; mkdir -p $OUT
A() { timeout 40 adb "$@"; }
timeout 180 adb install -r "$APK"
A shell pm grant $PKG android.permission.ACTIVITY_RECOGNITION || true
A shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
A shell settings put system accelerometer_rotation 0
A shell settings put system user_rotation 1
(adb logcat -b main,system,crash -v time > /tmp/live.txt 2>&1 &)
cat > /tmp/j.py <<'P'
import io, sys
from PIL import Image
try:
    im = Image.open(io.BytesIO(sys.stdin.buffer.read())).convert('RGB'); w = int(sys.argv[2])
    im.resize((w, w * im.size[1] // im.size[0])).save(sys.argv[1], quality=85)
except Exception as e: print('no picture', e)
P
cat > /tmp/ui.py <<'P'
import re, sys
s = open(sys.argv[1], encoding='utf-8', errors='ignore').read(); want = sys.argv[2]
for m in re.finditer(r'<node [^>]*>', s):
    n = m.group(0); t = re.search(r' text="([^"]*)"', n); b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
    if t and b and want in t.group(1):
        x0, y0, x1, y1 = map(int, b.groups()); print((x0 + x1) // 2, (y0 + y1) // 2); break
P
shot() { A exec-out screencap -p | python3 /tmp/j.py "$OUT/$1.jpg" "${2:-1000}"; }
tapText() {
  A shell rm -f /sdcard/ui.xml; timeout 25 adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; A shell cat /sdcard/ui.xml > /tmp/ui.xml
  xy=$(python3 /tmp/ui.py /tmp/ui.xml "$1"); echo "TAP '$1' -> $xy" >> $OUT/log.txt; [ -n "$xy" ] && A shell input tap $xy
}
A shell settings put secure immersive_mode_confirmations confirmed; A shell am start -n $PKG/.MainActivity; sleep 14; shot 00-start 640
tapText "DEV"; sleep 3; shot 01-dev 640; grep -o "text=\"[^\"]*\"" /tmp/ui.xml > $OUT/ui0.txt
tapText "1. No dots"; sleep 2.5; shot 10-rule1-a; sleep 3; shot 11-rule1-b
SZ=$(A shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); P1=${SZ%x*}; P2=${SZ#*x}
if [ "$P1" -gt "$P2" ]; then SW=$P1; SH=$P2; else SW=$P2; SH=$P1; fi
tapAt() { A shell input tap $((SW * $1 / 1000)) $((SH * $2 / 600)); }
A shell input keyevent 4; sleep 2; shot 19-back 640
tapAt 500 502; sleep 3; shot 25-crystal
A shell input keyevent 4; sleep 2
tapAt 178 358; sleep 1
for i in $(seq -w 1 40); do shot 3$i-solve; done
sleep 1; shot 99-after 640
grep -iE "littlewitch|AndroidRuntime|FATAL" /tmp/live.txt | tail -80 > $OUT/live.txt
