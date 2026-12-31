# MAC Auto Switch

Android Studio project built with Kotlin and Jetpack Compose.

## Current prototype (0.1.0)
- Arabic/English interface toggle
- Light/dark theme toggle
- Adjustable countdown interval (1–60 minutes; default 10)
- Start, pause, and reset controls
- MAC Editor / LSPosed integration status placeholder

## Important integration limitation
This prototype does **not** modify the device MAC address and does not send commands to MAC Editor.
Before adding an integration, the plugin must provide a documented, supported external API or
explicitly documented broadcast/intent contract. Do not guess action names, preference keys,
permissions, or receiver behavior. An unsupported integration can fail silently or interfere
with connectivity.

## Build
1. Open this folder in Android Studio (recent stable version).
2. Allow Gradle sync.
3. Select the `app` run configuration and run on an Android device.

Minimum Android version: Android 8.0 (API 26).
Target SDK: 35.
Package: `com.example.macautoswitch`
