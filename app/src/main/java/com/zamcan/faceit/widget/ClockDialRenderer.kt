package com.zamcan.faceit.widget

import android.graphics.*
import com.zamcan.faceit.materials.*
import kotlin.math.*

object ClockDialRenderer {
    fun render(value: ClockDesign, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        SurfaceRenderer.draw(canvas, RectF(0f, 0f, size.toFloat(), size.toFloat()), value.surface.copy(shape = SurfaceShape.CIRCLE))
        val center = size / 2f
        val face = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = value.dialBackground ?: if (Color.luminance(value.surface.foreground) > .5f) 0xE0101318.toInt() else 0xE0F7F4ED.toInt()
        }
        canvas.drawCircle(center, center, size * .38f, face)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = value.surface.foreground; strokeWidth = size * .008f }
        repeat(60) { minute ->
            val angle = minute * Math.PI / 30
            val outer = size * .415f
            val inner = outer - size * (if (minute % 5 == 0) .035f else .013f)
            canvas.drawLine(center + sin(angle).toFloat() * inner, center - cos(angle).toFloat() * inner,
                center + sin(angle).toFloat() * outer, center - cos(angle).toFloat() * outer, paint)
        }
        paint.textAlign = Paint.Align.CENTER; paint.textSize = size * .073f
        paint.typeface = if (value.numerals == ClockNumerals.ROMAN) Typeface.SERIF else Typeface.SANS_SERIF
        val romans = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
        for (hour in 1..12) {
            val text = when (value.numerals) {
                ClockNumerals.ROMAN -> romans[hour - 1]
                ClockNumerals.EASTERN -> hour.toString().map { ('٠'.code + (it - '0')).toChar() }.joinToString("")
                else -> hour.toString()
            }
            val angle = hour * Math.PI / 6
            canvas.drawText(text, center + sin(angle).toFloat() * size * .31f,
                center - cos(angle).toFloat() * size * .31f - (paint.ascent() + paint.descent()) / 2, paint)
        }
        if (value.kind == ClockDesignKind.MECHANICAL) {
            paint.style = Paint.Style.STROKE; paint.alpha = 110; paint.strokeWidth = size * .015f
            canvas.drawCircle(center, center, size * .17f, paint)
            repeat(12) { tooth ->
                val angle = tooth * Math.PI / 6
                canvas.drawLine(center + cos(angle).toFloat() * size * .14f, center + sin(angle).toFloat() * size * .14f,
                    center + cos(angle).toFloat() * size * .2f, center + sin(angle).toFloat() * size * .2f, paint)
            }
        }
        return bitmap
    }
}
