package com.dripscallion.plushworld

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.Drawable

/** Draws a soft raised plush surface with visible short fibers and a padded highlight. */
class FurTextureDrawable(
    private val baseColor: Int,
    private val radius: Float,
    private val strength: Float = 0.8f
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    override fun draw(canvas: Canvas) {
        val b = bounds
        rect.set(b.left.toFloat() + 1f, b.top.toFloat() + 1f, b.right.toFloat() - 1f, b.bottom.toFloat() - 1f)
        if (rect.width() <= 0f || rect.height() <= 0f) return
        val lighter = blendColor(baseColor, Color.WHITE, 0.42f)
        val darker = blendColor(baseColor, Color.rgb(126, 83, 112), 0.13f)
        paint.shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
            intArrayOf(Color.WHITE, lighter, baseColor, darker), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.shader = null

        val save = canvas.save()
        val path = android.graphics.Path().apply { addRoundRect(rect, radius, radius, android.graphics.Path.Direction.CW) }
        canvas.clipPath(path)
        val count = (rect.width() * rect.height() / 24f).toInt().coerceIn(70, 900)
        for (i in 0 until count) {
            val x = rect.left + ((i * 73L % 997L).toFloat() / 997f) * rect.width()
            val y = rect.top + ((i * 193L + 41L) % 991L).toFloat() / 991f * rect.height()
            val len = (1.8f + (i % 5) * 0.65f) * (0.55f + strength * 0.65f)
            paint.color = if (i % 3 == 0) Color.argb((24 + strength * 55).toInt(), 255, 255, 255)
                else Color.argb((15 + strength * 35).toInt(), 116, 77, 111)
            paint.strokeWidth = 0.65f
            canvas.drawLine(x, y, x + len * 0.28f, y - len, paint)
        }
        paint.color = Color.argb(100, 255, 255, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.3f
        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.style = Paint.Style.FILL
        canvas.restoreToCount(save)
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT

    private fun blendColor(from: Int, to: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        return Color.rgb(
            (Color.red(from) * (1f-t) + Color.red(to) * t).toInt(),
            (Color.green(from) * (1f-t) + Color.green(to) * t).toInt(),
            (Color.blue(from) * (1f-t) + Color.blue(to) * t).toInt()
        )
    }
}