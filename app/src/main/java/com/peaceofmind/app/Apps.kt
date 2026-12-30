package com.peaceofmind.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.telecom.TelecomManager

class App(val pkg: String, val activity: String, val label: String, val icon: Drawable)

/** Every app with a launcher icon, except ourselves. */
fun installedApps(context: Context): List<App> {
    val pm = context.packageManager
    val launchable = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(launchable, 0)
        .map(ResolveInfo::activityInfo)
        .distinctBy { it.packageName }
        .filter { it.packageName != context.packageName }
        .map { App(it.packageName, it.name, it.loadLabel(pm).toString(), it.loadIcon(pm)) }
        .sortedBy { it.label.lowercase() }
}

/** The phone's own home screen, shown while PoM is off. */
fun standardHome(context: Context): Intent? {
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    // Negative priority marks placeholders such as Settings' boot-time home.
    val other = context.packageManager.queryIntentActivities(home, 0).firstOrNull {
        it.priority >= 0 &&
            it.activityInfo.packageName != context.packageName &&
            it.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
    } ?: return null
    return home
        .setComponent(ComponentName(other.activityInfo.packageName, other.activityInfo.name))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

/** Never blockable: other home screens, and the phone app (emergency calls). */
fun exemptPackages(context: Context): Set<String> = buildSet {
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    context.packageManager.queryIntentActivities(home, 0).forEach { add(it.activityInfo.packageName) }
    context.getSystemService(TelecomManager::class.java).defaultDialerPackage?.let { add(it) }
}
