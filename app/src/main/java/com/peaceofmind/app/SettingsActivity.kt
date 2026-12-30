package com.peaceofmind.app

import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button

/** Settings: any setup still missing, then the Theme and Apps pages. */
class SettingsActivity : LockedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)
        onClick(R.id.theme) { startActivity(Intent(this, ThemeActivity::class.java)) }
        onClick(R.id.apps) { startActivity(Intent(this, AppsActivity::class.java)) }
        onClick(R.id.use_home) {
            val roles = getSystemService(RoleManager::class.java)
            startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), 0)
        }
        onClick(R.id.enable) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        onClick(R.id.enable_notifications) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    override fun onUnlockedResume() {
        val store = Store(this)
        val blocker = store.blockerEnabled()
        val notifications = store.notificationAccess()
        val isHome = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)
        show(R.id.setup, !blocker || !notifications)
        show(R.id.enable, !blocker)
        show(R.id.enable_notifications, !notifications)
        show(R.id.use_home, !isHome)
        ToggleWidget.refresh(this)
    }

    private fun onClick(id: Int, action: () -> Unit) =
        findViewById<View>(id).setOnClickListener { action() }

    private fun show(id: Int, visible: Boolean) {
        findViewById<View>(id).visibility = if (visible) View.VISIBLE else View.GONE
    }
}
