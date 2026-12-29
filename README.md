# NauellClock

A lightweight Android digital clock with an electric-blue display and a resizable home-screen widget.

## Build APK

Every push to `main` starts the GitHub Actions workflow **Build Nauell Clock APK**.

1. Open the repository's **Actions** tab.
2. Select the latest successful **Build Nauell Clock APK** run.
3. Download the **Nauell-Clock-APK** artifact.
4. Extract the downloaded ZIP and install `app-debug.apk` on your Android device.

You can also start a build manually from **Actions → Build Nauell Clock APK → Run workflow**.

## Install on Android

1. Download and extract the APK artifact.
2. Open `app-debug.apk` on your phone.
3. If Android asks, allow installation from the app used to open the APK.
4. Confirm installation.

The app does not require network access or an account.

## Add the home-screen widget

1. Touch and hold an empty area of the home screen.
2. Open **Widgets**.
3. Find **NauellClock Digital**.
4. Touch and hold the widget, then place it on the home screen.
5. Resize it if needed.

## Development

- Android application ID: `com.nauelltech.nauellclock`
- Minimum Android version: Android 6.0 (API 23)
- Compile SDK: 35
- Build task: `gradle assembleDebug`
