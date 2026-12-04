package com.zamcan.faceit.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import kotlinx.coroutines.*

/** Native time-aware clocks plus bounded calendar, battery and photo widget rendering. */
class FaceItClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { ids.forEach { updateWidget(context, manager, it) } }
            catch (error: Exception) { android.util.Log.w("FaceItWidget", "Widget update failed", error) }
            finally { pending.finish() }
        }
    }
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) { onUpdate(context, manager, intArrayOf(id)) }
    override fun onDeleted(context: Context, ids: IntArray) { ids.forEach { ClockDesignStore(context).delete(it) } }
    override fun onRestored(context: Context, oldIds: IntArray, newIds: IntArray) {
        oldIds.zip(newIds).forEach { (old, new) -> ClockDesignStore(context).save(ClockDesignStore(context).read(old), new) }
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.zamcan.faceit.WIDGET_PINNED") {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            val token = intent.getStringExtra("design_token") ?: return
            val prefs = context.getSharedPreferences("faceit_pending_widgets", Context.MODE_PRIVATE)
            val raw = prefs.getString(token, null) ?: return
            val manager = AppWidgetManager.getInstance(context)
            if (id in manager.getAppWidgetIds(android.content.ComponentName(context, FaceItClockWidgetProvider::class.java))) {
                ClockDesignStore(context).save(ClockDesign.fromJson(org.json.JSONObject(raw)), id)
                prefs.edit().remove(token).apply()
                onUpdate(context, manager, intArrayOf(id))
            }
        } else if (intent.action in setOf(Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED)) {
            val manager = AppWidgetManager.getInstance(context)
            onUpdate(context, manager, manager.getAppWidgetIds(android.content.ComponentName(context, FaceItClockWidgetProvider::class.java)))
        }
    }
    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            manager.updateAppWidget(widgetId, ClockWidgetViews.build(context, ClockDesignStore(context).read(widgetId), widgetId))
        }
    }
}
