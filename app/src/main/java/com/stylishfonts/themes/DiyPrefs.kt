package com.stylishfonts.themes

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

/**
 * DIY Keyboard settings (v4), shared by DiyActivity (writer, on Save)
 * and KeyboardService (reader, every time the keyboard opens).
 *
 * IMPORTANT (user constraint): defaults reproduce the v3 look exactly
 * when DIY is untouched — theme gradient background, neutral brightness,
 * theme key/text colours, 100% font size, 100% keyboard height, glossy
 * rounded keys, no typing effect, standard click sound.
 */
object DiyPrefs {
    const val FILE = "stylish_fonts_themes"

    // Background: "theme" (default, v3), "none", "gradient", "photo"
    const val BG_TYPE = "diy_bg_type"
    const val BG_COLORS = "diy_bg_colors" // "start,end,accent" hex
    const val BG_PHOTO = "diy_bg_photo" // file name inside filesDir
    const val BG_DECO = "diy_bg_deco" // scene decorations (v5 scenic backgrounds)
    const val BG_NAME = "diy_bg_name" // selected scenic background name
    const val BG_BRIGHTNESS = "diy_bg_brightness" // 0..100, 50 neutral
    const val KB_BRIGHTNESS = "diy_kb_brightness" // 0..100, 50 neutral
    const val TEXT_COLOR = "diy_text_color" // "" = theme colour
    const val KEY_COLOR = "diy_key_color" // "" = theme colour
    const val FONT_SIZE = "diy_font_size" // percent 70..140, default 100
    const val KB_HEIGHT = "diy_kb_height" // percent 75..130, default 100
    const val KEY_SHAPE = "diy_key_shape" // Glossy/Rounded/Square/Pill/Outline/Flat
    const val DECO_EMOJI = "diy_deco_emoji" // "" = theme emoji
    const val EFFECT = "diy_effect" // None/Hearts/Stars/Sparkles/Bubbles/Flowers
    const val EFFECT_SIZE = "diy_effect_size" // percent 50..200, default 100 (v8)
    const val EFFECT_STYLE = "diy_effect_style" // Fly Up/Spin Round/... (v8)
    const val EFFECT_AMOUNT = "diy_effect_amount" // 1..5 particles (v8)
    const val NUMBER_COLOR = "diy_number_color" // "" = theme colour (v8)
    const val NUMBER_STYLE = "diy_number_style" // Theme/Glossy/... (v8)
    const val SOUND = "diy_sound" // legacy single sound (pre-v8)
    const val SOUND_CHAR = "diy_sound_char" // character keys (v8)
    const val SOUND_FUNC = "diy_sound_func" // function keys (v8)
    const val VOLUME = "diy_volume" // 0..100, default 50
    const val UNICODE_STYLE = "diy_unicode_style" // "" = normal typing
    const val THEME_NAME = "diy_theme_name" // theme these DIY visuals belong to
    const val BASE_THEME_ID = "diy_base_theme_id" // v12: theme DIY starts from
    const val FONT_NAME = "diy_font_name" // v12: DIY font for base theme
    const val MY_KEYBOARDS = "my_keyboards_presets" // v17 saved DIY presets
    const val CUTE_PALETTE_V22 = "cute_palette_v22" // one-time fix
    const val BG_ASSET = "diy_bg_asset" // v24 image background asset
    const val TEXT_ONLY_KEYS = "diy_text_only_keys" // v24 hide key buttons

    /**
     * v22: phone screenshot showed a Cute Plush keyboard with a black
     * number row and white letters on washed keys — stale DIY colour
     * overrides (text/number/key) saved before the Cute palette
     * existed, still matching the theme name so apply-reset never
     * cleared them. Clear only those three colour overrides once;
     * every other DIY choice (font/shape/sound/effect) is kept, and
     * colours the user picks after v22 are never touched again.
     */
    fun migrateCutePaletteV22(prefs: SharedPreferences, category: String) {
        if (category != "Cute Plush") return
        if (prefs.getBoolean(CUTE_PALETTE_V22, false)) return
        prefs.edit()
            .putString(TEXT_COLOR, "")
            .putString(KEY_COLOR, "")
            .putString(NUMBER_COLOR, "")
            .putBoolean(CUTE_PALETTE_V22, true)
            .apply()
    }

