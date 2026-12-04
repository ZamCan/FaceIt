package com.zamcan.faceit.icons

import android.content.Context
import com.zamcan.faceit.materials.SurfaceStyle
import org.json.JSONObject

class AppIconStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("faceit_icon_styles", Context.MODE_PRIVATE)
    fun defaults(): SurfaceStyle = SurfaceStyle.fromJson(preferences.getString("defaults", null)?.let { runCatching { JSONObject(it) }.getOrNull() })
    fun styleFor(component: String): SurfaceStyle = preferences.getString("app:$component", null)
        ?.let { runCatching { SurfaceStyle.fromJson(JSONObject(it)) }.getOrNull() } ?: defaults()
    fun save(style: SurfaceStyle, component: String? = null) {
        check(preferences.edit().putString(if (component == null) "defaults" else "app:$component", style.toJson().toString()).commit()) { "Could not save icon style" }
    }
    fun reset(component: String) { check(preferences.edit().remove("app:$component").commit()) }
}
