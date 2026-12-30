package com.pieceofmind.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ToggleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_TOGGLE) return

        val on = intent.getBooleanExtra(RemoteViews.EXTRA_CHECKED, false)
        Store(context).on = on
        PauseService.sync()
        if (on) BlockerService.goHome() // switches to the PoM home screen, if chosen

        refresh(context) // Keep every copy of the widget in sync.
    }

    private fun render(context: Context, manager: AppWidgetManager, id: Int) {
        val store = Store(context)
        val on = store.on
        val state = when {
            !on -> R.string.off
            store.blockerEnabled() && store.notificationAccess() -> R.string.on
            else -> R.string.needs_setup
        }
        val settings = PendingIntent.getActivity(
            context,
            0,
            Intent(context, AppsActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Mutable so the system can add EXTRA_CHECKED; the intent is explicit.
        val toggle = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, ToggleWidget::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val views = RemoteViews(context.packageName, R.layout.toggle_widget).apply {
            setCompoundButtonChecked(R.id.toggle, on)
            setTextViewText(R.id.state, context.getString(state))
            setOnClickPendingIntent(R.id.settings, settings)
            setOnCheckedChangeResponse(R.id.toggle, RemoteViews.RemoteResponse.fromPendingIntent(toggle))
        }
        manager.updateAppWidget(id, views)
    }

    companion object {
        private const val ACTION_TOGGLE = "com.pieceofmind.app.TOGGLE"

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ToggleWidget::class.java))
            ToggleWidget().onUpdate(context, manager, ids)
        }
    }
}
