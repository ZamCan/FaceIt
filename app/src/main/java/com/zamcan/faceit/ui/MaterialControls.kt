package com.zamcan.faceit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import com.zamcan.faceit.materials.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val MATERIAL_COLOURS = linkedMapOf("Obsidian" to 0xFF18202B.toInt(), "Pearl" to 0xFFF4EFE7.toInt(),
    "Mint" to 0xFF497F76.toInt(), "Rose" to 0xFF9D596B.toInt(), "Sapphire" to 0xFF345782.toInt(), "Gold" to 0xFFA98340.toInt())

@Composable
fun MaterialControls(value: SurfaceStyle, onChange: (SurfaceStyle) -> Unit) {
    Text("Material", style = MaterialTheme.typography.titleMedium)
    SurfaceMaterial.entries.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { material ->
                val chosen = value.material == material
                val style = value.copy(material = material)
                var swatch by remember(style) { mutableStateOf<android.graphics.Bitmap?>(null) }
                LaunchedEffect(style) {
                    swatch = withContext(Dispatchers.Default) {
                        android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888).also {
                            SurfaceRenderer.draw(android.graphics.Canvas(it), android.graphics.RectF(0f, 0f, 96f, 96f), style)
                        }
                    }
                }
                Surface(onClick = { onChange(style) }, modifier = Modifier.weight(1f).semantics { selected = chosen },
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        swatch?.let { Image(it.asImageBitmap(), null, Modifier.size(48.dp)) }
                        Text(material.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
    ChoiceChips("Shape", SurfaceShape.entries.map { it.label }, value.shape.label) { label ->
        onChange(value.copy(shape = SurfaceShape.entries.first { it.label == label }))
    }
    ChoiceChips("Background colour", MATERIAL_COLOURS.keys.toList(), MATERIAL_COLOURS.entries.firstOrNull { it.value == value.background }?.key ?: "") {
        onChange(value.copy(background = MATERIAL_COLOURS.getValue(it)))
    }
    ChoiceChips("Gradient colour", MATERIAL_COLOURS.keys.toList(), MATERIAL_COLOURS.entries.firstOrNull { it.value == value.gradient }?.key ?: "") {
        onChange(value.copy(gradient = MATERIAL_COLOURS.getValue(it)))
    }
    ChoiceChips("Foreground / edge", listOf("Light", "Dark"), if (value.foreground == 0xFFFFFFFF.toInt()) "Light" else "Dark") {
        onChange(value.copy(foreground = if (it == "Light") 0xFFFFFFFF.toInt() else 0xFF111318.toInt()))
    }
    MaterialSlider("Corner radius", value.corner) { onChange(value.copy(corner = it)) }
    MaterialSlider("Opacity", value.opacity) { onChange(value.copy(opacity = it)) }
    MaterialSlider("Edge reflection", value.highlight) { onChange(value.copy(highlight = it)) }
    MaterialSlider("Shadow", value.shadow) { onChange(value.copy(shadow = it)) }
    MaterialSlider("Elevation", value.elevation) { onChange(value.copy(elevation = it)) }
    MaterialSlider("Raised depth", value.depth) { onChange(value.copy(depth = it)) }
}

@Composable
private fun MaterialSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Text(label, style = MaterialTheme.typography.labelLarge)
    Slider(value = value, onValueChange = onChange, modifier = Modifier.semantics { contentDescription = label })
}
