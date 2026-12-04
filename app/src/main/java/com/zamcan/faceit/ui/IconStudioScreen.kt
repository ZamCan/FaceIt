package com.zamcan.faceit.ui

import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zamcan.faceit.icons.*
import com.zamcan.faceit.materials.*
import com.zamcan.faceit.launcher.FaceItHomeActivity
import kotlinx.coroutines.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private data class InstalledIcon(val component: ComponentName, val label: String)

@Composable
fun IconStudioScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { AppIconStore(context) }
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<InstalledIcon>>(emptyList()) }
    var revision by remember { mutableIntStateOf(0) }
    var editor by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf(store.defaults()) }
    var message by remember { mutableStateOf<String?>(null) }
    var exporting by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            context.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                .map { InstalledIcon(ComponentName(it.activityInfo.packageName, it.activityInfo.name), it.loadLabel(context.packageManager).toString()) }
                .distinctBy { it.component }.sortedBy { it.label.lowercase() }
        }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            exporting = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri) ?: error("Could not open export")
                        ZipOutputStream(output).use { zip ->
                            apps.forEachIndexed { index, app ->
                                ensureActive()
                                val bitmap = AppIconRenderer.render(context.packageManager.getActivityIcon(app.component), store.styleFor(app.component.flattenToString()), 512)
                                try {
                                    zip.putNextEntry(ZipEntry("${index}_${app.component.packageName}.png"))
                                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, zip))
                                    zip.closeEntry()
                                } finally { bitmap.recycle() }
                            }
                        }
                    }
                    message = "PNG assets exported. Import them in a launcher that supports custom images."
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (error: Exception) { message = error.message ?: "Export failed" }
                finally { exporting = false }
            }
        }
    }
    val editing = editor
    if (editing != null) {
        androidx.activity.compose.BackHandler { editor = null }
        LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { ScreenHeader(title = if (editing.isEmpty()) "Pack material" else apps.firstOrNull { it.component.flattenToString() == editing }?.label ?: "App icon", onBack = { editor = null }) }
            item {
                val app = apps.firstOrNull { it.component.flattenToString() == editing } ?: apps.firstOrNull()
                app?.let { StyledAppIcon(it, draft, Modifier.fillMaxWidth().height(180.dp)) }
            }
            item { MaterialControls(draft) { draft = it } }
            item {
                Button(onClick = {
                    runCatching { store.save(draft, editing.takeIf { it.isNotEmpty() }) }
                        .onSuccess { revision++; editor = null; message = "Icon style saved for Face It Home" }
                        .onFailure { message = it.message }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save icon design") }
                if (editing.isNotEmpty()) TextButton(onClick = { store.reset(editing); revision++; editor = null }) { Text("Use pack default") }
            }
        }
    } else {
        Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(18.dp))
            ScreenHeader(title = "Icons", eyebrow = "Your apps, your finish", description = "Original app identities in a shared material. Applied inside optional Face It Home.")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { draft = store.defaults(); editor = "" }) { Text("Edit pack") }
                OutlinedButton(onClick = { context.startActivity(Intent(context, FaceItHomeActivity::class.java)) }) { Text("Apply in Home") }
            }
            TextButton(onClick = { export.launch("FaceIt-icons.zip") }, enabled = apps.isNotEmpty() && !exporting) { Text(if (exporting) "Exporting…" else "Export PNG assets") }
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Text("Tap an app for its own design", style = MaterialTheme.typography.labelLarge)
            LazyVerticalGrid(columns = GridCells.Adaptive(92.dp), modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(apps, key = { it.component.flattenToString() }) { app ->
                    val style = remember(revision, app.component) { store.styleFor(app.component.flattenToString()) }
                    Surface(onClick = { editor = app.component.flattenToString(); draft = style }, color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large) {
                        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            StyledAppIcon(app, style, Modifier.size(72.dp))
                            Text(app.label, style = MaterialTheme.typography.labelSmall, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StyledAppIcon(app: InstalledIcon, style: SurfaceStyle, modifier: Modifier) {
    val context = LocalContext.current
    var bitmap by remember(app.component, style) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(app.component, style) {
        bitmap = withContext(Dispatchers.Default) { runCatching {
            AppIconRenderer.render(context.packageManager.getActivityIcon(app.component), style, 192)
        }.getOrNull() }
    }
    bitmap?.let { Image(it.asImageBitmap(), app.label, modifier = modifier) }
}
