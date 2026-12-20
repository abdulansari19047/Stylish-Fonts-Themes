package com.stylishfonts.themes

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import org.json.JSONObject

/**
 * DIY Keyboard screen (v4) — original implementation of the reference
 * app's DIY flow: Backgrounds / Keyboards / Icons / Fonts / Effects /
 * Sounds tabs, live mini-keyboard preview, Save applies everything to
 * the real keyboard (KeyboardService reads the same prefs).
 *
 * Nothing is written until Save (photo is copied to a pending file and
 * only becomes the background on Save), and every default matches the
 * v3 look, so opening DIY and leaving changes nothing.
 */
class DiyActivity : Activity() {

    companion object {
        /** v23: exact theme Customize must open on. */
        const val EXTRA_THEME = "extra_theme_name"
        private const val REQUEST_PHOTO = 7001
        private const val PENDING_PHOTO = "diy_background_photo_pending.jpg"
    }

    private lateinit var prefs: SharedPreferences
    private lateinit var previewBox: FrameLayout
    private lateinit var testTextView: TextView
    private var testText: String = ""
    private var testShifted: Boolean = false
    private lateinit var tabContent: LinearLayout
    private lateinit var tabRow: LinearLayout
    private var currentTab: String = "Backgrounds"

    // Working copy of DIY settings; persisted only on Save.
    private var bgType: String = "theme"
    private var bgColors: String = ""
    private var bgBrightness: Int = 50
    private var kbBrightness: Int = 50
    private var textColor: String = ""
    private var keyColor: String = ""
    private var fontSize: Int = 100
    private var kbHeight: Int = 100
    private var keyShape: String = "Theme"
    private var decoEmoji: String = ""
    private var effect: String = "None"
    private var effectSize: Int = 100 // percent 50..200 (v8)
    private var effectStyle: String = "Fly Up" // v8 animation style
    private var effectAmount: Int = 1 // v8 particles 1..5
    private var numberColor: String = "" // v8 "" = theme colour
    private var numberStyle: String = "Theme" // v8 number key look
    private var soundChar: String = "Click" // v8 character keys
    private var soundFunc: String = "Click" // v8 function keys
    private var volume: Int = 50
    private var fontName: String = "Baloo 2"
    private var photoPending: Boolean = false
    private var bgDeco: String = ""
    private var bgName: String = ""
    private var bgAsset: String = ""
    private var textOnlyKeys: Boolean = false
    private var bgCategory: String = "All"
    private var bgShown: Int = 24
    private var effectsShown: Int = 32
    private var loadedForTheme: String = ""
    private lateinit var themeNameView: TextView
    private var diyMatchedThemeOnLoad: Boolean = false

