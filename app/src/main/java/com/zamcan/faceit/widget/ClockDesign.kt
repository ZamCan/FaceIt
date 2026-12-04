package com.zamcan.faceit.widget

import com.zamcan.faceit.materials.SurfaceStyle
import org.json.JSONObject
import java.time.ZoneId

enum class WidgetContent(val label: String) { CLOCK("Clock"), BATTERY("Battery"), CALENDAR("Month calendar"), PHOTO("Photo") }

enum class ClockDesignKind(val label: String) { DIGITAL("Digital"), ANALOG("Analog"), HYBRID("Hybrid"), MECHANICAL("Mechanical"), FLIP("Flip inspired") }
enum class ClockNumerals(val label: String) { WESTERN("Western Arabic"), EASTERN("Eastern Arabic"), ROMAN("Roman") }
enum class ClockTapAction(val label: String) { CLOCK("Clock / alarms"), CONFIGURE("Configure widget") }

data class ClockDesign(
    val content: WidgetContent = WidgetContent.CLOCK,
    val photoFile: String? = null,
    val kind: ClockDesignKind = ClockDesignKind.DIGITAL,
    val numerals: ClockNumerals = ClockNumerals.WESTERN,
    val surface: SurfaceStyle = SurfaceStyle(),
    val darkHands: Boolean = false,
    val dialBackground: Int? = null,
    val hour24: Boolean = true,
    val zone: String = "",
    val showDate: Boolean = true,
    val showBattery: Boolean = false,
    val tapAction: ClockTapAction = ClockTapAction.CLOCK
) {
    fun toJson() = JSONObject().apply {
        put("content", content.name); put("photoFile", photoFile)
        put("kind", kind.name); put("numerals", numerals.name); put("surface", surface.toJson())
        put("dialBackground", dialBackground); put("darkHands", darkHands); put("hour24", hour24); put("zone", zone)
        put("showDate", showDate); put("showBattery", showBattery); put("tapAction", tapAction.name)
    }
    companion object {
        fun fromJson(json: JSONObject?): ClockDesign {
            if (json == null) return ClockDesign()
            fun validZone(value: String) = value.takeIf { it.isBlank() || runCatching { ZoneId.of(it) }.isSuccess } ?: ""
            return ClockDesign(
                content = runCatching { WidgetContent.valueOf(json.optString("content")) }.getOrDefault(WidgetContent.CLOCK),
                photoFile = json.optString("photoFile", "").takeIf { it.isNotBlank() && it != "null" && !it.contains('/') && !it.contains('\\') },
                kind = runCatching { ClockDesignKind.valueOf(json.optString("kind")) }.getOrDefault(ClockDesignKind.DIGITAL),
                numerals = runCatching { ClockNumerals.valueOf(json.optString("numerals")) }.getOrDefault(ClockNumerals.WESTERN),
                surface = SurfaceStyle.fromJson(json.optJSONObject("surface")), darkHands = json.optBoolean("darkHands", false),
                dialBackground = if (json.has("dialBackground") && !json.isNull("dialBackground")) json.optInt("dialBackground") else null,
                hour24 = json.optBoolean("hour24", true), zone = validZone(json.optString("zone", "")),
                showDate = json.optBoolean("showDate", true), showBattery = json.optBoolean("showBattery", false),
                tapAction = runCatching { ClockTapAction.valueOf(json.optString("tapAction")) }.getOrDefault(ClockTapAction.CLOCK))
        }
    }
}
