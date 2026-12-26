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
sleep 5; timeout 180 adb install -r "$APK"; prep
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


sleep 15; A shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS; dump; sleep 2; dump
start() { A shell am start -n $PKG/.MainActivity; sleep ${1:-13}; dump; }
# Reads, edits and writes the save (python code in $1 works on the text s).
edit() {
  A shell am force-stop $PKG; sleep 1
  A shell run-as $PKG cat shared_prefs/gogo_v3.xml > /tmp/save.xml
  python3 -c "
import re
s=open('/tmp/save.xml').read()
def rm(k):
    global s
    s=re.sub(r'\s*<(string|int|long|boolean|float) name=\"'+k+r'\"[^>]*/>','',s); s=re.sub(r'\s*<string name=\"'+k+r'\">[^<]*</string>','',s); s=re.sub(r'\s*<set name=\"'+k+r'\">.*?</set>','',s,flags=re.S)
def put(x):
    global s
    s=s.replace('</map>',x+'\n</map>')
$1
open('/tmp/save2.xml','w').write(s)"
  A shell "run-as $PKG sh -c 'cat > shared_prefs/gogo_v3.xml'" < /tmp/save2.xml
}
keys() { A shell run-as $PKG cat shared_prefs/gogo_v3.xml | grep -E "link|pickNew|scenesOpen|ash_|clean_|circle_|<string>|scene\"|points|set|tutorial\"" | cut -c1-200 > $OUT/save-$1.txt; }
# Taps on (through dialogue boxes) until the text $2 is on screen, at most $3 times.
until_() {
  local i; for i in $(seq 1 "$3"); do dump; if grep -q "$2" /tmp/ui.xml; then echo "FOUND '$2' after $i ($1)" >> $OUT/texts.txt; return 0; fi
    python3 /tmp/ui.py /tmp/ui.xml | head -12 | sed "s/^/   $1.$i /" >> $OUT/texts.txt; tap 500 ${4:-820}; sleep 1.5; done
  echo "NOT FOUND '$2' ($1)" >> $OUT/texts.txt; return 1
}
wait_() { local i; for i in $(seq 1 "$3"); do dump; if grep -q "$2" /tmp/ui.xml; then echo "SEEN '$2' at $i ($1)" >> $OUT/texts.txt; return 0; fi; sleep 1; done; echo "NOT SEEN '$2' ($1)" >> $OUT/texts.txt; return 1; }


# Closes any lesson window (taps its "tap" sign and its last button).
lessons() { local k xy miss=0; for k in $(seq 1 14); do dump
  xy=$(python3 /tmp/ui.py /tmp/ui.xml "Got it!"); [ -z "$xy" ] && xy=$(python3 /tmp/ui.py /tmp/ui.xml "tap ▾")
  if [ -n "$xy" ]; then A shell input tap $xy; sleep 1.5; miss=0; else miss=$((miss+1)); [ $miss -ge 3 ] && return 0; sleep 1.5; fi; done; }
