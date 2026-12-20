package com.stylishfonts.themes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File

/**
 * Real keyboard (IME) for Stylish Fonts & Themes — added in v3 after the
 * user found themes did not apply anywhere without it.
 *
 * Renders the theme + keyboard font selected in the app (same
 * SharedPreferences file/keys) and re-reads them every time the keyboard
 * opens, so a theme applied in the app shows on the next keyboard open.
 * Android requires the user to enable + select this keyboard manually in
 * system settings; no app can do that step itself.
 */
class KeyboardService : InputMethodService() {

    private enum class Page { LETTERS, NUMPAD, SYMBOLS, EMOJI, STYLES, SPECIAL }

    private var page: Page = Page.LETTERS
    // v8 shift: OFF -> one tap ONE (one uppercase, then auto-lower)
    // -> double tap CAPS lock -> tap again OFF.
    private enum class ShiftState { OFF, ONE, CAPS }
    private var shiftState: ShiftState = ShiftState.OFF
    private var lastShiftTapMs: Long = 0L
    private val shifted: Boolean get() = shiftState != ShiftState.OFF
    private val handler = Handler(Looper.getMainLooper())
    private var repeatDelete: Runnable? = null
    private val typefaceCache = HashMap<Int, Typeface>()

    // DIY state (v4), re-read on every keyboard open. Defaults = v3 look.
    private var diyFontScale: Float = 1f
    private var diyHeightScale: Float = 1f
    private var diyTextColor: String = ""
    private var diyKeyColor: String = ""
    private var diyKbBrightness: Int = 50
    private var diyKeyShape: String = "Glossy"
    private var diyEffect: String = "None"
    private var diyEffectSize: Int = 100 // percent 50..200 (v8)
    private var diyEffectStyle: String = "Fly Up" // v8
    private var diyEffectAmount: Int = 1 // v8
    private var diyNumberColor: String = "" // v8
    private var diyNumberStyle: String = "Theme" // v8
    private var diySoundChar: String = "Click" // v8 character keys
    private var diySoundFunc: String = "Click" // v8 function keys
    private var diyVolume: Int = 50
    private var diyUnicodeStyle: String = ""
    private var diyTextOnlyKeys: Boolean = false // v24
    private var diyMatchesTheme: Boolean = false
    private var rootFrame: FrameLayout? = null
    // v18 typing smoothness: cached at build time so a keypress does
    // no prefs read; letter views updated in place on shift change
    // instead of rebuilding the whole keyboard view tree.
    private var soundAnimationOn: Boolean = true
    private var currentFancyTheme: Boolean = false
    private val letterViews = ArrayList<Pair<TextView, Char>>()
    private var shiftKeyView: TextView? = null
    private var specialCategory: String = "Special"

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Re-read theme/font/language so app changes apply immediately.
        page = Page.LETTERS
        shiftState = ShiftState.OFF
        setInputView(buildKeyboard())
    }

    override fun onDestroy() {
        stopRepeatDelete()
        KeyboardSounds.release()
        super.onDestroy()
    }

    // ------------------------------------------------------------ Building

    private fun buildKeyboard(): View {
        letterViews.clear()
        shiftKeyView = null
        val prefs = getSharedPreferences("stylish_fonts_themes", Context.MODE_PRIVATE)
        val theme = Themes.byName(prefs.getString("selected_theme", null))
        DiyPrefs.migrateCutePaletteV22(prefs, theme.category)
        // Saved DIY visuals belong to the theme they were made for. A
        // newly applied theme must appear exactly as previewed until
        // the user customises that theme in DIY and saves it.
        diyMatchesTheme =
            (prefs.getString(DiyPrefs.BASE_THEME_ID, null)
                ?: prefs.getString(DiyPrefs.THEME_NAME, null)) == theme.name
        val fontName = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.FONT_NAME, null) ?: theme.font
        } else {
            theme.font
        }
        val fancyTheme = theme.imageAsset.isNotEmpty()
        currentFancyTheme = fancyTheme
        soundAnimationOn = prefs.getBoolean("sound_animation", true)
        // Fancy themes themselves use Fredoka. DIY may change fontName;
        // never force Fredoka here or that DIY choice would be ignored.
        val keyTypeface = typefaceFor(fontName)
        val language = prefs.getString("language", "English") ?: "English"
        val numberRow = prefs.getBoolean("number_row", true) // v5: always on by default
        diyFontScale = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.FONT_SIZE, 100) / 100f
        } else {
            1f
        }
        diyHeightScale = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.KB_HEIGHT, 100) / 100f
        } else {
            1f
        }
        diyTextColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.TEXT_COLOR, "") ?: ""
        } else {
            ""
        }
        diyKeyColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.KEY_COLOR, "") ?: ""
        } else {
            ""
        }
        diyKbBrightness = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.KB_BRIGHTNESS, 50)
        } else {
            50
        }
        diyKeyShape = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.KEY_SHAPE, "Theme") ?: "Theme"
        } else {
            "Theme"
        }
        diyEffect = prefs.getString(DiyPrefs.EFFECT, "None") ?: "None"
        diyEffectSize = prefs.getInt(DiyPrefs.EFFECT_SIZE, 100)
            .coerceIn(50, 200)
        diyEffectStyle = prefs.getString(DiyPrefs.EFFECT_STYLE, "Fly Up")
            ?: "Fly Up"
        diyEffectAmount = prefs.getInt(DiyPrefs.EFFECT_AMOUNT, 1)
            .coerceIn(1, 5)
        diyNumberColor = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.NUMBER_COLOR, "") ?: ""
        } else {
            ""
        }
        diyNumberStyle = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.NUMBER_STYLE, "Theme") ?: "Theme"
        } else {
            "Theme"
        }
        val legacySound = prefs.getString(DiyPrefs.SOUND, "Click") ?: "Click"
        diySoundChar = prefs.getString(DiyPrefs.SOUND_CHAR, null)
            ?: legacySound
        diySoundFunc = prefs.getString(DiyPrefs.SOUND_FUNC, null)
            ?: legacySound
        diyVolume = prefs.getInt(DiyPrefs.VOLUME, 50)
        diyUnicodeStyle = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.UNICODE_STYLE, "") ?: ""
        } else {
            ""
        }
        val bgBrightness = if (diyMatchesTheme) {
            prefs.getInt(DiyPrefs.BG_BRIGHTNESS, 50)
        } else {
            50
        }
        diyTextOnlyKeys = diyMatchesTheme &&
            prefs.getBoolean(DiyPrefs.TEXT_ONLY_KEYS, false)
        val bgType = if (diyMatchesTheme) {
            prefs.getString(DiyPrefs.BG_TYPE, "theme") ?: "theme"
        } else {
            "theme"
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // v18: same inset for every theme. The v13 wider Fancy
            // inset showed plush-image side banners the card does
            // not have; user: apply -> keyboard/Customize must be
            // exactly the card, nothing extra at the sides.
            // v31 reference proportions: wide fur border around
            // small square keys (plush-backgrounds-sample-2).
            if (PlushImages.isPlushTheme(theme)) {
                setPadding(dp(14), dp(8), dp(14), dp(14))
            } else {
                setPadding(dp(8), dp(4), dp(8), dp(8))
            }
        }
        root.background = keyboardBackground(theme, bgType, bgBrightness, prefs)
        // v6 compact top toolbar: Aa | clear-copied-text |
        // copied-text strip | special characters. Sits ABOVE the
        // number row; Font Style entry is at the top, not below.
        root.addView(toolbar(theme, keyTypeface, prefs))
        // Theme / scenic-background decoration strip.
        val stripDeco = if (bgType == "scene") {
            prefs.getString(DiyPrefs.BG_DECO, "") ?: ""
        } else if (bgType == "theme" && theme.category == "Cute Plush") {
            theme.mascot + " " + theme.decorations // v22 mascot in strip, never over keys
        } else if (bgType == "theme" && theme.imageAsset.isNotEmpty()) {
            "" // plush image already carries decorations + mascot
        } else {
            theme.decorations
        }
        if (stripDeco.isNotEmpty()) {
            root.addView(TextView(this).apply {
                text = stripDeco
                textSize = 11f
                gravity = Gravity.CENTER
                includeFontPadding = false
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(14)
                )
            })
        }

        when (page) {
            Page.LETTERS -> {
                if (numberRow) {
                    // Distinct per-theme colour row (v6), like reference;
                    // matches the number row in the app theme previews.
                    val numRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }
                    for ((digitIndex, digit) in "1234567890".withIndex()) {
                        val label = digit.toString()
                        numRow.addView(key(
                            label, theme, keyTypeface, 46, 1f,
                            accentRow = true, keyIndex = digitIndex
                        ) { commit(label) })
                    }
                    root.addView(numRow)
                }
                val rows = when (language) {
                    "German" -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
                    "French" -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
                    else -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
                }
                root.addView(keyRow(
                    rows[0].map { displayLetter(it, fancyTheme) }, theme, keyTypeface, 58,
                    rowIndex = 1
                ) { commit(if (shifted) it.uppercase() else it.lowercase(), styled = true); afterLetterTyped() })
                root.addView(keyRow(
                    rows[1].map { displayLetter(it, fancyTheme) }, theme, keyTypeface, 58,
                    sidePaddingDp = if (rows[1].length < 10) 14 else 2,
                    rowIndex = 2
                ) { commit(if (shifted) it.uppercase() else it.lowercase(), styled = true); afterLetterTyped() })
                // Shift + letters + backspace.
                val third = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                val shiftKey = key(
                    when (shiftState) {
                        ShiftState.CAPS -> "⇪"
                        ShiftState.ONE -> "⬆"
                        ShiftState.OFF -> "⇧"
                    },
                    theme, keyTypeface, 58, 1.5f,
                    highlighted = shifted, functionKey = true
                ) {
                    val now = System.currentTimeMillis()
                    shiftState = when (shiftState) {
                        ShiftState.OFF -> ShiftState.ONE
                        ShiftState.ONE ->
                            if (now - lastShiftTapMs <= 400) {
                                ShiftState.CAPS
                            } else {
                                ShiftState.OFF
                            }
                        ShiftState.CAPS -> ShiftState.OFF
                    }
                    lastShiftTapMs = now
                    updateShiftLabels()
                }
                shiftKeyView = shiftKey
                third.addView(shiftKey)
                for ((chIndex, ch) in rows[2].withIndex()) {
                    val label = displayLetter(ch, fancyTheme)
                    val letterKey = key(
                        label, theme, keyTypeface, 54, 1f,
                        keyIndex = chIndex, rowIndex = 3
                    ) {
                        commit(if (shifted) label.uppercase() else label.lowercase(), styled = true)
                        afterLetterTyped()
                    }
                    letterViews.add(letterKey to ch)
                    third.addView(letterKey)
                }
                third.addView(backspaceKey(theme, keyTypeface))
                root.addView(third)
            }
            Page.NUMPAD -> {
                // v13 full numeric keypad (user's phone video):
                // left + - * / stacked, centre big 1-9, right % and
                // backspace, bottom / ABC , !?# 0 = . enter.
                // Theme colours/font/red accents/toolbar retained.
                val padRows = listOf(
                    Triple("+", listOf("1", "2", "3"), "%"),
                    Triple("-", listOf("4", "5", "6"), "⌫"),
                    Triple("*", listOf("7", "8", "9"), "")
                )
                for ((rowIdx, padRow) in padRows.withIndex()) {
                    val rowLayout = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }
                    val op = padRow.first
                    rowLayout.addView(key(
                        op, theme, keyTypeface, 62, 1.1f,
                        functionKey = true, textSizeSp = 24f
                    ) { commit(op) })
                    for ((digitIdx, digit) in padRow.second.withIndex()) {
                        rowLayout.addView(key(
                            digit, theme, keyTypeface, 62, 1f,
                            keyIndex = digitIdx, rowIndex = rowIdx + 1,
                            textSizeSp = 28f
                        ) { commit(digit) })
                    }
                    when (padRow.third) {
                        "%" -> rowLayout.addView(key(
                            "%", theme, keyTypeface, 62, 1.1f,
                            functionKey = true, textSizeSp = 24f
                        ) { commit("%") })
                        "⌫" -> rowLayout.addView(
                            backspaceKey(theme, keyTypeface, 62, 1.1f)
                        )
                        else -> rowLayout.addView(View(this).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, dp(62), 1.1f
                            ).apply {
                                setMargins(dp(2), dp(2), dp(2), dp(2))
                            }
                        })
                    }
                    root.addView(rowLayout)
                }
                val padBottom = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                padBottom.addView(key(
                    "/", theme, keyTypeface, 54, 1.1f,
                    functionKey = true, textSizeSp = 24f
                ) { commit("/") })
                padBottom.addView(key(
                    "ABC", theme, keyTypeface, 54, 1.4f,
                    functionKey = true
                ) {
                    page = Page.LETTERS
                    setInputView(buildKeyboard())
                })
                padBottom.addView(key(
                    ",", theme, keyTypeface, 54, 0.8f, textSizeSp = 22f
                ) { commit(",") })
                padBottom.addView(key(
                    "!?#", theme, keyTypeface, 54, 1.2f,
                    functionKey = true
                ) {
                    page = Page.SYMBOLS
                    setInputView(buildKeyboard())
                })
                padBottom.addView(key(
                    "0", theme, keyTypeface, 54, 1f, textSizeSp = 28f
                ) { commit("0") })
                padBottom.addView(key(
                    "=", theme, keyTypeface, 54, 0.8f,
                    functionKey = true, textSizeSp = 22f
                ) { commit("=") })
                padBottom.addView(key(
                    ".", theme, keyTypeface, 54, 0.8f, textSizeSp = 22f
                ) { commit(".") })
                padBottom.addView(key(
                    "⏎", theme, Typeface.DEFAULT, 54, 1.4f,
                    functionKey = true
                ) { sendEnter() })
                root.addView(padBottom)
            }
            Page.SYMBOLS -> {
                val rows = listOf(
                    "1234567890",
                    "@#₹$%&*()-",
                    "!?.,:;\"'/"
                )
                for (row in rows) {
                    root.addView(keyRow(
                        row.map { it.toString() }, theme, keyTypeface, 54
                    ) { commit(it) })
                }
                val extra = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                for (symbol in listOf("+", "=", "_", "<", ">", "[", "]", "{", "}")) {
                    extra.addView(key(symbol, theme, keyTypeface, 54, 1f) {
                        commit(symbol)
                    })
                }
                extra.addView(backspaceKey(theme, keyTypeface))
                root.addView(extra)
            }
            Page.STYLES -> {
                // Font Style panel at the TOP (Aa in toolbar): all styles,
                // 2-column scrollable, name rendered in its own style.
                val options = listOf<Pair<String, String>>(
                    "" to "Normal"
                ) + TextStyles.allStyles.map {
                    it.name to safeStyleSample(it)
                }
                val panel = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                }
                var i = 0
                while (i < options.size) {
                    val chunk = options.subList(i, minOf(i + 2, options.size))
                    val rowLayout = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }
                    for ((styleName, sample) in chunk) {
                        rowLayout.addView(key(
                            sample + "\n" + styleName.ifEmpty { "Normal" },
                            theme, Typeface.DEFAULT, 52, 1f,
                            highlighted = diyUnicodeStyle == styleName
                        ) {
                            diyUnicodeStyle = styleName
                            if (diyMatchesTheme) {
                                prefs.edit()
                                    .putString(
                                        DiyPrefs.UNICODE_STYLE, styleName
                                    )
                                    .apply()
                            } else {
                                DiyPrefs.resetVisualForTheme(
                                    prefs.edit(), theme.name
                                )
                                    .putString(
                                        "selected_keyboard_font", theme.font
                                    )
                                    .putString(
                                        DiyPrefs.FONT_NAME, theme.font
                                    )
                                    .putString(
                                        DiyPrefs.UNICODE_STYLE, styleName
                                    )
                                    .apply()
                            }
                            page = Page.LETTERS
                            setInputView(buildKeyboard())
                        })
                    }
                    if (chunk.size == 1) {
                        rowLayout.addView(View(this).apply {
                            layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f)
                        })
                    }
                    panel.addView(rowLayout)
                    i += 2
                }
                root.addView(panelScroll(panel))
            }
            Page.SPECIAL -> {
                root.addView(specialPanel(theme, keyTypeface, prefs))
            }
            Page.EMOJI -> {
                val emojis = listOf(
                    "😀", "😂", "🥰", "😍", "😘", "😎", "🤩", "😴",
                    "😭", "😡", "🥳", "🤔", "👍", "👏", "🙏", "💪",
                    "❤️", "💜", "💗", "🔥", "✨", "⭐", "🌸", "🎉",
                    "🎂", "🍕", "☕", "🌈", "🦋", "🐱", "🐶", "🌙",
                    "☀️", "💎", "👑", "🎮", "⚽", "🚀", "🎵", "💯"
                )
                var i = 0
                while (i < emojis.size) {
                    val chunk = emojis.subList(i, minOf(i + 8, emojis.size))
                    root.addView(keyRow(chunk, theme, Typeface.DEFAULT, 46) {
                        commit(it)
                    })
                    i += 8
                }
            }
        }

        // Bottom row: page toggles, globe, space, full stop, enter.
        // NUMPAD carries its own bottom row (ABC , !?# 0 = . enter).
        if (page != Page.NUMPAD) {
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        bottom.addView(key(
            if (page == Page.SYMBOLS) "ABC" else "?123",
            theme, keyTypeface, 54, 1.6f, functionKey = true
        ) {
            // ?123 opens the FULL numeric keypad (v13); symbols are
            // reached from the numpad's !?# key.
            page = if (page == Page.SYMBOLS) Page.LETTERS else Page.NUMPAD
            setInputView(buildKeyboard())
        })
        bottom.addView(key(
            if (page == Page.EMOJI) "ABC" else "😀",
            theme, Typeface.DEFAULT, 54, 1.2f, functionKey = true
        ) {
            page = if (page == Page.EMOJI) Page.LETTERS else Page.EMOJI
            setInputView(buildKeyboard())
        })
        bottom.addView(key("🌐", theme, Typeface.DEFAULT, 54, 1.2f, functionKey = true) {
            switchKeyboard()
        })
        // v6: no Aa key in the bottom row any more (user request) —
        // Aa lives only in the top toolbar; spacebar takes the space.
        val deco = if (diyMatchesTheme) {
            (prefs.getString(DiyPrefs.DECO_EMOJI, "") ?: "")
                .ifEmpty { theme.emoji }
        } else {
            theme.emoji
        }
        bottom.addView(key(
            deco + "  space  " + deco,
            theme, keyTypeface, 54, 4.6f, functionKey = true
        ) { commit(" ") })
        bottom.addView(key(".", theme, keyTypeface, 54, 1f) { commit(".") })
        bottom.addView(key("⏎", theme, Typeface.DEFAULT, 54, 1.6f, functionKey = true) {
            sendEnter()
        })
        root.addView(bottom)
        }
        val frame = FrameLayout(this)
        frame.addView(root)
        // v22: NO mascot overlay on the key grid. The v20 sticker
        // (118x142dp scene crop) covered I/O/P/L/delete/enter and
        // blocked typing. Mascot emoji sits in the decoration strip.
        // Mascot emoji only for non-image themes (v9 image has it).
        if (theme.imageAsset.isEmpty() && theme.mascot.isNotEmpty()) {
            frame.addView(TextView(this).apply {
                text = theme.mascot
                textSize = 40f
                isClickable = false
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    setMargins(0, 0, dp(2), dp(2))
                }
            })
        }
        rootFrame = frame
        return frame
    }

    private fun keyboardBackground(
        theme: ThemeItem,
        bgType: String,
        bgBrightness: Int,
        prefs: android.content.SharedPreferences
    ): android.graphics.drawable.Drawable {
        fun adjusted(hex: String): Int = DiyPrefs.adjustBrightness(
            Color.parseColor(hex), bgBrightness
        )
        val orientation = when (theme.gradientDir % 4) {
            1 -> GradientDrawable.Orientation.LEFT_RIGHT
            2 -> GradientDrawable.Orientation.BOTTOM_TOP
            3 -> GradientDrawable.Orientation.BL_TR
            else -> GradientDrawable.Orientation.TL_BR
        }
        when (bgType) {
            "photo" -> {
                try {
                    val file = File(filesDir, DiyPrefs.PHOTO_FILE)
                    if (file.exists()) {
                        val bounds = BitmapFactory.Options()
                            .apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(file.absolutePath, bounds)
                        var sample = 1
                        while (bounds.outWidth / sample > 1080) sample *= 2
                        val options = BitmapFactory.Options()
                            .apply { inSampleSize = sample }
                        val bitmap = BitmapFactory.decodeFile(
                            file.absolutePath, options
                        )
                        if (bitmap != null) {
                            val drawable = BitmapDrawable(resources, bitmap)
                            if (bgBrightness != 50) {
                                val factor = bgBrightness / 50f
                                val mul = (factor.coerceAtMost(1f) * 255).toInt()
                                val add = if (factor > 1f) {
                                    ((factor - 1f) * 90).toInt().coerceAtMost(90)
                                } else {
                                    0
                                }
                                drawable.colorFilter = LightingColorFilter(
                                    Color.rgb(mul, mul, mul),
                                    Color.rgb(add, add, add)
                                )
                            }
                            return drawable
                        }
                    }
                } catch (e: Exception) {
                    // Fall through to theme gradient.
                }
            }
            "image" -> {
                val asset = prefs.getString(DiyPrefs.BG_ASSET, "") ?: ""
                PlushImages.drawable(this, asset, 0f, bgBrightness)
                    ?.let { return it }
            }
            "gradient", "scene" -> {
                val parts = (prefs.getString(DiyPrefs.BG_COLORS, "") ?: "")
                    .split(",")
                if (parts.size == 3) {
                    return GradientDrawable(
                        orientation,
                        intArrayOf(
                            adjusted(parts[0]), adjusted(parts[1]),
                            adjusted(parts[2])
                        )
                    )
                }
            }
            "none" -> {
                return GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setColor(DiyPrefs.adjustBrightness(Color.WHITE, bgBrightness))
                }
            }
        }
        // v9 Fancy: plush image background (DIY picks above still win).
        PlushImages.drawable(this, PlushImages.furBackgroundAsset(theme), 0f, bgBrightness) // v30 deep fur bg, visible between keys
            ?.let { return it }
        return GradientDrawable(
            orientation,
            intArrayOf(
                adjusted(theme.bgStart), adjusted(theme.bgEnd),
                adjusted(theme.accent)
            )
        )
    }

    private fun displayLetter(ch: Char, fancy: Boolean = false): String =
        // v14: Fancy labels always uppercase like baked card;
        // typed character still follows shift state.
        if (shifted || fancy) ch.uppercaseChar().toString() else ch.toString()

    private fun keyRow(
        labels: List<String>,
        theme: ThemeItem,
        keyTypeface: Typeface,
        heightDp: Int,
        sidePaddingDp: Int = 0,
        rowIndex: Int = 0,
        onTap: (String) -> Unit
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            if (sidePaddingDp > 0) setPadding(dp(sidePaddingDp), 0, dp(sidePaddingDp), 0)
        }
        for ((labelIndex, label) in labels.withIndex()) {
            val keyView = key(
                label, theme, keyTypeface, heightDp, 1f,
                keyIndex = labelIndex, rowIndex = rowIndex
            ) {
                onTap(label)
            }
            if (label.length == 1 && label[0].isLetter()) {
                letterViews.add(keyView to label[0].lowercaseChar())
            }
            row.addView(keyView)
        }
        return row
    }

    private fun key(
        label: String,
        theme: ThemeItem,
        keyTypeface: Typeface,
        heightDp: Int,
        weight: Float,
        highlighted: Boolean = false,
        accentRow: Boolean = false,
        keyIndex: Int = 0,
        rowIndex: Int = 0,
        keyColorOverride: Int? = null,
        textColorOverride: Int? = null,
        functionKey: Boolean = false,
        textSizeSp: Float? = null,
        onTap: () -> Unit
    ): TextView {
        // v11 Fancy plush: red accent char keys (W, G) + red function
        // keys (shift, delete, enter) like the reference.
        val fancyRed = false && theme.category == "Fancy Keyboard" // v30 single colour && !accentRow &&
            keyColorOverride == null && diyKeyColor.isEmpty() &&
            (label == "W" || label == "G" || label == "w" || label == "g" ||
                label == "⇧" || label == "⬆" || label == "⇪" ||
                label == "⌫" || label == "⏎")
        // v19 Cute Plush: gentle accent keys (soft theme accent),
        // never forced red like Fancy.
        val cuteAccent = false && theme.category == "Cute Plush" // v30 single colour && !accentRow &&
            keyColorOverride == null && diyKeyColor.isEmpty() &&
            (label == "W" || label == "G" || label == "w" || label == "g" ||
                label == "⇧" || label == "⬆" || label == "⇪" ||
                label == "⌫" || label == "⏎")
        val keyColor = if (PlushImages.isPlushTheme(theme) && keyColorOverride == null) {
            PlushImages.WHITE_KEY // v31 always white, DIY colour cannot recolour plush buttons
        } else if (fancyRed) {
            DiyPrefs.adjustBrightness(Color.parseColor("#C61E2D"), diyKbBrightness)
        } else if (cuteAccent) {
            DiyPrefs.adjustBrightness(PlushImages.cuteAccentColor(theme), diyKbBrightness)
        } else if (keyColorOverride != null) {
            keyColorOverride
        } else if (accentRow) {
            // Number row: theme's distinct colour (v6), or the user's
            // DIY number colour (v8) when they picked one.
            DiyPrefs.adjustBrightness(
                DiyPrefs.parseColorOr(
                    diyNumberColor,
                    Color.parseColor(Themes.numberRowColorHex(theme))
                ),
                diyKbBrightness
            )
        } else {
            // v8 plush: alternating key colours unless the user set
            // their own DIY key colour.
            if (theme.category == "Cute Plush" && diyKeyColor.isEmpty()) {
                // v21 sample palette: cream alternating tinted keys.
                DiyPrefs.adjustBrightness(
                    PlushImages.cuteKeyColor(theme, keyIndex, rowIndex),
                    diyKbBrightness
                )
            } else {
                val themeKey = if (theme.keyStyle == "Plush" &&
                    (keyIndex + rowIndex) % 3 == 0 && theme.altKeyColor.isNotEmpty()
                ) {
                    theme.altKeyColor
                } else {
                    theme.keyColor
                }
                DiyPrefs.adjustBrightness(
                    DiyPrefs.parseColorOr(diyKeyColor, Color.parseColor(themeKey)),
                    diyKbBrightness
                )
            }
        }
        val themeShape =
            if (diyKeyShape == "Theme") theme.keyStyle else diyKeyShape
        val effectiveShape = if (accentRow && diyNumberStyle != "Theme") {
            diyNumberStyle
        } else {
            themeShape
        }
        val radiusDp = when (effectiveShape) {
            "Plush" -> 10 // v31 small square puffy like reference
            "Square" -> 2
            "Pill" -> 24
            "Rounded" -> 10
            else -> 9
        }
        // v12: DIY shape override wins; "Theme" (default after apply)
        // shows the applied theme's exact key look, matching DIY.
        val look = effectiveShape
        // Key style changes ONLY shape/corner/border. Fill gradient
        // and colours are identical for every style (blend factor
        // from the theme's own look), so choosing Rounded/Square/
        // Pill/Outline/Flat/Glossy/Plush never recolours keys,
        // letters, number row or red accent keys.
        val normal: GradientDrawable = if (look == "Outline") {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(radiusDp).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), keyColor)
            }
        } else if (look == "Flat") {
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(radiusDp).toFloat()
                setColor(
                    if (highlighted) {
                        blend(keyColor, if (PlushImages.isPlushTheme(theme)) PlushImages.NEUTRAL_EDGE else Color.parseColor(theme.accent), 0.45f)
                    } else {
                        keyColor
                    }
                )
            }
        } else GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                blend(
                    keyColor, Color.WHITE,
                    if (theme.keyStyle == "Plush") 0.35f else 0.55f
                ),
                if (highlighted) {
                    blend(keyColor, if (PlushImages.isPlushTheme(theme)) PlushImages.NEUTRAL_EDGE else Color.parseColor(theme.accent), 0.45f)
                } else {
                    keyColor
                }
            )
        ).apply {
            cornerRadius = dp(radiusDp).toFloat()
            when (look) {
                "Plush" -> setStroke(
                    dp(2),
                    blend(Color.parseColor(theme.accent), Color.WHITE, 0.25f),
                    dp(5).toFloat(), dp(4).toFloat()
                )
                else -> setStroke(
                    dp(1), blend(keyColor, Color.BLACK, 0.18f)
                )
            }
        }
        val pressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(blend(keyColor, if (PlushImages.isPlushTheme(theme)) PlushImages.NEUTRAL_EDGE else Color.parseColor(theme.accent), 0.55f))
        }
        // v20 Cute Plush: plush-textured key (fur/stitch/shadow)
        // over the blurred sample scene, colours from the theme.
        val normalDrawable: android.graphics.drawable.Drawable =
            if (PlushImages.isPlushTheme(theme)) // v31 always thick white puffy
                PlushImages.plushKey(keyColor, Color.parseColor(theme.accent),
                    dp(radiusDp).toFloat())
            else normal
        // v24 Text only keys: no button background/border at rest,
        // only letter text; pressed shows a faint wash as feedback.
        val states = if (diyTextOnlyKeys) {
            StateListDrawable().apply {
                addState(
                    intArrayOf(android.R.attr.state_pressed),
                    GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(radiusDp).toFloat()
                        setColor(Color.argb(55, 255, 255, 255))
                    }
                )
                addState(intArrayOf(), GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setColor(Color.TRANSPARENT)
                })
            }
        } else {
            StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_pressed), pressed)
                addState(intArrayOf(), normalDrawable)
            }
        }
        // v9: letter only in keys, big and fully visible on cream.
        return TextView(this).apply {
            text = label
            textSize = (textSizeSp
                ?: if (label.length > 3) 14f else 19f) * diyFontScale
            setLineSpacing(0f, 0.85f)
            includeFontPadding = false
            gravity = Gravity.CENTER
            typeface = keyTypeface
            setTextColor(
                if (PlushImages.isPlushTheme(theme) && !diyTextOnlyKeys &&
                    textColorOverride == null) {
                    PlushImages.DARK_LETTER // v31 dark on white keys
                } else if (diyTextColor.isNotEmpty() && textColorOverride == null) {
                    DiyPrefs.parseColorOr(diyTextColor, Color.WHITE)
                } else if (fancyRed) {
                    Color.WHITE
                } else if (cuteAccent) {
                    Color.parseColor("#3A2430")
                } else if (textColorOverride != null) {
                    textColorOverride
                } else if (accentRow) {
                    if (diyNumberColor.isEmpty()) {
                        Color.parseColor(Themes.numberRowTextColorHex(theme))
                    } else {
                        val c = DiyPrefs.parseColorOr(
                            diyNumberColor, Color.WHITE
                        )
                        val lum = (0.299 * Color.red(c) +
                            0.587 * Color.green(c) +
                            0.114 * Color.blue(c)) / 255.0
                        if (lum > 0.62) Color.parseColor("#1F2937")
                        else Color.WHITE
                    }
                } else {
                    DiyPrefs.parseColorOr(
                        diyTextColor, Color.parseColor(theme.keyTextColor)
                    )
                }
            )
            maxLines = 2
            background = states
            isClickable = true
            elevation = if (diyTextOnlyKeys) 0f else dp(1).toFloat()
            if (diyTextOnlyKeys) {
                val lum = (0.299 * Color.red(currentTextColor) +
                    0.587 * Color.green(currentTextColor) +
                    0.114 * Color.blue(currentTextColor)) / 255.0
                setShadowLayer(
                    6f, 0f, 1.5f,
                    if (lum > 0.55) Color.argb(220, 40, 20, 50)
                    else Color.argb(220, 255, 255, 255)
                )
            }
            val effectiveHeightDp = if (PlushImages.isPlushTheme(theme)) {
                // v31 reference: small square keys, wide fur gaps
                when {
                    accentRow -> 40
                    heightDp >= 54 -> 48
                    else -> heightDp
                }
            } else heightDp
            layoutParams = LinearLayout.LayoutParams(
                0, dp((effectiveHeightDp * diyHeightScale).toInt().coerceAtLeast(28)), weight
            ).apply {
                if (PlushImages.isPlushTheme(theme)) {
                    setMargins(dp(5), dp(5), dp(5), dp(5)) // wide fur gaps
                } else {
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
            }
            setOnClickListener { view ->
                playClickIfEnabled(functionKey)
                spawnEffect(view)
                onTap()
            }
        }
    }

    private fun backspaceKey(
        theme: ThemeItem,
        keyTypeface: Typeface,
        heightDp: Int = 54,
        weight: Float = 1.5f
    ): TextView {
        val view = key(
            "⌫", theme, Typeface.DEFAULT, heightDp, weight,
            functionKey = true
        ) { deleteOne() }
        // Long-press repeat: delete on press, then keep deleting while held.
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    playClickIfEnabled(functionKey = true)
                    deleteOne()
                    val runnable = object : Runnable {
                        override fun run() {
                            deleteOne()
                            handler.postDelayed(this, 60)
                        }
                    }
                    repeatDelete = runnable
                    handler.postDelayed(runnable, 420)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopRepeatDelete()
                    true
                }
                else -> false
            }
        }
        return view
    }

    private fun stopRepeatDelete() {
        repeatDelete?.let { handler.removeCallbacks(it) }
        repeatDelete = null
    }

    // -------------------------------------------------------------- Actions

    private fun commit(text: String, styled: Boolean = false) {
        try {
            val output = if (styled && diyUnicodeStyle.isNotEmpty()) {
                TextStyles.allStyles
                    .firstOrNull { it.name == diyUnicodeStyle }
                    ?.transform(text) ?: text
            } else {
                text
            }
            currentInputConnection?.commitText(output, 1)
        } catch (e: Exception) {
            // Editor went away; nothing safe to do.
        }
    }

    private fun deleteOne() {
        try {
            val connection = currentInputConnection ?: return
            if (!connection.deleteSurroundingText(1, 0)) {
                connection.sendKeyEvent(
                    KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)
                )
                connection.sendKeyEvent(
                    KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL)
                )
            }
        } catch (e: Exception) {
            // Ignore: editor not ready.
        }
    }

    private fun sendEnter() {
        try {
            val action = currentInputEditorInfo?.imeOptions
                ?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
            val handled = if (
                action != EditorInfo.IME_ACTION_NONE &&
                action != EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                sendDefaultEditorAction(true)
            } else {
                false
            }
            if (!handled) commit("\n")
        } catch (e: Exception) {
            commit("\n")
        }
    }

    private fun switchKeyboard() {
        try {
            val switched = if (Build.VERSION.SDK_INT >= 28) {
                switchToNextInputMethod(false)
            } else {
                false
            }
            if (!switched) {
                val manager = getSystemService(Context.INPUT_METHOD_SERVICE)
                    as? InputMethodManager
                manager?.showInputMethodPicker()
            }
        } catch (e: Exception) {
            // No other keyboard available; stay on this one.
        }
    }

    /** v8: one-shot shift returns to lowercase after one letter. */
    private fun afterLetterTyped() {
        if (shiftState == ShiftState.ONE) {
            shiftState = ShiftState.OFF
            updateShiftLabels()
        }
    }

    /** v18: shift change updates labels in place — no full rebuild,
     *  no bitmap/background redraw, so typing stays smooth. */
    private fun updateShiftLabels() {
        for ((view, ch) in letterViews) {
            view.text = displayLetter(ch, currentFancyTheme)
        }
        shiftKeyView?.text = when (shiftState) {
            ShiftState.CAPS -> "⇪"
            ShiftState.ONE -> "⬆"
            ShiftState.OFF -> "⇧"
        }
    }

    private fun playClickIfEnabled(functionKey: Boolean = false) {
        try {
            if (!soundAnimationOn) return
            // Shared with the DIY Sounds preview so both sound identical.
            KeyboardSounds.play(
                this,
                if (functionKey) diySoundFunc else diySoundChar,
                diyVolume
            )
        } catch (e: Exception) {
            // Sound is optional.
        }
    }

    /**
     * Typing effect (v8): emoji particles from the pressed key, in the
     * user's chosen style (Fly Up / Spin Round / Side Slide / Bounce /
     * Burst), size (50-200%) and amount (1-5 particles).
     */
    private fun spawnEffect(keyView: View) {
        try {
            val emoji = DiyPrefs.effects
                .firstOrNull { it.first == diyEffect }?.second
                ?: return
            if (diyEffect == "None") return
            val frame = rootFrame ?: return
            // v18: cap live particles so fast typing cannot pile up
            // animating views and make typing heavy.
            if (frame.childCount > 24) return
            val keyLocation = IntArray(2)
            val frameLocation = IntArray(2)
            keyView.getLocationOnScreen(keyLocation)
            frame.getLocationOnScreen(frameLocation)
            val effectScale = diyEffectSize / 100f
            val amount = diyEffectAmount.coerceIn(1, 5)
            for (i in 0 until amount) {
                val spread = (i - (amount - 1) / 2f)
                val particle = TextView(this).apply {
                    text = emoji
                    textSize = 20f * effectScale
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        leftMargin = keyLocation[0] - frameLocation[0] +
                            keyView.width / 2 -
                            dp((12 * effectScale).toInt()) +
                            dp((spread * 14).toInt())
                        topMargin = keyLocation[1] - frameLocation[1] - dp(8)
                    }
                }
                frame.addView(particle)
                val rise = dp((64 * effectScale).toInt()).toFloat()
                val animator = particle.animate()
                    .alpha(0f)
                    .setDuration(700)
                    .withEndAction {
                        try {
                            frame.removeView(particle)
                        } catch (e: Exception) {
                            // View already gone.
                        }
                    }
                when (diyEffectStyle) {
                    "Spin Round" -> animator
                        .translationY(-rise)
                        .rotation(360f)
                    "Side Slide" -> animator
                        .translationX(
                            dp(90).toFloat() *
                                if (spread < 0) -1f else 1f
                        )
                        .translationY(-rise * 0.35f)
                    "Bounce" -> animator
                        .translationY(-rise)
                        .scaleX(1.35f)
                        .scaleY(1.35f)
                        .setInterpolator(
                            android.view.animation.OvershootInterpolator(2.2f)
                        )
                    "Burst" -> animator
                        .translationX(dp((spread * 46).toInt()).toFloat())
                        .translationY(-rise * (1f - kotlin.math.abs(spread) * 0.18f))
                        .scaleX(1.5f)
                        .scaleY(1.5f)
                    else -> animator.translationY(-rise) // Fly Up
                }
                animator.start()
            }
        } catch (e: Exception) {
            // Effects are decoration only.
        }
    }

    // ------------------------------------------- toolbar & panels (v5/v6)

    private fun panelScroll(content: View): ScrollView = ScrollView(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp((252 * diyHeightScale).toInt().coerceAtLeast(170))
        )
        isVerticalScrollBarEnabled = true
        isFillViewport = true
        content.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        addView(content)
    }

    private fun toolbarButton(
        label: String,
        theme: ThemeItem,
        keyTypeface: Typeface,
        highlighted: Boolean = false,
        onTap: () -> Unit
    ): TextView = key(label, theme, keyTypeface, 32, 1f, highlighted, functionKey = true) { onTap() }
        .apply {
            // v7: compact toolbar — 34x30dp buttons, still easy to tap.
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(30)).apply {
                setMargins(dp(1), dp(1), dp(1), dp(1))
            }
        }

    private fun toolbar(
        theme: ThemeItem,
        keyTypeface: Typeface,
        prefs: android.content.SharedPreferences
    ): LinearLayout {
        captureClipboard(prefs)
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        bar.addView(toolbarButton(
            "Aa", theme, keyTypeface,
            highlighted = page == Page.STYLES || diyUnicodeStyle.isNotEmpty()
        ) {
            page = if (page == Page.STYLES) Page.LETTERS else Page.STYLES
            setInputView(buildKeyboard())
        })
        // v6: clipboard/trash/home icons removed (user request). This
        // clear button deletes the shown copied text so the strip goes
        // empty and stays empty until something new is copied.
        bar.addView(toolbarButton("✕", theme, Typeface.DEFAULT) {
            clearCopiedText(prefs)
            setInputView(buildKeyboard())
        })
        // Copied-text strip: shows current clipboard, tap pastes it.
        // After the user clears it (✕), the same text must not show
        // again; only a newly copied text appears.
        val clearedText = prefs.getString("clip_cleared_text", "") ?: ""
        val rawClip = currentClipText()
        if (rawClip.isEmpty() && clearedText.isNotEmpty()) {
            // Clipboard really is empty now, so forget the marker:
            // copying the same text again later must show it again.
            prefs.edit().remove("clip_cleared_text").apply()
        }
        val clipText = if (rawClip == clearedText) "" else rawClip
        bar.addView(TextView(this).apply {
            // v16: copied text only when something is copied; after
            // paste or ✕ delete, a flower decoration shows instead.
            text = if (clipText.isEmpty()) {
                "🌸 ✨ 🌼 ✨ 🌸"
            } else {
                clipText.replace("\n", " ")
            }
            textSize = if (clipText.isEmpty()) 15f else 13f
            gravity = if (clipText.isEmpty()) {
                Gravity.CENTER
            } else {
                Gravity.CENTER_VERTICAL
            }
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(
                DiyPrefs.parseColorOr(
                    diyTextColor, Color.parseColor(theme.keyTextColor)
                )
            )
            setPadding(dp(8), dp(2), dp(8), dp(2))
            // v9: cream pill behind copied text on plush image themes
            // so it stays readable on dark backgrounds too.
            if (theme.imageAsset.isNotEmpty()) {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(15).toFloat()
                    setColor(Color.parseColor("#F2FFF8EE"))
                }
            }
            isClickable = true
            layoutParams = LinearLayout.LayoutParams(0, dp(30), 1f).apply {
                setMargins(dp(1), dp(1), dp(1), dp(1))
            }
            setOnClickListener {
                playClickIfEnabled(functionKey = true)
                if (clipText.isNotEmpty()) {
                    commit(clipText)
                    // Pasted: hide it and show the flower decoration
                    // until something new is copied.
                    prefs.edit()
                        .putString("clip_cleared_text", clipText)
                        .apply()
                    setInputView(buildKeyboard())
                }
            }
        })
        bar.addView(toolbarButton(
            "✦", theme, Typeface.DEFAULT,
            highlighted = page == Page.SPECIAL
        ) {
            page = if (page == Page.SPECIAL) Page.LETTERS else Page.SPECIAL
            setInputView(buildKeyboard())
        })
        return bar
    }

    private fun currentClipText(): String = try {
        val manager = getSystemService(Context.CLIPBOARD_SERVICE)
            as? ClipboardManager
        val clip: ClipData? = manager?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(this)?.toString()?.trim() ?: ""
        } else {
            ""
        }
    } catch (e: Exception) {
        ""
    }

    private fun clipHistory(
        prefs: android.content.SharedPreferences
    ): MutableList<String> {
        val raw = prefs.getString("clip_history", "") ?: ""
        return if (raw.isEmpty()) {
            mutableListOf()
        } else {
            raw.split("\u0001").filter { it.isNotEmpty() }.toMutableList()
        }
    }

    private fun saveClipHistory(
        prefs: android.content.SharedPreferences,
        history: List<String>
    ) {
        try {
            prefs.edit()
                .putString("clip_history", history.take(10).joinToString("\u0001"))
                .apply()
        } catch (e: Exception) {
            // History is a convenience only.
        }
    }

    private fun captureClipboard(prefs: android.content.SharedPreferences) {
        try {
            val text = currentClipText()
            if (text.isEmpty() || text.length > 500) return
            if (text == (prefs.getString("clip_cleared_text", "") ?: "")) return
            val history = clipHistory(prefs)
            if (history.firstOrNull() == text) return
            history.remove(text)
            history.add(0, text)
            saveClipHistory(prefs, history)
        } catch (e: Exception) {
            // Clipboard may be restricted; strip simply stays empty.
        }
    }

    /**
     * v6 clear button: deletes the copied text shown in the strip —
     * clears the system clipboard, removes it from saved history, and
     * remembers it so the same text does not reappear. Copying anything
     * new shows in the strip again as usual.
     */
    private fun clearCopiedText(prefs: android.content.SharedPreferences) {
        try {
            val shown = currentClipText()
            val manager = getSystemService(Context.CLIPBOARD_SERVICE)
                as? ClipboardManager
            try {
                manager?.setPrimaryClip(ClipData.newPlainText("", ""))
            } catch (e: Exception) {
                // Some phones restrict clearing; the marker below still
                // keeps the strip empty for this text.
            }
            val history = clipHistory(prefs)
            if (shown.isNotEmpty()) history.remove(shown)
            saveClipHistory(prefs, history)
            prefs.edit().putString("clip_cleared_text", shown).apply()
        } catch (e: Exception) {
            // Clearing is best-effort; keyboard must never crash.
        }
    }

    private fun specialPanel(
        theme: ThemeItem,
        keyTypeface: Typeface,
        prefs: android.content.SharedPreferences
    ): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val recent = (prefs.getString("recent_special", "") ?: "")
            .split("\u0001").filter { it.isNotEmpty() }
        val items: List<String> = if (specialCategory == "Recent") {
            recent
        } else {
            SpecialChars.categories
                .firstOrNull { it.first == specialCategory }?.second
                ?: emptyList()
        }
        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        if (items.isEmpty()) {
            grid.addView(TextView(this).apply {
                text = "No recent characters yet.\nTap any special character and it will show here."
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(
                    DiyPrefs.parseColorOr(
                        diyTextColor, Color.parseColor(theme.keyTextColor)
                    )
                )
                setPadding(dp(16), dp(28), dp(16), dp(28))
            })
        } else {
            var i = 0
            while (i < items.size) {
                val chunk = items.subList(i, minOf(i + 8, items.size))
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                for (symbol in chunk) {
                    row.addView(key(symbol, theme, Typeface.DEFAULT, 46, 1f) {
                        commit(symbol)
                        rememberRecentSpecial(prefs, symbol)
                    })
                }
                if (chunk.size < 8) {
                    row.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            0, dp(46), (8 - chunk.size).toFloat()
                        )
                    })
                }
                grid.addView(row)
                i += 8
            }
        }
        container.addView(panelScroll(grid))
        // Bottom category tabs like the reference panel.
        val tabsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val tabNames = listOf("Recent") +
            SpecialChars.categories.map { it.first }
        for (name in tabNames) {
            val icon = SpecialChars.categoryIcons[name] ?: name
            // v6: every category tab its own attractive colour, so each
            // looks like a distinct tool (user request). Selected tab =
            // full colour with white icon; others = pale tint of the
            // same colour with the colour as icon/text.
            val tabColor = Color.parseColor(
                SpecialChars.categoryColors[name] ?: "#7C4DFF"
            )
            val selected = specialCategory == name
            tabsRow.addView(key(
                icon, theme, Typeface.DEFAULT, 42, 1f,
                keyColorOverride = if (selected) {
                    tabColor
                } else {
                    blend(tabColor, Color.WHITE, 0.82f)
                },
                textColorOverride = if (selected) Color.WHITE else tabColor,
                functionKey = true
            ) {
                specialCategory = name
                setInputView(buildKeyboard())
            }.apply {
                textSize = if (icon.length > 2) 12f else 17f
                if (selected) typeface = Typeface.DEFAULT_BOLD
            })
        }
        container.addView(tabsRow)
        return container
    }

    private fun rememberRecentSpecial(
        prefs: android.content.SharedPreferences,
        symbol: String
    ) {
        try {
            val recent = (prefs.getString("recent_special", "") ?: "")
                .split("\u0001").filter { it.isNotEmpty() }.toMutableList()
            recent.remove(symbol)
            recent.add(0, symbol)
            prefs.edit()
                .putString(
                    "recent_special",
                    recent.take(40).joinToString("\u0001")
                )
                .apply()
        } catch (e: Exception) {
            // Recently-used is a convenience only.
        }
    }

    /** Preview sample that never shows tofu boxes on the user's phone. */
    private fun safeStyleSample(style: StyleItem): String =
        if (style.name in TOFU_PREVIEW_STYLES) {
            "Aa Bb Cc"
        } else {
            style.transform("Abc")
        }

    private fun typefaceFor(fontName: String): Typeface {
        val font = KeyboardFonts.byName(fontName)
        typefaceCache[font.resId]?.let { return it }
        val loaded = try {
            resources.getFont(font.resId) ?: Typeface.DEFAULT_BOLD
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }
        typefaceCache[font.resId] = loaded
        return loaded
    }

    private fun blend(color: Int, other: Int, ratio: Float): Int {
        val r = (Color.red(color) * (1 - ratio) + Color.red(other) * ratio).toInt()
        val g = (Color.green(color) * (1 - ratio) + Color.green(other) * ratio).toInt()
        val b = (Color.blue(color) * (1 - ratio) + Color.blue(other) * ratio).toInt()
        return Color.rgb(r, g, b)
    }

    companion object {
        // Styles whose glyphs render as tofu boxes on some phones
        // (regional-indicator flags, squared/enclosing/keycap forms).
        // The style still works when typing/copying; only the preview
        // sample is shown in plain letters.
        private val TOFU_PREVIEW_STYLES = setOf(
            "Flag Letters", "Squared", "Dark Squared", "Dark Bubble",
            "Enclosing Circle", "Enclosing Square", "Keycap Style",
            "Hearts Above", "Sparkle Above"
        )
    }
}
