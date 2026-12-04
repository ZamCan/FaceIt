package com.zamcan.faceit.widget
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import com.zamcan.faceit.materials.*
import java.time.LocalDate
class ClockDesignTest {
    @Test fun everyClockFamilyAndWidgetContentPersistsItsIndependentSettings() {
        ClockDesignKind.entries.forEach { kind -> WidgetContent.entries.forEach { content ->
            val design = ClockDesign(content = content, photoFile = "mine.webp", kind = kind,
                numerals = ClockNumerals.EASTERN, surface = SurfaceStyle(material = SurfaceMaterial.CRYSTAL),
                darkHands = true, dialBackground = 0xFF203040.toInt(), hour24 = false, zone = "Africa/Dar_es_Salaam", showDate = false, showBattery = true,
                tapAction = ClockTapAction.CONFIGURE)
            assertEquals(design, ClockDesign.fromJson(design.toJson()))
        } }
    }
    @Test fun staleEnumsAndInvalidTimezonesFallBackWithoutLosingValidSettings() {
        val design = ClockDesign.fromJson(JSONObject("""{"kind":"gone","zone":"not/a/zone","hour24":false,"showBattery":true}"""))
        assertEquals(ClockDesignKind.DIGITAL, design.kind)
        assertEquals("", design.zone)
        assertFalse(design.hour24)
        assertTrue(design.showBattery)
    }
    @Test fun photoReferencesCannotEscapePrivateStorage() {
        assertNull(ClockDesign.fromJson(JSONObject("""{"photoFile":"../private"}""")).photoFile)
        assertNull(ClockDesign.fromJson(JSONObject("""{"photoFile":"folder\\\\file.png"}""")).photoFile)
    }
    @Test fun monthCalendarIncludesLeapDayAndMondayFirstAlignment() {
        val leap = ClockWidgetViews.monthText(LocalDate.of(2024, 2, 15))
        assertTrue(leap.contains("29"))
        assertFalse(leap.contains("30"))
        assertEquals("          1  2  3  4", leap.lines()[2])
    }
}
