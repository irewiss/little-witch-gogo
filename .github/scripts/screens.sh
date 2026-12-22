#!/usr/bin/env bash
# Installs the demo on the emulator, opens a few states and saves screenshots in screens/.
# (uiautomator can't read the screen while Gogo animates, so states are opened with intent extras.)
set -x
APK="$1"
PKG=com.littlewitch.gogo
ACT=$PKG/.MainActivity
mkdir -p screens
adb install -r "$APK"
adb shell pm grant $PKG android.permission.ACTIVITY_RECOGNITION || true
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
adb shell appops set $PKG GET_USAGE_STATS allow || true
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
# Hide the "Viewing full screen" tip and any "not responding" popup that covered the shots.
adb shell settings put secure immersive_mode_confirmations confirmed || true

# ONLY (a regex, from the workflow input) shoots only the sections whose name matches, so a run takes minutes.
SKIP=false
section() { if [ -n "$ONLY" ] && [[ ! "$1" =~ $ONLY ]]; then SKIP=true; else SKIP=false; fi; }
sleep() { $SKIP || command sleep "$@"; }
adb() { if $SKIP && [ "$1" = shell ] && [ "$2" = input ]; then return 0; fi; command adb "$@"; }
shot() { $SKIP && return 0; adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1 || true; adb exec-out screencap -p > "screens/$1.png"; }
launch() { $SKIP && return 0; adb shell am force-stop $PKG; sleep 1; adb shell am start -n $ACT "$@"; }

section main
launch
sleep 25
shot 01-title

launch --ez skipWelcome true
sleep 20
shot 02-atelier-studying

section settings
launch --ez skipWelcome true --ez settings true
sleep 20
shot 03-settings
section main

launch --ez skipWelcome true --es force EXPLORING --ez demoData true
sleep 18
shot 04-teleport-out
sleep 6
shot 05-outdoors
sleep 7
shot 06-outdoors-walking
sleep 9
shot 07-outdoors-later

launch --ez skipWelcome true --es force TREASURE
sleep 22
shot 08-treasure
sleep 1
shot 09-treasure-later

launch --ez skipWelcome true --ez demoData true --es panel inventory
sleep 20
shot 10-inventory

launch --ez skipWelcome true --es panel grimoire
sleep 20
shot 11-grimoire

section log
launch --ez skipWelcome true --ez demoData true --es panel log
sleep 20
shot 40-log
section main

launch --ez skipWelcome true --es panel away
sleep 20
shot 12-away

launch --ez skipWelcome true --es panel levelup
sleep 20
shot 13-levelup
sleep 1
shot 14-levelup-later

launch --ez skipWelcome true --es force DISCOVERY
sleep 22
shot 15-discovery

launch --ez skipWelcome true --es panel steps
sleep 20
shot 18-steps

launch --ez skipWelcome true --es force CHEST
sleep 21
shot 16-chest
sleep 1
shot 17-chest-later
launch --ez skipWelcome true --es force READING
sleep 21
shot 19-research-write

launch --ez skipWelcome true --es force RESEARCH_THINK
sleep 21
shot 20-research-think

launch --ez skipWelcome true --es force PURIFY
sleep 21
shot 21-purify

launch --ez skipWelcome true --es force SLEEPING --ez demoData true
sleep 22
shot 22-sleeping
sleep 2
sleep 1
shot 23-sleeping-cloud
sleep 1
shot 24-sleeping-cloud-later
section map
launch --ez skipWelcome true --es panel map
sleep 20
shot 25-map-day1

launch --ez skipWelcome true --es panel map --ez mapDemo true
sleep 20
shot 26-map-second-location

section main
launch --ez skipWelcome true --es force JUMP_RIGHT
sleep 21
shot 27-puddle-jump
sleep 1
shot 28-puddle-jump-later

# Explore mode (2026-12-07): she walks the Trails with the phone still; then with today's idle steps used up.
launch --ez skipWelcome true --es mode EXPLORE
sleep 26
shot 29-explore-idle
sleep 8
shot 30-explore-idle-later
launch --ez skipWelcome true --es mode EXPLORE --ez idleFull true
sleep 24
shot 31-explore-tired
launch --ez skipWelcome true --es mode FOCUS --es panel steps
sleep 20
shot 32-steps-breakdown

