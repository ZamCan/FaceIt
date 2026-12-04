package com.zamcan.faceit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.zamcan.faceit.materials.*

private val MATERIAL_COLOURS = linkedMapOf("Obsidian" to 0xFF18202B.toInt(), "Pearl" to 0xFFF4EFE7.toInt(),
    "Mint" to 0xFF497F76.toInt(), "Rose" to 0xFF9D596B.toInt(), "Sapphire" to 0xFF345782.toInt(), "Gold" to 0xFFA98340.toInt())

@Composable
fun MaterialControls(value: SurfaceStyle, onChange: (SurfaceStyle) -> Unit) {
    ChoiceChips("Material", SurfaceMaterial.entries.map { it.label }, value.material.label) { label ->
        onChange(value.copy(material = SurfaceMaterial.entries.first { it.label == label }))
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
    MaterialSlider("Raised depth", value.depth) { onChange(value.copy(depth = it)) }
}

@Composable
private fun MaterialSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Text(label, style = MaterialTheme.typography.labelLarge)
    Slider(value = value, onValueChange = onChange, modifier = Modifier.semantics { contentDescription = label })
}