    /**
     * Applying a theme starts from that exact theme. Clear every saved
     * DIY visual override so an older DIY background/key colour cannot
     * cover the newly applied theme in DIY or on the real keyboard.
     * Sound, effect and volume preferences are intentionally preserved.
     */
    fun resetVisualForTheme(
        editor: SharedPreferences.Editor,
        themeName: String
    ): SharedPreferences.Editor = editor
        .putString(THEME_NAME, themeName)
        .putString(BASE_THEME_ID, themeName)
        .putString(BG_TYPE, "theme")
        .putString(BG_COLORS, "")
        .putString(BG_DECO, "")
        .putString(BG_NAME, "")
        .putInt(BG_BRIGHTNESS, 50)
        .putInt(KB_BRIGHTNESS, 50)
        .putString(TEXT_COLOR, "")
        .putString(KEY_COLOR, "")
        .putInt(FONT_SIZE, 100)
        .putInt(KB_HEIGHT, 100)
        .putString(KEY_SHAPE, "Theme") // v12: theme's own key look, not always Glossy
        .putString(DECO_EMOJI, "")
        .putString(NUMBER_COLOR, "")
        .putString(NUMBER_STYLE, "Theme")
        .putString(UNICODE_STYLE, "")
        .putString(BG_ASSET, "")
        .putBoolean(TEXT_ONLY_KEYS, false)

    /** Saved DIY keyboards ("My Keyboards" folder, v17). */
    fun myKeyboards(prefs: SharedPreferences): JSONArray = try {
        JSONArray(prefs.getString(MY_KEYBOARDS, "[]") ?: "[]")
    } catch (e: Exception) {
        JSONArray()
    }

    fun saveMyKeyboard(prefs: SharedPreferences, preset: JSONObject) {
        val all = myKeyboards(prefs)
        all.put(preset)
        prefs.edit().putString(MY_KEYBOARDS, all.toString()).apply()
    }

    fun deleteMyKeyboard(prefs: SharedPreferences, index: Int) {
        val all = myKeyboards(prefs)
        if (index < 0 || index >= all.length()) return
        val kept = JSONArray()
        for (i in 0 until all.length()) {
            if (i != index) kept.put(all.getJSONObject(i))
        }
        prefs.edit().putString(MY_KEYBOARDS, kept.toString()).apply()
    }

    /** Write a saved preset back as the live keyboard, exactly. */
    fun applyMyKeyboard(
        editor: SharedPreferences.Editor,
        preset: JSONObject
    ): SharedPreferences.Editor {
        val themeName = preset.optString("theme")
        return editor
            .putString("selected_theme", themeName)
            .putString("selected_keyboard_font", preset.optString("font"))
            .putString(THEME_NAME, themeName)
            .putString(BASE_THEME_ID, themeName)
            .putString(FONT_NAME, preset.optString("font"))
            .putString(BG_TYPE, preset.optString("bgType", "theme"))
            .putString(BG_COLORS, preset.optString("bgColors"))
            .putString(BG_DECO, preset.optString("bgDeco"))
            .putString(BG_NAME, preset.optString("bgName"))
            .putString(BG_PHOTO, PHOTO_FILE)
            .putInt(BG_BRIGHTNESS, preset.optInt("bgBrightness", 50))
            .putInt(KB_BRIGHTNESS, preset.optInt("kbBrightness", 50))
            .putString(TEXT_COLOR, preset.optString("textColor"))
            .putString(KEY_COLOR, preset.optString("keyColor"))
            .putInt(FONT_SIZE, preset.optInt("fontSize", 100))
            .putInt(KB_HEIGHT, preset.optInt("kbHeight", 100))
            .putString(KEY_SHAPE, preset.optString("keyShape", "Theme"))
            .putString(DECO_EMOJI, preset.optString("decoEmoji"))
            .putString(EFFECT, preset.optString("effect", "None"))
            .putInt(EFFECT_SIZE, preset.optInt("effectSize", 100))
            .putString(EFFECT_STYLE, preset.optString("effectStyle", "Fly Up"))
            .putInt(EFFECT_AMOUNT, preset.optInt("effectAmount", 1))
            .putString(NUMBER_COLOR, preset.optString("numberColor"))
            .putString(NUMBER_STYLE, preset.optString("numberStyle", "Theme"))
            .putString(SOUND, preset.optString("soundChar", "Click"))
            .putString(SOUND_CHAR, preset.optString("soundChar", "Click"))
            .putString(SOUND_FUNC, preset.optString("soundFunc", "Click"))
            .putInt(VOLUME, preset.optInt("volume", 50))
            .putString(UNICODE_STYLE, preset.optString("unicodeStyle"))
            .putString(BG_ASSET, preset.optString("bgAsset"))
            .putBoolean(TEXT_ONLY_KEYS, preset.optBoolean("textOnlyKeys", false))
    }

