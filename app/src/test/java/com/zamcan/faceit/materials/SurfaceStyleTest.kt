package com.zamcan.faceit.materials
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
class SurfaceStyleTest {
    @Test fun allRequiredMaterialsAreDistinctAndRoundTrip() {
        assertEquals(12, SurfaceMaterial.entries.size)
        SurfaceMaterial.entries.forEach { material ->
            val value = SurfaceStyle(material = material, background = 0xFF934F67.toInt(), corner = .7f, opacity = .6f, depth = .8f, elevation = .2f)
            assertEquals(value, SurfaceStyle.fromJson(value.toJson()))
        }
    }
    @Test fun badStoredControlsCannotEscapeRenderingBounds() {
        val value = SurfaceStyle.fromJson(JSONObject("""{"material":"gone","shape":"bad","opacity":9,"corner":-2,"highlight":99,"shadow":-4}"""))
        assertEquals(SurfaceMaterial.FROSTED_GLASS, value.material)
        assertEquals(1f, value.opacity, .001f)
        assertEquals(0f, value.corner, .001f)
        assertEquals(0f, value.shadow, .001f)
    }
    @Test fun changingMaterialKeepsIndependentUserColoursAndGeometry() {
        val value = SurfaceStyle(background = 123, foreground = 456, gradient = 789, shape = SurfaceShape.CIRCLE)
        val next = value.copy(material = SurfaceMaterial.GOLD)
        assertEquals(value, next.copy(material = value.material))
    }
}
