# Peace Of Mind

A very simple Android focus app. Switch it on and the apps you have not allowed are blocked.

- Home screen widget with an On/Off switch
- Settings > Apps: choose which apps are allowed during PoM, one by one or a whole category
- Settings > Theme: a built-in wallpaper or your own photo for the Peace Of Mind home screen
- Child lock: switching off asks for the screen lock, and Peace Of Mind settings, phone Settings
  and the uninstaller are unavailable while on
- Sends you back home when you open a blocked app
- Pauses notifications from blocked apps (experimental, not yet tested)
- Optional home screen that lists only your allowed apps while on

## Install

Requires Android 12 or newer.

1. Download the APK from the latest [release](../../releases/latest) on your phone.
2. Open it and allow your browser to install unknown apps.
3. Open Peace Of Mind and give it Accessibility and notification access.

On Android 13 or newer, sideloaded apps may need **App info > ⋮ > Allow restricted settings** first.

Accessibility access is used to see which app is in front. Notification access lets the app read
your notifications; it uses only the sending app and the notification ID. The app has no internet permission.

Set a screen lock on the phone, or anyone can switch it off. The child lock is not tamper-proof:
restarting in safe mode, for example, disables apps like this one.

This is an early version. The APK is signed with a debug key.

## Build

    ./gradlew assembleRelease