    const val PHOTO_FILE = "diy_background_photo.jpg"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Brightness: 50 = unchanged, 0 = much darker, 100 = much lighter. */
    fun adjustBrightness(color: Int, value: Int): Int {
        val clamped = value.coerceIn(0, 100)
        if (clamped == 50) return color
        return if (clamped > 50) {
            blend(color, Color.WHITE, (clamped - 50) / 50f * 0.55f)
        } else {
            blend(color, Color.BLACK, (50 - clamped) / 50f * 0.55f)
        }
    }

    fun blend(color: Int, other: Int, ratio: Float): Int {
        val r = (Color.red(color) * (1 - ratio) + Color.red(other) * ratio).toInt()
        val g = (Color.green(color) * (1 - ratio) + Color.green(other) * ratio).toInt()
        val b = (Color.blue(color) * (1 - ratio) + Color.blue(other) * ratio).toInt()
        return Color.rgb(r, g, b)
    }

    fun parseColorOr(hex: String?, fallback: Int): Int {
        if (hex.isNullOrEmpty()) return fallback
        return try {
            Color.parseColor(hex)
        } catch (e: Exception) {
            fallback
        }
    }

    val gradientBackgrounds: List<Triple<String, String, String>> = listOf(
        Triple("#FCE7F3", "#F9A8D4", "#EC4899"),
        Triple("#EDE9FE", "#C4B5FD", "#8B5CF6"),
        Triple("#1E1B4B", "#7C3AED", "#EC4899"),
        Triple("#022C22", "#10B981", "#34D399"),
        Triple("#FFFBEB", "#FDE68A", "#F59E0B"),
        Triple("#ECFEFF", "#67E8F9", "#06B6D4"),
        Triple("#FFF7ED", "#FB7185", "#F97316"),
        Triple("#0F172A", "#334155", "#94A3B8"),
        Triple("#F0FDF4", "#86EFAC", "#22C55E"),
        Triple("#7F1D1D", "#DC2626", "#F59E0B"),
        Triple("#09090B", "#27272A", "#71717A"),
        Triple("#451A03", "#D97706", "#FBBF24"),
        Triple("#EFF6FF", "#93C5FD", "#3B82F6"),
        Triple("#ECFDF5", "#A7F3D0", "#34D399"),
        Triple("#FEF9C3", "#FCA5A5", "#F59E0B"),
        Triple("#FFFBEB", "#7DD3FC", "#FBBF24")
    )

    val paletteColors: List<String> = listOf(
        "", "#FFFFFF", "#111827", "#7C4DFF", "#EC4899", "#EF4444",
        "#F97316", "#F59E0B", "#22C55E", "#14B8A6", "#06B6D4",
        "#3B82F6", "#8B5CF6", "#F472B6", "#FDE68A", "#A7F3D0",
        "#BFDBFE", "#FBCFE8", "#78350F", "#4B5563"
    )

    // "Theme" = the applied theme's own key look (v12 default, so DIY
    // opens exactly like the selected theme); user can still override.
    val keyShapes: List<String> =
        listOf("Theme", "Glossy", "Plush", "Rounded", "Square", "Pill", "Outline", "Flat")

