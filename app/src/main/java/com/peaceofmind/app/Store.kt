package com.peaceofmind.app

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/** Saved state shared by the widget, the settings pages and the blocker. */
class Store(private val context: Context) {
    private val prefs = context.getSharedPreferences("state", Context.MODE_PRIVATE)

    var on: Boolean
        get() = prefs.getBoolean("on", false)
        set(value) = prefs.edit().putBoolean("on", value).apply()

    var wallpaper: Wallpaper
        get() = Wallpaper.values().firstOrNull { it.name == prefs.getString("wallpaper", null) } ?: Wallpaper.CALM
        set(value) = prefs.edit().putString("wallpaper", value.name).apply()

    /** Packages with "Allow during PoM" switched off. */
    val blocked: Set<String>
        get() = prefs.getStringSet("blocked", emptySet()).orEmpty()

    /** Keys of the notifications we have snoozed. */
    var held: Set<String>
        get() = prefs.getStringSet("held", emptySet()).orEmpty()
        set(value) = prefs.edit().putStringSet("held", value).apply()

    fun notificationAccess(): Boolean =
        context.getSystemService(NotificationManager::class.java)
            .isNotificationListenerAccessGranted(ComponentName(context, PauseService::class.java))

    fun setAllowed(pkg: String, allowed: Boolean) {
        val updated = if (allowed) blocked - pkg else blocked + pkg
        prefs.edit().putStringSet("blocked", updated).apply()
    }

    fun blockerEnabled(): Boolean {
        val mine = ComponentName(context, BlockerService::class.java)
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty()
            .split(':')
            .any { ComponentName.unflattenFromString(it) == mine }
    }
}
