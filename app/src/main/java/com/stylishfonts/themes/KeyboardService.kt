package com.stylishfonts.themes

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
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
import android.widget.LinearLayout
import android.widget.TextView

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

    private enum class Page { LETTERS, SYMBOLS, EMOJI }

    private var page: Page = Page.LETTERS
    private var shifted: Boolean = false
    private val handler = Handler(Looper.getMainLooper())
    private var repeatDelete: Runnable? = null
    private val typefaceCache = HashMap<Int, Typeface>()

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
        super.onDestroy()
    }

    // ------------------------------------------------------------ Building

    private fun buildKeyboard(): View {
        val prefs = getSharedPreferences("stylish_fonts_themes", Context.MODE_PRIVATE)
        val theme = Themes.byName(prefs.getString("selected_theme", null))
        val fontName = prefs.getString("selected_keyboard_font", null) ?: theme.font
        val keyTypeface = typefaceFor(fontName)
        val language = prefs.getString("language", "English") ?: "English"
        val numberRow = prefs.getBoolean("number_row", false)

        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.parseColor(theme.bgStart),
                Color.parseColor(theme.bgEnd),
                Color.parseColor(theme.accent)
            )
        )
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(6), dp(4), dp(6), dp(8))
        }
        // Theme decoration strip.
        root.addView(TextView(this).apply {
            text = theme.decorations
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(2))
        })

        when (page) {
            Page.LETTERS -> {
                if (numberRow) {
                    root.addView(keyRow(
                        "1234567890".map { it.toString() }, theme, keyTypeface, 44
                    ) { commit(it) })
                }
                val rows = when (language) {
                    "German" -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
                    "French" -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
                    else -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
                }
                root.addView(keyRow(
                    rows[0].map { displayLetter(it) }, theme, keyTypeface, 54
                ) { commit(it) })
                root.addView(keyRow(
                    rows[1].map { displayLetter(it) }, theme, keyTypeface, 54,
                    sidePaddingDp = if (rows[1].length < 10) 14 else 2
                ) { commit(it) })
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
                        commit(label)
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
            theme.emoji + "  space  " + theme.emoji,
            theme, keyTypeface, 54, 4.2f
        ) { commit(" ") })
        bottom.addView(key(".", theme, keyTypeface, 54, 1f) { commit(".") })
        bottom.addView(key("⏎", theme, Typeface.DEFAULT, 54, 1.6f) {
            sendEnter()
        })
        root.addView(bottom)
        return root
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
        onTap: () -> Unit
    ): TextView {
        val keyColor = Color.parseColor(theme.keyColor)
        val normal = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                blend(keyColor, Color.WHITE, 0.55f),
                if (highlighted) blend(keyColor, Color.parseColor(theme.accent), 0.45f)
                else keyColor
            )
        ).apply {
            cornerRadius = dp(9).toFloat()
            setStroke(dp(1), blend(keyColor, Color.BLACK, 0.18f))
        }
        val pressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(9).toFloat()
            setColor(blend(keyColor, Color.parseColor(theme.accent), 0.55f))
        }
        val states = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
        return TextView(this).apply {
            text = label
            textSize = if (label.length > 3) 14f else 19f
            gravity = Gravity.CENTER
            typeface = keyTypeface
            setTextColor(Color.parseColor(theme.keyTextColor))
            background = states
            isClickable = true
            elevation = dp(1).toFloat()
            layoutParams = LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener {
                playClickIfEnabled()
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

    private fun commit(text: String) {
        try {
            currentInputConnection?.commitText(text, 1)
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
            if (prefs.getBoolean("sound_animation", true)) {
                val audio = getSystemService(Context.AUDIO_SERVICE)
                    as? AudioManager
                audio?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
            }
        } catch (e: Exception) {
            // Sound is optional.
        }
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
}