    // v5: 70 typing effects (None + 69 emoji stickers, reference-style grid).
    // Emoji chosen to render on Android 12 (no Unicode 14+ glyphs).
    val effects: List<Pair<String, String>> = listOf(
        "None" to "🚫",
        "Hearts" to "💗",
        "Pink Heart" to "💖",
        "Purple Heart" to "💜",
        "Blue Heart" to "💙",
        "Green Heart" to "💚",
        "Yellow Heart" to "💛",
        "Orange Heart" to "🧡",
        "Red Heart" to "❤️",
        "Two Hearts" to "💕",
        "Revolving Hearts" to "💞",
        "Stars" to "⭐",
        "Glowing Star" to "🌟",
        "Sparkles" to "✨",
        "Dizzy Star" to "💫",
        "Fire" to "🔥",
        "Flowers" to "🌸",
        "Hibiscus" to "🌺",
        "Sunflower" to "🌻",
        "Rose" to "🌹",
        "Tulip" to "🌷",
        "Butterfly" to "🦋",
        "Bee" to "🐝",
        "Rainbow" to "🌈",
        "Sun" to "☀️",
        "Moon" to "🌙",
        "Snow" to "❄️",
        "Water Drop" to "💧",
        "Party" to "🎉",
        "Confetti" to "🎊",
        "Balloon" to "🎈",
        "Gift" to "🎁",
        "Crown" to "👑",
        "Diamond" to "💎",
        "Strawberry" to "🍓",
        "Cherry" to "🍒",
        "Peach" to "🍑",
        "Lemon" to "🍋",
        "Watermelon" to "🍉",
        "Grapes" to "🍇",
        "Cake" to "🍰",
        "Cupcake" to "🧁",
        "Donut" to "🍩",
        "Cookie" to "🍪",
        "Coffee" to "☕",
        "Cat" to "🐱",
        "Dog" to "🐶",
        "Rabbit" to "🐰",
        "Fox" to "🦊",
        "Panda" to "🐼",
        "Unicorn" to "🦄",
        "Frog" to "🐸",
        "Music Note" to "🎵",
        "Music Notes" to "🎶",
        "Guitar" to "🎸",
        "Piano" to "🎹",
        "Rocket" to "🚀",
        "Football" to "⚽",
        "Trophy" to "🏆",
        "Football Boot" to "👟",
        "Goal Net" to "🥅",
        "Gold Medal" to "🥇",
        "Stadium" to "🏟️",
        "Game" to "🎮",
        "Camera" to "📸",
        "Hundred" to "💯",
        "Thumbs Up" to "👍",
        "Pray" to "🙏",
        "Heart Eyes" to "😍",
        "Smiling Hearts" to "🥰"
    )

    // v26: 39 typing sounds (None + 38 pleasant, no gimmicks).
    // Every option
    // previews on tap in DIY and sounds different (KeyboardSounds maps
    // each name to its own tone + length).
    val sounds: List<Pair<String, String>> = listOf(
        "None" to "🚫", "Click" to "⌨️", "Soft Pop" to "🎈",
        "Mechanical Thock" to "⌨️", "Creamy Switch" to "🍦",
        "Bubble Pop" to "💭", "Water Drop" to "💧", "Glass Tap" to "🥂",
        "Wooden Tap" to "🪵", "Soft Tap" to "☁️", "Deep Tap" to "🥁",
        "High Tap" to "🔺", "Typewriter Soft" to "⌨️", "Piano Soft" to "🎹",
        "Marimba" to "🎶", "Xylophone Soft" to "🎼", "Bell Soft" to "🔔",
        "Chime" to "🎐", "Harp Soft" to "🎻", "Flute Soft" to "🎋",
        "Guitar Soft" to "🎸", "Bird Soft" to "🐦", "Sparkle" to "✨",
        "Crystal" to "💎", "Coin Soft" to "🪙", "Camera Soft" to "📷",
        "Clock Tick" to "🕐", "Finger Snap" to "👌", "Rain Drop" to "🌧️",
        "Pebble Tap" to "🪨", "Velvet Tap" to "🧸", "Bamboo Tap" to "🎍",
        "Ceramic Tap" to "🏺", "Paper Tap" to "📄", "Dream Pop" to "🌙",
        "Coconut Knock" to "🥥", "Soft Drum Pad" to "🥁",
        "Steel Tongue Drum" to "🛸", "Cork Pop" to "🍾"
    )

