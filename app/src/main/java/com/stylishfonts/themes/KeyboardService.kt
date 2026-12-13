package com.stylishfonts.themes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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

    private enum class Page { LETTERS, SYMBOLS, EMOJI, STYLES, CLIPBOARD, SPECIAL }

    private var page: Page = Page.LETTERS
    private var shifted: Boolean = false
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
    private var diySound: String = "Click"
    private var diyVolume: Int = 50
    private var diyUnicodeStyle: String = ""
    private var rootFrame: FrameLayout? = null
    private var specialCategory: String = "Special"

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Re-read theme/font/language so app changes apply immediately.
        page = Page.LETTERS
        shifted = false
        setInputView(buildKeyboard())
    }

    override fun onDestroy() {
        stopRepeatDelete()
        KeyboardSounds.release()
        super.onDestroy()
    }

    // ------------------------------------------------------------ Building

    private fun buildKeyboard(): View {
        val prefs = getSharedPreferences("stylish_fonts_themes", Context.MODE_PRIVATE)
        val theme = Themes.byName(prefs.getString("selected_theme", null))
        val fontName = prefs.getString("selected_keyboard_font", null) ?: theme.font
        val keyTypeface = typefaceFor(fontName)
        val language = prefs.getString("language", "English") ?: "English"
        val numberRow = prefs.getBoolean("number_row", true) // v5: always on by default
        diyFontScale = prefs.getInt(DiyPrefs.FONT_SIZE, 100) / 100f
        diyHeightScale = prefs.getInt(DiyPrefs.KB_HEIGHT, 100) / 100f
        diyTextColor = prefs.getString(DiyPrefs.TEXT_COLOR, "") ?: ""
        diyKeyColor = prefs.getString(DiyPrefs.KEY_COLOR, "") ?: ""
        diyKbBrightness = prefs.getInt(DiyPrefs.KB_BRIGHTNESS, 50)
        diyKeyShape = prefs.getString(DiyPrefs.KEY_SHAPE, "Glossy") ?: "Glossy"
        diyEffect = prefs.getString(DiyPrefs.EFFECT, "None") ?: "None"
        diySound = prefs.getString(DiyPrefs.SOUND, "Click") ?: "Click"
        diyVolume = prefs.getInt(DiyPrefs.VOLUME, 50)
        diyUnicodeStyle = prefs.getString(DiyPrefs.UNICODE_STYLE, "") ?: ""
        val bgBrightness = prefs.getInt(DiyPrefs.BG_BRIGHTNESS, 50)
        val bgType = prefs.getString(DiyPrefs.BG_TYPE, "theme") ?: "theme"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(4), dp(6), dp(8))
        }
        root.background = keyboardBackground(theme, bgType, bgBrightness, prefs)
        // v5 top toolbar (like reference): Aa | clipboard | trash |
        // copied-text strip | special characters | home. Sits ABOVE the
        // number row; Font Style entry is at the top, not below.
        root.addView(toolbar(theme, keyTypeface, prefs))
        // Theme / scenic-background decoration strip.
        val stripDeco = if (bgType == "scene") {
            prefs.getString(DiyPrefs.BG_DECO, "") ?: ""
        } else {
            theme.decorations
        }
        if (stripDeco.isNotEmpty()) {
            root.addView(TextView(this).apply {
                text = stripDeco
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(2))
            })
        }

        when (page) {
            Page.LETTERS -> {
                if (numberRow) {
                    // Distinct colour row (theme accent), like reference.
                    val numRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                    }
                    for (digit in "1234567890") {
                        val label = digit.toString()
                        numRow.addView(key(
                            label, theme, keyTypeface, 44, 1f,
                            accentRow = true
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
                    rows[0].map { displayLetter(it) }, theme, keyTypeface, 54
                ) { commit(it, styled = true) })
                root.addView(keyRow(
                    rows[1].map { displayLetter(it) }, theme, keyTypeface, 54,
                    sidePaddingDp = if (rows[1].length < 10) 14 else 2
                ) { commit(it, styled = true) })
                // Shift + letters + backspace.
                val third = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                third.addView(key(
                    if (shifted) "⬆" else "⇧", theme, keyTypeface, 54, 1.5f,
                    highlighted = shifted
                ) {
                    shifted = !shifted
                    setInputView(buildKeyboard())
                })
                for (ch in rows[2]) {
                    val label = displayLetter(ch)
                    third.addView(key(label, theme, keyTypeface, 54, 1f) {
                        commit(label, styled = true)
                    })
                }
                third.addView(backspaceKey(theme, keyTypeface))
                root.addView(third)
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
                            prefs.edit()
                                .putString(DiyPrefs.UNICODE_STYLE, styleName)
                                .apply()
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
            Page.CLIPBOARD -> {
                root.addView(clipboardPanel(theme, keyTypeface, prefs))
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
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        bottom.addView(key(
            if (page == Page.SYMBOLS) "ABC" else "?123",
            theme, keyTypeface, 54, 1.6f
        ) {
            page = if (page == Page.SYMBOLS) Page.LETTERS else Page.SYMBOLS
            setInputView(buildKeyboard())
        })
        bottom.addView(key(
            if (page == Page.EMOJI) "ABC" else "😀",
            theme, Typeface.DEFAULT, 54, 1.2f
        ) {
            page = if (page == Page.EMOJI) Page.LETTERS else Page.EMOJI
            setInputView(buildKeyboard())
        })
        bottom.addView(key("🌐", theme, Typeface.DEFAULT, 54, 1.2f) {
            switchKeyboard()
        })
        bottom.addView(key(
            if (page == Page.STYLES) "ABC" else "Aa",
            theme, keyTypeface, 54, 1.2f,
            highlighted = diyUnicodeStyle.isNotEmpty()
        ) {
            page = if (page == Page.STYLES) Page.LETTERS else Page.STYLES
            setInputView(buildKeyboard())
        })
        val deco = (prefs.getString(DiyPrefs.DECO_EMOJI, "") ?: "")
            .ifEmpty { theme.emoji }
        bottom.addView(key(
            deco + "  space  " + deco,
            theme, keyTypeface, 54, 3.4f
        ) { commit(" ") })
        bottom.addView(key(".", theme, keyTypeface, 54, 1f) { commit(".") })
        bottom.addView(key("⏎", theme, Typeface.DEFAULT, 54, 1.6f) {
            sendEnter()
        })
        root.addView(bottom)
        val frame = FrameLayout(this)
        frame.addView(root)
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
        return GradientDrawable(
            orientation,
            intArrayOf(
                adjusted(theme.bgStart), adjusted(theme.bgEnd),
                adjusted(theme.accent)
            )
        )
    }

    private fun displayLetter(ch: Char): String =
        if (shifted) ch.uppercaseChar().toString() else ch.toString()

    private fun keyRow(
        labels: List<String>,
        theme: ThemeItem,
        keyTypeface: Typeface,
        heightDp: Int,
        sidePaddingDp: Int = 0,
        onTap: (String) -> Unit
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            if (sidePaddingDp > 0) setPadding(dp(sidePaddingDp), 0, dp(sidePaddingDp), 0)
        }
        for (label in labels) {
            row.addView(key(label, theme, keyTypeface, heightDp, 1f) {
                onTap(label)
            })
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
        onTap: () -> Unit
    ): TextView {
        val keyColor = if (accentRow) {
            // Number row: distinct theme-accent colour, darker than letters.
            DiyPrefs.adjustBrightness(
                blend(
                    Color.parseColor(theme.accent),
                    Color.BLACK, 0.22f
                ),
                diyKbBrightness
            )
        } else {
            DiyPrefs.adjustBrightness(
                DiyPrefs.parseColorOr(diyKeyColor, Color.parseColor(theme.keyColor)),
                diyKbBrightness
            )
        }
        val radiusDp = when (diyKeyShape) {
            "Square" -> 2
            "Pill" -> 24
            "Rounded" -> 10
            else -> 9
        }
        // DIY shape (when changed from Glossy) wins; otherwise the
        // theme's own key look gives generated themes their variety.
        val look = if (diyKeyShape != "Glossy") diyKeyShape else theme.keyStyle
        val normal: GradientDrawable = when (look) {
            "Outline" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(radiusDp).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), keyColor)
            }
            "Flat", "Dark" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(radiusDp).toFloat()
                setColor(
                    if (highlighted) {
                        blend(keyColor, Color.parseColor(theme.accent), 0.45f)
                    } else {
                        keyColor
                    }
                )
            }
            "Translucent" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(radiusDp).toFloat()
                setColor(
                    Color.argb(
                        150, Color.red(keyColor), Color.green(keyColor),
                        Color.blue(keyColor)
                    )
                )
                setStroke(dp(1), blend(keyColor, Color.WHITE, 0.4f))
            }
            else -> GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    blend(keyColor, Color.WHITE, 0.55f),
                    if (highlighted) {
                        blend(keyColor, Color.parseColor(theme.accent), 0.45f)
                    } else {
                        keyColor
                    }
                )
            ).apply {
                cornerRadius = dp(radiusDp).toFloat()
                setStroke(dp(1), blend(keyColor, Color.BLACK, 0.18f))
            }
        }
        val pressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(blend(keyColor, Color.parseColor(theme.accent), 0.55f))
        }
        val states = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
        return TextView(this).apply {
            text = label
            textSize = (if (label.length > 3) 14f else 19f) * diyFontScale
            gravity = Gravity.CENTER
            typeface = keyTypeface
            setTextColor(
                if (accentRow) {
                    Color.WHITE
                } else {
                    DiyPrefs.parseColorOr(
                        diyTextColor, Color.parseColor(theme.keyTextColor)
                    )
                }
            )
            maxLines = 2
            background = states
            isClickable = true
            elevation = dp(1).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                0, dp((heightDp * diyHeightScale).toInt().coerceAtLeast(28)), weight
            ).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener { view ->
                playClickIfEnabled()
                spawnEffect(view)
                onTap()
            }
        }
    }

    private fun backspaceKey(theme: ThemeItem, keyTypeface: Typeface): TextView {
        val view = key("⌫", theme, Typeface.DEFAULT, 54, 1.5f) { deleteOne() }
        // Long-press repeat: delete on press, then keep deleting while held.
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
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

    private fun playClickIfEnabled() {
        try {
            val prefs = getSharedPreferences(
                "stylish_fonts_themes", Context.MODE_PRIVATE
            )
            if (!prefs.getBoolean("sound_animation", true)) return
            // Shared with the DIY Sounds preview so both sound identical.
            KeyboardSounds.play(this, diySound, diyVolume)
        } catch (e: Exception) {
            // Sound is optional.
        }
    }

    /** Typing effect: small emoji floats up from the pressed key. */
    private fun spawnEffect(keyView: View) {
        try {
            val emoji = DiyPrefs.effects
                .firstOrNull { it.first == diyEffect }?.second
                ?: return
            if (diyEffect == "None") return
            val frame = rootFrame ?: return
            val keyLocation = IntArray(2)
            val frameLocation = IntArray(2)
            keyView.getLocationOnScreen(keyLocation)
            frame.getLocationOnScreen(frameLocation)
            val particle = TextView(this).apply {
                text = emoji
                textSize = 20f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    leftMargin = keyLocation[0] - frameLocation[0] +
                        keyView.width / 2 - dp(12)
                    topMargin = keyLocation[1] - frameLocation[1] - dp(8)
                }
            }
            frame.addView(particle)
            particle.animate()
                .translationY(-dp(64).toFloat())
                .alpha(0f)
                .setDuration(650)
                .withEndAction {
                    try {
                        frame.removeView(particle)
                    } catch (e: Exception) {
                        // View already gone.
                    }
                }
                .start()
        } catch (e: Exception) {
            // Effects are decoration only.
        }
    }


    // ------------------------------------------------- v5 toolbar & panels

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
    ): TextView = key(label, theme, keyTypeface, 40, 1f, highlighted) { onTap() }
        .apply {
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(40)).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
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
        bar.addView(toolbarButton(
            "📋", theme, Typeface.DEFAULT,
            highlighted = page == Page.CLIPBOARD
        ) {
            page = if (page == Page.CLIPBOARD) Page.LETTERS else Page.CLIPBOARD
            setInputView(buildKeyboard())
        })
        bar.addView(toolbarButton("🗑", theme, Typeface.DEFAULT) {
            deleteWord()
        })
        // Copied-text strip: shows current clipboard, tap pastes it.
        val clipText = currentClipText()
        bar.addView(TextView(this).apply {
            text = if (clipText.isEmpty()) {
                "Copy something — it will show here"
            } else {
                clipText.replace("\n", " ")
            }
            textSize = 14f
            gravity = Gravity.CENTER_VERTICAL
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(
                DiyPrefs.parseColorOr(
                    diyTextColor, Color.parseColor(theme.keyTextColor)
                )
            )
            setPadding(dp(10), dp(6), dp(10), dp(6))
            isClickable = true
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener {
                playClickIfEnabled()
                if (clipText.isNotEmpty()) commit(clipText)
            }
        })
        bar.addView(toolbarButton(
            "✦", theme, Typeface.DEFAULT,
            highlighted = page == Page.SPECIAL
        ) {
            page = if (page == Page.SPECIAL) Page.LETTERS else Page.SPECIAL
            setInputView(buildKeyboard())
        })
        bar.addView(toolbarButton("⌂", theme, Typeface.DEFAULT) {
            try {
                val intent = Intent(this@KeyboardService, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } catch (e: Exception) {
                // App activity unavailable; stay on keyboard.
            }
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
            val history = clipHistory(prefs)
            if (history.firstOrNull() == text) return
            history.remove(text)
            history.add(0, text)
            saveClipHistory(prefs, history)
        } catch (e: Exception) {
            // Clipboard may be restricted; strip simply stays empty.
        }
    }

    private fun clipboardPanel(
        theme: ThemeItem,
        keyTypeface: Typeface,
        prefs: android.content.SharedPreferences
    ): View {
        captureClipboard(prefs)
        val history = clipHistory(prefs)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        if (history.isEmpty()) {
            panel.addView(TextView(this).apply {
                text = "Nothing copied yet.\nCopy any text and it will appear here — tap to paste."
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
            for (item in history) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                row.addView(key(
                    item.replace("\n", " ").take(60),
                    theme, Typeface.DEFAULT, 48, 1f
                ) {
                    commit(item)
                    page = Page.LETTERS
                    setInputView(buildKeyboard())
                }.apply { gravity = Gravity.CENTER_VERTICAL })
                row.addView(toolbarButton("✕", theme, Typeface.DEFAULT) {
                    val updated = clipHistory(prefs)
                    updated.remove(item)
                    saveClipHistory(prefs, updated)
                    setInputView(buildKeyboard())
                })
                panel.addView(row)
            }
            panel.addView(key(
                "Clear clipboard history", theme, keyTypeface, 44, 1f
            ) {
                saveClipHistory(prefs, emptyList())
                setInputView(buildKeyboard())
            })
        }
        return panelScroll(panel)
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
            tabsRow.addView(key(
                icon, theme, Typeface.DEFAULT, 42, 1f,
                highlighted = specialCategory == name
            ) {
                specialCategory = name
                setInputView(buildKeyboard())
            }.apply { textSize = if (icon.length > 2) 12f else 17f })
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

    private fun deleteWord() {
        try {
            val connection = currentInputConnection ?: return
            val before = connection.getTextBeforeCursor(64, 0)?.toString()
            if (before.isNullOrEmpty()) {
                deleteOne()
                return
            }
            val trimmed = before.trimEnd()
            val lastSpace = trimmed.lastIndexOf(' ')
            val count = if (lastSpace < 0) {
                before.length
            } else {
                before.length - lastSpace - 1
            }
            if (count > 0) {
                connection.deleteSurroundingText(count, 0)
            } else {
                deleteOne()
            }
        } catch (e: Exception) {
            deleteOne()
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
