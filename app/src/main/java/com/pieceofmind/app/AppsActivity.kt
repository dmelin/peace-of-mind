package com.pieceofmind.app

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

/** App Settings: every app on the phone with its "Allow during PoM" switch. */
class AppsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.apps)
        findViewById<Button>(R.id.use_home).setOnClickListener {
            val roles = getSystemService(RoleManager::class.java)
            startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), 0)
        }
        findViewById<Button>(R.id.enable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.enable_notifications).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        val store = Store(this)
        if (store.on) {
            Toast.makeText(this, R.string.settings_locked, Toast.LENGTH_SHORT).show()
            return finish()
        }
        val blocker = store.blockerEnabled()
        val notifications = store.notificationAccess()
        val isHome = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)
        fun show(id: Int, visible: Boolean) {
            findViewById<View>(id).visibility = if (visible) View.VISIBLE else View.GONE
        }
        show(R.id.use_home, !isHome)
        show(R.id.setup, !blocker || !notifications)
        show(R.id.enable, !blocker)
        show(R.id.enable_notifications, !notifications)
        findViewById<ListView>(R.id.list).adapter = Adapter(installedApps(this).filter { it.pkg !in exemptPackages(this) })
        ToggleWidget.refresh(this)
    }

    private inner class Adapter(private val apps: List<App>) : BaseAdapter() {
        override fun getCount() = apps.size
        override fun getItem(position: Int) = apps[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView ?: layoutInflater.inflate(R.layout.app_row, parent, false)
            val app = apps[position]
            row.findViewById<ImageView>(R.id.icon).setImageDrawable(app.icon)
            row.findViewById<TextView>(R.id.name).text = app.label
            row.findViewById<Switch>(R.id.allow).apply {
                setOnCheckedChangeListener(null) // rows are reused
                isChecked = app.pkg !in Store(context).blocked
                contentDescription = getString(R.string.allow_app, app.label)
                setOnCheckedChangeListener { _, checked ->
                    Store(context).setAllowed(app.pkg, checked)
                    PauseService.sync()
                }
            }
            return row
        }
    }
}
