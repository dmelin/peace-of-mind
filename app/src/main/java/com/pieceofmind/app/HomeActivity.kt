package com.pieceofmind.app

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView

/** The Piece Of Mind home screen: the toggle on top, apps below. No widgets. */
class HomeActivity : Activity() {

    private var apps = emptyList<App>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home)
        findViewById<View>(R.id.settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<GridView>(R.id.grid).setOnItemClickListener { _, _, position, _ ->
            val app = apps[position]
            startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(ComponentName(app.pkg, app.activity))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (Store(this).on || !showStandardHome()) render()
    }

    private fun showStandardHome(): Boolean {
        startActivity(standardHome(this) ?: return false)
        return true
    }

    // A home screen has nowhere to go back to.
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = Unit

    private fun render() {
        val store = Store(this)
        store.wallpaper.showIn(findViewById(R.id.wallpaper))
        findViewById<Switch>(R.id.toggle).apply {
            setOnCheckedChangeListener(null)
            isChecked = store.on
            setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    setPom(context, true)
                    render()
                } else {
                    render() // stays on until the screen lock is confirmed
                    startActivity(Intent(context, UnlockActivity::class.java))
                }
            }
        }
        // Only speaks up when blocking cannot work; the switch already shows on or off.
        val needsSetup = store.on && !(store.blockerEnabled() && store.notificationAccess())
        findViewById<View>(R.id.state).visibility = if (needsSetup) View.VISIBLE else View.GONE

        // While PoM is on, only allowed apps are listed.
        findViewById<View>(R.id.settings).visibility = if (store.on) View.GONE else View.VISIBLE
        val hidden = if (store.on) store.blocked - exemptPackages(this) + LOCKED_PACKAGES else emptySet()
        apps = installedApps(this).filter { it.pkg !in hidden }
        findViewById<GridView>(R.id.grid).adapter = Adapter()
    }

    private inner class Adapter : BaseAdapter() {
        override fun getCount() = apps.size
        override fun getItem(position: Int) = apps[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val cell = convertView ?: layoutInflater.inflate(R.layout.home_app, parent, false)
            cell.findViewById<ImageView>(R.id.icon).setImageDrawable(apps[position].icon)
            cell.findViewById<TextView>(R.id.name).text = apps[position].label
            return cell
        }
    }
}
