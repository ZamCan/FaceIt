package com.zamcan.faceit.ui

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zamcan.faceit.data.*
import com.zamcan.faceit.graphics.WallpaperComposition
import com.zamcan.faceit.ui.theme.LocalFaceItColors
import kotlinx.coroutines.*

private enum class ProductPillar(val label: String) { WALLPAPERS("Wallpapers"), WIDGETS("Widgets"), ICONS("Icons") }

/** The binding three-pillar product scope. Legacy data remains in its original stores. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FaceItProductionApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { EnvironmentStore(context) }
    var environment by remember { mutableStateOf(store.load()) }
    var pillar by rememberSaveable { mutableStateOf(ProductPillar.WALLPAPERS) }
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var busy by remember { mutableStateOf(false) }
    var displaySettings by remember { mutableStateOf(false) }
    val baseMotion = rememberMotionPolicy()
    val motion = if (environment.resourceProfile == "Essential" || environment.motion == "Static") baseMotion.copy(animationsEnabled = false, reason = "Essential profile") else baseMotion
    val repository = remember { ArtworkRepository(context) }
    fun update(value: PersonalEnvironment) { environment = value; store.save(value) }
    fun apply(flags: Int, scene: PersonalEnvironment = environment) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val bitmap = WallpaperComposition.composeWallpaper(context, scene) ?: error("Could not render wallpaper")
                    try { WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, flags) } finally { bitmap.recycle() }
                }
                snackbar.showSnackbar("Wallpaper applied")
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) { snackbar.showSnackbar(error.message ?: "Wallpaper could not be applied") }
            finally { busy = false }
        }
    }
    BackHandler(enabled = detail != null || pillar != ProductPillar.WALLPAPERS) {
        if (detail != null) detail = null else pillar = ProductPillar.WALLPAPERS
    }
    if (displaySettings) ModalBottomSheet(onDismissRequest = { displaySettings = false }) {
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Display & resources", style = MaterialTheme.typography.headlineSmall)
            ChoiceChips("Resource profile", listOf("Essential", "Balanced", "Immersive"), environment.resourceProfile) {
                update(environment.copy(resourceProfile = it))
            }
            Text("Essential uses static interaction surfaces. Balanced and Immersive retain supported motion while respecting Android animation, battery and thermal settings. Artwork and widgets use bounded static rendering in every profile.")
            ChoiceChips("Motion", listOf("Static", "Subtle"), environment.motion) { update(environment.copy(motion = it)) }
            TextButton(onClick = { displaySettings = false }) { Text("Done") }
        }
    }
    CompositionLocalProvider(LocalMotionPolicy provides motion) {
        FaceItBackdrop(Modifier.fillMaxSize()) {
            Scaffold(containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    NavigationBar(containerColor = LocalFaceItColors.current.card) {
                        ProductPillar.entries.forEach { item -> NavigationBarItem(
                            selected = item == pillar, onClick = { pillar = item; detail = null },
                            icon = { Icon(when(item) { ProductPillar.WALLPAPERS -> Icons.Rounded.Wallpaper; ProductPillar.WIDGETS -> Icons.Rounded.Widgets; ProductPillar.ICONS -> Icons.Rounded.Apps }, null) },
                            label = { Text(item.label, maxLines = 1) }) }
                    }
                }) { padding ->
                val modifier = Modifier.fillMaxSize().padding(padding)
                when (detail) {
                    "editor" -> CompositionScreen(environment, repository.fileFor(environment.selectedArtworkFile.orEmpty()), repository.fileFor(environment.selectedObjectFile.orEmpty()), modifier,
                        onSave = { scene -> scope.launch {
                            try { withContext(Dispatchers.IO) { CompositionLibrary(context).save(scene) }; update(scene); snackbar.showSnackbar("${scene.name} saved") }
                            catch (error: Exception) { snackbar.showSnackbar(error.message ?: "Save failed") }
                        } }, onOpenLibrary = { detail = "imports" })
                    "saved" -> CompositionLibraryScreen(modifier) { update(it); detail = "preview" }
                    "imports" -> ArtworkStudioScreen(environment.selectedArtworkFile, environment.selectedObjectFile, modifier,
                        onSelected = { artwork, layer -> update(if (layer == "Object") environment.copy(selectedObjectFile = artwork.fileName) else environment.copy(selectedArtworkFile = artwork.fileName, nameGroundId = null)); detail = "preview" },
                        onClearLayer = { layer -> update(if (layer == "Object") environment.copy(selectedObjectFile = null) else environment.copy(selectedArtworkFile = null)) })
                    "recovery" -> VaultScreen(modifier) { detail = null }
                    "preview" -> WallpaperDetailScreen(environment, modifier, busy, onBack = { detail = null }, onEdit = { detail = "editor" }, onApply = { apply(it) })
                    else -> when (pillar) {
                        ProductPillar.WALLPAPERS -> Column(modifier) {
                            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.Center) {
                                TextButton(onClick = { detail = "saved" }) { Text("Saved designs") }
                                TextButton(onClick = { detail = "imports" }) { Text("Imports") }
                                IconButton(onClick = { displaySettings = true }) { Icon(Icons.Rounded.Tune, "Display & resources") }
                                if (java.io.File(context.noBackupFilesDir, "faceit-vault").listFiles()?.any { it.extension == "vlt" } == true) {
                                    TextButton(onClick = { detail = "recovery" }) { Text("Previous data") }
                                }
                            }
                            PhotoGalleryScreen(modifier = Modifier.weight(1f), selectedId = environment.curatedPhotoId,
                                onSelect = { photo -> update(environment.copy(curatedPhotoId = photo.id, selectedArtworkFile = null, selectedObjectFile = null, photoFill = photo.height > photo.width, cropX = .5f, cropY = .5f, useProceduralBackground = false, mainObject = "None", nameEnabled = false)); detail = "preview" },
                                onApply = { photo, flags ->
                                    val scene = environment.copy(curatedPhotoId = photo.id, selectedArtworkFile = null, selectedObjectFile = null, photoFill = photo.height > photo.width, cropX = .5f, cropY = .5f, useProceduralBackground = false, mainObject = "None", nameEnabled = false)
                                    update(scene)
                                    apply(flags, scene)
                                }, onBack = null)
                        }
                        ProductPillar.WIDGETS -> WidgetStudioScreen(modifier)
                        ProductPillar.ICONS -> IconStudioScreen(modifier)
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperDetailScreen(environment: PersonalEnvironment, modifier: Modifier, busy: Boolean,
    onBack: () -> Unit, onEdit: () -> Unit, onApply: (Int) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var choosing by remember { mutableStateOf(false) }
    LaunchedEffect(environment) { image = withContext(Dispatchers.Default) { WallpaperComposition.compose(context, environment, 540, 1200) } }
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader(title = "Wallpaper preview", onBack = onBack)
        CompositionPreview(environment, null, null, Modifier.fillMaxWidth().weight(1f), image)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Crop & compose") }
            Button(onClick = { choosing = true }, enabled = !busy && image != null, modifier = Modifier.weight(1f)) { Text(if (busy) "Applying…" else "Apply wallpaper") }
        }
    }
    if (choosing) ApplyWallpaperDialog(onDismiss = { choosing = false }, onApply = { choosing = false; onApply(it) })
}
