package com.pieceofmind.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/** Snoozes notifications from blocked apps while PoM is on, and releases them afterwards. */
class PauseService : NotificationListenerService() {

    override fun onListenerConnected() {
        instance = this
        sync()
        ToggleWidget.refresh(this)
    }

    override fun onListenerDisconnected() {
        instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) = holdIfBlocked(sbn)

    /** Brings held and visible notifications in line with the current settings. */
    private fun sync() {
        val store = Store(this)
        val release = store.held.filter { !store.on || packageOf(it) !in store.blocked }.toSet()
        // Snoozing again for a moment makes Android post the notification again.
        release.forEach { snoozeNotification(it, 1L) }
        store.held = store.held - release
        activeNotifications?.forEach(::holdIfBlocked)
    }

    private fun holdIfBlocked(sbn: StatusBarNotification) {
        val store = Store(this)
        if (!store.on || sbn.packageName !in store.blocked) return

        store.held = store.held + sbn.key
        snoozeNotification(sbn.key, HOLD_MS)
    }

    // Notification keys look like "user|package|id|tag|uid".
    private fun packageOf(key: String) = key.split('|').getOrNull(1)

    companion object {
        private const val HOLD_MS = 24 * 60 * 60 * 1000L
        private var instance: PauseService? = null

        fun sync() {
            instance?.sync()
        }
    }
}