    /** v8: how the typing effect moves (user: fly / spin / side...). */
    val effectStyles: List<Pair<String, String>> = listOf(
        "Fly Up" to "⬆️", "Spin Round" to "🌀", "Side Slide" to "➡️",
        "Bounce" to "🏀", "Burst" to "💥"
    )

    /** v8: number-row key look choices ("Theme" = theme's own look). */
    val numberStyles: List<String> = listOf(
        "Theme", "Glossy", "Plush", "Rounded", "Square", "Pill",
        "Outline", "Flat"
    )

    val decoEmojis: List<String> = listOf(
        "", "💜", "💗", "⭐", "✨", "🌸", "🦋", "🐱", "🔥", "🌈", "👑", "🎮"
    )

    // v24: 20 real image backgrounds (user-approved sample styles),
    // assets bg_01.webp .. bg_20.webp, original generated scenes.
    val imageBackgrounds: List<Pair<String, String>> = listOf(
        "Pink Sakura" to "bg_01.webp", "Cozy Cafe" to "bg_02.webp",
        "Beach Palm" to "bg_03.webp", "Lavender Field" to "bg_04.webp",
        "Christmas Village" to "bg_05.webp", "Candy Land" to "bg_06.webp",
        "Unicorn Rainbow" to "bg_07.webp", "Kawaii Cats" to "bg_08.webp",
        "Strawberry" to "bg_09.webp", "Pink Marble" to "bg_10.webp",
        "Sunset Lake" to "bg_11.webp", "Northern Lights" to "bg_12.webp",
        "Autumn Forest" to "bg_13.webp", "Tropical Leaves" to "bg_14.webp",
        "Pastel Bokeh" to "bg_15.webp", "Glitter Gold" to "bg_16.webp",
        "Watercolor Flowers" to "bg_17.webp", "Cute Bears" to "bg_18.webp",
        "Ocean Boat" to "bg_19.webp", "Galaxy Castle" to "bg_20.webp"
    )


    // v27: 20 plush/cotton fur backgrounds (user-approved sample),
    // assets plushbg_01.webp .. plushbg_20.webp, fur-texture images.
    val plushBackgrounds: List<Pair<String, String>> = listOf(
        "Plush Pink" to "plushbg_01.webp",
        "Plush Baby Pink" to "plushbg_02.webp",
        "Plush Hot Pink" to "plushbg_03.webp",
        "Plush Cream" to "plushbg_04.webp",
        "Plush Mint" to "plushbg_05.webp",
        "Plush Sky Blue" to "plushbg_06.webp",
        "Plush Lavender" to "plushbg_07.webp",
        "Plush Red" to "plushbg_08.webp",
        "Plush Deep Green" to "plushbg_09.webp",
        "Plush Navy" to "plushbg_10.webp",
        "Plush Peach" to "plushbg_11.webp",
        "Plush White" to "plushbg_12.webp",
        "Plush Rose" to "plushbg_13.webp",
        "Plush Coral" to "plushbg_14.webp",
        "Plush Turquoise" to "plushbg_15.webp",
        "Plush Purple" to "plushbg_16.webp",
        "Plush Chocolate" to "plushbg_17.webp",
        "Plush Grey" to "plushbg_18.webp",
        "Plush Yellow" to "plushbg_19.webp",
        "Plush Black" to "plushbg_20.webp"
    )

    // ------------------------------------------------ v5 scenic backgrounds
    // Reference DIY Backgrounds has many image backgrounds in categories.
    // Ours are original generated scenes: layered gradient + emoji
    // decorations per category (no copied/IP artwork). 12 categories x 11
    // = 132 scenes, deterministic colours from each category's base hue.
    data class BgScene(
        val name: String,
        val category: String,
        val colors: Triple<String, String, String>,
        val decorations: String
    )

