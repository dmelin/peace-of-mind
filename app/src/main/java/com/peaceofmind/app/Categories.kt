package com.peaceofmind.app

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo

/** Standard app roles. These say more than the declared category (Chrome declares "productivity"). */
private val ROLES = listOf(
    Intent.CATEGORY_APP_MESSAGING to R.string.cat_communication,
    Intent.CATEGORY_APP_EMAIL to R.string.cat_communication,
    Intent.CATEGORY_APP_CONTACTS to R.string.cat_communication,
    Intent.CATEGORY_APP_BROWSER to R.string.cat_internet,
    Intent.CATEGORY_APP_MUSIC to R.string.cat_music,
    Intent.CATEGORY_APP_GALLERY to R.string.cat_photos,
    Intent.CATEGORY_APP_MAPS to R.string.cat_maps,
    Intent.CATEGORY_APP_CALENDAR to R.string.cat_tools,
    Intent.CATEGORY_APP_CALCULATOR to R.string.cat_tools,
    Intent.CATEGORY_APP_FILES to R.string.cat_tools,
)

/** A function giving each package its category heading. */
fun categorizer(context: Context): (String) -> String {
    val pm = context.packageManager
    val roles = mutableMapOf<String, Int>()
    ROLES.forEach { (role, title) ->
        val intent = Intent(Intent.ACTION_MAIN).addCategory(role)
        pm.queryIntentActivities(intent, 0).forEach { roles.putIfAbsent(it.activityInfo.packageName, title) }
    }
    return { pkg ->
        val declared = pm.getApplicationInfo(pkg, 0).category
        val title = roles[pkg] ?: when (declared) {
            ApplicationInfo.CATEGORY_GAME -> R.string.cat_games
            ApplicationInfo.CATEGORY_AUDIO -> R.string.cat_music
            ApplicationInfo.CATEGORY_VIDEO -> R.string.cat_video
            ApplicationInfo.CATEGORY_IMAGE -> R.string.cat_photos
            ApplicationInfo.CATEGORY_SOCIAL -> R.string.cat_social
            ApplicationInfo.CATEGORY_NEWS -> R.string.cat_news
            ApplicationInfo.CATEGORY_MAPS -> R.string.cat_maps
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> R.string.cat_tools
            else -> R.string.cat_other
        }
        context.getString(title)
    }
}
