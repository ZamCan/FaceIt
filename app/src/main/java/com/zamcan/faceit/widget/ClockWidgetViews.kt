package com.zamcan.faceit.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.BatteryManager
import android.os.Build
import android.provider.AlarmClock
import android.view.View
import android.widget.RemoteViews
import com.zamcan.faceit.R
import com.zamcan.faceit.data.ArtworkRepository
import com.zamcan.faceit.materials.SurfaceRenderer
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ClockWidgetViews {
    fun build(context: Context, value: ClockDesign, widgetId: Int? = null): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.faceit_clock_widget)
        val size = if (widgetId == null) 384 else 768
        val material = Bitmap.createBitmap(size, size / 2, Bitmap.Config.ARGB_8888)
        SurfaceRenderer.draw(Canvas(material), RectF(0f, 0f, size.toFloat(), size / 2f), value.surface)
        views.setImageViewBitmap(R.id.faceit_widget_material, material)
        val analog = value.content == WidgetContent.CLOCK && value.kind in setOf(ClockDesignKind.ANALOG, ClockDesignKind.HYBRID, ClockDesignKind.MECHANICAL) && (value.zone.isEmpty() || Build.VERSION.SDK_INT >= 31)
        val digital = value.content == WidgetContent.CLOCK && (!analog || value.kind == ClockDesignKind.HYBRID)
        views.setViewVisibility(R.id.faceit_clock_face, if (analog) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.faceit_clock_light, if (!value.darkHands) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.faceit_clock_dark, if (value.darkHands) View.VISIBLE else View.GONE)
        if (analog) {
            views.setImageViewBitmap(R.id.faceit_clock_dial, ClockDialRenderer.render(value, if (widgetId == null) 256 else 512))
            if (Build.VERSION.SDK_INT >= 31) {
                listOf(R.id.faceit_clock_light, R.id.faceit_clock_dark).forEach { views.setString(it, "setTimeZone", value.zone.takeIf { zone -> zone.isNotBlank() }) }
            }
        }
        views.setViewVisibility(R.id.faceit_widget_time, if (digital && value.kind != ClockDesignKind.FLIP) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.faceit_widget_flip, if (digital && value.kind == ClockDesignKind.FLIP) View.VISIBLE else View.GONE)
        val format = if (value.hour24) "HH:mm" else "h:mm a"
        listOf(R.id.faceit_widget_time, R.id.faceit_widget_flip, R.id.faceit_widget_date).forEach { id ->
            val pattern = if (id == R.id.faceit_widget_date) "EEE, d MMM" else format
            views.setCharSequence(id, "setFormat12Hour", pattern)
            views.setCharSequence(id, "setFormat24Hour", pattern)
            views.setString(id, "setTimeZone", value.zone.takeIf { it.isNotBlank() })
            views.setTextColor(id, value.surface.foreground)
            views.setInt(id, "setBackgroundColor", if (Color.luminance(value.surface.foreground) > .5f) 0xE0101318.toInt() else 0xE0F7F4ED.toInt())
        }
        views.setViewVisibility(R.id.faceit_widget_date, if (value.showDate && value.content != WidgetContent.PHOTO) View.VISIBLE else View.GONE)
        val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) "${level * 100 / scale}%" else "Unavailable"
        views.setTextViewText(R.id.faceit_widget_battery, "$percent battery · snapshot")
        views.setTextColor(R.id.faceit_widget_battery, value.surface.foreground)
        views.setInt(R.id.faceit_widget_battery, "setBackgroundColor", if (Color.luminance(value.surface.foreground) > .5f) 0xE0101318.toInt() else 0xE0F7F4ED.toInt())
        views.setViewVisibility(R.id.faceit_widget_battery, if (value.showBattery || value.content == WidgetContent.BATTERY) View.VISIBLE else View.GONE)
        if (value.content == WidgetContent.BATTERY) views.setTextViewTextSize(R.id.faceit_widget_battery, android.util.TypedValue.COMPLEX_UNIT_SP, 24f)
        views.setInt(R.id.faceit_widget_calendar, "setBackgroundColor", if (Color.luminance(value.surface.foreground) > .5f) 0xE0101318.toInt() else 0xE0F7F4ED.toInt())
        views.setViewVisibility(R.id.faceit_widget_calendar, if (value.content == WidgetContent.CALENDAR) View.VISIBLE else View.GONE)
        if (value.content == WidgetContent.CALENDAR) {
            val date = LocalDate.now(if (value.zone.isEmpty()) ZoneId.systemDefault() else ZoneId.of(value.zone))
            views.setTextViewText(R.id.faceit_widget_calendar, monthText(date))
            views.setTextColor(R.id.faceit_widget_calendar, value.surface.foreground)
        }
        views.setViewVisibility(R.id.faceit_widget_photo, if (value.content == WidgetContent.PHOTO) View.VISIBLE else View.GONE)
        if (value.content == WidgetContent.PHOTO) {
            val file = ArtworkRepository(context).fileFor(value.photoFile.orEmpty())
            val bitmap = file?.let {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(it.absolutePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
                    var sample = 1
                    while ((bounds.outWidth.toLong() / sample) * (bounds.outHeight.toLong() / sample) > 2_000_000L) sample *= 2
                    BitmapFactory.decodeFile(it.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
                }
            }
            if (bitmap == null) {
                views.setViewVisibility(R.id.faceit_widget_photo, View.GONE)
                views.setViewVisibility(R.id.faceit_widget_calendar, View.VISIBLE)
                views.setTextViewText(R.id.faceit_widget_calendar, "Photo unavailable. Configure this widget to choose a photo.")
                views.setTextColor(R.id.faceit_widget_calendar, value.surface.foreground)
            } else views.setImageViewBitmap(R.id.faceit_widget_photo, bitmap)
        }

        if (widgetId != null) {
            val configure = Intent(context, FaceItClockWidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            val clock = Intent(AlarmClock.ACTION_SHOW_ALARMS)
            val action = if (value.tapAction == ClockTapAction.CLOCK && clock.resolveActivity(context.packageManager) != null) clock else configure
            views.setOnClickPendingIntent(R.id.faceit_widget_root, PendingIntent.getActivity(context, widgetId, action, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }
        return views
    }

    fun monthText(date: LocalDate): String {
        val first = date.withDayOfMonth(1)
        val cells = MutableList(first.dayOfWeek.value - 1) { "  " }
        for (day in 1..date.lengthOfMonth()) cells.add(day.toString().padStart(2))
        return date.format(DateTimeFormatter.ofPattern("MMMM yyyy")) + "\nMo Tu We Th Fr Sa Su\n" + cells.chunked(7).joinToString("\n") { it.joinToString(" ") }
    }
}
