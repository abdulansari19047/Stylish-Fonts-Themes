package com.stylishfonts.themes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.ColorFilter
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable

/**
 * v9/v10: real plush/felt images for the 50 Fancy Keyboard
 * themes (user rejected the v8 code-gradient look and approved
 * generated plush images instead). Each theme maps to one asset
 * (fancy_01.webp .. fancy_50.webp, variants of 8 generated plush
 * scenes). Decoded sampled (<=720px wide, the asset size), cached,
 * null-safe: any failure returns null and callers fall back to the
 * theme gradient, so a missing/corrupt asset can never crash.
 */
object PlushImages {

    private val cache = HashMap<String, Bitmap?>()

    /** v31 user rule: plush buttons are ALWAYS white/cream-white,
     *  background carries the colour (deep cotton fur). */
    val WHITE_KEY: Int = Color.parseColor("#FFF8EE")
    val DARK_LETTER: Int = Color.parseColor("#2B2118")
    val NEUTRAL_EDGE: Int = Color.parseColor("#D8D0C2")

    /** v10 baked preview asset for a Fancy background asset. */
    fun previewAsset(imageAsset: String): String = when {
        imageAsset.isEmpty() -> ""
        imageAsset.startsWith("cute_") ->
            imageAsset.replaceFirst("cute_", "cute_preview_")
        else -> imageAsset.replaceFirst("fancy_", "fancy_preview_")
    }

    // v22: NO mascot overlay asset. The v20 scene crops contained
    // keyboard keys/letters in most themes and the big sticker
    // covered I/O/P/L/delete/enter on the phone, blocking typing.
    // Mascot lives in the baked card image + decoration strip only.

    /** v20 plush-textured key: gradient + fur strokes + stitch +
     *  shadow, never flat colour. Colours come from the theme. */
    fun plushKey(color: Int, accent: Int, radiusPx: Float): Drawable =
        // v31: neutral cream edge/stitch, never theme-coloured tint
        PlushKeyDrawable(color, NEUTRAL_EDGE, radiusPx)

    fun blend(c: Int, o: Int, f: Float): Int = Color.rgb(
        (Color.red(c) + (Color.red(o) - Color.red(c)) * f).toInt(),
        (Color.green(c) + (Color.green(o) - Color.green(c)) * f).toInt(),
        (Color.blue(c) + (Color.blue(o) - Color.blue(c)) * f).toInt())

    /** v21 Cute Plush key palette, shared by IME/Customize/preview
     *  so all three match the sample: cream/white keys alternating
     *  with deeper theme-tinted keys (sample look), never uniform. */
    fun cuteKeyColor(theme: ThemeItem, keyIndex: Int, rowIndex: Int): Int =
        singleKeyColor(theme) // v30 single colour, no alternating

    /** v21 soft accent for W/G/function keys (sample gentle accent,
     *  not the saturated dark block of v20). */
    fun cuteAccentColor(theme: ThemeItem): Int = WHITE_KEY // v31 no coloured buttons


    /** v31: coloured deep cotton-fur background nearest the theme
     *  hue. Light/cream/white fur is excluded: buttons are white,
     *  so the background must carry a clear colour (pink/blue/
     *  green/red/purple...) with strong contrast behind them. */
    fun furBackgroundAsset(theme: ThemeItem): String {
        val palette = listOf(
            "#F27AA5" to "plushbg_01.webp", "#EC407A" to "plushbg_03.webp",
            "#5FA8D3" to "plushbg_06.webp", "#9B7EDE" to "plushbg_07.webp",
            "#D32F2F" to "plushbg_08.webp", "#14532D" to "plushbg_09.webp",
            "#1E3A6E" to "plushbg_10.webp", "#E88CA0" to "plushbg_13.webp",
            "#F8836B" to "plushbg_14.webp", "#14919B" to "plushbg_15.webp",
            "#7C3AED" to "plushbg_16.webp", "#7B4B2A" to "plushbg_17.webp",
            "#23232D" to "plushbg_20.webp")
        fun hsv(c: Int): FloatArray {
            val out = FloatArray(3); Color.colorToHSV(c, out); return out
        }
        val bgHsv = hsv(Color.parseColor(theme.bgStart))
        val accentHsv = hsv(Color.parseColor(theme.accent))
        // Pale theme backgrounds have unreliable hue: use accent.
        val source = if (bgHsv[1] < 0.25f) accentHsv else bgHsv
        return palette.minByOrNull { (hex, _) ->
            val c = hsv(Color.parseColor(hex))
            var hd = kotlin.math.abs(c[0] - source[0])
            if (hd > 180f) hd = 360f - hd
            hd + kotlin.math.abs(c[1] - source[1]) * 40f
        }!!.second
    }