seenAll() { edit "
for k in ['bar','study','steps','list','quest','menu','map','craft','craft2','decorate','decorate2','desk','pen0','pen','stay','craftwhen','deskgo','deskgo2','deskplace','walk','scene']: rm('g_'+k); put('<boolean name=\"g_'+k+'\" value=\"true\" />')
"; }
jump() { A shell pm clear $PKG; prep; A logcat -c; start 15; tapText "DEV" 330 42; sleep 2; tapText "$1" 200 500; sleep 8; calm "$1"; }
relaunch() { start 13; tap 709 730; sleep 7; calm relaunch; }
mapshots() { local i; for i in $(seq 1 ${2:-22}); do shot $1-$(printf %02d $i) 700; sleep 0.4; done; }

if [ "$PART" = A ]; then
jump "one circle left"
O=$(spot 4344 1448 2160 2160 1160); tap $O; sleep 4
until_ a04 'text="Hint"' 8
wait_ a05 "last circle\|last one" 30; shot a05-lastlink 900; texts a05
A shell am force-stop $PKG; sleep 1; relaunch; shot a08-relaunch 1200; texts a08
for i in 1 2 3 4; do tap 500 560; sleep 1.5; done; shot a09-chip 1200; texts a09
lessons; tapText "★ Draw the" 673 328; sleep 3; shot a10-link 1000; texts a10
wait_ a11 "open!\|Which town" 1; mapshots a11 28; texts a12; shot a12-map 1200; keys a12; alive a12
sleep 2; for i in 1 2 3 4 5 6; do dump; grep -q "Tap one on" /tmp/ui.xml && break; A shell input tap 300 110; sleep 2.5; done; sleep 2; shot a13-map 1200; texts a13
tap 531 278; sleep 2; shot a14-card 1200; texts a14
tapText "=Teleport" 830 690; sleep 1; shot a15 900; sleep 9; shot a15-arrived 1200; texts a15; alive a15
for i in 1 2 3 4; do tap 500 820; sleep 1.5; done; shot a16 1200; texts a16
fi

if [ "$PART" = B ]; then
jump "Kamon + Mouhtsue restored"; seenAll
edit "
for k in ['linkMig','linkSeen','pickNew','linked_[0-9]+','linkSky_[0-9]+','ash_[a-z0-9_]+','scenesOpen','points','circle_grand_library','clean_grand_library']: rm(k)
put('<set name=\"scenesOpen\"><string>atelier</string><string>cave</string><string>observatory</string><string>tea_garden</string><string>unnamed_temple</string></set><long name=\"points\" value=\"5000\" /><boolean name=\"circle_unnamed_temple\" value=\"true\" /><boolean name=\"clean_unnamed_temple\" value=\"true\" />')
"
keys b00; relaunch; shot b01 1200; texts b01; lessons; shot b02 1200; keys b01; alive b01
tap 968 185; sleep 2; shot b03-menu 900; tapText "=Map" 860 300; sleep 6; shot b04-map 1200; texts b04; lessons; alive b04; shot b05-map 1200; texts b05
tap 913 417; sleep 2; shot b06-card 1200; texts b06
tap 707 772; sleep 2; shot b07-card 1200; texts b07
fi

# A point (dx dy, painting pixels from a small circle at $1 $2) on the zoomed view, in screen pixels.
zp() { python3 -c "
import sys
cx,cy,ox,oy=map(float,sys.argv[1:5]); W,H=1672.0,941.0; sw,sh=$SW.0,$SH.0
k=max(sw/W,sh/H); vw=sw/k; mp=max(W-vw,0.0); fx=858.0 if cy>650 else 836.0
pan=min(max(fx-vw/2,0.0),mp); dx=-pan*k if mp>0 else (sw-W*k)/2; dy=(sh-H*k)/2
z=1.6; x=dx+cx*k; y=dy+cy*k
def cl(v,a,b): return max(a,min(b,v))
tx=cl(sw*.5-x*z,sw-sw*z,0); ty=cl(sh*.62-y*z,sh-sh*z,0)
print(int((x+ox*k)*z+tx),int((y+oy*k)*z+ty))" "$@"; }
rub() { # $1 $2 circle
  local r y a b; for r in 1 2 3; do for y in -56 -34 -12 10; do a=$(zp $1 $2 -115 $y); b=$(zp $1 $2 115 $y); A shell input swipe $a $b 350; A shell input swipe $b $a 350; done; done; }
twist() {
  local pts=""; for q in $(seq 0 40); do pts="$pts $(python3 -c "
import math
a=$q*2*math.pi/11
print(round(math.cos(a)*62,1), round(-26+math.sin(a)*50,1))" | { read x y; zp $1 $2 $x $y; } | tr ' ' ',')"; done
  A shell "f=1; for p in $pts; do x=\${p%,*}; y=\${p#*,}; if [ \$f = 1 ]; then input motionevent DOWN \$x \$y; f=0; else input motionevent MOVE \$x \$y; fi; done; input motionevent UP \$x \$y"; }

if [ "$PART" = C ]; then
jump "(forest)"; seenAll; relaunch
lessons; sleep 2; shot c01-town 1200; texts c01; for i in 1 2 3; do tap 500 300; sleep 1.5; done; shot c02-lesson 1200; texts c02
X=268; Y=580; A shell input tap $(spot 1672 941 836 $X $Y | { read a b; echo $((SW*a/1000)) $((SH*b/1000)); }); sleep 0.5; shot c03-in 900; sleep 2.5; shot c04-zoom 1200; texts c04; alive c04
a=$(zp $X $Y -115 -50); b=$(zp $X $Y 115 -50); A shell input swipe $a $b 350; A shell input swipe $b $a 350; shot c05-rub 1000; rub $X $Y; sleep 1; shot c06-clear 1200; texts c06; keys c06
twist $X $Y; shot c07-twist 1000; sleep 2; shot c08-pop 1200; texts c08; keys c08; alive c08
sleep 3; A shell input tap $(zp $X $Y 0 0); sleep 2; shot c09-sky 1000; wait_ c10 "It works" 25; shot c10-works 1200; texts c10; keys c10
for i in 1 2 3 4 5; do sleep 1; shot c11-$i 800; done; texts c11; sleep 3
X=1404; A shell input tap $(spot 1672 941 836 $X $Y | { read a b; echo $((SW*a/1000)) $((SH*b/1000)); }); sleep 3; shot c12-over 1200; texts c12
sh_() { python3 -c "
import math
i=$1; a=(i+.5)*math.pi/3; print(round(math.cos(a)*105*.98,1), round(math.sin(a)*26*1.05-(9+i*4.2),1))" | { read x y; zp $X $Y $x $y; }; }
A shell input tap $(sh_ 0); sleep 0.6; A shell input tap $(sh_ 5); sleep 0.4; shot c13-wrong 1200; texts c13; sleep 1
for i in 0 1 2 3 4 5; do A shell input tap $(sh_ $i); sleep 0.5; [ $i = 2 ] && shot c14-half 1000; done; sleep 0.6; shot c15-big 1200; texts c15; keys c15
a=$(zp $X $Y 0 -38); b=$(zp $X $Y 6 -120); A shell input swipe $a $b 500; shot c16-pull 1000; A shell input swipe $a $b 500; A shell input swipe $a $b 500; sleep 2; shot c17-out 1200; texts c17; keys c17; alive c17
sleep 4; lessons; A shell input tap $(zp $X $Y 0 0); sleep 2; shot c18-sky 900; wait_ c19 "last circle\|last one" 30; shot c19-last 1200; texts c19; keys c19
for i in 1 2 3 4 5; do dump; grep -q 'text="Hint"' /tmp/ui.xml && break; tap 500 820; sleep 1.5; done; shot c20-link 1000; texts c20
wait_ c20 "open!\|Which town\|Ley Lines" 25; mapshots c21 26; texts c22; shot c22-map 1200; keys c22; alive c22
fi

if [ "$PART" = D ]; then
n=0; for w in "(temple, one circle)" "(blossom)" "(coast)" "(snow)"; do n=$((n+1)); jump "$w"; seenAll; relaunch; lessons; sleep 1; shot d$n-town 1200; texts d$n; for i in 1 2 3; do tap 500 300; sleep 1.3; done; shot d$n-lesson 900
  if [ $n = 1 ]; then X=1392; Y=690; else X=268; Y=580; fi
  [ $n = 1 ] && A shell input tap $(spot 1672 941 858 $X $Y | { read a b; echo $((SW*a/1000)) $((SH*b/1000)); }) || A shell input tap $(spot 1672 941 836 $X $Y | { read a b; echo $((SW*a/1000)) $((SH*b/1000)); }); sleep 3; shot d$n-zoom 1200; texts d$n-zoom
  a=$(zp $X $Y -115 -50); b=$(zp $X $Y 115 -50); A shell input swipe $a $b 350; A shell input swipe $b $a 350; shot d$n-rub 1000; rub $X $Y; sleep 1; shot d$n-clear 1200; A shell input keyevent 4; sleep 2; shot d$n-back 900; texts d$n-back; alive d$n; done
fi

A logcat -d > /tmp/log1.txt; finish
grep -E "littlewitch|FATAL|OutOfMemory" /tmp/log1.txt | grep -iE "FATAL|Exception|ANR in|OutOfMemory|AndroidRuntime" | cut -c1-240 | tail -200 > $OUT/log1.txt
exit 0
