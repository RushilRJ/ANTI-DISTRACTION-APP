# AntiPhone

Android anti-distraction app: when a paired Bluetooth device is present, selected apps are hard-blocked.

This is an **Android Studio / Gradle** project. Open the folder, not a website.

## Open in Android Studio

1. Launch **Android Studio** (already installed at `C:\Program Files\Android\Android Studio`).
2. **File → Open** and choose this folder:
   `Documents\SIDE PROJECTS\ANTI-PHONE`
3. Wait for Gradle sync.
4. Plug in your phone (Android 12+) with USB debugging, or start an emulator.
5. Click **Run**.

Command line (uses the JDK bundled with Android Studio):

```bat
gradlew.bat assembleDebug
```

## Requirements

- Android Studio 2025.1.3 (or current)
- Android 12+ (API 31). Companion Device Manager presence APIs start there.
- A real paired Bluetooth device for trigger testing later. The emulator is not enough for that part.

## Current slice

App shell, navigation, lock/emergency preview. Bluetooth association and Accessibility blocking are next.
