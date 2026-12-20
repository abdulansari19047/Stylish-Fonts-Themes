package com.stylishfonts.themes

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Splash screen (v8, user request 2026-12-13): opening the app used
 * to show a black screen for 2-3 seconds. Now the centre shows the
 * app icon with "Stylish Fonts & Themes" below it on the brand
 * lavender-pink background, then the main UI opens.
 */
class SplashActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var navigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#F5F1FF"),
                    Color.parseColor("#EDE7FF"),
                    Color.parseColor("#FBCFE8")
                )
            )
            setPadding(dp(32), dp(32), dp(32), dp(32))
        }
        root.addView(ImageView(this).apply {
            setImageResource(R.drawable.splash_icon)
            layoutParams = LinearLayout.LayoutParams(dp(132), dp(132))
        })
        root.addView(TextView(this).apply {
            text = "Stylish Fonts & Themes"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#4C1D95"))
            setPadding(0, dp(22), 0, 0)
        })
        root.addView(TextView(this).apply {
            text = "Fonts • Keyboard Themes • Customize"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#7A6FA0"))
            setPadding(0, dp(8), 0, 0)
        })
        setContentView(root)

        handler.postDelayed({ openMain() }, 1100)
    }

    private fun openMain() {
        if (navigated || isFinishing) return
        navigated = true
        try {
            startActivity(Intent(this, MainActivity::class.java))
        } catch (e: Exception) {
            // MainActivity is in the same app; this cannot normally fail.
        }
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
