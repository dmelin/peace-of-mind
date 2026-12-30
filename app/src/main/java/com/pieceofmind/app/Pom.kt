package com.pieceofmind.app

import android.app.KeyguardManager
import android.content.Context

/** Always blocked while on: otherwise PoM could simply be disabled or uninstalled there. */
val LOCKED_PACKAGES = setOf(
    "com.android.settings",
    "com.google.android.settings.intelligence", // Settings search
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
)

/** Whether the phone has a PIN, pattern or password that can guard switching off. */
fun hasScreenLock(context: Context) =
    context.getSystemService(KeyguardManager::class.java).isDeviceSecure

/** The one place PoM is switched. Turning off with a screen lock goes through [UnlockActivity]. */
fun setPom(context: Context, on: Boolean) {
    Store(context).on = on
    PauseService.sync()
    ToggleWidget.refresh(context)
    if (on) BlockerService.goHome() // switches to the PoM home screen, if chosen
}
