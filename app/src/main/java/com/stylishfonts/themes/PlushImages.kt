package com.stylishfonts.themes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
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

    /** v10 baked preview asset for a Fancy background asset. */
    fun previewAsset(imageAsset: String): String = when {
        imageAsset.isEmpty() -> ""
        imageAsset.startsWith("cute_") ->
            imageAsset.replaceFirst("cute_", "cute_preview_")
        else -> imageAsset.replaceFirst("fancy_", "fancy_preview_")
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