# Evening batch (2026-12-07): crafting, holding an item, map zoom, scroll windows.
launch --ez skipWelcome true --es mode FOCUS --ez craftKit true --es panel craft
sleep 20
shot 33-craft
launch --ez skipWelcome true --ez demoData true --es panel inventory
sleep 20
adb shell input swipe 860 330 860 330 1500
sleep 2
shot 34-item-held
# "Kamon under the ash" (2026-12-22), played with real touches: wake up, clear the ash, find the first crystal, pull it.
section ash
if ! $SKIP; then
  read -r W H < <(command adb exec-out screencap -p | python3 -c "import struct,sys; d=sys.stdin.buffer.read(24); print(*struct.unpack('>II', d[16:24]))")
  # Positions are in thousandths of the screen.
  touch_at() { command adb shell input motionevent "$1" $((W * $2 / 1000)) $((H * $3 / 1000)); }
  # Rubs back and forth between two points, holding the finger down.
  rub() { touch_at DOWN $1 $2; for i in $(seq 1 $5); do touch_at MOVE $3 $4; command sleep 0.4; touch_at MOVE $1 $2; command sleep 0.4; done; touch_at UP $1 $2; }
  command adb shell am force-stop $PKG
  command adb logcat -c || true
  command adb shell am start -n $PKG/.AshActivity
  command sleep 25
  shot 60-ash-title
  command adb shell input tap $((W * 110 / 1000)) $((H * 690 / 1000))
  command sleep 8
  shot 61-ash-wake
  for i in 1 2 3 4 5 6 7 8; do command adb shell input tap $((W / 2)) $((H * 230 / 1000)); command sleep 1.5; done
  shot 62-ash-first-step
  rub 480 720 620 740 8
  shot 63-ash-cleaned
  rub 480 720 620 740 8
  rub 560 880 660 900 10
  command sleep 2
  shot 64-ash-crystal
  command adb shell am force-stop $PKG
  command adb logcat -d | grep -iE "chromium|webview|AndroidRuntime" | tail -80 > screens/ash-log.txt || true
fi
section map
launch --ez skipWelcome true --es panel map
sleep 18
adb shell input tap 1302 1014
sleep 1
adb shell input tap 1302 1014
sleep 2
shot 35-map-zoomed
launch --ez skipWelcome true --es panel map --ez mapDemo true --ez idleFull true
sleep 18
adb shell input tap 1302 1014
sleep 1
adb shell input tap 1302 1014
sleep 1
# Drag Home Ground to the middle of the screen, so its ley lines (and their fireflies) show.
adb shell input swipe 1000 600 1330 870 600
sleep 2
shot 37-map-second-zoomed
sleep 1
shot 38-map-fireflies-later
section settings
launch --ez skipWelcome true --ez settings true
sleep 35
adb shell input swipe 1800 950 1800 150 800
sleep 2
shot 36-settings-scroll
adb shell input swipe 1800 950 1800 150 800
sleep 2
shot 39-settings-bottom

# The HUD at every size (Raphael, 2026-12-10): interface size x Android font size x display size, search bar on show.
section sizes
if ! $SKIP; then
  BASE=$(command adb shell wm density | grep -o '[0-9]*' | head -1)
  for combo in "0.72 0.85 1.0" "0.85 1.0 1.0" "1.0 1.3 1.0" "1.0 2.0 1.0" "1.0 1.3 1.25" "0.72 1.0 0.85"; do
    set -- $combo
    command adb shell settings put system font_scale $2
    command adb shell wm density $(python3 -c "print(int($BASE*$3))")
    launch --ez skipWelcome true --es mode EXPLORE --ef uiScale $1 --ez searchDemo true
    command sleep 22
    shot "50-size-ui$1-font$2-disp$3"
  done
  command adb shell settings put system font_scale 1.0
  command adb shell wm density reset
fi

SKIP=false
adb logcat -d -b crash > screens/crash.txt || true
adb shell dumpsys meminfo $PKG > screens/meminfo.txt || true
exit 0
