# Build and install ClockMuse Lite

## Build with GitHub Actions
1. Open the repository's **Actions** tab.
2. Select **Build ClockMuse APK**.
3. Open the latest run and wait for a successful result.
4. Under **Artifacts**, download `ClockMuse-Free-debug-apk`.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Build locally
1. Open this repository in Android Studio.
2. Use JDK 17 and install Android SDK platform 35.
3. Wait for Gradle sync.
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Install on the itel A70
1. Copy `app-debug.apk` to the phone.
2. Open it using Files and allow installation from that source if Android asks.
3. Open ClockMuse Lite and select a clock design and colour.
4. Use **Set Live Wallpaper** to apply the clock to a supported home screen.
5. Use **Open Full-Screen Clock** only when needed; it keeps the LCD display on.
6. Leave Edge Lights disabled unless you want the optional overlay. Grant the overlay permission only when prompted.
7. Grant notification access only if you want playback-reactive edge lighting.

## Performance guidance
- Start with the live wallpaper and clock preview.
- Keep Edge Lights off if the phone feels warm, slow, or battery drain increases.
- Avoid leaving the full-screen clock open for long periods because the A70 uses an LCD display.
- Test the app for several minutes before relying on it.

## Verification
The source has been pushed to GitHub. The APK is not considered verified until the GitHub Actions build succeeds and the app is tested on a physical itel A70.
