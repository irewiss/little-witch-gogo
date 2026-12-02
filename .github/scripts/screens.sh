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
adb shell appops set $PKG GET_USAGE_STATS allow || true
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1

shot() { adb exec-out screencap -p > "screens/$1.png"; }
launch() { adb shell am force-stop $PKG; sleep 1; adb shell am start -n $ACT "$@"; }

launch
sleep 12
shot 01-welcome

launch --ez skipWelcome true
sleep 10
shot 02-atelier-studying

launch --ez settings true
sleep 8
shot 03-settings

launch --es force EXPLORING
sleep 9
shot 04-teleport-out
sleep 6
shot 05-outdoors
sleep 7
shot 06-outdoors-walking
sleep 9
shot 07-outdoors-later
exit 0
