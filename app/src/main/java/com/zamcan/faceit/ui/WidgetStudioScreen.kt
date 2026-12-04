package com.zamcan.faceit.ui

import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import com.zamcan.faceit.data.ArtworkRepository
import com.zamcan.faceit.widget.*
import kotlinx.coroutines.*

@Composable
fun WidgetStudioScreen(modifier: Modifier = Modifier, widgetId: Int? = null, onFinish: (() -> Unit)? = null, onCancel: (() -> Unit)? = onFinish) {
    val context = LocalContext.current
    val store = remember { ClockDesignStore(context) }
    var value by remember(widgetId) { mutableStateOf(store.read(widgetId)) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val draft = value
    var preview by remember { mutableStateOf<RemoteViews?>(null) }
    LaunchedEffect(draft) {
        preview = withContext(Dispatchers.Default) { ClockWidgetViews.build(context, draft) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    val photo = withContext(Dispatchers.IO) { ArtworkRepository(context).importImage(context, uri) }
                    value = value.copy(photoFile = photo.fileName)
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (error: Exception) { message = error.message ?: "Photo import failed" }
                finally { busy = false }
            }
        }
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { ScreenHeader(title = if (widgetId == null) "Widgets" else "Configure widget", eyebrow = "Clock studio & personal widgets",
            description = "Native clocks, battery snapshots, month calendars and your photographs.", onBack = onCancel) }
        item {
            AndroidView(factory = { FrameLayout(it) }, modifier = Modifier.fillMaxWidth().height(280.dp), update = { frame ->
                preview?.let { remote -> frame.removeAllViews(); frame.addView(remote.apply(context, frame)) }
            })
        }
        item { ChoiceChips("Widget", WidgetContent.entries.map { it.label }, value.content.label) { label ->
            value = value.copy(content = WidgetContent.entries.first { it.label == label }, tapAction = if (label == "Clock") ClockTapAction.CLOCK else ClockTapAction.CONFIGURE)
        } }
        if (value.content == WidgetContent.CLOCK) {
            item { ChoiceChips("Clock design", ClockDesignKind.entries.map { it.label }, value.kind.label) { label -> value = value.copy(kind = ClockDesignKind.entries.first { it.label == label }) } }
            if (value.kind in setOf(ClockDesignKind.ANALOG, ClockDesignKind.HYBRID, ClockDesignKind.MECHANICAL)) {
            item { ChoiceChips("Numerals", ClockNumerals.entries.map { it.label }, value.numerals.label) { label -> value = value.copy(numerals = ClockNumerals.entries.first { it.label == label }) } }
            item { ChoiceChips("Dial colour", listOf("Auto contrast", "Obsidian", "Pearl", "Rose", "Sapphire"), when (value.dialBackground) {
                0xFF111318.toInt() -> "Obsidian"; 0xFFF4EFE7.toInt() -> "Pearl"; 0xFF9D596B.toInt() -> "Rose"; 0xFF345782.toInt() -> "Sapphire"; else -> "Auto contrast"
            }) { label -> value = value.copy(dialBackground = when (label) {
                "Obsidian" -> 0xFF111318.toInt(); "Pearl" -> 0xFFF4EFE7.toInt(); "Rose" -> 0xFF9D596B.toInt(); "Sapphire" -> 0xFF345782.toInt(); else -> null
            }) } }
            item { ChoiceChips("Hands", listOf("Light", "Dark"), if (value.darkHands) "Dark" else "Light") { value = value.copy(darkHands = it == "Dark") } }
            }
            item { ChoiceChips("Time format", listOf("12 hour", "24 hour"), if (value.hour24) "24 hour" else "12 hour") { value = value.copy(hour24 = it == "24 hour") } }
        }
        if (value.content == WidgetContent.PHOTO) {
            item { Button(onClick = { picker.launch(arrayOf("image/png", "image/jpeg", "image/webp")) }, enabled = !busy) { Text(if (busy) "Importing…" else "Choose widget photo") } }
        }
        item {
            ChoiceChips("Timezone", listOf("Device", "UTC", "Africa/Dar_es_Salaam", "Europe/London", "America/New_York", "Asia/Dubai", "Asia/Kolkata"), value.zone.ifEmpty { "Device" }) { value = value.copy(zone = if (it == "Device") "" else it) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Date"); Spacer(Modifier.weight(1f)); Switch(value.showDate, { value = value.copy(showDate = it) }) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Battery snapshot"); Spacer(Modifier.weight(1f)); Switch(value.showBattery, { value = value.copy(showBattery = it) }) }
        }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { MaterialControls(value.surface) { value = value.copy(surface = it) } } }
        item { ChoiceChips("Tap action", ClockTapAction.entries.map { it.label }, value.tapAction.label) { label -> value = value.copy(tapAction = ClockTapAction.entries.first { it.label == label }) } }
        item {
            InfoNote("Android owns placement and resize. Native time updates while visible; no continuous flip or second-hand animation is promised. Battery is a periodic snapshot, and month calendar uses no personal calendar data.")
            if (android.os.Build.VERSION.SDK_INT < 31 && value.zone.isNotBlank()) InfoNote("Custom-timezone analog clocks use a live digital fallback on Android versions before 12.")
            message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            Button(onClick = {
                busy = true
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            store.save(value, widgetId)
                            if (widgetId != null) FaceItClockWidgetProvider.updateWidget(context, android.appwidget.AppWidgetManager.getInstance(context), widgetId)
                        }
                        message = "Widget design saved"
                        onFinish?.invoke()
                    } catch (cancelled: CancellationException) { throw cancelled }
                catch (error: Exception) { message = error.message ?: "Save failed" }
                    finally { busy = false }
                }
            }, enabled = !busy && (value.content != WidgetContent.PHOTO || value.photoFile != null), modifier = Modifier.fillMaxWidth()) { Text("Save widget design") }
            if (widgetId == null) {
                TextButton(onClick = {
                    val alarm = android.content.Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)
                    val target = alarm.resolveActivity(context.packageManager)?.packageName
                    if (target == null) message = "No supported Clock app was found"
                    else {
                        val entries = context.packageManager.queryIntentActivities(android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LAUNCHER), 0)
                            .filter { it.activityInfo.packageName == target }
                        entries.forEach { app -> com.zamcan.faceit.icons.AppIconStore(context).save(value.surface,
                            android.content.ComponentName(app.activityInfo.packageName, app.activityInfo.name).flattenToString()) }
                        message = if (entries.isEmpty()) "The Clock app has no launcher icon to customize" else "Clock icon material saved for Face It Home"
                    }
                }) { Text("Match Clock app icons") }
                OutlinedButton(onClick = {
                    runCatching { store.save(value); WidgetPlacement.request(context, value) }
                        .onSuccess { if (!it) message = "This launcher does not support direct placement. Use a launcher with widget support, then choose Face It from its Widgets menu." }
                        .onFailure { message = it.message ?: "Placement unavailable" }
                }, enabled = !busy && (value.content != WidgetContent.PHOTO || value.photoFile != null), modifier = Modifier.fillMaxWidth()) { Text("Place widget") }
            }
        }
    }
}
