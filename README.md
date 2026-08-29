# AntiPhone

Walk in. Focus on.

AntiPhone is an Android anti-distraction app. It watches a Bluetooth device you already own — headphones, a speaker, a car kit. When that device is present:

1. A **Don’t forget** checklist appears for the room you just entered.
2. Selected apps are **hard-blocked** until the device leaves (or you sit through a slow emergency unlock).

Everything stays on the phone. No account. No network.

## Open in Android Studio

1. **File → Open** this folder (`Documents\SIDE PROJECTS\ANTI-PHONE`).
2. Sync Gradle, plug in an Android 12+ phone, **Run**.

## First run

1. Allow notifications and Nearby devices.
2. Turn on AntiPhone in **Accessibility**. If the switch is grey: App info → ⋮ → **Allow restricted settings**.
3. Pick a paired Bluetooth device.
4. Check the apps to block.
5. Add walk-in reminders.
6. Flip **Watch** on.

Connect the device (or sit down next to the speaker). The checklist fires and blocked apps bounce Home.

Settings → **Preview arrival** tests the checklist without Bluetooth.

## Requirements

- Android 12+ (API 31)
- A real paired Bluetooth device for the trigger. The emulator is not enough for that part.
