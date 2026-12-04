package com.zamcan.faceit.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import java.util.UUID

object WidgetPlacement {
    fun request(context: Context, design: ClockDesign): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val token = "${System.currentTimeMillis()}-${UUID.randomUUID()}"
        val preferences = context.getSharedPreferences("faceit_pending_widgets", Context.MODE_PRIVATE)
        val edit = preferences.edit()
        preferences.all.keys.sorted().take((preferences.all.size - 19).coerceAtLeast(0)).forEach { edit.remove(it) }
        check(edit.putString(token, design.toJson().toString()).commit()) { "Could not prepare widget placement" }
        val callback = Intent(context, FaceItClockWidgetProvider::class.java)
            .setAction("com.zamcan.faceit.WIDGET_PINNED").putExtra("design_token", token)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (android.os.Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
        val pending = PendingIntent.getBroadcast(context, token.hashCode(), callback, flags)
        val extras = android.os.Bundle().apply { putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, ClockWidgetViews.build(context, design)) }
        val accepted = manager.requestPinAppWidget(ComponentName(context, FaceItClockWidgetProvider::class.java), extras, pending)
        if (!accepted) preferences.edit().remove(token).apply()
        return accepted
    }
}
