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
  if [ -n "$a" ]; then tapText "$a"; else tap 500 800; fi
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
  local xy k
  for k in 1 2 3 4; do dump; xy=$(python3 /tmp/ui.py /tmp/ui.xml "$1" 2>/dev/null); [ -n "$xy" ] && break; sleep 1.5; done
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
    tap 500 800; sleep 1.2; shot "$1-$(printf %02d $i)" 480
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
    s = re.sub(r'<%s name=\"%s\">[^<]*</%s>\n?' % (kind, name, kind), '', s)
    if kind == 'string': s = s.replace('</map>', '<string name=\"%s\">%s</string>\n</map>' % (name, value))
    else: s = s.replace('</map>', '<%s name=\"%s\" value=\"%s\" />\n</map>' % (kind, name, value))
$1
open('/tmp/save2.xml', 'w').write(s)
"
  A shell "run-as $PKG sh -c 'cat > shared_prefs/gogo_v3.xml'" < /tmp/save2.xml
}
freshStart() {
  A shell am force-stop $PKG; A shell pm clear $PKG; prep; A logcat -c; A shell am start -n $PKG/.MainActivity; sleep 14
  # Once in a while the emulator leaves only the splash after a data wipe: start it again.
  if ! A shell pidof $PKG >/dev/null; then echo "RESTARTED after a dead start" >> $OUT/texts.txt; A shell am force-stop $PKG; A shell am start -n $PKG/.MainActivity; sleep 14; fi
  dump
}
# Drags from star to star (thousandths), with a pause after each link.
link() { swipe $1 $2 $3 $4 700; sleep 1.4; }
restart() { A shell am start -n $PKG/.MainActivity; sleep 12; dump; tap 709 730; sleep 7; }

devPart() {  # $1 = entry, $2 = 1 to scroll down first, $3 = seconds to wait after
  freshStart
  tapText "DEV" 395 44; sleep 2
  if [ "${2:-1}" = 1 ]; then for k in 1 2 3 4 5; do swipe 500 880 500 150 350; sleep 0.6; done; sleep 2; fi
  tapText "$1"; sleep ${3:-5}
}
# A slow drag made of single touch events (thousandths), so the puzzle sees a finger move from star to star.
drag() {
  local a=$((SW * $1 / 1000)) b=$((SH * $2 / 1000)) c=$((SW * $3 / 1000)) d=$((SH * $4 / 1000)) k cmd
  cmd="input motionevent DOWN $a $b"
  for k in 1 2 3 4 5 6 7 8; do cmd="$cmd; input motionevent MOVE $((a + (c - a) * k / 8)) $((b + (d - b) * k / 8))"; done
  cmd="$cmd; input motionevent UP $c $d"
  timeout 90 adb shell "$cmd"; sleep 1.5
  dump; echo "DRAG $* -> $(grep -oE '★ [0-9]+ / [0-9]+' /tmp/ui.xml | head -1)" >> $OUT/texts.txt
}