    private data class SceneCat(
        val name: String,
        val hue: Float,
        val saturation: Float,
        val value: Float,
        val decos: List<String>
    )

    private val sceneCats: List<SceneCat> = listOf(
        SceneCat("Hot", 330f, 0.55f, 0.98f, listOf("🔥 ✨ 💗", "⭐ 💜 ✨", "💎 🌸 ✨")),
        SceneCat("Holiday", 150f, 0.5f, 0.9f, listOf("🎄 ⭐ 🔔", "🎁 ❄️ ✨", "🕯️ 🌟 🎀")),
        SceneCat("Color", 265f, 0.6f, 0.95f, listOf("🌈 ✨ 🎨", "💜 💗 💙", "⭐ 🌈 💫")),
        SceneCat("Christmas", 355f, 0.65f, 0.85f, listOf("🎄 🎅 ⭐", "❄️ 🔔 🎄", "🎁 🌟 ❄️")),
        SceneCat("Anime", 300f, 0.45f, 0.98f, listOf("🌸 ✨ 🦋", "💗 🌙 ⭐", "🌸 💜 ✨")),
        SceneCat("Cute", 340f, 0.4f, 1f, listOf("🐱 💗 🌸", "🐰 🎀 ✨", "🧁 🍓 💗")),
        SceneCat("Cartoon", 45f, 0.65f, 1f, listOf("🎈 🌈 ⭐", "🍭 🎉 ✨", "🐸 🌻 🎈")),
        SceneCat("Aesthetic", 35f, 0.3f, 0.97f, listOf("🌿 🤍 ✨", "☕ 🌸 🍂", "🦢 🌙 ✨")),
        SceneCat("Space", 250f, 0.7f, 0.55f, listOf("🚀 ⭐ 🌙", "🪐 ✨ 💫", "🌌 ⭐ 🚀")),
        SceneCat("Neon", 285f, 0.85f, 0.7f, listOf("💜 ⚡ ✨", "🌃 💗 ⚡", "✨ 🔮 💜")),
        SceneCat("Nature", 120f, 0.5f, 0.9f, listOf("🌿 🌸 🦋", "🌻 🐝 ☀️", "🍃 🌈 🌷")),
        SceneCat("Ocean", 200f, 0.6f, 0.92f, listOf("🌊 🐚 ✨", "🐠 💙 🌊", "🌅 🌊 🐬"))
    )

    private val sceneVariantNames: List<String> = listOf(
        "Dream", "Glow", "Sky", "Bloom", "Wave", "Star", "Mist",
        "Shine", "Cloud", "Magic", "Light"
    )

    private fun hsvHex(hue: Float, saturation: Float, value: Float): String {
        val color = Color.HSVToColor(
            floatArrayOf(
                ((hue % 360f) + 360f) % 360f,
                saturation.coerceIn(0f, 1f),
                value.coerceIn(0f, 1f)
            )
        )
        return String.format("#%06X", 0xFFFFFF and color)
    }

    val bgCategories: List<String> =
        listOf("All") + sceneCats.map { it.name }

    // v24: 5 spread variants per category (60) instead of 11 hue
    // shifts (132) — user: old backgrounds all looked the same.
    val scenicBackgrounds: List<BgScene> = sceneCats.flatMap { cat ->
        listOf(0, 2, 5, 7, 10).map { i ->
            val hueShift = (i - 5) * 9f
            val lightFirst = i % 3 != 2
            val start = hsvHex(
                cat.hue + hueShift,
                cat.saturation * if (lightFirst) 0.35f else 0.9f,
                if (lightFirst) 1f else cat.value * 0.75f
            )
            val mid = hsvHex(cat.hue + hueShift + 18f, cat.saturation, cat.value)
            val end = hsvHex(
                cat.hue + hueShift + 42f,
                (cat.saturation + 0.15f).coerceAtMost(1f),
                cat.value * 0.82f
            )
            BgScene(
                name = cat.name + " " + sceneVariantNames[i],
                category = cat.name,
                colors = Triple(start, mid, end),
                decorations = cat.decos[i % cat.decos.size]
            )
        }
    }
}