    private val colorBg: Int = Color.parseColor("#F5F1FF")
    private val colorCard: Int = Color.WHITE
    private val colorLavender: Int = Color.parseColor("#EDE7FF")
    private val colorText: Int = Color.parseColor("#241536")
    private val colorMuted: Int = Color.parseColor("#7A6FA0")
    private val colorAccent: Int = Color.parseColor("#7C4DFF")
    private val colorAccent2: Int = Color.parseColor("#EC4899")

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private val typefaceCache = HashMap<Int, Typeface>()
    private fun typefaceFor(name: String): Typeface {
        val font = KeyboardFonts.byName(name)
        typefaceCache[font.resId]?.let { return it }
        val loaded = try {
            resources.getFont(font.resId) ?: Typeface.DEFAULT_BOLD
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }
        typefaceCache[font.resId] = loaded
        return loaded
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = DiyPrefs.prefs(this)
        applyIntentTheme()
        loadState()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(colorBg)
        }
        // Top bar: back, title, Save.
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(8), dp(10), dp(14), dp(10))
            elevation = dp(2).toFloat()
        }
        bar.addView(TextView(this).apply {
            text = "‹"
            textSize = 30f
            setTextColor(colorText)
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
            setOnClickListener { finish() }
        })
        bar.addView(TextView(this).apply {
            text = "Customize Keyboard"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })
        bar.addView(TextView(this).apply {
            text = "Save"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = gradientBg(intArrayOf(colorAccent, colorAccent2), 16)
            setPadding(dp(20), dp(8), dp(20), dp(8))
            setOnClickListener { save() }
        })
        root.addView(bar)
        // v23: show exactly which theme Customize opened on.
        themeNameView = TextView(this).apply {
            text = theme().emoji + " " + theme().name
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorAccent)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(8), dp(14), 0)
        }
        root.addView(themeNameView)

        // Type-test bar: tap preview keys below to type here and
        // immediately hear/see the chosen sound, effect and font.
        val testBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(colorCard, 16, strokeColor = colorLavender)
            setPadding(dp(12), dp(6), dp(6), dp(6))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(14), dp(10), dp(14), 0) }
        }
        testTextView = TextView(this).apply {
            text = "Tap keys below to test typing…"
            textSize = 16f
            setTextColor(colorMuted)
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.START
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        testBar.addView(testTextView)
        testBar.addView(TextView(this).apply {
            text = "✕"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorAccent)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnClickListener {
                testText = ""
                refreshTestBar()
            }
        })
        root.addView(testBar)

        // Live preview.
        previewBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(14), dp(12), dp(14), dp(4)) }
        }
        root.addView(previewBox)

        // v17: save this exact DIY keyboard into My Keyboards folder.
        root.addView(TextView(this).apply {
            text = "💾 Save to My Keyboards"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorAccent)
            gravity = Gravity.CENTER
            background = roundedBg(colorLavender, 16)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(14), dp(6), dp(14), 0) }
            setOnClickListener { promptSaveMyKeyboard() }
        })

        // Tab chips.
        tabRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(14), dp(8), dp(14), dp(4))
        }
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(tabRow)
        })

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            isFillViewport = true
        }
        tabContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(28))
        }
        scroll.addView(tabContent)
        root.addView(scroll)

        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(
                    WindowInsets.Type.statusBars() or
                        WindowInsets.Type.navigationBars()
                )
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                insets
            }
        }
        setContentView(root)
        refreshPreview()
        refreshTabs()
        refreshTabContent()
    }

    /**
     * v23: the theme name travels with the Intent from every entry
     * path (card dialog, Themes/Mine/Settings Customize buttons).
     * If it differs from the stored selection or the DIY base, apply
     * it synchronously (commit) and reset DIY visuals to it, so
     * Customize can never open on a previous/different theme.
     */
    private fun applyIntentTheme() {
        val wanted = intent?.getStringExtra(EXTRA_THEME) ?: return
        val theme = Themes.byName(wanted)
        if (theme.name != wanted) return
        val selected = prefs.getString("selected_theme", null)
        val base = prefs.getString(DiyPrefs.BASE_THEME_ID, null)
            ?: prefs.getString(DiyPrefs.THEME_NAME, null)
        if (selected == theme.name && base == theme.name) return
        DiyPrefs.resetVisualForTheme(
            prefs.edit()
                .putString("selected_theme", theme.name)
                .putString("selected_keyboard_font", theme.font)
                .putString(DiyPrefs.FONT_NAME, theme.font),
            theme.name
        ).commit()
    }

    override fun onResume() {
        super.onResume()
        // v23: a reused/stale Customize instance (back stack, recents)
        // must reload when another theme was applied meanwhile.
        if (::prefs.isInitialized && loadedForTheme.isNotEmpty() &&
            prefs.getString("selected_theme", null) != loadedForTheme
        ) {
            applyIntentTheme()
            loadState()
            if (::previewBox.isInitialized) {
                refreshPreview()
                refreshTabs()
                refreshTabContent()
            }
        }
    }

    private fun loadState() {
        val selectedTheme = theme()
        DiyPrefs.migrateCutePaletteV22(prefs, selectedTheme.category)
        // DIY visuals belong to one theme. If another theme was applied
        // after the last DIY save (or this is an older install with no
        // theme marker), start DIY from the applied theme exactly.
        // v12: base-theme marker (fallback to old marker for upgrades).
        val diyMatchesTheme =
            (prefs.getString(DiyPrefs.BASE_THEME_ID, null)
                ?: prefs.getString(DiyPrefs.THEME_NAME, null)) ==
                selectedTheme.name
        loadedForTheme = selectedTheme.name
        diyMatchedThemeOnLoad = diyMatchesTheme
        bgType = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_TYPE, "theme") ?: "theme"
        } else {
            "theme"
        }
        bgColors = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_COLORS, "") ?: ""
        } else {
            ""
        }
        bgBrightness = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.BG_BRIGHTNESS, 50)
        } else {
            50
        }
        kbBrightness = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.KB_BRIGHTNESS, 50)
        } else {
            50
        }
        textColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.TEXT_COLOR, "") ?: ""
        } else {
            ""
        }
        keyColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.KEY_COLOR, "") ?: ""
        } else {
            ""
        }
        fontSize = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.FONT_SIZE, 100)
        } else {
            100
        }
        kbHeight = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.KB_HEIGHT, 100)
        } else {
            100
        }
        keyShape = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.KEY_SHAPE, "Theme") ?: "Theme"
        } else {
            "Theme" // theme's own shape/look (Plush/Flat/Outline/...)
        }
        decoEmoji = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.DECO_EMOJI, "") ?: ""
        } else {
            ""
        }
        effect = prefs.getString(DiyPrefs.EFFECT, "None") ?: "None"
        effectSize = prefs.getInt(DiyPrefs.EFFECT_SIZE, 100).coerceIn(50, 200)
        effectStyle = prefs.getString(DiyPrefs.EFFECT_STYLE, "Fly Up")
            ?: "Fly Up"
        effectAmount = prefs.getInt(DiyPrefs.EFFECT_AMOUNT, 1).coerceIn(1, 5)
        numberColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.NUMBER_COLOR, "") ?: ""
        } else {
            ""
        }
        numberStyle = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.NUMBER_STYLE, "Theme") ?: "Theme"
        } else {
            "Theme"
        }
        // Migrate the old single sound to both pickers (v8 split).
        val legacySound = prefs.getString(DiyPrefs.SOUND, "Click") ?: "Click"
        soundChar = prefs.getString(DiyPrefs.SOUND_CHAR, null) ?: legacySound
        soundFunc = prefs.getString(DiyPrefs.SOUND_FUNC, null) ?: legacySound
        volume = prefs.getInt(DiyPrefs.VOLUME, 50)
        bgDeco = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_DECO, "") ?: ""
        } else {
            ""
        }
        bgName = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_NAME, "") ?: ""
        } else {
            ""
        }
        bgAsset = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_ASSET, "") ?: ""
        } else {
            ""
        }
        textOnlyKeys = diyMatchesTheme &&
            prefs.getBoolean(DiyPrefs.TEXT_ONLY_KEYS, false)
        // v12: DIY font is stored per base theme; the global font pref
        // (changed from Fonts tab) must not cover the theme's font here.
        fontName = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.FONT_NAME, null)
                ?: selectedTheme.font
        } else {
            selectedTheme.font
        }
    }

    private fun promptSaveMyKeyboard() {
        val count = DiyPrefs.myKeyboards(prefs).length()
        val input = EditText(this).apply {
            setText("My Keyboard " + (count + 1))
            setSelection(text.length)
            hint = "Keyboard name"
        }
        AlertDialog.Builder(this)
            .setTitle("💾 Save to My Keyboards")
            .setMessage(
                "This exact keyboard — theme, colours, font, background, " +
                    "effect and sound — will be saved in Mine → " +
                    "My Keyboards. Tap it any time to apply it instantly."
            )
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                    .ifEmpty { "My Keyboard " + (count + 1) }
                try {
                    DiyPrefs.saveMyKeyboard(prefs, snapshotPreset(name))
                    Toast.makeText(
                        this,
                        "Saved to My Keyboards 💜 Find it in the Mine tab.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        this, "Could not save. Please try again.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun snapshotPreset(name: String): JSONObject {
        var photoFile = ""
        if (bgType == "photo") {
            val source = if (photoPending) {
                File(filesDir, PENDING_PHOTO)
            } else {
                File(filesDir, DiyPrefs.PHOTO_FILE)
            }
            if (source.exists()) {
                photoFile = "preset_photo_" +
                    System.currentTimeMillis() + ".jpg"
                source.copyTo(File(filesDir, photoFile), overwrite = true)
            }
        }
        return JSONObject()
            .put("name", name)
            .put("theme", loadedForTheme)
            .put("font", fontName)
            .put("bgType", bgType)
            .put("bgColors", bgColors)
            .put("bgDeco", bgDeco)
            .put("bgName", bgName)
            .put("bgAsset", bgAsset)
            .put("textOnlyKeys", textOnlyKeys)
            .put("photoFile", photoFile)
            .put("bgBrightness", bgBrightness)
            .put("kbBrightness", kbBrightness)
            .put("textColor", textColor)
            .put("keyColor", keyColor)
            .put("fontSize", fontSize)
            .put("kbHeight", kbHeight)
            .put("keyShape", keyShape)
            .put("decoEmoji", decoEmoji)
            .put("effect", effect)
            .put("effectSize", effectSize)
            .put("effectStyle", effectStyle)
            .put("effectAmount", effectAmount)
            .put("numberColor", numberColor)
            .put("numberStyle", numberStyle)
            .put("soundChar", soundChar)
            .put("soundFunc", soundFunc)
            .put("volume", volume)
            .put(
                "unicodeStyle",
                prefs.getString(DiyPrefs.UNICODE_STYLE, "") ?: ""
            )
    }

    private fun save() {
        try {
            if (photoPending) {
                val pending = File(filesDir, PENDING_PHOTO)
                if (pending.exists()) {
                    pending.copyTo(File(filesDir, DiyPrefs.PHOTO_FILE), overwrite = true)
                    pending.delete()
                }
            }
            val editor = prefs.edit()
                .putString("selected_theme", loadedForTheme)
                .putString(DiyPrefs.THEME_NAME, loadedForTheme)
                .putString(DiyPrefs.BASE_THEME_ID, loadedForTheme)
                .putString(DiyPrefs.FONT_NAME, fontName)
                .putString(DiyPrefs.BG_TYPE, bgType)
                .putString(DiyPrefs.BG_COLORS, bgColors)
                .putString(DiyPrefs.BG_DECO, bgDeco)
                .putString(DiyPrefs.BG_NAME, bgName)
                .putString(DiyPrefs.BG_ASSET, bgAsset)
                .putBoolean(DiyPrefs.TEXT_ONLY_KEYS, textOnlyKeys)
                .putString(DiyPrefs.BG_PHOTO, DiyPrefs.PHOTO_FILE)
                .putInt(DiyPrefs.BG_BRIGHTNESS, bgBrightness)
                .putInt(DiyPrefs.KB_BRIGHTNESS, kbBrightness)
                .putString(DiyPrefs.TEXT_COLOR, textColor)
                .putString(DiyPrefs.KEY_COLOR, keyColor)
                .putInt(DiyPrefs.FONT_SIZE, fontSize)
                .putInt(DiyPrefs.KB_HEIGHT, kbHeight)
                .putString(DiyPrefs.KEY_SHAPE, keyShape)
                .putString(DiyPrefs.DECO_EMOJI, decoEmoji)
                .putString(DiyPrefs.EFFECT, effect)
                .putInt(DiyPrefs.EFFECT_SIZE, effectSize)
                .putString(DiyPrefs.EFFECT_STYLE, effectStyle)
                .putInt(DiyPrefs.EFFECT_AMOUNT, effectAmount)
                .putString(DiyPrefs.NUMBER_COLOR, numberColor)
                .putString(DiyPrefs.NUMBER_STYLE, numberStyle)
                .putString(DiyPrefs.SOUND, soundChar)
                .putString(DiyPrefs.SOUND_CHAR, soundChar)
                .putString(DiyPrefs.SOUND_FUNC, soundFunc)
                .putInt(DiyPrefs.VOLUME, volume)
                .putString("selected_keyboard_font", fontName)
            if (!diyMatchedThemeOnLoad) {
                editor.putString(DiyPrefs.UNICODE_STYLE, "")
            }
            editor.apply()
            Toast.makeText(
                this,
                "Customize keyboard saved 💜 Open any app and type!",
                Toast.LENGTH_LONG
            ).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not save. Please try again.", Toast.LENGTH_LONG)
                .show()
        }
    }

    // ------------------------------------------------------------ Preview

    private fun theme(): ThemeItem =
        Themes.byName(prefs.getString("selected_theme", null))

    private fun refreshTestBar() {
        if (!::testTextView.isInitialized) return
        if (testText.isEmpty()) {
            testTextView.text = "Tap keys below to test typing…"
            testTextView.setTextColor(colorMuted)
            testTextView.typeface = Typeface.DEFAULT
        } else {
            testTextView.text = testText
            testTextView.setTextColor(colorText)
            testTextView.typeface = typefaceFor(fontName)
        }
        testTextView.textSize = 17f * fontSize / 100f
    }

    private fun spawnTestEffect() {
        val emoji = DiyPrefs.effects
            .firstOrNull { it.first == effect }?.second ?: return
        if (effect == "None") return
        repeat(effectAmount.coerceIn(1, 5)) { index ->
            val particle = TextView(this).apply {
                text = emoji
                textSize = 20f * effectSize / 100f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                    setMargins(index * dp(18), 0, 0, dp(36))
                }
            }
            previewBox.addView(particle)
            val drift = (index - 2) * dp(22).toFloat()
            particle.animate()
                .translationY(-dp(110).toFloat())
                .translationX(
                    if (effectStyle == "Side Slide") drift * 2 else drift
                )
                .rotation(if (effectStyle == "Spin Round") 360f else 0f)
                .alpha(0f)
                .setDuration(900)
                .withEndAction { previewBox.removeView(particle) }
                .start()
        }
    }

    private fun onPreviewKeyTap(label: String) {
        val functionKey = label in listOf(
            "⇧", "⌫", "⏎", "123", "Aa", "✕", "✦", "😊"
        ) || label.contains("space")
        KeyboardSounds.play(
            this, if (functionKey) soundFunc else soundChar, volume
        )
        when {
            label == "⇧" -> {
                testShifted = !testShifted
                refreshPreview()
                return
            }
            label == "⌫" -> testText = testText.dropLast(1)
            label == "⏎" -> testText += "\n"
            label == "✕" -> testText = ""
            label.contains("space") -> testText += " "
            label.length == 1 && label[0].isLetter() -> {
                testText += if (testShifted) label.uppercase()
                else label.lowercase()
                if (testShifted) testShifted = false
            }
            label.length == 1 && label[0].isDigit() -> testText += label
            label == "😊" -> testText += "😊"
            else -> return
        }
        if (testText.length > 120) testText = testText.takeLast(120)
        refreshTestBar()
        spawnTestEffect()
    }

    private fun refreshPreview() {
        if (::themeNameView.isInitialized) {
            themeNameView.text = theme().emoji + " " + theme().name
        }
        refreshTestBar()
        previewBox.removeAllViews()
        val theme = theme()
        val fancyTheme = theme.imageAsset.isNotEmpty() && bgType == "theme"
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // v18: same inset for every theme (v13 wide Fancy inset
            // showed side banners not on the card; removed).
            setPadding(dp(14), dp(10), dp(14), dp(12)) // v31 wide fur border
            elevation = dp(3).toFloat()
        }
        // Background.
        when (bgType) {
            "photo" -> {
                val file = if (photoPending) {
                    File(filesDir, PENDING_PHOTO)
                } else {
                    File(filesDir, DiyPrefs.PHOTO_FILE)
                }
                val bitmap = try {
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)
                    else null
                } catch (e: Exception) {
                    null
                }
                if (bitmap != null) {
                    box.background = BitmapDrawable(resources, bitmap)
                } else {
                    box.background = themeGradient(theme)
                }
            }
            "image" -> {
                box.background = PlushImages.drawable(
                    this, bgAsset, dp(16).toFloat(), bgBrightness
                ) ?: themeGradient(theme)
            }
            "gradient", "scene" -> {
                val parts = bgColors.split(",")
                if (parts.size == 3) {
                    box.background = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        intArrayOf(
                            DiyPrefs.adjustBrightness(
                                DiyPrefs.parseColorOr(parts[0], Color.WHITE),
                                bgBrightness
                            ),
                            DiyPrefs.adjustBrightness(
                                DiyPrefs.parseColorOr(parts[1], Color.WHITE),
                                bgBrightness
                            ),
                            DiyPrefs.adjustBrightness(
                                DiyPrefs.parseColorOr(parts[2], Color.WHITE),
                                bgBrightness
                            )
                        )
                    ).apply { cornerRadius = dp(16).toFloat() }
                } else {
                    box.background = themeGradient(theme)
                }
            }
            "none" -> {
                box.background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(16).toFloat()
                    setColor(
                        DiyPrefs.adjustBrightness(Color.WHITE, bgBrightness)
                    )
                }
            }
            // v9 Fancy: plush image is the theme background; any DIY
            // background the user picks above still wins over it.
            else -> box.background = PlushImages.drawable(
                this, PlushImages.furBackgroundAsset(theme), dp(16).toFloat(), bgBrightness // v30 fur bg
            ) ?: themeGradient(theme)
        }
        val plushImageBg = bgType == "theme" && theme.imageAsset.isNotEmpty()
        if (!plushImageBg) box.addView(TextView(this).apply {
            text = if (bgType == "scene" && bgDeco.isNotEmpty()) {
                bgDeco
            } else {
                theme.decorations
            }
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(3))
        })
        if (plushImageBg) {
            // v13: toolbar strip like baked card / real keyboard.
            val strip = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            strip.addView(previewKey("Aa", theme, 1f))
            strip.addView(previewKey("✕", theme, 1f))
            strip.addView(previewKey(
                if (theme.category == "Cute Plush")
                    theme.mascot + " " + theme.decorations
                else theme.decorations, theme, 4f))
            strip.addView(previewKey("✦", theme, 1f))
            box.addView(strip)
        }
        // Number row preview: always on, per-theme colour (v6).
        val numRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((digitIndex, digit) in "1234567890".withIndex()) {
            numRow.addView(previewKey(
                digit.toString(), theme, 1f, accentRow = true,
                keyIndex = digitIndex
            ))
        }
        box.addView(numRow)
        val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        for ((rowIndex, row) in rows.withIndex()) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            // v13 Fancy: red shift + red delete flank ZXCV row,
            // exactly like baked card and real keyboard.
            if (plushImageBg && rowIndex == 2) {
                rowLayout.addView(previewKey("⇧", theme, 1.5f, rowIndex = 3))
            }
            for ((chIndex, ch) in row.withIndex()) {
                rowLayout.addView(previewKey(
                    ch.toString(), theme, 1f, keyIndex = chIndex,
                    rowIndex = rowIndex + 1
                ))
            }
            if (plushImageBg && rowIndex == 2) {
                rowLayout.addView(previewKey("⌫", theme, 1.5f, rowIndex = 3))
            }
            box.addView(rowLayout)
        }
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        bottom.addView(previewKey("123", theme, 1.5f))
        if (plushImageBg) {
            val deco = decoEmoji.ifEmpty { theme.emoji }
            bottom.addView(previewKey(
                if (decoEmoji.isEmpty()) "😊" else decoEmoji, theme, 1f
            ))
            bottom.addView(previewKey(deco + "  space  " + deco, theme, 4f))
            bottom.addView(previewKey(".", theme, 1f))
            bottom.addView(previewKey("⏎", theme, 1.5f))
        } else {
            val deco = decoEmoji.ifEmpty { theme.emoji }
            bottom.addView(previewKey(deco + "  space  " + deco, theme, 4f))
            bottom.addView(previewKey("⌫", theme, 1.5f))
        }
        box.addView(bottom)
        previewBox.addView(box)
        // v22: no mascot overlay over Customize preview keys either
        // (same fix as keyboard; mascot emoji is in the strip above).
        // Mascot emoji only for non-image themes (v9 image has it).
        if (theme.imageAsset.isEmpty() && theme.mascot.isNotEmpty()) {
            previewBox.addView(TextView(this).apply {
                text = theme.mascot
                textSize = 36f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    setMargins(0, 0, dp(2), 0)
                }
            })
        }
        // v8 effect-size sample so the slider result is visible here.
        val effectEmoji = DiyPrefs.effects
            .firstOrNull { it.first == effect }?.second
        if (effect != "None" && effectEmoji != null) {
            previewBox.addView(TextView(this).apply {
                text = effectEmoji
                textSize = 20f * effectSize / 100f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    setMargins(dp(10), dp(2), 0, 0)
                }
            })
        }
    }

    private fun themeGradient(theme: ThemeItem): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                DiyPrefs.adjustBrightness(
                    Color.parseColor(theme.bgStart), bgBrightness
                ),
                DiyPrefs.adjustBrightness(
                    Color.parseColor(theme.bgEnd), bgBrightness
                ),
                DiyPrefs.adjustBrightness(
                    Color.parseColor(theme.accent), bgBrightness
                )
            )
        ).apply { cornerRadius = dp(16).toFloat() }

    private fun previewKey(
        label: String,
        theme: ThemeItem,
        weight: Float,
        accentRow: Boolean = false,
        keyIndex: Int = 0,
        rowIndex: Int = 0
    ): TextView {
        // v12: "Theme" shape = applied theme's exact key look.
        val themeShape = if (keyShape == "Theme") theme.keyStyle else keyShape
        // v11 Fancy: red accent char keys (W, G) unless user key colour.
        val fancyRed = false && theme.category == "Fancy Keyboard" // v30 single && !accentRow &&
            keyColor.isEmpty() && (label == "W" || label == "G" ||
                label == "⇧" || label == "⌫" || label == "⏎")
        val cuteAccent = false && (theme.category == "Cute Plush" || theme.category == "Fancy Keyboard") && !accentRow &&
            keyColor.isEmpty() && (label == "W" || label == "G" ||
                label == "⇧" || label == "⌫" || label == "⏎")
        val baseKey = if (PlushImages.isPlushTheme(theme)) {
            PlushImages.WHITE_KEY // v31 always white buttons
        } else if (fancyRed) {
            DiyPrefs.adjustBrightness(Color.parseColor("#C61E2D"), kbBrightness)
        } else if (cuteAccent) {
            DiyPrefs.adjustBrightness(PlushImages.cuteAccentColor(theme), kbBrightness)
        } else if (accentRow) {
            // v6 theme colour by default; v8 DIY number colour wins.
            DiyPrefs.adjustBrightness(
                DiyPrefs.parseColorOr(
                    numberColor,
                    Color.parseColor(Themes.numberRowColorHex(theme))
                ),
                kbBrightness
            )
        } else {
            // Colour must not change with key style: alternating
            // plush colours belong to the THEME, not selected shape.
            if ((theme.category == "Cute Plush" || theme.category == "Fancy Keyboard") && keyColor.isEmpty()) {
                DiyPrefs.adjustBrightness(
                    PlushImages.cuteKeyColor(theme, keyIndex, rowIndex),
                    kbBrightness
                )
            } else {
                val themeKey = if (theme.keyStyle == "Plush" && (keyIndex + rowIndex) % 3 == 0 &&
                    theme.altKeyColor.isNotEmpty()
                ) {
                    theme.altKeyColor
                } else {
                    theme.keyColor
                }
                DiyPrefs.adjustBrightness(
                    DiyPrefs.parseColorOr(keyColor, Color.parseColor(themeKey)),
                    kbBrightness
                )
            }
        }
        val effectiveShape = if (accentRow && numberStyle != "Theme") {
            numberStyle
        } else {
            themeShape
        }
        val radius = when (effectiveShape) {
            "Plush" -> dp(9).toFloat() // v21 puffier rounded-square
            "Square" -> dp(2).toFloat()
            "Pill" -> dp(24).toFloat()
            "Rounded" -> dp(10).toFloat()
            else -> dp(8).toFloat()
        }
        // Key style changes ONLY shape/corner/border. Fill gradient
        // and colours are identical for every style (blend factor
        // comes from the theme's own look, not the selected shape),
        // so Rounded/Square/Pill/Outline/Flat never recolour keys.
        val bg = if (effectiveShape == "Outline") {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = radius
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), baseKey)
            }
        } else if (effectiveShape == "Flat") {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = radius
                setColor(baseKey)
            }
        } else GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                DiyPrefs.blend(
                    baseKey, Color.WHITE,
                    if (theme.keyStyle == "Plush") 0.35f else 0.55f
                ),
                baseKey
            )
        ).apply {
            cornerRadius = radius
            when (effectiveShape) {
                "Plush" -> setStroke(
                    dp(2),
                    DiyPrefs.blend(
                        Color.parseColor(theme.accent), Color.WHITE, 0.25f
                    ),
                    dp(4).toFloat(), dp(3).toFloat()
                )
                else -> setStroke(
                    dp(1), DiyPrefs.blend(baseKey, Color.BLACK, 0.18f)
                )
            }
        }
        val height = ((if (theme.imageAsset.isNotEmpty()) 34 else 30) *
            kbHeight / 100).coerceIn(20, 48)
        // v9: letter only in keys (decoration clipped letters in v8).
        return TextView(this).apply {
            text = label
            textSize = (if (label.length > 3) 11f else 14f) * fontSize / 100f
            setLineSpacing(0f, 0.85f)
            gravity = Gravity.CENTER
            typeface = typefaceFor(fontName)
            setTextColor(
                if (PlushImages.isPlushTheme(theme) && !textOnlyKeys) {
                    PlushImages.DARK_LETTER // v31 dark on white keys
                } else if (textColor.isNotEmpty()) {
                    DiyPrefs.parseColorOr(textColor, Color.WHITE)
                } else if (fancyRed) {
                    Color.WHITE
                } else if (cuteAccent) {
                    Color.parseColor("#3A2430")
                } else if (accentRow) {
                    if (numberColor.isEmpty()) {
                        Color.parseColor(Themes.numberRowTextColorHex(theme))
                    } else {
                        val c = DiyPrefs.parseColorOr(numberColor, Color.WHITE)
                        val lum = (0.299 * Color.red(c) +
                            0.587 * Color.green(c) +
                            0.114 * Color.blue(c)) / 255.0
                        if (lum > 0.62) Color.parseColor("#1F2937")
                        else Color.WHITE
                    }
                } else {
                    DiyPrefs.parseColorOr(
                        textColor, Color.parseColor(theme.keyTextColor)
                    )
                }
            )
            // v24 Text only keys: button background/border completely
            // gone, only the letter text over the background, with a
            // contrasting shadow so it stays readable on any image.
            background = if (textOnlyKeys) null
            else if (PlushImages.isPlushTheme(theme)) // v31 thick white
                PlushImages.plushKey(baseKey, Color.parseColor(theme.accent), radius)
            else bg
            if (textOnlyKeys) {
                val lum = (0.299 * Color.red(currentTextColor) +
                    0.587 * Color.green(currentTextColor) +
                    0.114 * Color.blue(currentTextColor)) / 255.0
                setShadowLayer(
                    6f, 0f, 1.5f,
                    if (lum > 0.55) Color.argb(220, 40, 20, 50)
                    else Color.argb(220, 255, 255, 255)
                )
                elevation = 0f
            }
            isClickable = true
            setOnClickListener { onPreviewKeyTap(label) }
            maxLines = 2
            includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(0, dp(height), weight).apply {
                setMargins(dp(4), dp(4), dp(4), dp(4)) // v31 wide fur gaps
            }
        }
    }

    // ---------------------------------------------------------------- Tabs

    private val tabs = listOf(
        "Backgrounds" to "🖼️", "Keyboards" to "⌨️", "Icons" to "😊",
        "Fonts" to "Aa", "Effects" to "✨", "Sounds" to "🎵"
    )

    private fun refreshTabs() {
        tabRow.removeAllViews()
        for ((name, icon) in tabs) {
            val selected = name == currentTab
            tabRow.addView(TextView(this).apply {
                text = icon + " " + name
                textSize = 14f
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else colorText)
                gravity = Gravity.CENTER
                background = if (selected) {
                    gradientBg(intArrayOf(colorAccent, colorAccent2), 20)
                } else {
                    roundedBg(colorCard, 20, strokeColor = colorLavender)
                }
                setPadding(dp(16), dp(8), dp(16), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                setOnClickListener {
                    currentTab = name
                    bgShown = 24
                    effectsShown = 32
                    refreshTabs()
                    refreshTabContent()
                }
            })
        }
    }

    private fun refreshTabContent() {
        tabContent.removeAllViews()
        when (currentTab) {
            "Backgrounds" -> buildBackgrounds()
            "Keyboards" -> buildKeyboards()
            "Icons" -> buildIcons()
            "Fonts" -> buildFonts()
            "Effects" -> buildEffects()
            "Sounds" -> buildSounds()
        }
    }

    private fun buildBackgrounds() {
        tabContent.addView(sectionTitle("Choose a background for your keyboard!"))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        row.addView(optionCard("⬆️\nChoose My Photo", bgType == "photo", 1f) {
            pickPhoto()
        })
        row.addView(optionCard("🚫\nNone", bgType == "none", 1f) {
            bgType = "none"; refreshPreview(); refreshTabContent()
        })
        row.addView(optionCard("🎨\nTheme", bgType == "theme", 1f) {
            bgType = "theme"; refreshPreview(); refreshTabContent()
        })
        tabContent.addView(row)
        buildImageBackgrounds("Plush backgrounds", DiyPrefs.plushBackgrounds)
        buildImageBackgrounds("New backgrounds", DiyPrefs.imageBackgrounds)
        buildScenicBackgrounds()
        tabContent.addView(sectionTitle("Colour backgrounds"))
        var i = 0
        val gradients = DiyPrefs.gradientBackgrounds
        while (i < gradients.size) {
            val gridRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 3) {
                if (i + j >= gradients.size) {
                    gridRow.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, dp(64), 1f)
                    })
                } else {
                    val triple = gradients[i + j]
                    val value = triple.first + "," + triple.second + "," + triple.third
                    val selected = bgType == "gradient" && bgColors == value
                    gridRow.addView(TextView(this).apply {
                        text = if (selected) "✓" else ""
                        textSize = 20f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(Color.WHITE)
                        gravity = Gravity.CENTER
                        background = GradientDrawable(
                            GradientDrawable.Orientation.TL_BR,
                            intArrayOf(
                                Color.parseColor(triple.first),
                                Color.parseColor(triple.second),
                                Color.parseColor(triple.third)
                            )
                        ).apply {
                            cornerRadius = dp(14).toFloat()
                            if (selected) setStroke(dp(3), colorAccent)
                        }
                        layoutParams = LinearLayout.LayoutParams(0, dp(64), 1f)
                            .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                        setOnClickListener {
                            bgType = "gradient"
                            bgColors = value
                            refreshPreview()
                            refreshTabContent()
                        }
                    })
                }
            }
            tabContent.addView(gridRow)
            i += 3
        }
    }


    /** v24/v27: real image backgrounds (approved sample styles). */
    private fun buildImageBackgrounds(title: String, images: List<Pair<String, String>>) {
        tabContent.addView(sectionTitle(
            "$title (${images.size})"
        ))
        var i = 0
        while (i < images.size) {
            val gridRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 2) {
                if (i + j >= images.size) {
                    gridRow.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, dp(84), 1f)
                    })
                } else {
                    val (name, asset) = images[i + j]
                    val selected = bgType == "image" && bgAsset == asset
                    gridRow.addView(TextView(this).apply {
                        text = name + if (selected) "  ✓" else ""
                        textSize = 13f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(Color.WHITE)
                        setShadowLayer(5f, 0f, 1.5f, Color.BLACK)
                        gravity = Gravity.CENTER
                        background = PlushImages.drawable(
                            this@DiyActivity, asset, dp(14).toFloat(), 50
                        )
                        layoutParams = LinearLayout.LayoutParams(0, dp(84), 1f)
                            .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                        setOnClickListener {
                            bgType = "image"
                            bgAsset = asset
                            bgName = name
                            refreshPreview()
                            refreshTabContent()
                        }
                    })
                }
            }
            tabContent.addView(gridRow)
            i += 2
        }
    }

    /** v24: hide key buttons, only letter text remains. */
    private fun textOnlyToggle() {
        tabContent.addView(sectionTitle("Text only keys"))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        row.addView(optionCard(
            "ABC\nButtons on", !textOnlyKeys, 1f
        ) {
            textOnlyKeys = false; refreshPreview(); refreshTabContent()
        })
        row.addView(optionCard(
            "A B C\nText only", textOnlyKeys, 1f
        ) {
            textOnlyKeys = true; refreshPreview(); refreshTabContent()
        })
        tabContent.addView(row)
        tabContent.addView(TextView(this).apply {
            text = "Text only: key buttons disappear completely, " +
                "only the letters show over your background."
            textSize = 13f
            setTextColor(colorMuted)
            setPadding(dp(2), 0, dp(2), dp(8))
        })
    }

    /**
     * v5 scenic backgrounds: 132 original generated scenes in reference
     * categories (Hot/Holiday/Color/Christmas/Anime/Cute/Cartoon/
     * Aesthetic/Space/Neon/Nature/Ocean), chips filter, batched grid.
     */
    private fun buildScenicBackgrounds() {
        tabContent.addView(sectionTitle(
            "Scenic backgrounds (${DiyPrefs.scenicBackgrounds.size})"
        ))
        val chips = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(2), 0, dp(6))
        }
        for (category in DiyPrefs.bgCategories) {
            val selected = bgCategory == category
            chips.addView(TextView(this).apply {
                text = category
                textSize = 13f
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else colorText)
                gravity = Gravity.CENTER
                maxLines = 1
                background = if (selected) {
                    gradientBg(intArrayOf(colorAccent, colorAccent2), 18)
                } else {
                    roundedBg(colorCard, 18, strokeColor = colorLavender)
                }
                setPadding(dp(14), dp(7), dp(14), dp(7))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                setOnClickListener {
                    bgCategory = category
                    bgShown = 24
                    refreshTabContent()
                }
            })
        }
        tabContent.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(chips)
        })
        val scenes = DiyPrefs.scenicBackgrounds.filter {
            bgCategory == "All" || it.category == bgCategory
        }
        val shown = scenes.take(bgShown)
        var i = 0
        while (i < shown.size) {
            val gridRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 3) {
                if (i + j >= shown.size) {
                    gridRow.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, dp(84), 1f)
                    })
                } else {
                    val scene = shown[i + j]
                    val value = scene.colors.first + "," + scene.colors.second +
                        "," + scene.colors.third
                    val selected = bgType == "scene" && bgName == scene.name
                    gridRow.addView(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        setPadding(dp(6), dp(8), dp(6), dp(8))
                        background = GradientDrawable(
                            GradientDrawable.Orientation.TL_BR,
                            intArrayOf(
                                Color.parseColor(scene.colors.first),
                                Color.parseColor(scene.colors.second),
                                Color.parseColor(scene.colors.third)
                            )
                        ).apply {
                            cornerRadius = dp(14).toFloat()
                            if (selected) setStroke(dp(3), colorAccent)
                        }
                        layoutParams = LinearLayout.LayoutParams(0, dp(84), 1f)
                            .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                        addView(TextView(this@DiyActivity).apply {
                            text = scene.decorations
                            textSize = 17f
                            gravity = Gravity.CENTER
                            maxLines = 1
                        })
                        addView(TextView(this@DiyActivity).apply {
                            text = scene.name + if (selected) "  ✓" else ""
                            textSize = 11f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(Color.WHITE)
                            gravity = Gravity.CENTER
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            setShadowLayer(3f, 0f, 1f, Color.BLACK)
                        })
                        setOnClickListener {
                            bgType = "scene"
                            bgColors = value
                            bgDeco = scene.decorations
                            bgName = scene.name
                            refreshPreview()
                            refreshTabContent()
                        }
                    })
                }
            }
            tabContent.addView(gridRow)
            i += 3
        }
        if (bgShown < scenes.size) {
            tabContent.addView(TextView(this).apply {
                text = "Load more backgrounds (${scenes.size - bgShown} more)"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = gradientBg(intArrayOf(colorAccent, colorAccent2), 16)
                setPadding(dp(16), dp(12), dp(16), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(4), dp(8), dp(4), dp(4)) }
                setOnClickListener {
                    bgShown += 24
                    refreshTabContent()
                }
            })
        }
    }

    private fun buildKeyboards() {
        textOnlyToggle()
        tabContent.addView(sectionTitle("Custom colours & sizes for your keyboard!"))
        tabContent.addView(sliderRow("Background brightness", bgBrightness, 0, 100) {
            bgBrightness = it; refreshPreview()
        })
        tabContent.addView(sliderRow("Keyboard brightness", kbBrightness, 0, 100) {
            kbBrightness = it; refreshPreview()
        })
        tabContent.addView(sliderRow("Font size", fontSize, 70, 140) {
            fontSize = it; refreshPreview()
        })
        tabContent.addView(sliderRow("Keyboard size (height)", kbHeight, 75, 130) {
            kbHeight = it; refreshPreview()
        })
        tabContent.addView(sectionTitle("Text Color"))
        tabContent.addView(colorPalette(textColor) {
            textColor = it; refreshPreview(); refreshTabContent()
        })
        tabContent.addView(sectionTitle("Keyboard Color"))
        tabContent.addView(colorPalette(keyColor) {
            keyColor = it; refreshPreview(); refreshTabContent()
        })
        // v8: number-row colour + number key style (user request).
        tabContent.addView(sectionTitle("Number Row Color"))
        tabContent.addView(colorPalette(numberColor) {
            numberColor = it; refreshPreview(); refreshTabContent()
        })
        tabContent.addView(sectionTitle("Number Key Style"))
        var ni = 0
        while (ni < DiyPrefs.numberStyles.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 4) {
                if (ni + j < DiyPrefs.numberStyles.size) {
                    val style = DiyPrefs.numberStyles[ni + j]
                    row.addView(optionCard(
                        "7\n" + style, numberStyle == style, 1f
                    ) {
                        numberStyle = style
                        refreshPreview(); refreshTabContent()
                    })
                }
            }
            tabContent.addView(row)
            ni += 4
        }
    }

    private fun buildIcons() {
        textOnlyToggle()
        tabContent.addView(sectionTitle("Choose a key style for your keyboard!"))
        var i = 0
        while (i < DiyPrefs.keyShapes.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 3) {
                if (i + j < DiyPrefs.keyShapes.size) {
                    val shape = DiyPrefs.keyShapes[i + j]
                    row.addView(optionCard("a\n" + shape, keyShape == shape, 1f) {
                        keyShape = shape; refreshPreview(); refreshTabContent()
                    })
                }
            }
            tabContent.addView(row)
            i += 3
        }
        tabContent.addView(sectionTitle("Spacebar decoration"))
        val decoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (emoji in DiyPrefs.decoEmojis.take(6)) {
            decoRow.addView(optionCard(
                if (emoji.isEmpty()) "Theme" else emoji,
                decoEmoji == emoji, 1f
            ) {
                decoEmoji = emoji; refreshPreview(); refreshTabContent()
            })
        }
        tabContent.addView(decoRow)
        val decoRow2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for (emoji in DiyPrefs.decoEmojis.drop(6)) {
            decoRow2.addView(optionCard(emoji, decoEmoji == emoji, 1f) {
                decoEmoji = emoji; refreshPreview(); refreshTabContent()
            })
        }
        tabContent.addView(decoRow2)
    }

    private fun buildFonts() {
        tabContent.addView(sectionTitle(
            "Choose a font for your keyboard! (${KeyboardFonts.all.size} fonts)"
        ))
        var i = 0
        while (i < KeyboardFonts.all.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 2) {
                if (i + j < KeyboardFonts.all.size) {
                    val font = KeyboardFonts.all[i + j]
                    val selected = fontName == font.name
                    row.addView(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(12), dp(10), dp(12), dp(10))
                        background = if (selected) {
                            roundedBg(
                                colorLavender, 16,
                                strokeColor = colorAccent, strokeWidthDp = 2
                            )
                        } else {
                            roundedBg(colorLavender, 16)
                        }
                        layoutParams = LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                            .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                        addView(TextView(this@DiyActivity).apply {
                            text = font.name + if (selected) "  ✓" else ""
                            textSize = 18f
                            typeface = typefaceFor(font.name)
                            setTextColor(colorText)
                            maxLines = 1
                        })
                        addView(TextView(this@DiyActivity).apply {
                            text = "AaBbCc 123"
                            textSize = 14f
                            typeface = typefaceFor(font.name)
                            setTextColor(colorMuted)
                            maxLines = 1
                        })
                        setOnClickListener {
                            fontName = font.name
                            refreshPreview()
                            refreshTabContent()
                        }
                    })
                }
            }
            tabContent.addView(row)
            i += 2
        }
    }

    private fun buildEffects() {
        tabContent.addView(sectionTitle(
            "Choose an effect for your keyboard! (${DiyPrefs.effects.size} effects)"
        ))
        // v8: typing-effect size control (bigger / smaller).
        tabContent.addView(sliderRow("Effect size", effectSize, 50, 200) {
            effectSize = it
            refreshPreview()
        })
        tabContent.addView(sliderRow("Effect amount", effectAmount, 1, 5) {
            effectAmount = it
            refreshPreview()
        })
        tabContent.addView(sectionTitle("Effect style — how it moves"))
        val styleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((styleName, styleIcon) in DiyPrefs.effectStyles) {
            styleRow.addView(optionCard(
                styleIcon + "\n" + styleName,
                effectStyle == styleName, 1f
            ) {
                effectStyle = styleName
                refreshPreview(); refreshTabContent()
            })
        }
        tabContent.addView(styleRow)
        tabContent.addView(TextView(this).apply {
            text = "The effect plays from the key while you type, in the style above."
            textSize = 13f
            setTextColor(colorMuted)
            setPadding(dp(2), 0, dp(2), dp(8))
        })
        val shown = DiyPrefs.effects.take(effectsShown)
        var i = 0
        while (i < shown.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 4) {
                if (i + j < shown.size) {
                    val (name, icon) = shown[i + j]
                    row.addView(optionCard(icon + "\n" + name, effect == name, 1f) {
                        effect = name; refreshPreview(); refreshTabContent()
                    })
                } else {
                    row.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, dp(64), 1f)
                    })
                }
            }
            tabContent.addView(row)
            i += 4
        }
        if (effectsShown < DiyPrefs.effects.size) {
            tabContent.addView(TextView(this).apply {
                text = "Load more effects (${DiyPrefs.effects.size - effectsShown} more)"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = gradientBg(intArrayOf(colorAccent, colorAccent2), 16)
                setPadding(dp(16), dp(12), dp(16), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(4), dp(8), dp(4), dp(4)) }
                setOnClickListener {
                    effectsShown += 32
                    refreshTabContent()
                }
            })
        }
    }

    private fun buildSounds() {
        tabContent.addView(sectionTitle(
            "Choose sounds for your keyboard! (${DiyPrefs.sounds.size} sounds)"
        ))
        tabContent.addView(sliderRow("Volume", volume, 0, 100) {
            volume = it
        })
        // v8: character keys and function keys have separate sounds.
        tabContent.addView(sectionTitle("Character Keys Sound (letters, numbers)"))
        buildSoundGrid(soundChar) { picked ->
            soundChar = picked
            KeyboardSounds.play(this, picked, maxOf(volume, 70))
            refreshTabContent()
        }
        tabContent.addView(sectionTitle(
            "Function Keys Sound (shift, delete, space, enter)"
        ))
        buildSoundGrid(soundFunc) { picked ->
            soundFunc = picked
            KeyboardSounds.play(this, picked, maxOf(volume, 70))
            refreshTabContent()
        }
    }

    private fun buildSoundGrid(selected: String, onPick: (String) -> Unit) {
        var i = 0
        while (i < DiyPrefs.sounds.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 3) {
                if (i + j < DiyPrefs.sounds.size) {
                    val (name, icon) = DiyPrefs.sounds[i + j]
                    row.addView(optionCard(icon + "\n" + name, selected == name, 1f) {
                        onPick(name)
                    })
                } else {
                    row.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, dp(64), 1f)
                    })
                }
            }
            tabContent.addView(row)
            i += 3
        }
    }

    // -------------------------------------------------------------- Photo

    private fun pickPhoto() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            startActivityForResult(intent, REQUEST_PHOTO)
        } catch (e: Exception) {
            Toast.makeText(
                this, "Photo picker is not available on this phone.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    @Deprecated("Activity result API kept simple for zero dependencies")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PHOTO) return
        if (resultCode != RESULT_OK) return // cancelled: change nothing
        val uri: Uri = data?.data ?: return
        try {
            val input = contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("no stream")
            input.use { stream ->
                FileOutputStream(File(filesDir, PENDING_PHOTO)).use { out ->
                    stream.copyTo(out)
                }
            }
            // Verify it really decodes as an image before accepting.
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(File(filesDir, PENDING_PHOTO).absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IllegalStateException("not an image")
            }
            photoPending = true
            bgType = "photo"
            refreshPreview()
            refreshTabContent()
            Toast.makeText(
                this, "Photo selected — tap Save to apply 💜", Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this, "Could not use that photo. Please pick another.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // -------------------------------------------------------------- Pieces

    private fun sectionTitle(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(colorText)
        setPadding(dp(2), dp(12), dp(2), dp(8))
    }

    private fun optionCard(
        label: String,
        selected: Boolean,
        weight: Float,
        onClick: () -> Unit
    ): TextView = TextView(this).apply {
        text = label + if (selected) "\n✓" else ""
        textSize = 14f
        maxLines = 3
        includeFontPadding = false
        gravity = Gravity.CENTER
        setTextColor(colorText)
        background = if (selected) {
            roundedBg(colorLavender, 16, strokeColor = colorAccent, strokeWidthDp = 2)
        } else {
            roundedBg(colorCard, 16, strokeColor = colorLavender)
        }
        setPadding(dp(8), dp(14), dp(8), dp(14))
        layoutParams = LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, weight)
            .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
        setOnClickListener { onClick() }
    }

    private fun sliderRow(
        label: String,
        value: Int,
        min: Int,
        max: Int,
        onChange: (Int) -> Unit
    ): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(2))
        }
        val title = TextView(this).apply {
            text = label + ": " + value
            textSize = 15f
            setTextColor(colorText)
        }
        box.addView(title)
        box.addView(SeekBar(this).apply {
            this.max = max - min
            progress = value - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?, progress: Int, fromUser: Boolean
                ) {
                    val newValue = progress + min
                    title.text = label + ": " + newValue
                    onChange(newValue)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        })
        return box
    }

    private fun colorPalette(selected: String, onPick: (String) -> Unit): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        var i = 0
        val colors = DiyPrefs.paletteColors
        while (i < colors.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for (j in 0 until 5) {
                if (i + j < colors.size) {
                    val hex = colors[i + j]
                    val isSelected = selected == hex
                    row.addView(TextView(this).apply {
                        text = when {
                            hex.isEmpty() -> "Theme"
                            isSelected -> "✓"
                            else -> ""
                        }
                        textSize = if (hex.isEmpty()) 10f else 16f
                        typeface = Typeface.DEFAULT_BOLD
                        gravity = Gravity.CENTER
                        maxLines = 1
                        includeFontPadding = false
                        setTextColor(
                            if (hex == "#111827" || hex == "#7C4DFF") {
                                Color.WHITE
                            } else {
                                colorText
                            }
                        )
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setColor(
                                if (hex.isEmpty()) colorLavender
                                else Color.parseColor(hex)
                            )
                            setStroke(
                                dp(if (isSelected) 3 else 1),
                                if (isSelected) colorAccent else colorLavender
                            )
                        }
                        layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
                            .apply { setMargins(dp(5), dp(5), dp(5), dp(5)) }
                        setOnClickListener { onPick(hex) }
                    })
                }
            }
            container.addView(row)
            i += 5
        }
        return container
    }

    private fun roundedBg(
        color: Int,
        radiusDp: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radiusDp).toFloat()
        setColor(color)
        if (strokeColor != null) setStroke(dp(strokeWidthDp), strokeColor)
    }

    private fun gradientBg(colors: IntArray, radiusDp: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
            cornerRadius = dp(radiusDp).toFloat()
        }

}