LESSONS="study list menu map decorate pen quest scene stay steps craftwhen desk deskmake deskplace"
quiet() { editSave "
for g in '$LESSONS'.split(): put('boolean', 'g_' + g, 'true')
put('boolean', 'walkReady', 'false')
$1"; }
back() { A shell input keyevent 4; sleep 2; }
menu() {
  local xy
  for xy in "975 70" "985 110" "990 160" "960 50"; do
    tap $xy; sleep 2; dump; if grep -q 'text="Settings"' /tmp/ui.xml; then echo "MENU opened at $xy" >> $OUT/texts.txt; return 0; fi
  done
  echo "MENU NOT FOUND" >> $OUT/texts.txt
}

# ---- A: after Kamon (DEV "Kamon + Mouhtsue restored"): road sky in the recap, goal line, map notice closes with Back,
# the map corner, the To-Go List, the Star Atlas.
devPart "Kamon + Mouhtsue restored" 0 8
texts a0-landed; shot a0-landed 1000
calm a0
quiet ""
restart; sleep 4; texts a1-goal; shot a1-goal 1000; alive a1
tapText "Witchcraft level" 500 60; sleep 12; texts a2-map; shot a2-map 1000
back; texts a3-afterback; shot a3-afterback 1000
tapText "Witchcraft level" 500 60; sleep 6; texts a4-map2; shot a4-map2 1000
back
tapText "My To-Go List" 120 60; sleep 2; texts a5-list; shot a5-list 1000; back
menu; texts a6-menu; shot a6-menu 1000
tapText "Star Atlas"; sleep 3; texts a7-atlas; shot a7-atlas 1000
tapText "Draw again"; sleep 5; texts a8-again; shot a8-again 1000; alive a8
tapText "=✕" 56 94; sleep 2; texts a9-closed; alive a9
A logcat -d > /tmp/logA.txt
if [ "${ONLY_A:-1}" = 1 ]; then finish; grep -iE "AndroidRuntime|FATAL|OutOfMemory|ANR in|IllegalState|IndexOutOf|NullPointer" /tmp/logA.txt | cut -c1-240 | tail -300 > $OUT/logA.txt; exit 0; fi

# ---- B: tonight's sky at the Observatory.
quiet "put('string', 'scene', 'observatory')"
restart; sleep 4; texts b1-obs; shot b1-obs 1000
tapText "Tonight's sky"; sleep 3; texts b2-line; shot b2-line 1000
for i in 1 2 3; do tap 500 800; sleep 2; done
sleep 3; texts b3-puzzle; shot b3-puzzle 1000; alive b3
back; back
A logcat -d > /tmp/logB.txt

# ---- C: a rescue's ending (as if Mouhtsue's rescue had just been finished), then "welcome back" after 3 days away.
quiet "put('int', 'rescueThanks', '8')"
restart; sleep 3; texts c1-rescue; shot c1-rescue 1000
for i in 1 2 3; do tap 500 800; sleep 2; done
quiet "put('string', 'lastOpenDay', '2026-12-21')"
restart; sleep 3; texts c2-welcome; shot c2-welcome 1000
for i in 1 2 3; do tap 500 800; sleep 2; texts c3-line$i; done
alive c3
A logcat -d > /tmp/logC.txt

# ---- D: the chest's first opening: Gogo's intro, then the star lock.
quiet "put('boolean', 'g_chestlock', 'false')
put('boolean', 'g_chestopen', 'false')"
restart; sleep 3; menu; tapText "=Pen"; sleep 3; texts d1-chest; shot d1-chest 1000
for i in 1 2 3; do tap 500 800; sleep 2; done
sleep 2; texts d2-lock; shot d2-lock 1000; alive d2
back; back
A logcat -d > /tmp/logF.txt

# ---- E: the opening story after 8 hours away ("Last time..."), then the chapter card.
freshStart
A shell am force-stop $PKG
cat > /tmp/pro.xml <<'X'
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <int name="at" value="60" />
    <long name="t" value="1766600000000" />
</map>
X
A shell "run-as $PKG sh -c 'cat > shared_prefs/gogo_prologue.xml'" < /tmp/pro.xml
A shell am start -n $PKG/.MainActivity; sleep 12; dump; tap 709 730; sleep 8; texts e1-recap; shot e1-recap 1000; alive e1
tap 30 500; sleep 2; texts e2-after; shot e2-after 1000
devPart "1. The Atelier" 1 1.5
shot e3-card 1000; sleep 0.5; shot e3-card2 1000; texts e3-card
A logcat -d > /tmp/logG.txt

# ---- F: the ash scene's first line, the player's, in a gold answer bar.
A shell am force-stop $PKG
A shell am start -n $PKG/.AshActivity; sleep 8; texts f0-title; shot f0-title 1000
tapText "Play" 500 700; sleep 4; shot f1-line 1000; texts f1-line; sleep 3; shot f2-line 1000
alive f2
A logcat -d > /tmp/logH.txt

finish
for n in A B C F G H; do grep -iE "AndroidRuntime|FATAL|OutOfMemory|ANR in|IllegalState|IllegalArgument|IndexOutOf|NullPointer" /tmp/log$n.txt | cut -c1-240 | tail -300 > $OUT/log$n.txt; done
exit 0
