#!/usr/bin/env bash
# One-off look check of the star puzzles (branch only, never merged): DEV menu -> "Tour of skies", screenshots all along.
set -x
APK="$1"; PKG=com.littlewitch.gogo; OUT=storyout; mkdir -p $OUT
A() { timeout 40 adb "$@"; }
timeout 180 adb install -r "$APK"
A shell pm grant $PKG android.permission.ACTIVITY_RECOGNITION || true
A shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
A shell settings put system accelerometer_rotation 0
A shell settings put system user_rotation 1
A shell settings put secure immersive_mode_confirmations confirmed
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
A shell am start -n $PKG/.MainActivity; sleep 14; shot 00-start 640
SZ=$(A shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); P1=${SZ%x*}; P2=${SZ#*x}; W=$(( P1 > P2 ? P1 : P2 )); H=$(( P1 > P2 ? P2 : P1 ))
tapText "DEV"; [ -z "$xy" ] && A shell input tap $((W * 245 / 1000)) $((H * 18 / 1000)); sleep 3; shot 01-dev 640
for i in 1 2 3 4 5 6 7 8; do
  xy=""; tapText "finding Orion"; [ -n "$xy" ] && break
  A shell input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*35/100)) 600; sleep 2
done
sleep 9; shot 10-line1
tapc() { A shell input tap $((W*60/100)) $((H*88/100)); sleep "$1"; }
tapc 1; tapc 3; shot 11-answer1; A shell input tap $((W*50/100)) $((H*49/100)); sleep 3; shot 12-where
tapc 1; tapc 2; shot 13-answer2; A shell input tap $((W*50/100)) $((H*49/100)); sleep 2; shot 14-tap
A shell input tap $((W*20/100)) $((H*70/100)); sleep 0.3; shot 15-miss; sleep 6; shot 16-ring
A shell input tap $((W*66/100)) $((H*30/100)); sleep 3; shot 17-see
tapc 0.5; shot 18-feel; sleep 3; shot 19-lines; sleep 3; shot 20-lit
tapc 1; tapc 3; shot 21-wow; tapc 1; tapc 5; shot 22-puzzle; sleep 3; shot 23-puzzle
grep -iE "littlewitch|AndroidRuntime|FATAL" /tmp/live.txt | tail -80 > $OUT/live.txt
