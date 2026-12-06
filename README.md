# Hira Hero 平仮ヒーロー

Hira Hero is an Android game for learning Japanese hiragana through quick handwriting challenges. Hiragana-bearing monsters fall from the top of the screen; draw the displayed character before a monster reaches the bottom to defeat it and earn points.

## How to play

1. Create a local account or sign in.
2. Choose a castle and an available character class.
3. Trace the monster's hiragana on the drawing area. The game uses Google ML Kit's Japanese Digital Ink Recognition model to check the handwriting, and plays audio for the target character.
4. Defeat as many monsters as possible during the 60-second round. Each successful hit is worth 50 points. A monster reaching the bottom ends the round.

The game includes four hiragana groups:

| Castle | Hiragana group | Classes |
| --- | --- | --- |
| Seion (清音) | Basic, unvoiced sounds | A, K, S, T, N, H, M, Y, R, W+N |
| Dakuon (濁音) | Voiced sounds | G, Z, D, B |
| Handakuon (半濁音) | Semi-voiced sounds | P |
| Yoon (拗音) | Contracted sounds | KY, GY, SH, J, CH, NY, HY, BY, MY, PY, RY |

Progression unlocks classes in sequence as rounds are completed. The app also includes an auto-scrolling story intro, a scrollable tutorial with castle maps, a leaderboard, background music, and an ending story unlocked after the final Yoon class.

## Requirements

- Android Studio with its bundled JDK (JDK 17 or newer)
- Android SDK platforms and build tools requested by Android Studio/Gradle
- An Android device or emulator running Android 7.0 (API 24) or newer
- Internet access on first launch so ML Kit can download the Japanese handwriting recognition model

The project currently uses Android Gradle Plugin 9.1.1, Gradle 9.5.1, `compileSdk` 36, `targetSdk` 37, and `minSdk` 24. The recognition model is downloaded by the app at first launch; allow that download to finish before starting a handwriting round.

## Get the source

```bash
git clone https://github.com/benedictyongyc-rgb/Hira-Hero.git
cd Hira-Hero
```

You can also download the repository as a ZIP from GitHub and extract it.

## Run with Android Studio

1. Open Android Studio and choose **Open**.
2. Select the cloned or extracted project folder (the one containing `settings.gradle.kts`).
3. Allow Gradle to sync and install any Android SDK components it requests.
4. Connect an Android device with USB debugging enabled, or create and start an emulator using API 24 or newer.
5. Select the `app` run configuration and click **Run**.

## Build from a terminal

Run these commands from the project root. The Gradle wrapper downloads the configured Gradle distribution if needed.

**Windows PowerShell**

```powershell
.\gradlew.bat :app:assembleDebug
```

**macOS or Linux**

```bash
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected device with Android Debug Bridge:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Project notes

- The Android application source is under `app/src/main/java/com/example/splashactivity/`; layouts, illustrations, fonts, and audio are under `app/src/main/res/`.
- Accounts and leaderboard totals are stored locally on the device using SQLite. This project does not provide a hosted account service or cloud synchronization.
- This is a learning project, not production authentication. Avoid using a real or reused password.
- No repository license file is currently present. Check with the repository owner before redistributing or reusing the code or bundled media.
