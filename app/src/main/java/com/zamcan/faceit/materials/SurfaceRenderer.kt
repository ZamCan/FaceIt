package com.zamcan.faceit.materials

import android.graphics.*

/** Shared static layered material renderer; bounded by the requested output size. */
object SurfaceRenderer {
    fun draw(canvas: Canvas, bounds: RectF, style: SurfaceStyle) {
        val inset = bounds.width() * .055f
        val rect = RectF(bounds).apply { inset(inset, inset) }
        val radius = when (style.shape) { SurfaceShape.CIRCLE -> rect.width() / 2f; SurfaceShape.SQUARE -> 0f; else -> rect.width() * style.corner * .5f }
        val path = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        val depth = bounds.width() * .065f * style.depth
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb((style.shadow * 75).toInt(), 0, 0, 0) }
        canvas.save(); canvas.translate(0f, depth + bounds.width() * .04f * style.elevation); canvas.drawPath(path, shadow); canvas.restore()
        if (depth > 0f) {
            val side = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blend(style.background, Color.BLACK, .5f); alpha = (style.opacity * 255).toInt() }
            for (step in 8 downTo 1) {
                canvas.save(); canvas.translate(0f, depth * step / 8); canvas.drawPath(path, side); canvas.restore()
            }
        }
        val base = when (style.material) {
            SurfaceMaterial.GOLD -> 0xFFBA8E3D.toInt()
            SurfaceMaterial.PEARL -> 0xFFE5DCD4.toInt()
            SurfaceMaterial.MARBLE -> 0xFFE1DDD4.toInt()
            SurfaceMaterial.BRUSHED_METAL -> 0xFF858F99.toInt()
            SurfaceMaterial.GRAPHITE -> 0xFF303740.toInt()
            else -> style.background
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            alpha = (style.opacity * (if (style.material == SurfaceMaterial.CLEAR_GLASS) 160 else 255)).toInt()
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(blend(base, style.background, .32f), style.gradient), null, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(path, paint)
        canvas.save(); canvas.clipPath(path)
        val sheen = when (style.material) { SurfaceMaterial.MATTE -> .08f; SurfaceMaterial.CERAMIC -> .25f; SurfaceMaterial.SATIN -> .35f; else -> .6f }
        paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(Color.argb((style.highlight * sheen * 255).toInt(), 255, 255, 255), Color.TRANSPARENT,
                Color.argb((style.highlight * 32).toInt(), 255, 255, 255)), floatArrayOf(0f, .5f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(rect, paint)
        when (style.material) {
            SurfaceMaterial.BRUSHED_METAL, SurfaceMaterial.SATIN -> {
                paint.shader = null; paint.color = Color.argb(20, 255, 255, 255); paint.strokeWidth = bounds.width() / 300f
                repeat(40) { i -> val y = rect.top + rect.height() * i / 40f; canvas.drawLine(rect.left, y, rect.right, y, paint) }
            }
            SurfaceMaterial.MARBLE -> {
                paint.shader = null; paint.color = Color.argb(45, 40, 40, 48); paint.style = Paint.Style.STROKE; paint.strokeWidth = bounds.width() * .007f
                repeat(3) { i -> canvas.drawPath(Path().apply {
                    moveTo(rect.left + rect.width() * i / 3f, rect.top)
                    cubicTo(rect.right, rect.centerY() - rect.height() * .2f, rect.left, rect.centerY(), rect.right, rect.bottom)
                }, paint) }; paint.style = Paint.Style.FILL
            }
            SurfaceMaterial.CRYSTAL -> {
                paint.shader = null; paint.color = Color.argb(32, 255, 255, 255)
                canvas.drawPath(Path().apply { moveTo(rect.left, rect.top); lineTo(rect.right, rect.top); lineTo(rect.centerX(), rect.centerY()); close() }, paint)
            }
            SurfaceMaterial.FROSTED_GLASS -> {
                paint.shader = null; paint.color = Color.argb(12, 255, 255, 255)
                repeat(12) { y -> repeat(12) { x -> canvas.drawCircle(rect.left + rect.width() * x / 12f, rect.top + rect.height() * y / 12f, bounds.width() * .005f, paint) } }
            }
            else -> Unit
        }
        canvas.restore()
        paint.shader = null; paint.style = Paint.Style.STROKE; paint.strokeWidth = bounds.width() * .012f
        paint.color = (style.foreground and 0x00FFFFFF) or ((style.highlight * 155).toInt() shl 24)
        canvas.drawPath(path, paint)
    }
    private fun blend(a: Int, b: Int, amount: Float): Int = Color.rgb(
        (Color.red(a) * (1 - amount) + Color.red(b) * amount).toInt(),
        (Color.green(a) * (1 - amount) + Color.green(b) * amount).toInt(),
        (Color.blue(a) * (1 - amount) + Color.blue(b) * amount).toInt())
}
