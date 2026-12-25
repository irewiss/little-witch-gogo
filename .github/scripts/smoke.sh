#!/usr/bin/env bash
# One-off crash check of the rework (branch only, never merged): the developer jump "Kamon + Mouhtsue restored", a quest
# light, its story and puzzle, the Quests list, the map; a far town's cleaning and circle; a new game in the Atelier.
set -x
APK="$1"; PKG=com.littlewitch.gogo; OUT=storyout; mkdir -p $OUT
A() { timeout 40 adb "$@"; }
prep() {
  A shell pm grant $PKG android.permission.ACTIVITY_RECOGNITION || true
  A shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
  A shell appops set $PKG GET_USAGE_STATS allow || true
}
timeout 180 adb install -r "$APK"; prep
(adb logcat -b main,system,crash -v time > /tmp/live.txt 2>&1 &)
(while sleep 0.5; do q=$(pgrep -f qemu-system | head -1); [ -n "$q" ] && echo "$(date +%T.%N | cut -c1-12) rss_kb=$(ps -o rss= -p $q) host_avail_mb=$(free -m | awk '/Mem:/{print $7}')"; done > /tmp/emu-rss.txt 2>&1 &)
finish() {
  grep -iE "littlewitch|AndroidRuntime|FATAL|lowmemory|lmkd|Out of memory|oom|panic|watchdog|OpenGLRenderer|EGL|gralloc|F libc|DEBUG  :|Fatal signal|ActivityManager: (Process|Kill|Start|Low|Force)|Choreographer|ANR" /tmp/live.txt | cut -c1-260 | tail -700 > $OUT/live.txt
  tail -60 /tmp/live.txt | cut -c1-260 > $OUT/live-tail.txt
  tail -120 /tmp/emu-rss.txt > $OUT/emu-rss.txt
}
A shell settings put system accelerometer_rotation 0
A shell settings put system user_rotation 1
A shell settings put secure immersive_mode_confirmations confirmed || true
cat > /tmp/j.py <<'P'
import io, sys
from PIL import Image
try:
    im = Image.open(io.BytesIO(sys.stdin.buffer.read())).convert('RGB'); w = int(sys.argv[2])
    im.resize((w, w * im.size[1] // im.size[0])).save(sys.argv[1], quality=78)
except Exception as e: print('no picture', e)
P
cat > /tmp/ui.py <<'P'
import re, sys
try: s = open(sys.argv[1], encoding='utf-8', errors='ignore').read()
except Exception: sys.exit(0)
want = sys.argv[2] if len(sys.argv) > 2 else None
for m in re.finditer(r'<node [^>]*>', s):
    n = m.group(0)
    t = re.search(r' text="([^"]*)"', n); b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
    if not t or not t.group(1) or not b: continue
    x0, y0, x1, y1 = map(int, b.groups())
    if want is None: print(t.group(1)[:140], f'@{(x0 + x1) // 2},{(y0 + y1) // 2}')
    elif (t.group(1) == want[1:]) if want.startswith('=') else (want in t.group(1)): print((x0 + x1) // 2, (y0 + y1) // 2); break
P
# SHOTS=0: no screen capture (on this emulator a capture while a blurred window shows, like the check-in, ends the emulator).
SHOTS=1
shot() { [ "$SHOTS" = 1 ] || return 0; A exec-out screencap -p | python3 /tmp/j.py "$OUT/$1.jpg" "${2:-640}"; }
SZ=$(A shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); P1=${SZ%x*}; P2=${SZ#*x}
if [ "${P1:-0}" -gt "${P2:-0}" ]; then SW=$P1; SH=$P2; else SW=${P2:-2400}; SH=${P1:-1080}; fi
echo "SCREEN ${SW}x${SH}" >> $OUT/texts.txt
tap() { A shell input tap $((SW * $1 / 1000)) $((SH * $2 / 1000)); }  # thousandths of the screen
swipe() { A shell input swipe $((SW * $1 / 1000)) $((SH * $2 / 1000)) $((SW * $3 / 1000)) $((SH * $4 / 1000)) ${5:-600}; }
# A point of a painting (w h, Gogo's feet x, point x y) on screen, in thousandths, as the game frames it (Scene.kt SceneLayout).
spot() { python3 -c "
import sys
W,H,F,X,Y=map(float,sys.argv[1:6]); sw,sh=$SW.0,$SH.0
k=max(sw/W,sh/H); vw=sw/k; mp=max(W-vw,0.0); pan=min(max(F-vw/2,0.0),mp)
dx=-pan*k if mp>0 else (sw-W*k)/2; dy=(sh-H*k)/2
print(int((dx+X*k)*1000/sw), int((dy+Y*k)*1000/sh))" "$@"; }
# Light 0 of a place (w h feet_x circle_x circle_y circle_rx circle_ry), as Quests.lightAt puts it.
light0() { python3 -c "
import sys
W,H,F,CX,CY,RX,RY=map(float,sys.argv[1:8]); sw,sh=$SW.0,$SH.0
k=max(sw/W,sh/H); off=min(RX*1.3, sw/k/2*0.72); x=max(min(CX-off,W*0.93),W*0.07)
print(W,H,F,x,CY-RY-H*0.10)" "$@" | { read a b c d e; spot $a $b $c $d $e; }; }
dump1() { rm -f /tmp/ui.xml; A shell rm -f /sdcard/ui.xml; timeout 25 adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; A shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null; }
# A system "isn't responding" window (the emulator's launcher, under load) is answered with Wait, and noted.
dump() {
  local k; dump1
  for k in 1 2 3; do
    grep -q "isn't responding\|isn&apos;t responding" /tmp/ui.xml 2>/dev/null || return 0
    echo "SYSTEM WINDOW: $(grep -o 'text="[^"]*responding[^"]*"' /tmp/ui.xml | head -1)" >> $OUT/texts.txt
    local xy; xy=$(python3 /tmp/ui.py /tmp/ui.xml "Wait" 2>/dev/null); [ -n "$xy" ] && A shell input tap $xy
    sleep 3; dump1
  done
}
texts() { dump; echo "== $1" >> $OUT/texts.txt; python3 /tmp/ui.py /tmp/ui.xml >> $OUT/texts.txt 2>&1; }
# Taps the middle of the first text holding $1, else the spot $2 $3 (thousandths).
tapText() {
  dump; local xy; xy=$(python3 /tmp/ui.py /tmp/ui.xml "$1" 2>/dev/null)
  if [ -n "$xy" ]; then echo "TAPTEXT '$1' at $xy" >> $OUT/texts.txt; A shell input tap $xy
  else echo "TAPTEXT '$1' NOT FOUND" >> $OUT/texts.txt; [ -n "$2" ] && tap $2 $3; fi
}
# Presses Continue while a window asks for it (the check-in after a developer jump), with no capture.
calm() {
  local k; dump
  for k in 1 2 3 4; do
    grep -q 'text="Continue"' /tmp/ui.xml 2>/dev/null || return 0
    echo "CONTINUE pressed ($1)" >> $OUT/texts.txt; python3 /tmp/ui.py /tmp/ui.xml >> $OUT/texts.txt 2>&1
    tapText "=Continue"; sleep 3; dump
  done
}
alive() {
  if A shell pidof $PKG >/dev/null; then echo "alive at $1" >> $OUT/texts.txt; return 0; fi
  echo "THE GAME IS GONE at $1" >> $OUT/texts.txt
  if ! timeout 10 adb get-state >/dev/null 2>&1; then echo "THE DEVICE IS GONE at $1" >> $OUT/texts.txt; finish; exit 0; fi
}
# Taps through a story until the puzzle's Hint button is there.
untilPuzzle() {
  local i; for i in $(seq 1 "$2"); do
    dump; if grep -q 'text="Hint"' /tmp/ui.xml; then echo "PUZZLE after $i turns ($1)" >> $OUT/texts.txt; return 0; fi
    tap 500 560; sleep 1.2; shot "$1-$(printf %02d $i)" 480
  done
  echo "NO PUZZLE after $2 turns ($1)" >> $OUT/texts.txt
}

sleep 20; A shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS; dump; sleep 2; dump
# ---- B: the same save, standing in Matsuyamouh (a far forest town: vines), not cleaned yet.
A shell am force-stop $PKG; A shell pm clear $PKG; prep
A shell am start -n $PKG/.MainActivity; sleep 14; dump
tapText "DEV" 330 42; sleep 2
SHOTS=0
tapText "Kamon + Mouhtsue" 229 305; sleep 8; calm b00; texts b00-jumped
A shell am force-stop $PKG; sleep 1
A shell run-as $PKG cat shared_prefs/gogo_v3.xml > /tmp/save.xml
python3 - <<'P'
import re
s = open('/tmp/save.xml').read()
s = re.sub(r'<string name="scene">[^<]*</string>', '<string name="scene">town_10</string>', s)
open('/tmp/save2.xml', 'w').write(s)
print('scenesOpen town_10:', 'town_10' in s)
P
A shell "run-as $PKG sh -c 'cat > shared_prefs/gogo_v3.xml'" < /tmp/save2.xml
A logcat -c
A shell am start -n $PKG/.MainActivity; sleep 12
dump; tap 709 730; sleep 7; calm b02; texts b02-town; tapText "=Study"; sleep 4; texts b02-study; alive b02; SHOTS=1; shot b02-town 1200; alive b02-shot
# Which wipe opens the map? (run 1: the map opened during these wipes). One small picture after each.
i=0; for y in 170 270 370 470 570 670 770 870 960; do
  i=$((i+1)); swipe 500 $y 10 $y; shot "w$(printf %02d $i)a-y$y" 400; swipe 500 $y 990 $y; shot "w$(printf %02d $i)b-y$y" 400
done
sleep 2; shot b03-wiped 1200; alive b03
# Run 2: a wipe that began on the plaque opened the map. Fixed; if the map is open anyway, say so and close it.
dump; if grep -q 'Show only the ley lines' /tmp/ui.xml; then echo "MAP OPENED DURING THE WIPES" >> $OUT/texts.txt; A shell input keyevent 4; sleep 2; shot b03b-back 800; fi
C=$(spot 1672 941 836 1056 680); echo "CRYSTAL at $C" >> $OUT/texts.txt; tap $C; sleep 0.8; shot b04a-pulled 1200; sleep 0.8; shot b04b-pulled 1200; sleep 1.2; shot b04c-pulled 1200; alive b04; sleep 6; shot b04d-later 800
O=$(spot 1672 941 836 836 690); echo "CIRCLE at $O" >> $OUT/texts.txt; tap $O; sleep 4; shot b05-circle 1000; texts b05-circle
untilPuzzle b06-story 10
sleep 2; shot b07-puzzle 1200; texts b07-puzzle; alive b07
A logcat -d > /tmp/logB.txt


# ---- D (review 2026-12-25): Decorate with an empty bag says so; the Journal lists the cleaned place.
tap 968 185; sleep 2; texts d01-menu; tapText "=Journal"; sleep 3; shot d02-journal 1000; texts d02-journal; A shell input keyevent 4; sleep 2
tap 968 185; sleep 2; tapText "=Decorate"; sleep 9; shot d03-decorate 1200; texts d03-decorate; alive d03
A logcat -d > /tmp/logD.txt
finish
for n in B D; do grep -iE "AndroidRuntime|FATAL|OutOfMemory|ANR in|IllegalState|IllegalArgument|IndexOutOf|NullPointer" /tmp/log$n.txt | cut -c1-240 | tail -300 > $OUT/log$n.txt; done
exit 0
