package com.stylishfonts.themes

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Stylish Fonts & Themes — Phase 1 v4.
 *
 * Design (from the user's reference videos, original implementation):
 * light lavender background, purple primary, pink-purple gradients,
 * top bar with centred title + Premium pill, bottom navigation with
 * Themes / Fonts / Mine / Settings.
 *
 * Single-activity app with programmatic UI and zero third-party
 * dependencies. No permissions, no ads, no analytics, no network.
 * v3 adds the real keyboard (KeyboardService IME): applied themes
 * and fonts show on it in every app once the user enables it.
 */
class MainActivity : Activity() {

    private enum class Tab(val label: String, val icon: String) {
        THEMES("Themes", "🎨"),
        FONTS("Fonts", "Aa"),
        MINE("Mine", "💜"),
        SETTINGS("Settings", "⚙️")
    }

    // ------------------------------------------------------------- Colors
    private val darkMode: Boolean
        get() = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private val colorBg: Int
        get() = if (darkMode) Color.parseColor("#171126") else Color.parseColor("#F5F1FF")
    private val colorCard: Int
        get() = if (darkMode) Color.parseColor("#241A3E") else Color.WHITE
    private val colorCardLavender: Int
        get() = if (darkMode) Color.parseColor("#2C2050") else Color.parseColor("#EDE7FF")
    private val colorText: Int
        get() = if (darkMode) Color.parseColor("#F5F0FF") else Color.parseColor("#241536")
    private val colorMuted: Int
        get() = if (darkMode) Color.parseColor("#B9AED6") else Color.parseColor("#7A6FA0")
    private val colorBar: Int
        get() = if (darkMode) Color.parseColor("#1E1535") else Color.WHITE
    private val colorAccent: Int = Color.parseColor("#7C4DFF")
    private val colorAccent2: Int = Color.parseColor("#EC4899")
    private val colorGold: Int = Color.parseColor("#F59E0B")

    // -------------------------------------------------------------- State
    private lateinit var prefs: SharedPreferences
    private lateinit var titleView: TextView
    private lateinit var promoBanner: LinearLayout
    private lateinit var bottomNav: LinearLayout
    private lateinit var contentLayout: LinearLayout
    private lateinit var scrollView: ScrollView
    private var fontsGrid: LinearLayout? = null
    private var themesGrid: LinearLayout? = null
    private var themeSearchText: String = ""
    private var themesShown: Int = 24
    private var pendingThemesRefresh: Runnable? = null
    private var templatesLayout: LinearLayout? = null

    private var currentTab: Tab = Tab.THEMES
    private var inputText: String = ""
    private var searchText: String = ""
    private var testText: String = ""
    private var themeCategory: String = "All"
    private var fontCategory: String = "All"
    private var heroIndex: Int = 0

    private val handler = Handler(Looper.getMainLooper())
    private var pendingFontsRefresh: Runnable? = null
    private var pendingTemplatesRefresh: Runnable? = null

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    // ------------------------------------------------------- Keyboard fonts
    private val typefaceCache = HashMap<Int, Typeface>()

    /** Bundled keyboard font by display name; never crashes the UI. */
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

    private fun selectedKeyboardFontName(): String {
        val theme = Themes.byName(prefs.getString("selected_theme", null))
        return if (
            prefs.getString(DiyPrefs.THEME_NAME, null) == theme.name
        ) {
            prefs.getString("selected_keyboard_font", null) ?: theme.font
        } else {
            theme.font
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("stylish_fonts_themes", Context.MODE_PRIVATE)

        if (savedInstanceState != null) {
            inputText = savedInstanceState.getString("input_text") ?: ""
            testText = savedInstanceState.getString("test_text") ?: ""
            searchText = savedInstanceState.getString("search_text") ?: ""
            val savedThemeCategory = savedInstanceState.getString("theme_category")
            if (savedThemeCategory != null &&
                Themes.categories.any { it.first == savedThemeCategory }
            ) {
                themeCategory = savedThemeCategory
            }
            val savedFontCategory = savedInstanceState.getString("font_category")
            if (savedFontCategory != null && savedFontCategory in fontCategories) {
                fontCategory = savedFontCategory
            }
            heroIndex = savedInstanceState.getInt("hero_index", 0)
            val savedTab = savedInstanceState.getString("tab")
            if (savedTab != null) {
                currentTab = try {
                    Tab.valueOf(savedTab)
                } catch (e: IllegalArgumentException) {
                    Tab.THEMES
                }
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(colorBg)
        }
        root.addView(buildTopBar())

        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            isFillViewport = true
        }
        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(24))
        }
        scrollView.addView(contentLayout)
        root.addView(scrollView)

        promoBanner = buildPromoBanner()
        root.addView(promoBanner)

        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(colorBar)
            setPadding(dp(8), dp(6), dp(8), dp(8))
            elevation = dp(6).toFloat()
        }
        root.addView(bottomNav)

        // Android 15+ (targetSdk 36) is edge-to-edge: keep the top bar
        // below the status bar and the bottom nav above the gesture bar.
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
        refreshChrome()
        refreshContent()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("input_text", inputText)
        outState.putString("test_text", testText)
        outState.putString("search_text", searchText)
        outState.putString("theme_category", themeCategory)
        outState.putString("font_category", fontCategory)
        outState.putInt("hero_index", heroIndex)
        outState.putString("tab", currentTab.name)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    // ------------------------------------------------------- Top / bottom

    private fun buildTopBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(colorBar)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            elevation = dp(2).toFloat()
        }
        // Our own "A✦" mark in a gradient rounded box.
        bar.addView(TextView(this).apply {
            text = "A✦"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = gradientBg(intArrayOf(colorAccent, colorAccent2), 12)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
        })
        titleView = TextView(this).apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        bar.addView(titleView)
        bar.addView(TextView(this).apply {
            text = "👑 Premium"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = gradientBg(
                intArrayOf(Color.parseColor("#F59E0B"), Color.parseColor("#EC4899")), 20
            )
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setOnClickListener { showPremiumDialog() }
        })
        return bar
    }

    private fun buildPromoBanner(): LinearLayout {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradientBg(intArrayOf(colorAccent2, colorAccent), 0)
            setPadding(dp(16), dp(10), dp(8), dp(10))
        }
        banner.addView(TextView(this).apply {
            text = "👑 Premium coming soon — all styles & themes, no ads"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
            setOnClickListener { showPremiumDialog() }
        })
        banner.addView(TextView(this).apply {
            text = "✕"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(4), dp(10), dp(4))
            setOnClickListener {
                prefs.edit().putBoolean("promo_dismissed_v2", true).apply()
                promoBanner.visibility = View.GONE
            }
        })
        return banner
    }

    private fun refreshChrome() {
        titleView.text = currentTab.label
        promoBanner.visibility =
            if (prefs.getBoolean("promo_dismissed_v2", false)) View.GONE else View.VISIBLE
        bottomNav.removeAllViews()
        for (tab in Tab.entries) {
            val selected = tab == currentTab
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(4))
                background = if (selected) roundedBg(colorCardLavender, 16) else null
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
                setOnClickListener {
                    if (currentTab != tab) {
                        currentTab = tab
                        refreshChrome()
                        refreshContent()
                        scrollView.scrollTo(0, 0)
                    }
                }
            }
            item.addView(TextView(this).apply {
                text = tab.icon
                textSize = 19f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (selected) colorAccent else colorMuted)
            })
            item.addView(TextView(this).apply {
                text = tab.label
                textSize = 12f
                gravity = Gravity.CENTER
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) colorAccent else colorMuted)
            })
            bottomNav.addView(item)
        }
    }

    private fun refreshContent() {
        fontsGrid = null
        themesGrid = null
        templatesLayout = null
        contentLayout.removeAllViews()
        when (currentTab) {
            Tab.THEMES -> buildThemesTab()
            Tab.FONTS -> buildFontsTab()
            Tab.MINE -> buildMineTab()
            Tab.SETTINGS -> buildSettingsTab()
        }
    }

    // ------------------------------------------------------------- Themes

    private val heroPromos: List<Triple<String, String, String>> = listOf(
        Triple("🎄 Christmas Themes are here", "Festive keyboards for the holidays", "Christmas"),
        Triple("🐱 Cute Themes you will love", "Pastel keyboards with sweet emoji", "Cute"),
        Triple("💜 Neon Nights Collection", "Glow-up your keyboard after dark", "Neon")
    )

    private fun buildThemesTab() {
        // Hero banner (tap to see the next promo / jump to its category).
        val (heroTitle, heroSub, heroCategory) = heroPromos[heroIndex % heroPromos.size]
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(14))
            background = gradientBg(
                intArrayOf(colorAccent, colorAccent2), 20
            )
            elevation = dp(3).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
            setOnClickListener {
                themeCategory = heroCategory
                heroIndex++
                themesShown = 24
                refreshContent()
            }
        }
        hero.addView(TextView(this).apply {
            text = heroTitle
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        hero.addView(TextView(this).apply {
            text = heroSub
            textSize = 14f
            setTextColor(Color.parseColor("#F3E8FF"))
            setPadding(0, dp(3), 0, dp(10))
        })
        val heroTheme = Themes.allThemes.firstOrNull { it.category == heroCategory }
            ?: Themes.allThemes.first()
        hero.addView(keyboardPreview(heroTheme, keyTextSize = 9f, keyHeightDp = 24))
        hero.addView(TextView(this).apply {
            text = heroPromos.indices.joinToString(" ") {
                if (it == heroIndex % heroPromos.size) "●" else "○"
            }
            textSize = 11f
            setTextColor(Color.WHITE)
        })
        contentLayout.addView(hero)

        contentLayout.addView(chipRow(
            Themes.categories.map { it.second },
            Themes.categories.first { it.first == themeCategory }.second
        ) { label ->
            themeCategory = Themes.categories.first { it.second == label }.first
            themesShown = 24
            refreshContent()
        })

        // DIY Keyboard entry (v4): backgrounds, colours, sizes, effects.
        contentLayout.addView(Button(this).apply {
            text = "🎨 Customize Keyboard — make your own keyboard"
            textSize = 16f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = gradientBg(intArrayOf(colorAccent, colorAccent2), 16)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            setOnClickListener { openDiy() }
        })

        val themeSearch = EditText(this).apply {
            hint = "🔍 Search ${Themes.allThemes.size} themes (pink, neon, cute…)"
            filters = arrayOf(InputFilter.LengthFilter(60))
            textSize = 15f
            setTextColor(colorText)
            setHintTextColor(colorMuted)
            inputType = InputType.TYPE_CLASS_TEXT
            background = roundedBg(colorCardLavender, 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
            if (themeSearchText.isNotEmpty()) {
                setText(themeSearchText)
                setSelection(themeSearchText.length)
            }
        }
        themeSearch.addTextChangedListener(simpleWatcher { text ->
            themeSearchText = text
            themesShown = 24
            pendingThemesRefresh?.let { handler.removeCallbacks(it) }
            val runnable = Runnable { updateThemesGrid() }
            pendingThemesRefresh = runnable
            handler.postDelayed(runnable, 200)
        })
        contentLayout.addView(themeSearch)

        themesGrid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentLayout.addView(themesGrid)
        updateThemesGrid()

        contentLayout.addView(emptyText(
            "Tap a theme, then Apply — it sets on your keyboard in " +
                "every app. First time? Enable our keyboard in Settings."
        ))
    }


    /** Batched theme grid (450 themes): renders 24 at a time so the
     *  tab stays smooth; Load more appends the next batch. */
    private fun updateThemesGrid() {
        val grid = themesGrid ?: return
        grid.removeAllViews()
        val query = themeSearchText.trim().lowercase()
        val themes = Themes.allThemes.filter { theme ->
            (themeCategory == "All" || theme.category == themeCategory) &&
                (query.isEmpty() || theme.name.lowercase().contains(query) ||
                    theme.category.lowercase().contains(query))
        }
        grid.addView(sectionTitle(
            "${themes.size} themes" +
                if (themeCategory == "All") "" else " • $themeCategory"
        ))
        if (themes.isEmpty()) {
            grid.addView(emptyText(
                "No theme found for \"$query\". Try: pink, neon, cute, space."
            ))
            return
        }
        addTwoColumnRowsTo(grid, themes.take(themesShown).map { themeCard(it) })
        if (themesShown < themes.size) {
            grid.addView(Button(this).apply {
                text = "Load more themes (${themes.size - themesShown} more)"
                textSize = 15f
                isAllCaps = false
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                background = gradientBg(intArrayOf(colorAccent, colorAccent2), 14)
                setPadding(dp(16), dp(10), dp(16), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(4); bottomMargin = dp(8) }
                setOnClickListener {
                    themesShown += 24
                    updateThemesGrid()
                }
            })
        }
    }

    private fun openDiy(themeName: String = selectedThemeName()) {
        try {
            // v23: pass the exact theme explicitly; Customize must
            // open on THIS theme, never a stale/previous one.
            startActivity(
                Intent(this, DiyActivity::class.java)
                    .putExtra(DiyActivity.EXTRA_THEME, themeName)
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Customize Keyboard could not open.", Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun themeCard(theme: ThemeItem): View {
        val selected = selectedThemeName() == theme.name
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = roundedBg(
                colorCard, 16,
                strokeColor = if (selected) colorAccent else null,
                strokeWidthDp = if (selected) 2 else 1
            )
            elevation = dp(3).toFloat()
            setOnClickListener {
                // v13: tapping a card SELECTS the theme (user expects
                // select -> DIY shows same theme). Apply + reset DIY
                // visuals first, then show preview dialog.
                applyThemeSelection(theme)
                refreshContent()
                showThemeDialog(theme)
            }
        }
        // v8: wider, shorter, keyboard-shaped preview (user: tall
        // cards did not look like a keyboard). Same height for all.
        val previewFrame = FrameLayout(this)
        // v10 Fancy: baked preview image, exactly like the approved
        // mock samples (no live key overlay). Others: live preview.
        previewFrame.addView(
            bakedFancyPreview(theme)
                ?: keyboardPreview(theme, keyTextSize = 7.5f, keyHeightDp = 15)
        )
        if (selected) {
            previewFrame.addView(TextView(this).apply {
                text = "✓"
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = roundedBg(colorAccent, 14)
                layoutParams = FrameLayout.LayoutParams(dp(28), dp(28)).apply {
                    gravity = Gravity.TOP or Gravity.END
                    setMargins(0, dp(6), dp(6), 0)
                }
            })
        }
        card.addView(previewFrame)

        val nameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        nameRow.addView(TextView(this).apply {
            text = theme.emoji + " " + theme.name
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })
        nameRow.addView(TextView(this).apply {
            text = if (isFavouriteTheme(theme.name)) "★" else "☆"
            textSize = 17f
            setTextColor(colorGold)
            setPadding(dp(6), 0, dp(2), 0)
            setOnClickListener { toggleFavouriteTheme(theme.name) }
        })
        card.addView(nameRow)

        card.addView(TextView(this).apply {
            // Premium gating disabled for the test period (user,
            // 2026-12-12): every theme is free to apply. The premium
            // flag stays in data for later re-enable.
            text = if (selected) "✓ Selected" else "Free"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(
                if (selected) Color.WHITE else Color.parseColor("#166534")
            )
            background = roundedBg(
                if (selected) colorAccent else Color.parseColor("#DCFCE7"), 12
            )
            setPadding(dp(10), dp(3), dp(10), dp(3))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        })
        return card
    }

    /**
     * v10 Fancy Keyboard preview: the keyboard is baked into the
     * preview image (assets/fancy_preview_XX.webp, same composition
     * as the user-approved mock samples: plush background, big cream
     * rounded keys, alternating pastel, distinct number row), shown
     * full-bleed at its wide 900x560 keyboard aspect. Null (missing
     * asset) falls back to the live keyboardPreview.
     */
    private fun bakedFancyPreview(theme: ThemeItem): View? {
        // v31: baked cards show old coloured keys; live preview
        // (white keys on coloured fur) must match IME/Customize.
        if (PlushImages.isPlushTheme(theme)) return null
        if (theme.imageAsset.isEmpty()) return null
        val bitmap = PlushImages.bitmap(
            this, PlushImages.previewAsset(theme.imageAsset), maxWidth = 900
        ) ?: return null
        return ImageView(this).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_XY
            adjustViewBounds = true
            contentDescription = theme.name + " keyboard preview"
            elevation = dp(2).toFloat()
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(
                        0, 0, view.width, view.height, dp(22).toFloat()
                    )
                }
            }
            clipToOutline = true
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    /**
     * Mini keyboard drawn in code (original art): rich 3-stop gradient,
     * emoji decorations scattered over it, glossy rounded key pills,
     * a number row on top in this theme's own distinct colour (v6,
     * like the reference app), QWERTY rows and a spacebar bottom row.
     * Used by grid cards, hero, big preview dialog and Mine.
     */
    private fun keyboardPreview(
        theme: ThemeItem,
        keyTextSize: Float,
        keyHeightDp: Int
    ): View {
        val bg = GradientDrawable(
            when (theme.gradientDir % 4) {
                1 -> GradientDrawable.Orientation.LEFT_RIGHT
                2 -> GradientDrawable.Orientation.BOTTOM_TOP
                3 -> GradientDrawable.Orientation.BL_TR
                else -> GradientDrawable.Orientation.TL_BR
            },
            intArrayOf(
                Color.parseColor(theme.bgStart),
                Color.parseColor(theme.bgEnd),
                Color.parseColor(theme.accent)
            )
        ).apply {
            cornerRadius = dp(if (theme.keyStyle == "Plush") 22 else 16).toFloat()
        }

        val plushImage = theme.imageAsset.isNotEmpty()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // v9 Fancy: real plush image background (fallback gradient).
            background = PlushImages.drawable(
                this@MainActivity, PlushImages.furBackgroundAsset(theme), dp(22).toFloat() // v30 fur bg
            ) ?: bg
            setPadding(dp(14), dp(10), dp(14), dp(12)) // v31 wide fur border
            elevation = dp(2).toFloat()
        }
        // Decoration strip on top (theme emoji art). Skipped for plush
        // image themes — the image already carries the decorations.
        if (!plushImage) box.addView(TextView(this).apply {
            text = theme.decorations
            textSize = keyTextSize + 3f
            gravity = Gravity.CENTER
            includeFontPadding = false
            setPadding(0, 0, 0, dp(2))
        })
        val keyTypeface = typefaceFor(theme.font)
        // Number row 1-0 on top, this theme's own colour (v6) — the
        // same colour the real keyboard uses for this theme.
        val numRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        for ((digitIndex, digit) in "1234567890".withIndex()) {
            numRow.addView(keyView(
                digit.toString(), theme, keyTextSize + 1f,
                (keyHeightDp * 0.8f).toInt().coerceAtLeast(14), 1f,
                keyTypeface, accentRow = true, keyIndex = digitIndex
            ))
        }
        box.addView(numRow)
        val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        for ((rowIndex, row) in rows.withIndex()) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            for ((chIndex, ch) in row.withIndex()) {
                rowLayout.addView(keyView(
                    ch.toString(), theme, keyTextSize, keyHeightDp, 1f,
                    keyTypeface, keyIndex = chIndex, rowIndex = rowIndex + 1
                ))
            }
            box.addView(rowLayout)
        }
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        bottomRow.addView(keyView(
            "123", theme, keyTextSize, keyHeightDp, 1.5f, keyTypeface
        ))
        bottomRow.addView(keyView(
            theme.emoji + "  space  " + theme.emoji,
            theme, keyTextSize + 1f, keyHeightDp, 4f, keyTypeface
        ))
        bottomRow.addView(keyView(
            "⌫", theme, keyTextSize, keyHeightDp, 1.5f, keyTypeface
        ))
        box.addView(bottomRow)

        // Scatter a few decorations over the corners for a rich look.
        val frame = FrameLayout(this)
        frame.addView(box)
        val decoItems = theme.decorations.split(" ").filter { it.isNotEmpty() }
        val gravities = listOf(
            Gravity.TOP or Gravity.START,
            Gravity.TOP or Gravity.END,
            Gravity.BOTTOM or Gravity.START,
            Gravity.BOTTOM or Gravity.END
        )
        // Mascot emoji only for non-image themes; v9 plush images
        // already have the mascot peeking from the corner.
        // v22: no scene-crop overlay in preview (crops contained
        // keys/letters); baked card already shows the mascot.
        if (!plushImage && theme.mascot.isNotEmpty()) {
            frame.addView(TextView(this).apply {
                text = theme.mascot
                textSize = keyTextSize + 15f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    setMargins(0, 0, dp(2), 0)
                }
            })
        }
        for ((index, cornerGravity) in gravities.withIndex()) {
            if (plushImage || decoItems.isEmpty()) break
            frame.addView(TextView(this).apply {
                text = decoItems[index % decoItems.size]
                textSize = keyTextSize + 5f
                alpha = 0.85f
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = cornerGravity
                    setMargins(dp(4), dp(2), dp(4), dp(2))
                }
            })
        }
        return frame
    }

    /** Glossy key pill: light-top gradient, soft border, rounded corners. */
    private fun keyView(
        label: String,
        theme: ThemeItem,
        textSize: Float,
        heightDp: Int,
        weight: Float,
        keyTypeface: Typeface,
        accentRow: Boolean = false,
        keyIndex: Int = 0,
        rowIndex: Int = 0
    ): TextView {
        val plush = theme.keyStyle == "Plush"
        // v11 Fancy: red accent char keys (W, G).
        val fancyRed = false && theme.category == "Fancy Keyboard" // v30 single && !accentRow &&
            (label == "W" || label == "G")
        val cuteAccent = false && theme.category == "Cute Plush" // v30 single && !accentRow &&
            (label == "W" || label == "G")
        val keyColor = if (PlushImages.isPlushTheme(theme)) {
            PlushImages.singleKeyColor(theme) // v30 all same incl number
        } else if (fancyRed) {
            Color.parseColor("#C61E2D")
        } else if (cuteAccent) {
            PlushImages.cuteAccentColor(theme)
        } else if (accentRow) {
            Color.parseColor(Themes.numberRowColorHex(theme))
        } else if (theme.category == "Cute Plush") {
            PlushImages.cuteKeyColor(theme, keyIndex, rowIndex)
        } else if (plush && (keyIndex + rowIndex) % 3 == 0 &&
            theme.altKeyColor.isNotEmpty()
        ) {
            // v9 plush: cream keys with alternating pastel accent keys.
            Color.parseColor(theme.altKeyColor)
        } else {
            Color.parseColor(theme.keyColor)
        }
        val gloss: GradientDrawable = when (if (accentRow) "Glossy" else theme.keyStyle) {
            "Outline" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), keyColor)
            }
            "Flat", "Dark" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(keyColor)
                setStroke(dp(1), blend(keyColor, Color.BLACK, 0.12f))
            }
            "Translucent" -> GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(
                    Color.argb(
                        150, Color.red(keyColor), Color.green(keyColor),
                        Color.blue(keyColor)
                    )
                )
                setStroke(dp(1), blend(keyColor, Color.WHITE, 0.4f))
            }
            "Plush" -> GradientDrawable(
                // Puffy felt key: soft light top, big radius, dashed
                // stitch border in the theme accent colour.
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(blend(keyColor, Color.WHITE, 0.35f), keyColor)
            ).apply {
                cornerRadius = dp(6).toFloat() // v14 square puffy
                setStroke(
                    dp(2), blend(Color.parseColor(theme.accent), Color.WHITE, 0.25f),
                    dp(4).toFloat(), dp(3).toFloat()
                )
            }
            else -> GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(blend(keyColor, Color.WHITE, 0.55f), keyColor)
            ).apply {
                cornerRadius = dp(8).toFloat()
                setStroke(dp(1), blend(keyColor, Color.BLACK, 0.18f))
            }
        }
        // v9: no tiny decoration inside preview keys — it clipped
        // letters to "W.."/"S.." in the v8 grid. Letter only, full.
        return TextView(this).apply {
            text = label
            this.textSize = textSize
            setLineSpacing(0f, 0.85f)
            includeFontPadding = false
            gravity = Gravity.CENTER
            typeface = keyTypeface
            setTextColor(
                if (PlushImages.isPlushTheme(theme)) {
                    PlushImages.DARK_LETTER // v31 dark on white keys
                } else if (fancyRed) {
                    Color.WHITE
                } else if (cuteAccent) {
                    Color.parseColor("#3A2430")
                } else if (accentRow) {
                    Color.parseColor(Themes.numberRowTextColorHex(theme))
                } else {
                    Color.parseColor(theme.keyTextColor)
                }
            )
            background = if (PlushImages.isPlushTheme(theme)) // v31 thick white
                PlushImages.plushKey(keyColor, Color.parseColor(theme.accent),
                    dp(9).toFloat())
            else gloss
            maxLines = 1
            ellipsize = null
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
                setMargins(dp(3), dp(3), dp(3), dp(3)) // v31 wide fur gaps
            }
        }
    }

    private fun blend(color: Int, other: Int, ratio: Float): Int {
        val r = (Color.red(color) * (1 - ratio) + Color.red(other) * ratio).toInt()
        val g = (Color.green(color) * (1 - ratio) + Color.green(other) * ratio).toInt()
        val b = (Color.blue(color) * (1 - ratio) + Color.blue(other) * ratio).toInt()
        return Color.rgb(r, g, b)
    }

    /** Select/apply a theme and reset DIY visuals to it exactly. */
    private fun applyThemeSelection(theme: ThemeItem) {
        DiyPrefs.resetVisualForTheme(
            prefs.edit()
                .putString("selected_theme", theme.name)
                .putString("selected_keyboard_font", theme.font)
                .putString(DiyPrefs.FONT_NAME, theme.font),
            theme.name
        ).commit() // v23: synchronous — Customize/IME must never read stale theme
    }

    private fun showThemeDialog(theme: ThemeItem) {
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), 0)
        }
        view.addView(
            bakedFancyPreview(theme)
                ?: keyboardPreview(theme, keyTextSize = 13f, keyHeightDp = 36)
        )
        view.addView(TextView(this).apply {
            text = theme.category + " • Free • Font: " + theme.font
            textSize = 14f
            setTextColor(colorMuted)
            setPadding(0, dp(12), 0, 0)
        })
        view.addView(TextView(this).apply {
            text = "Apply sets this theme (and its " + theme.font +
                " letters) on your keyboard in every app."
            textSize = 14f
            setTextColor(colorText)
            setPadding(0, dp(6), 0, 0)
        })
        // v12: DIY must start from THIS theme — apply it first, then
        // open DIY so every aspect (bg/font/shape/number) matches.
        view.addView(Button(this).apply {
            text = "🎨 Customize with this theme"
            setOnClickListener {
                applyThemeSelection(theme)
                try {
                    startActivity(
                        Intent(this@MainActivity, DiyActivity::class.java)
                            .putExtra(DiyActivity.EXTRA_THEME, theme.name)
                    )
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Customize Keyboard could not open.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })
        AlertDialog.Builder(this)
            .setTitle(theme.emoji + " " + theme.name)
            .setView(view)
            .setPositiveButton("Apply theme") { _, _ ->
                run {
                    applyThemeSelection(theme)
                    refreshContent()
                    if (isKeyboardActive()) {
                        Toast.makeText(
                            this,
                            "Theme applied to your keyboard 💜",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        showEnableKeyboardDialog(theme.name)
                    }
                }
            }
            .setNeutralButton(
                if (isFavouriteTheme(theme.name)) "★ Saved" else "☆ Favourite"
            ) { _, _ -> toggleFavouriteTheme(theme.name) }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun selectedThemeName(): String =
        prefs.getString("selected_theme", null) ?: Themes.allThemes.first().name

    // -------------------------------------------------------------- Fonts

    private val fontCategories: List<String> = listOf(
        "All", "Cursive", "Bold", "Gothic", "Bubble",
        "Classic", "Decorated", "Small Caps", "Symbols", "Symbols & Kaomoji"
    )

    private fun buildFontsTab() {
        // Keyboard fonts (real letter fonts, like the reference app):
        // every card is written in its own font. Picking one saves it
        // for the real keyboard (KeyboardService).
        contentLayout.addView(sectionTitle("Keyboard fonts (${KeyboardFonts.all.size})"))
        contentLayout.addView(TextView(this).apply {
            text = "Tap a font to select it for your keyboard."
            textSize = 13f
            setTextColor(colorMuted)
            setPadding(dp(2), 0, dp(2), dp(10))
        })
        addTwoColumnRows(KeyboardFonts.all.map { keyboardFontCard(it) })

        contentLayout.addView(sectionTitle("Stylish text styles"))
        val inputCard = cardLayout()
        val inputEdit = EditText(this).apply {
            hint = "Type your name or text here…"
            filters = arrayOf(InputFilter.LengthFilter(300))
            textSize = 18f
            setTextColor(colorText)
            setHintTextColor(colorMuted)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            background = roundedBg(colorCardLavender, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (inputText.isNotEmpty()) {
                setText(inputText)
                setSelection(inputText.length)
            }
        }
        inputEdit.addTextChangedListener(simpleWatcher { text ->
            inputText = text
            scheduleFontsRefresh()
        })
        inputCard.addView(inputEdit)

        val searchEdit = EditText(this).apply {
            hint = "🔍 Search styles (bold, cursive, gothic…)"
            filters = arrayOf(InputFilter.LengthFilter(60))
            textSize = 15f
            setTextColor(colorText)
            setHintTextColor(colorMuted)
            inputType = InputType.TYPE_CLASS_TEXT
            background = roundedBg(colorCardLavender, 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
            if (searchText.isNotEmpty()) {
                setText(searchText)
                setSelection(searchText.length)
            }
        }
        searchEdit.addTextChangedListener(simpleWatcher { text ->
            searchText = text
            scheduleFontsRefresh()
        })
        inputCard.addView(searchEdit)
        contentLayout.addView(inputCard)

        contentLayout.addView(chipRow(fontCategories, fontCategory) { label ->
            fontCategory = label
            refreshContent()
        })

        fontsGrid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentLayout.addView(fontsGrid)
        updateFontsGrid()
    }

    private fun keyboardFontCard(font: KeyboardFont): View {
        val selected = selectedKeyboardFontName() == font.name
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = if (selected) {
                roundedBg(colorCardLavender, 16, strokeColor = colorAccent, strokeWidthDp = 2)
            } else {
                roundedBg(colorCardLavender, 16)
            }
            elevation = dp(1).toFloat()
            setOnClickListener {
                val theme = Themes.byName(
                    prefs.getString("selected_theme", null)
                )
                if (
                    prefs.getString(DiyPrefs.THEME_NAME, null) == theme.name
                ) {
                    prefs.edit()
                        .putString("selected_keyboard_font", font.name)
                        .putString(DiyPrefs.FONT_NAME, font.name)
                        .apply()
                } else {
                    DiyPrefs.resetVisualForTheme(
                        prefs.edit()
                            .putString("selected_keyboard_font", font.name)
                            .putString(DiyPrefs.FONT_NAME, font.name),
                        theme.name
                    ).apply()
                }
                Toast.makeText(
                    this@MainActivity,
                    font.name + " selected 💜 Open any app and type — " +
                        "your keyboard letters now use this font",
                    Toast.LENGTH_LONG
                ).show()
                refreshContent()
            }
        }
        val nameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        nameRow.addView(TextView(this).apply {
            text = font.name
            textSize = 19f
            typeface = typefaceFor(font.name)
            setTextColor(colorText)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })
        if (selected) {
            nameRow.addView(TextView(this).apply {
                text = "✓"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                background = roundedBg(colorAccent, 12)
                setPadding(dp(7), dp(1), dp(7), dp(1))
            })
        }
        card.addView(nameRow)
        card.addView(TextView(this).apply {
            text = "AaBbCc 123"
            textSize = 15f
            typeface = typefaceFor(font.name)
            setTextColor(colorMuted)
            maxLines = 1
            setPadding(0, dp(4), 0, 0)
        })
        card.addView(TextView(this).apply {
            text = font.mood
            textSize = 11f
            setTextColor(colorMuted)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(4), 0, 0)
        })
        return card
    }

    private fun scheduleFontsRefresh() {
        pendingFontsRefresh?.let { handler.removeCallbacks(it) }
        val runnable = Runnable { updateFontsGrid() }
        pendingFontsRefresh = runnable
        handler.postDelayed(runnable, 180)
    }

    private fun currentInput(): String =
        inputText.trim().ifEmpty { "Stylish Fonts" }

    private fun updateFontsGrid() {
        val grid = fontsGrid ?: return
        grid.removeAllViews()
        if (fontCategory == "Symbols & Kaomoji") {
            buildSymbolsSection(grid)
            return
        }
        val query = searchText.trim().lowercase()
        val input = currentInput()
        val styles = TextStyles.allStyles.filter { style ->
            (fontCategory == "All" || style.category == fontCategory) &&
                (query.isEmpty() || style.name.lowercase().contains(query) ||
                    style.category.lowercase().contains(query))
        }
        if (styles.isEmpty()) {
            grid.addView(emptyText(
                "No style found for \"$query\". Try: bold, cursive, gothic, bubble."
            ))
            return
        }
        grid.addView(sectionTitle("${styles.size} styles • tap Copy to use"))
        addTwoColumnRowsTo(grid, styles.map { styleCard(it, it.transform(input)) })
    }

    private fun styleCard(style: StyleItem, styledText: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedBg(colorCardLavender, 16)
            elevation = dp(1).toFloat()
        }
        card.addView(TextView(this).apply {
            // v5: some glyphs render as tofu boxes on the user's phone;
            // preview those styles in plain letters (Copy still copies
            // the real styled text).
            text = if (style.name in TOFU_PREVIEW_STYLES) {
                currentInput()
            } else {
                styledText
            }
            textSize = 17f
            setTextColor(colorText)
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            minHeight = dp(48)
        })
        card.addView(TextView(this).apply {
            text = style.name
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorMuted)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(6), 0, dp(8))
        })
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        actions.addView(miniButton("Copy", primary = true) {
            copyText(styledText)
        })
        actions.addView(miniButton("Share", primary = false) {
            shareText(styledText)
        })
        actions.addView(TextView(this).apply {
            text = if (isFavourite(styledText)) "★" else "☆"
            textSize = 19f
            setTextColor(colorGold)
            setPadding(dp(8), 0, dp(2), 0)
            setOnClickListener { toggleFavourite(styledText) }
        })
        card.addView(actions)
        return card
    }

    private fun buildSymbolsSection(parent: LinearLayout) {
        parent.addView(sectionTitle("Emoji — tap to copy"))
        for ((groupName, emojis) in Content.emojiGroups) {
            parent.addView(sectionTitle(groupName))
            parent.addView(symbolGrid(emojis))
        }
        parent.addView(sectionTitle("Symbols — tap to copy"))
        for ((groupName, symbols) in Content.symbolGroups) {
            parent.addView(sectionTitle(groupName))
            parent.addView(symbolGrid(symbols))
        }
        parent.addView(sectionTitle("Kaomoji — tap to copy"))
        for (kaomoji in Content.kaomoji) {
            parent.addView(textRowCard(kaomoji))
        }
    }

    private fun symbolGrid(items: List<String>): GridLayout {
        val grid = GridLayout(this).apply {
            columnCount = 6
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        for (item in items) {
            grid.addView(Button(this).apply {
                text = item
                textSize = 19f
                isAllCaps = false
                setTextColor(colorText)
                background = roundedBg(colorCard, 12, strokeColor = colorCardLavender)
                minWidth = 0
                minimumWidth = 0
                minHeight = dp(52)
                minimumHeight = dp(52)
                setPadding(0, dp(6), 0, dp(6))
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                setOnClickListener { copyText(item) }
            })
        }
        return grid
    }

    // --------------------------------------------------------------- Mine

    private fun buildMineTab() {
        contentLayout.addView(sectionTitle("Test your new keyboard here!"))
        val testCard = cardLayout()
        val testEdit = EditText(this).apply {
            hint = "Type something to test…"
            filters = arrayOf(InputFilter.LengthFilter(300))
            textSize = 19f
            typeface = typefaceFor(selectedKeyboardFontName())
            setTextColor(colorText)
            setHintTextColor(colorMuted)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            background = roundedBg(colorCardLavender, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (testText.isNotEmpty()) {
                setText(testText)
                setSelection(testText.length)
            }
        }
        testEdit.addTextChangedListener(simpleWatcher { text ->
            testText = text
            scheduleTemplatesRefresh()
        })
        testCard.addView(testEdit)
        testCard.addView(TextView(this).apply {
            text = "Keyboard font: " + selectedKeyboardFontName() +
                " (change it in the Fonts tab)"
            textSize = 12f
            setTextColor(colorMuted)
            setPadding(dp(2), dp(8), dp(2), 0)
        })
        contentLayout.addView(testCard)

        // Keyboard status + enable/choose shortcuts
        val statusCard = cardLayout()
        statusCard.addView(TextView(this).apply {
            text = "⌨️ Keyboard: " + keyboardStatusText()
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
        })
        if (!isKeyboardActive()) {
            val statusButtons = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(10), 0, 0)
            }
            statusButtons.addView(miniButton("Step 1: Enable", primary = true) {
                openKeyboardSettings()
            })
            statusButtons.addView(miniButton("Step 2: Choose", primary = false) {
                openKeyboardPicker()
            })
            statusCard.addView(statusButtons)
        }
        contentLayout.addView(statusCard)

        // Selected theme
        val theme = Themes.byName(selectedThemeName())
        contentLayout.addView(sectionTitle("My keyboard theme"))
        val selectedCard = cardLayout()
        selectedCard.addView(keyboardPreview(theme, keyTextSize = 11f, keyHeightDp = 30))
        val themeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        themeRow.addView(TextView(this).apply {
            text = theme.emoji + " " + theme.name + " • " + theme.font
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })
        themeRow.addView(miniButton("Change theme", primary = true) {
            currentTab = Tab.THEMES
            refreshChrome()
            refreshContent()
            scrollView.scrollTo(0, 0)
        })
        selectedCard.addView(themeRow)
        selectedCard.addView(Button(this).apply {
            text = "🎨 Customize Keyboard — background, colours, sizes"
            textSize = 15f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = gradientBg(intArrayOf(colorAccent, colorAccent2), 14)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
            setOnClickListener { openDiy() }
        })
        contentLayout.addView(selectedCard)

        // v17: My Keyboards folder — saved DIY keyboards, one-tap apply.
        val myKeyboards = DiyPrefs.myKeyboards(prefs)
        contentLayout.addView(
            sectionTitle("📁 My Keyboards (${myKeyboards.length()})")
        )
        if (myKeyboards.length() == 0) {
            contentLayout.addView(emptyText(
                "No saved keyboards yet. Make your perfect keyboard in " +
                     "Customize, tap \"Save to My Keyboards\", and it will stay " +
                    "here forever — tap it any time to apply instantly."
            ))
        } else {
            for (index in 0 until myKeyboards.length()) {
                val preset = myKeyboards.optJSONObject(index) ?: continue
                contentLayout.addView(myKeyboardCard(preset, index))
            }
        }

        // Favourite themes
        val favThemes = Themes.allThemes.filter { isFavouriteTheme(it.name) }
        if (favThemes.isNotEmpty()) {
            contentLayout.addView(sectionTitle("Favourite themes (${favThemes.size})"))
            addTwoColumnRows(favThemes.map { themeCard(it) })
        }

        // Favourite styles
        val favourites = loadFavourites()
        contentLayout.addView(sectionTitle("Favourite styles (${favourites.size})"))
        if (favourites.isEmpty()) {
            contentLayout.addView(emptyText(
                "No favourites yet. Tap ☆ on any style in Fonts and it will be saved here."
            ))
        } else {
            for (fav in favourites) {
                contentLayout.addView(textRowCard(fav, showShare = true, showRemove = true))
            }
        }

        // Templates
        contentLayout.addView(sectionTitle("Templates — tap to copy"))
        templatesLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentLayout.addView(templatesLayout)
        updateTemplates()
    }

    private fun myKeyboardCard(preset: JSONObject, index: Int): View {
        val baseTheme = Themes.byName(preset.optString("theme"))
        val card = cardLayout()
        card.addView(
            keyboardPreview(baseTheme, keyTextSize = 11f, keyHeightDp = 30)
        )
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        row.addView(TextView(this).apply {
            text = "⌨️ " + preset.optString("name", "My Keyboard") +
                "\n" + baseTheme.name + " • " + preset.optString("font")
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        })
        row.addView(miniButton("Apply", primary = true) {
            applyMyKeyboard(preset)
        })
        row.addView(miniButton("Delete", primary = false) {
            AlertDialog.Builder(this)
                .setTitle("Delete saved keyboard?")
                .setMessage(
                    "\"" + preset.optString("name", "My Keyboard") +
                        "\" will be removed from My Keyboards."
                )
                .setPositiveButton("Delete") { _, _ ->
                    val photo = preset.optString("photoFile")
                    if (photo.isNotEmpty()) {
                        try {
                            File(filesDir, photo).delete()
                        } catch (e: Exception) {
                            // Preset removal below is what matters.
                        }
                    }
                    DiyPrefs.deleteMyKeyboard(prefs, index)
                    refreshContent()
                }
                .setNegativeButton("Cancel", null)
                .show()
        })
        card.addView(row)
        card.setOnClickListener { applyMyKeyboard(preset) }
        return card
    }

    private fun applyMyKeyboard(preset: JSONObject) {
        try {
            val photo = preset.optString("photoFile")
            if (preset.optString("bgType") == "photo" && photo.isNotEmpty()) {
                val source = File(filesDir, photo)
                if (source.exists()) {
                    source.copyTo(
                        File(filesDir, DiyPrefs.PHOTO_FILE), overwrite = true
                    )
                }
            }
            DiyPrefs.applyMyKeyboard(prefs.edit(), preset).apply()
            Toast.makeText(
                this,
                "\"" + preset.optString("name", "My Keyboard") +
                    "\" applied to your keyboard 💜",
                Toast.LENGTH_LONG
            ).show()
            refreshContent()
        } catch (e: Exception) {
            Toast.makeText(
                this, "Could not apply. Please try again.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun scheduleTemplatesRefresh() {
        pendingTemplatesRefresh?.let { handler.removeCallbacks(it) }
        val runnable = Runnable { updateTemplates() }
        pendingTemplatesRefresh = runnable
        handler.postDelayed(runnable, 250)
    }

    private fun updateTemplates() {
        val parent = templatesLayout ?: return
        parent.removeAllViews()
        val name = testText.trim().ifEmpty { inputText.trim() }.ifEmpty { "Your Name" }
        parent.addView(TextView(this).apply {
            text = "Your typed text fills {name} in templates."
            textSize = 13f
            setTextColor(colorMuted)
            setPadding(dp(2), 0, dp(2), dp(4))
        })
        for (group in Content.templateGroups) {
            parent.addView(sectionTitle(group.title))
            for (template in group.items) {
                parent.addView(textRowCard(
                    template.replace("{name}", name), showShare = true
                ))
            }
        }
    }

    // ----------------------------------------------------------- Settings

    private val languages: List<Pair<String, String>> = listOf(
        "English" to "🇺🇸 English (main)",
        "Hindi" to "🇮🇳 Hindi",
        "German" to "🇩🇪 Deutsch (German)",
        "French" to "🇫🇷 Français (French)"
    )

    private fun buildSettingsTab() {
        // Keyboard group
        contentLayout.addView(sectionTitle("Keyboard"))
        val keyboardCard = cardLayout(paddingDp = 6)
        val currentLanguage = prefs.getString("language", "English") ?: "English"
        keyboardCard.addView(settingRow(
            "🌍", "Language",
            languages.firstOrNull { it.first == currentLanguage }?.second ?: currentLanguage
        ) { showLanguageDialog() })
        keyboardCard.addView(divider())
        keyboardCard.addView(settingRow(
            "⌨️", "Enable / choose keyboard",
            keyboardStatusText()
        ) { showHowToChangeKeyboardDialog() })
        keyboardCard.addView(divider())
        keyboardCard.addView(settingRow(
            "🎨", "Customize Keyboard",
            "Background photo, colours, font & keyboard size, effects, sounds"
        ) { openDiy() })
        keyboardCard.addView(divider())
        keyboardCard.addView(toggleRow(
            "🎵", "Sound Animation",
            "Typing sounds while you type", "sound_animation", true
        ))
        keyboardCard.addView(divider())
        keyboardCard.addView(toggleRow(
            "🔢", "Number Row",
            "Always show numbers on keyboard", "number_row", true
        ))
        keyboardCard.addView(divider())
        keyboardCard.addView(toggleRow(
            "💬", "Popups on Press",
            "Show big letter popup while typing", "popups_on_press", true
        ))
        contentLayout.addView(keyboardCard)

        // Help group
        contentLayout.addView(sectionTitle("Help & About"))
        val helpCard = cardLayout(paddingDp = 6)
        helpCard.addView(settingRow(
            "✨", "How to use fonts",
            "Copy stylish text into any app"
        ) { showHelpDialog() })
        helpCard.addView(divider())
        helpCard.addView(settingRow(
            "⭐", "Rate us", "Thank you for your support"
        ) { showRateDialog() })
        helpCard.addView(divider())
        helpCard.addView(settingRow(
            "📤", "Share this app", "Share with friends"
        ) { shareApp() })
        helpCard.addView(divider())
        helpCard.addView(settingRow(
            "🔒", "Privacy Policy", "No data collected"
        ) { showPrivacyDialog() })
        helpCard.addView(divider())
        helpCard.addView(settingRow(
            "ℹ️", "App version", "1.4 (Phase 1 v5)"
        ) { })
        contentLayout.addView(helpCard)
    }

    private fun settingRow(
        icon: String,
        title: String,
        subtitle: String,
        onClick: () -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { onClick() }
        }
        row.addView(TextView(this).apply {
            text = icon
            textSize = 19f
            gravity = Gravity.CENTER
            background = roundedBg(colorCardLavender, 12)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
        })
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        texts.addView(TextView(this).apply {
            text = title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
        })
        texts.addView(TextView(this).apply {
            text = subtitle
            textSize = 13f
            setTextColor(colorMuted)
        })
        row.addView(texts)
        row.addView(TextView(this).apply {
            text = "›"
            textSize = 22f
            setTextColor(colorMuted)
        })
        return row
    }

    private fun toggleRow(
        icon: String,
        title: String,
        subtitle: String,
        prefKey: String,
        defaultValue: Boolean
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        row.addView(TextView(this).apply {
            text = icon
            textSize = 19f
            gravity = Gravity.CENTER
            background = roundedBg(colorCardLavender, 12)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
        })
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
            layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        texts.addView(TextView(this).apply {
            text = title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
        })
        texts.addView(TextView(this).apply {
            text = subtitle
            textSize = 13f
            setTextColor(colorMuted)
        })
        row.addView(texts)
        row.addView(Switch(this).apply {
            isChecked = prefs.getBoolean(prefKey, defaultValue)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(prefKey, checked).apply()
            }
        })
        return row
    }

    private fun divider(): View {
        return View(this).apply {
            setBackgroundColor(colorCardLavender)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
            ).apply { setMargins(dp(66), 0, dp(12), 0) }
        }
    }

    // ------------------------------------------------------------ Dialogs

    private val TOFU_PREVIEW_STYLES = setOf(
        "Flag Letters", "Squared", "Dark Squared", "Dark Bubble",
        "Enclosing Circle", "Enclosing Square", "Keycap Style",
        "Hearts Above", "Sparkle Above"
    )

    private fun showPremiumDialog() {
        AlertDialog.Builder(this)
            .setTitle("👑 Premium coming soon")
            .setMessage(
                "Premium will arrive in a later update.\n\n" +
                    "Right now EVERYTHING is free — all themes, all fonts, " +
                    "all styles and Customize. No coins, no locks, no waiting."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLanguageDialog() {
        val current = prefs.getString("language", "English") ?: "English"
        val labels = languages.map { it.second }.toTypedArray()
        val checked = languages.indexOfFirst { it.first == current }
        AlertDialog.Builder(this)
            .setTitle("🌍 Language")
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                prefs.edit().putString("language", languages[which].first).apply()
                dialog.dismiss()
                Toast.makeText(
                    this, "Language saved: " + languages[which].first,
                    Toast.LENGTH_SHORT
                ).show()
                refreshContent()
            }
            .setMessage(
                "English is the main language. Hindi, German and French " +
                    "templates are in the Mine tab; full keyboard layouts " +
                    "come with the keyboard update."
            )
            .setNegativeButton("Close", null)
            .show()
    }

    // ------------------------------------------------- Keyboard enable flow
    // Android security: no app can enable/select its own keyboard. The
    // user does two manual steps (same as the reference app); we guide
    // them and show live status.

    private fun isKeyboardEnabled(): Boolean {
        return try {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE)
                as? InputMethodManager ?: return false
            manager.enabledInputMethodList.any { it.packageName == packageName }
        } catch (e: Exception) {
            false
        }
    }

    private fun isKeyboardActive(): Boolean {
        return try {
            val current = Settings.Secure.getString(
                contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD
            )
            current != null && current.startsWith(packageName)
        } catch (e: Exception) {
            false
        }
    }

    private fun keyboardStatusText(): String = when {
        isKeyboardActive() -> "✅ Active — themes apply in every app"
        isKeyboardEnabled() -> "Enabled — tap to choose it as your keyboard"
        else -> "Not enabled yet — tap to turn it on"
    }

    private fun openKeyboardSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Open phone Settings → System → Languages & input → " +
                    "On-screen keyboard, then turn on Stylish Fonts & Themes",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openKeyboardPicker() {
        try {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE)
                as? InputMethodManager
            manager?.showInputMethodPicker()
        } catch (e: Exception) {
            openKeyboardSettings()
        }
    }

    private fun showEnableKeyboardDialog(themeName: String) {
        AlertDialog.Builder(this)
            .setTitle("💜 Theme saved: " + themeName)
            .setMessage(
                "One last step so this theme shows when you type in " +
                    "WhatsApp, Instagram and every app:\n\n" +
                    "Step 1 — Enable: turn ON \"Stylish Fonts & Themes\" " +
                    "in keyboard settings.\n" +
                    "Step 2 — Choose: pick \"Stylish Fonts & Themes\" as " +
                    "your keyboard.\n\n" +
                    "Android asks you to do these two steps yourself for " +
                    "your safety — every keyboard app works this way."
            )
            .setPositiveButton("Step 1: Enable") { _, _ -> openKeyboardSettings() }
            .setNeutralButton("Step 2: Choose") { _, _ -> openKeyboardPicker() }
            .setNegativeButton("Later", null)
            .show()
    }

    private fun showHowToChangeKeyboardDialog() {
        AlertDialog.Builder(this)
            .setTitle("⌨️ Enable / choose keyboard")
            .setMessage(
                keyboardStatusText() + "\n\n" +
                    "Step 1 — Enable: turn ON \"Stylish Fonts & Themes\" " +
                    "in keyboard settings.\n" +
                    "Step 2 — Choose: pick \"Stylish Fonts & Themes\" as " +
                    "your keyboard.\n\n" +
                    "After that, every theme and font you apply here shows " +
                    "when you type in any app. Tip: while typing, tap the " +
                    "🌐 key to switch back to your old keyboard anytime."
            )
            .setPositiveButton("Step 1: Enable") { _, _ -> openKeyboardSettings() }
            .setNeutralButton("Step 2: Choose") { _, _ -> openKeyboardPicker() }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showHelpDialog() {
        AlertDialog.Builder(this)
            .setTitle("✨ How to use fonts")
            .setMessage(
                "1. Go to the Fonts tab and type your name or any text.\n" +
                    "2. Pick a style you like and tap Copy.\n" +
                    "3. Paste it in your Instagram bio, WhatsApp name/status, " +
                    "TikTok, Snapchat or any chat.\n\n" +
                    "Good to know:\n" +
                    "• Fancy text works in bios, display names, captions and " +
                    "messages. It usually does not work in usernames.\n" +
                    "• German and French letters (ä, ö, ü, é, è…) keep their " +
                    "accent. The German ß has no fancy version, so it stays ß.\n" +
                    "• Hindi (Devanagari) has no fancy Unicode letters, so " +
                    "Hindi text stays as it is — decorate it with Hindi " +
                    "frames and templates in the Mine tab. Hinglish works " +
                    "with every style."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showRateDialog() {
        AlertDialog.Builder(this)
            .setTitle("⭐ Rate us")
            .setMessage(
                "Thank you! Rating will open on the Play Store after the " +
                    "app is published. Your feedback in testing helps us " +
                    "make it better."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showPrivacyDialog() {
        AlertDialog.Builder(this)
            .setTitle("🔒 Privacy Policy")
            .setMessage(
                "Stylish Fonts & Themes collects nothing.\n\n" +
                    "• No account, no ads, no tracking\n" +
                    "• No internet permission in this version\n" +
                    "• Your favourites, theme and settings are saved only " +
                    "on your phone"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    // ------------------------------------------------------------- Pieces

    private fun chipRow(
        labels: List<String>,
        selectedLabel: String,
        onSelect: (String) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(2), dp(2), dp(2), dp(6))
        }
        for (label in labels) {
            val selected = label == selectedLabel
            row.addView(TextView(this).apply {
                text = label
                textSize = 14f
                typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (selected) Color.WHITE else colorText)
                gravity = Gravity.CENTER
                background = if (selected) {
                    gradientBg(intArrayOf(colorAccent, colorAccent2), 20)
                } else {
                    roundedBg(colorCard, 20, strokeColor = colorCardLavender)
                }
                setPadding(dp(16), dp(8), dp(16), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                setOnClickListener { onSelect(label) }
            })
        }
        return HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    private fun addTwoColumnRows(cards: List<View>) {
        addTwoColumnRowsTo(contentLayout, cards)
    }

    private fun addTwoColumnRowsTo(parent: LinearLayout, cards: List<View>) {
        var i = 0
        while (i < cards.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
            }
            val left = cards[i]
            left.layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(0, 0, dp(5), 0) }
            row.addView(left)
            if (i + 1 < cards.size) {
                val right = cards[i + 1]
                right.layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                ).apply { setMargins(dp(5), 0, 0, 0) }
                row.addView(right)
            } else {
                row.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { setMargins(dp(5), 0, 0, 0) }
                })
            }
            parent.addView(row)
            i += 2
        }
    }

    private fun cardLayout(paddingDp: Int = 14): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(paddingDp), dp(12), dp(paddingDp), dp(12))
            background = roundedBg(colorCard, 16)
            elevation = dp(1).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
    }

    private fun textRowCard(
        text: String,
        showShare: Boolean = false,
        showRemove: Boolean = false
    ): View {
        val card = cardLayout()
        card.addView(TextView(this).apply {
            this.text = text
            textSize = 17f
            setTextColor(colorText)
            setPadding(0, 0, 0, dp(10))
        })
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        actions.addView(miniButton("Copy", primary = true) { copyText(text) })
        if (showShare) {
            actions.addView(miniButton("Share", primary = false) { shareText(text) })
        }
        if (showRemove) {
            actions.addView(miniButton("Remove", primary = false) {
                removeFavourite(text)
            })
        }
        card.addView(actions)
        return card
    }

    private fun sectionTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(colorText)
            setPadding(dp(2), dp(12), dp(2), dp(8))
        }
    }

    private fun emptyText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(colorMuted)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(24), dp(16), dp(24))
        }
    }

    private fun miniButton(label: String, primary: Boolean, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setTextColor(if (primary) Color.WHITE else colorAccent)
            background = if (primary) {
                gradientBg(intArrayOf(colorAccent, colorAccent2), 12)
            } else {
                roundedBg(colorCard, 12, strokeColor = colorCardLavender)
            }
            setPadding(dp(14), dp(5), dp(14), dp(5))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, dp(8), 0) }
            setOnClickListener { onClick() }
        }
    }

    private fun roundedBg(
        color: Int,
        radiusDp: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(color)
            if (strokeColor != null) setStroke(dp(strokeWidthDp), strokeColor)
        }
    }

    private fun gradientBg(colors: IntArray, radiusDp: Int): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT, colors
        ).apply { cornerRadius = dp(radiusDp).toFloat() }
    }

    private fun simpleWatcher(onChange: (String) -> Unit): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                onChange(s?.toString() ?: "")
            }
        }
    }

    // ------------------------------------------------------------ Actions

    private fun copyText(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Stylish Fonts & Themes", text))
        // Android 13+ shows its own clipboard confirmation.
        if (Build.VERSION.SDK_INT < 33) {
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Share stylish text"))
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Try Stylish Fonts & Themes — fancy fonts, cute keyboard " +
                    "themes, symbols and templates for every chat! ✨"
            )
        }
        startActivity(Intent.createChooser(intent, "Share this app"))
    }

    // --------------------------------------------------------- Favourites

    private fun loadStringList(key: String): MutableList<String> {
        val list = mutableListOf<String>()
        try {
            val raw = prefs.getString(key, "[]") ?: "[]"
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                list.add(array.getString(i))
            }
        } catch (e: Exception) {
            // Corrupted saved data: start fresh instead of crashing.
        }
        return list
    }

    private fun saveStringList(key: String, list: List<String>) {
        val array = JSONArray()
        for (item in list) array.put(item)
        prefs.edit().putString(key, array.toString()).apply()
    }

    private fun loadFavourites(): MutableList<String> = loadStringList("favourites")

    private fun isFavourite(text: String): Boolean = loadFavourites().contains(text)

    private fun toggleFavourite(text: String) {
        val list = loadFavourites()
        if (list.contains(text)) {
            list.remove(text)
            Toast.makeText(this, "Removed from favourites", Toast.LENGTH_SHORT).show()
        } else {
            list.add(0, text)
            Toast.makeText(this, "Saved to favourites ★", Toast.LENGTH_SHORT).show()
        }
        saveStringList("favourites", list)
        updateFontsGrid()
    }

    private fun removeFavourite(text: String) {
        val list = loadFavourites()
        list.remove(text)
        saveStringList("favourites", list)
        Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show()
        refreshContent()
    }

    private fun isFavouriteTheme(name: String): Boolean =
        loadStringList("favourite_themes").contains(name)

    private fun toggleFavouriteTheme(name: String) {
        val list = loadStringList("favourite_themes")
        if (list.contains(name)) {
            list.remove(name)
            Toast.makeText(this, "Removed from favourite themes", Toast.LENGTH_SHORT).show()
        } else {
            list.add(0, name)
            Toast.makeText(this, "Saved to favourite themes ★", Toast.LENGTH_SHORT).show()
        }
        saveStringList("favourite_themes", list)
        refreshContent()
    }
}
