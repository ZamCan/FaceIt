package com.zamcan.faceit.widget

import android.content.Context
import org.json.JSONObject
import com.zamcan.faceit.materials.SurfaceStyle

class ClockDesignStore(private val context: Context) {
    fun read(widgetId: Int? = null): ClockDesign {
        val prefs = context.getSharedPreferences(if (widgetId == null) "faceit_clock_studio" else "faceit_clock_widget_$widgetId", Context.MODE_PRIVATE)
        val json = prefs.getString("profile", null)
        if (json != null) return runCatching { ClockDesign.fromJson(JSONObject(json)) }.getOrDefault(ClockDesign())
        if (widgetId != null) {
            if (!prefs.contains("style")) return read()
            val old = FaceItClockWidgetStyles.find(prefs.getString("style", "Obsidian"))
            return ClockDesign(surface = SurfaceStyle(background = old.background, gradient = old.background, foreground = old.time))
        }
        return ClockDesign()
    }
    fun save(value: ClockDesign, widgetId: Int? = null) {
        val prefs = context.getSharedPreferences(if (widgetId == null) "faceit_clock_studio" else "faceit_clock_widget_$widgetId", Context.MODE_PRIVATE)
        check(prefs.edit().putString("profile", value.toJson().toString()).commit()) { "Could not save clock design" }
    }
    fun delete(widgetId: Int) { context.deleteSharedPreferences("faceit_clock_widget_$widgetId") }
}
