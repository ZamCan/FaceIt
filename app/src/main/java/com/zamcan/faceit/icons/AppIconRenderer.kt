package com.zamcan.faceit.icons

import android.graphics.*
import android.graphics.drawable.Drawable
import com.zamcan.faceit.materials.SurfaceRenderer
import com.zamcan.faceit.materials.SurfaceStyle

object AppIconRenderer {
    /** The actual app emblem is retained; the configured material frames its identity. */
    fun render(original: Drawable, style: SurfaceStyle, size: Int = 144): Bitmap {
        require(size in 32..1024)
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        SurfaceRenderer.draw(canvas, RectF(0f, 0f, size.toFloat(), size.toFloat()), style)
        val inset = (size * .24f).toInt()
        val previous = original.bounds.let { Rect(it) }
        original.setBounds(inset, inset, size - inset, size - inset)
        original.draw(canvas)
        original.bounds = previous
        return output
    }
}