    /** v31 user: ALL plush keys WHITE/cream-white always, every
     *  theme, incl number/function keys. Colour lives in the fur
     *  background only; no coloured buttons. */
    fun singleKeyColor(theme: ThemeItem): Int = WHITE_KEY

    fun isPlushTheme(theme: ThemeItem): Boolean =
        theme.category == "Cute Plush" || theme.category == "Fancy Keyboard"

    private class PlushKeyDrawable(
        private val color: Int, private val accent: Int,
        private val radius: Float
    ) : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private fun blend(c: Int, o: Int, f: Float): Int = Color.rgb(
            (Color.red(c) + (Color.red(o) - Color.red(c)) * f).toInt(),
            (Color.green(c) + (Color.green(o) - Color.green(c)) * f).toInt(),
            (Color.blue(c) + (Color.blue(o) - Color.blue(c)) * f).toInt())
        override fun draw(canvas: Canvas) {
            val b = bounds; if (b.width() <= 0 || b.height() <= 0) return
            // v31 sample key exactly: cream/white SQUARE puffy plush
            // key, soft shadow, gentle bottom thickness. No own
            // invention: no coloured tint, no dashed stitch ring.
            val edge = (b.height() * 0.13f).coerceIn(5f, 11f)
            val r = RectF(b.left + 1f, b.top + 1f, b.right - 1f, b.bottom - edge)
            paint.style = Paint.Style.FILL; paint.shader = null
            // soft shadow under the puffy key
            paint.color = Color.argb(52, 70, 40, 45)
            canvas.drawRoundRect(
                RectF(r.left + 1f, r.top + edge + 4f, r.right + 1f, r.bottom + edge + 4f),
                radius, radius, paint)
            paint.color = Color.argb(38, 70, 40, 45)
            canvas.drawRoundRect(
                RectF(r.left, r.top + edge + 2f, r.right, r.bottom + edge + 2f),
                radius, radius, paint)
            // cream side wall (bottom thickness of the sample key)
            paint.shader = LinearGradient(0f, r.bottom - edge, 0f, r.bottom + edge,
                intArrayOf(Color.parseColor("#F3E7D3"), Color.parseColor("#E2D2B8")),
                null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(
                RectF(r.left, r.top + edge, r.right, r.bottom + edge),
                radius, radius, paint)
            // cream/white puffy top, brightest at top like sample
            paint.shader = LinearGradient(0f, r.top, 0f, r.bottom,
                intArrayOf(Color.WHITE, Color.parseColor("#FFF8EE"),
                    Color.parseColor("#F8ECD9")),
                floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(r, radius, radius, paint)
            paint.shader = null
            // soft top highlight
            paint.color = Color.argb(70, 255, 255, 255)
            canvas.drawRoundRect(
                RectF(r.left + 5f, r.top + 3f, r.right - 5f,
                    r.top + r.height() * 0.42f),
                radius * 0.8f, radius * 0.8f, paint)
            // faint plush fibres only (sample texture, very subtle)
            canvas.save()
            val clip = Path(); clip.addRoundRect(r, radius, radius, Path.Direction.CW)
            canvas.clipPath(clip)
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 1.1f
            var seed = 1234567
            fun rnd(): Float { seed = seed * 1103515245 + 12345; return ((seed ushr 16) and 0x7FFF) / 32767f }
            for (i in 0 until 90) {
                val x = r.left + rnd() * r.width(); val y = r.top + rnd() * r.height()
                paint.color = if (i % 2 == 0) Color.argb(26, 255, 255, 255)
                    else Color.argb(16, 150, 120, 90)
                canvas.drawLine(x, y, x + 3f + rnd() * 4f, y + 2f + rnd() * 3f, paint)
            }
            canvas.restore()
            // thin warm-cream border
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 1.6f
            paint.color = Color.parseColor("#E8DCC6")
            canvas.drawRoundRect(r, radius, radius, paint)
            paint.pathEffect = null
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
        override fun setColorFilter(cf: ColorFilter?) { paint.colorFilter = cf; invalidateSelf() }
        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    fun bitmap(
        context: Context,
        asset: String,
        maxWidth: Int = 720
    ): Bitmap? {
        if (asset.isEmpty()) return null
        val cacheKey = asset + "@" + maxWidth
        synchronized(cache) {
            if (cache.containsKey(cacheKey)) return cache[cacheKey]
        }
        val decoded = try {
            val bounds = BitmapFactory.Options()
                .apply { inJustDecodeBounds = true }
            context.assets.open(asset).use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxWidth) sample *= 2
            val options = BitmapFactory.Options()
                .apply { inSampleSize = sample }
            context.assets.open(asset).use {
                BitmapFactory.decodeStream(it, null, options)
            }
        } catch (e: Exception) {
            null
        }
        synchronized(cache) {
            // Keep memory bounded: at most ~12 plush bitmaps resident.
            if (cache.size >= 12) cache.clear()
            cache[cacheKey] = decoded
        }
        return decoded
    }

    /**
     * Centre-crop (bottom-anchored, so the mascot peeking from the
     * bottom corner of the image stays visible) plush background with
     * optional rounded corners and DIY brightness applied.
     */
    fun drawable(
        context: Context,
        asset: String,
        cornerRadiusPx: Float = 0f,
        brightness: Int = 50
    ): Drawable? {
        val bitmap = bitmap(context, asset) ?: return null
        return PlushDrawable(bitmap, cornerRadiusPx, brightness)
    }

    private class PlushDrawable(
        private val bitmap: Bitmap,
        private val cornerRadiusPx: Float,
        brightness: Int
    ) : Drawable() {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            .apply {
                if (brightness != 50) {
                    val factor = brightness / 50f
                    val mul = (factor.coerceAtMost(1f) * 255).toInt()
                    val add = if (factor > 1f) {
                        ((factor - 1f) * 90).toInt().coerceAtMost(90)
                    } else {
                        0
                    }
                    colorFilter = LightingColorFilter(
                        android.graphics.Color.rgb(mul, mul, mul),
                        android.graphics.Color.rgb(add, add, add)
                    )
                }
            }
        private val src = Rect()
        private val dst = RectF()
        private val clipPath = Path()

        override fun draw(canvas: Canvas) {
            val b = bounds
            if (b.width() <= 0 || b.height() <= 0) return
            // Source crop matching destination aspect, anchored to the
            // bottom of the image so the corner mascot stays visible.
            val dstRatio = b.width().toFloat() / b.height().toFloat()
            val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
            if (srcRatio > dstRatio) {
                val cropW = (bitmap.height * dstRatio).toInt()
                    .coerceIn(1, bitmap.width)
                val left = (bitmap.width - cropW) / 2
                src.set(left, 0, left + cropW, bitmap.height)
            } else {
                val cropH = (bitmap.width / dstRatio).toInt()
                    .coerceIn(1, bitmap.height)
                src.set(0, bitmap.height - cropH, bitmap.width, bitmap.height)
            }
            dst.set(b)
            if (cornerRadiusPx > 0f) {
                clipPath.reset()
                clipPath.addRoundRect(dst, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawBitmap(bitmap, src, dst, paint)
                canvas.restore()
            } else {
                canvas.drawBitmap(bitmap, src, dst, paint)
            }
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
            invalidateSelf()
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
            invalidateSelf()
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.OPAQUE
    }
}
