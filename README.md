# ClockMuse Lite — itel A70 Edition

A free, lightweight Android clock and edge-lighting app. The interface and implementation are original and do not include Muviz Edge proprietary source code, branding, or artwork.

## Features
- Six clock layouts: Classic, Stacked, Analog, Outline, Neon and Minimal.
- Five accent colours: Gold, White, Lavender, Ice Blue and Mint.
- Black live-clock wallpaper, refreshed once per minute.
- Full-screen clock mode with dimmed brightness while open.
- Optional edge-light overlay; playback-state pulse is enabled only when media is playing.
- No ads, subscriptions or paid feature locks.

## Build an APK
A GitHub Actions workflow builds a debug APK on every push to `main`, and can also be started manually:
1. Open the **Actions** tab.
2. Select **Build ClockMuse APK**.
3. Wait for the run to finish successfully.
4. Download the `ClockMuse-Free-debug-apk` artifact.

## Device notes
Designed to keep background work low on modest Android phones such as the itel A70. Wallpaper rendering and the preview update once per minute. Edge lighting is optional and polls media playback state every five seconds only while the edge service is running.

The full-screen clock keeps the LCD backlight on while open. It is not a true screen-off AOD. Live wallpaper support and overlay permissions depend on the phone's Android software. Music playback detection requires the user to enable notification access.

## Build requirements
- Android Studio or Gradle 8.9
- JDK 17
- Android SDK platform 35 and build tools 35.0.0
- Minimum Android API 23; target API 33

See [BUILD_AND_INSTALL.md](BUILD_AND_INSTALL.md) for device installation steps.
