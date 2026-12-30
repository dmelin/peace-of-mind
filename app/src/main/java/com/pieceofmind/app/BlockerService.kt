package com.pieceofmind.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

/** Sends the user home when a blocked app comes to the front while PoM is on. */
class BlockerService : AccessibilityService() {

    override fun onServiceConnected() {
        instance = this
        ToggleWidget.refresh(this)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        val store = Store(this)
        if (!store.on || (pkg !in store.blocked && pkg !in LOCKED_PACKAGES)) return

        performGlobalAction(GLOBAL_ACTION_HOME)
        Toast.makeText(this, R.string.blocked, Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() = Unit

    companion object {
        private var instance: BlockerService? = null

        /** Presses Home, which opens whichever home screen is the default. */
        fun goHome() {
            instance?.performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }
}
