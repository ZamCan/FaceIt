package com.zamcan.faceit.materials

import org.json.JSONObject

enum class SurfaceMaterial(val label: String) {
    CLEAR_GLASS("Clear glass"), FROSTED_GLASS("Frosted glass"), TINTED_GLASS("Tinted glass"),
    CRYSTAL("Crystal"), PEARL("Pearl"), SATIN("Satin"), CERAMIC("Ceramic"), MARBLE("Marble"),
    BRUSHED_METAL("Brushed metal"), GOLD("Gold"), GRAPHITE("Graphite"), MATTE("Matte")
}
enum class SurfaceShape(val label: String) { ROUNDED("Rounded"), CIRCLE("Circle"), SQUARE("Square") }

data class SurfaceStyle(
    val material: SurfaceMaterial = SurfaceMaterial.FROSTED_GLASS,
    val shape: SurfaceShape = SurfaceShape.ROUNDED,
    val background: Int = 0xFF284D50.toInt(),
    val foreground: Int = 0xFFFFFFFF.toInt(),
    val gradient: Int = 0xFF101C2B.toInt(),
    val corner: Float = .25f,
    val opacity: Float = 1f,
    val highlight: Float = .65f,
    val shadow: Float = .4f,
    val depth: Float = .3f,
    val elevation: Float = .4f
) {
    fun toJson() = JSONObject().apply {
        put("material", material.name); put("shape", shape.name)
        put("background", background); put("foreground", foreground); put("gradient", gradient)
        put("corner", corner.toDouble()); put("opacity", opacity.toDouble())
        put("highlight", highlight.toDouble()); put("shadow", shadow.toDouble()); put("depth", depth.toDouble()); put("elevation", elevation.toDouble())
    }
    companion object {
        fun fromJson(json: JSONObject?): SurfaceStyle {
            if (json == null) return SurfaceStyle()
            val base = SurfaceStyle()
            fun number(key: String, default: Float): Float = json.optDouble(key, default.toDouble()).toFloat()
                .takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: default
            return SurfaceStyle(
                material = runCatching { SurfaceMaterial.valueOf(json.optString("material")) }.getOrDefault(base.material),
                shape = runCatching { SurfaceShape.valueOf(json.optString("shape")) }.getOrDefault(base.shape),
                background = json.optInt("background", base.background), foreground = json.optInt("foreground", base.foreground),
                gradient = json.optInt("gradient", base.gradient), corner = number("corner", base.corner),
                opacity = number("opacity", base.opacity), highlight = number("highlight", base.highlight),
                shadow = number("shadow", base.shadow), depth = number("depth", base.depth), elevation = number("elevation", base.elevation)
            )
        }
    }
}
