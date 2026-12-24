#!/usr/bin/env bash
# One-off check for the thread "Review transitions between scenes and puzzles" (branch only, never merged).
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
    elif (t.group(1).lower() == want[1:].lower()) if want.startswith('=') else (want in t.group(1)): print((x0 + x1) // 2, (y0 + y1) // 2); break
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
# A point (x y, 0..1) of a story painting W x H under the story camera (cx cy zoom), in thousandths (KamonStage.kt camPoint).
camspot() { python3 -c "
import sys
W,H,CX,CY,Z,X,Y=map(float,sys.argv[1:8]); w,h=$SW.0,$SH.0
k=max(w/W,h/H)*max(1.0,Z)
ox=min(max(w/2-CX*W*k,w-W*k),0.0); oy=min(max(h/2-CY*H*k,h-H*k),0.0)
print(int((ox+X*W*k)*1000/w), int((oy+Y*H*k)*1000/h))" "$@"; }
ANSWERS="So this is where you live|The bucket is still there|Can we keep her|Is she wet"
# One step of a dialogue: picks the first answer when there is a choice, else taps to go on.
vnStep() {
  local a; a=$(grep -oE "$ANSWERS" /tmp/ui.xml 2>/dev/null | head -1)
  if [ -n "$a" ]; then tapText "$a"; else tap 500 560; fi
}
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

seen() { A shell run-as $PKG cat shared_prefs/gogo_v3.xml | grep -oE 'name="(ashDone|tutorial|circle_atelier|scene|xp|points)"[^/]*' | tr '\n' ' ' | sed "s/^/SAVE $1: /" >> $OUT/texts.txt; echo >> $OUT/texts.txt; }
editSave() {  # $1 = python code run on s (the save's xml)
  A shell am force-stop $PKG; sleep 1
  A shell run-as $PKG cat shared_prefs/gogo_v3.xml > /tmp/save.xml
  python3 -c "
import re
s = open('/tmp/save.xml').read()
def put(kind, name, value):
    global s
    s = re.sub(r'<%s name=\"%s\"[^>]*/>\n?' % (kind, name), '', s)
    s = s.replace('</map>', '<%s name=\"%s\" value=\"%s\" />\n</map>' % (kind, name, value))
$1
open('/tmp/save2.xml', 'w').write(s)
"
  A shell "run-as $PKG sh -c 'cat > shared_prefs/gogo_v3.xml'" < /tmp/save2.xml
}
freshStart() { A shell am force-stop $PKG; A shell pm clear $PKG; prep; A logcat -c; A shell am start -n $PKG/.MainActivity; sleep 14; dump; }
restart() { A shell am start -n $PKG/.MainActivity; sleep 12; dump; tap 709 730; sleep 7; }

# ---- R1: the game as it opens after the ash scene (DEV "Atelier"), then the way to the Glowing Cave and the lessons that follow.
freshStart
tapText "DEV" 330 42; sleep 2
tapText "Atelier (skip" 229 200; sleep 1.6
shot r00-card 1000; texts r00-card
sleep 4.5
shot r01-atelier 1000; texts r01-atelier; alive r01; seen r01
for i in $(seq 1 12); do
  dump; if grep -q 'Tap the glowing circle' /tmp/ui.xml; then echo "RUNES LESSON after $i turns" >> $OUT/texts.txt; break; fi
  vnStep; sleep 2.2; texts r01-line$i; [ $i = 3 ] && shot r01-line3 900
done
shot r01b-lesson 1000
# Stand-in for drawing the Atelier's constellation: the save gets what placeCrystals gives (circle done, cave open, 100 XP).
editSave "
put('boolean', 'circle_atelier', 'true'); put('long', 'xp', '100')
if 'name=\"scenesOpen\"' in s: s = s.replace('<set name=\"scenesOpen\">', '<set name=\"scenesOpen\">\n<string>cave</string>')
else: s = s.replace('</map>', '<set name=\"scenesOpen\"><string>atelier</string><string>cave</string></set>\n</map>')
"
restart
texts r02-back; shot r02-back 1000
for i in 1 2 3 4 5 6 7 8 9; do dump; if grep -q 'text="Go there"' /tmp/ui.xml; then break; fi; texts r02-vn$i; vnStep; sleep 2.5; done
texts r03-goto; shot r03-goto 1000
tapText "=Go there"; sleep 4; texts r04-cave-4s; shot r04-cave-4s 1000
sleep 4; texts r04-cave-8s; shot r04-cave-8s 1000
sleep 6; texts r04-cave-14s; shot r04-cave-14s 1000
# Every lesson that comes, answered as a player would (its lit target), until the Pen lesson or 26 turns.
for i in $(seq 1 6); do
  dump; echo "== r05-$i" >> $OUT/texts.txt; python3 /tmp/ui.py /tmp/ui.xml >> $OUT/texts.txt 2>&1
  if grep -q 'Open my list' /tmp/ui.xml; then tapText "My To-Go List!" 80 60; sleep 3; texts r05-$i-list; shot r05-$i-list 900; A shell input keyevent 4
  elif grep -q 'Tap the roll' /tmp/ui.xml; then tap 968 185
  elif grep -q 'Tap the Map' /tmp/ui.xml; then tapText "=Map"; sleep 4; texts r05-$i-map; shot r05-$i-map 900; A shell input keyevent 4
  elif grep -q 'Tap Decorate' /tmp/ui.xml; then tapText "=Decorate"; sleep 7; texts r05-$i-decorate; shot r05-$i-decorate 900; seen r05-$i
  elif grep -q 'Tap the Pen' /tmp/ui.xml; then shot r05-$i-pen 900; echo "PEN LESSON at turn $i" >> $OUT/texts.txt; break
  elif grep -q 'text="Continue"' /tmp/ui.xml; then tapText "=Continue"
  else tap 300 420; fi
  sleep 2.5
done
shot r06-end 1000; texts r06-end; alive r06; seen r06
A logcat -d > /tmp/logA.txt

# ---- R2: Kamon restored (DEV jump), lessons marked as seen, then the map's ley line panel.
freshStart
tapText "DEV" 330 42; sleep 2
tapText "Kamon + Mouhtsue" 229 305; sleep 8; calm r10; texts r10-jumped
editSave "
for k in ['study', 'list', 'menu', 'map', 'decorate', 'pen', 'quest', 'steps', 'stay', 'desk']: put('boolean', 'g_' + k, 'true')
"
restart
calm r11; texts r11-back; shot r11-back 1000
tapText "The Lantern Grove" 500 50; sleep 6; texts r12-map; shot r12-map 1000; alive r12
A logcat -d > /tmp/logB.txt

# ---- R3: Back pressed during the ash scene (story version, DEV "Ash scene"), then a restart.
freshStart
tapText "DEV" 330 42; sleep 2
tapText "=Ash scene" 229 230; sleep 14; shot r20-ash 1000; seen r20
A shell input keyevent 4; sleep 3; texts r21-ask; shot r21-ask 1000; seen r21-ask
tapText "=Stay"; sleep 4; texts r21-stayed; shot r21-stayed 1000; seen r21-stayed; alive r21
A shell input keyevent 4; sleep 3; tapText "=Leave"; sleep 6; texts r21-after-leave; shot r21-after-leave 1000; seen r21
A shell am force-stop $PKG; sleep 1; restart; texts r22-restart; shot r22-restart 1000; seen r22
A logcat -d > /tmp/logC.txt

# ---- R4: Gogo's seal on Amasu's notes (DEV "The files"): her lines, the floor to tap, the Telescope puzzle.
devPart() {
  freshStart
  tapText "DEV" 330 42; sleep 2
  for k in 1 2 3 4 5; do swipe 500 880 500 150 350; sleep 0.6; done
  tapText "$1"; sleep 5
}
devPart "The files"
for i in $(seq 1 14); do
  dump; if grep -q 'Tap the floor' /tmp/ui.xml; then echo "SEAL PROMPT after $i turns" >> $OUT/texts.txt; break; fi
  texts r30-line$i; [ $i = 2 ] && shot r30-line2 900; tap 500 560; sleep 2.2
done
sleep 2; shot r31-floor 1000; texts r31-floor
tap $(camspot 1670 941 0.56 0.66 1.2 0.6 0.88); sleep 4
texts r32-puzzle; shot r32-puzzle 1000; alive r32
A logcat -d > /tmp/logD.txt

# ---- R5: the giant shield (DEV "The giant shield"): the fight goes on to the shield's stars, then its puzzle.
devPart "The giant shield"
for i in $(seq 1 30); do
  dump; if grep -q 'Tap the shield' /tmp/ui.xml; then echo "SHIELD PROMPT after $i turns" >> $OUT/texts.txt; break; fi
  tap 500 560; sleep 2
done
sleep 1; shot r40-shield 1000; texts r40-shield
tap $(camspot 1672 941 0.5 0.62 1 0.506 0.39); sleep 4
texts r41-puzzle; shot r41-puzzle 1000; alive r41
A logcat -d > /tmp/logE.txt

finish
for n in A B C D E; do grep -iE "AndroidRuntime|FATAL|OutOfMemory|ANR in|IllegalState|IllegalArgument|IndexOutOf|NullPointer" /tmp/log$n.txt | cut -c1-240 | tail -300 > $OUT/log$n.txt; done
exit 0
