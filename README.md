# Little Witch Gogo

A cosy Android companion. Gogo, a clumsy little witch, lives through your real life:

- You **walk** → Gogo explores the world (steps from Health Connect, or the phone's step counter).
- You **study** with the phone down and the game open → Gogo studies at home.
- You come back → Gogo tells you what happened, and brings back things to craft, collect and place in her home.

No GPS, no location, nothing read from the phone but the step count. No server: everything stays on the phone.

## Install on a phone

Every push to `main` builds an APK on GitHub Actions and publishes it as the **latest** release.
Open the latest release on the phone, tap the `.apk`, and allow installs from the browser when Android asks.
New builds install over the old one (they share a demo signing key in `keystore/`, for testing only).

## Writing Gogo's lines

All dialogue is in `app/src/main/assets/dialogue/gogo.txt`. The format is explained at the top of that file.

## Code map

| File | What it does |
| --- | --- |
| `Content.kt` | Materials, recipes, stickers, Locations and Scenes, pacing numbers |
| `Save.kt` | The save (preferences `gogo_v3`) |
| `Steps.kt`, `Health.kt`, `Sensors.kt` | Step counting |
| `Study.kt` | Study sessions |
| `Game.kt` | Check-in rules, crafting |
| `Goals.kt` | Gogo's list |
| `Dialogue.kt` | Reads the dialogue files |
| `Tutorial.kt` | First session |
| `GameScreen.kt` | Main screen |
| `CheckIn.kt` | Trail recap, dialogue screen, rewards |
| `MapScreen.kt` | World map |
| `Panels.kt` | Windows (menu, crafting, album, journal, settings...) |
| `Sprites.kt`, `Scene.kt`, `Place.kt`, `Trail.kt` | Animations and drawing |

## Build locally

Android SDK 36 and JDK 17: `./gradlew assembleDebug`.
