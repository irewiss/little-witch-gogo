# Little Witch Gogo

A cosy Android companion: Gogo, a clumsy little witch, lives in her Atelier and reacts to what you really do with your day.

- You walk → Gogo goes out exploring and brings things back.
- You use your phone → Gogo studies her books.
- Your phone charges → Gogo naps.
- First time you open the app each day → Gogo stretches.

Only counters are read (steps, screen-on time, unlocks, charging). Never app names or content. No server: everything stays on the phone.

## Install on a phone

Every push to `main` builds an APK on GitHub Actions and publishes it as the **latest** release.
Open the latest release on the phone, tap the `.apk`, and allow installs from the browser when Android asks.
New builds install over the old one and keep Gogo's log (they share a demo signing key in `keystore/`).

## Build locally

Android SDK 35 and JDK 17: `./gradlew assembleDebug`.

## Art

Animations come from the "Gogo Animation Cleaned" Drive folder (512 x 512, 180 ms per frame), backgrounds from "[Backgrounds]".
