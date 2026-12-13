package com.stylishfonts.themes

/**
 * Keyboard themes for Stylish Fonts & Themes (Phase 1 v8 — 450 themes).
 *
 * Every theme here is original: a colour palette + emoji decoration drawn
 * in code as a mini keyboard preview. No copied artwork and no movie,
 * cartoon or celebrity themes. In Phase 2 the real keyboard will use the
 * same palettes, so a theme picked now carries over.
 *
 * Premium themes are placeholders in Phase 1 (crown badge, tapping Apply
 * shows "Premium coming soon"). Free themes can be selected and saved.
 */
data class ThemeItem(
    val name: String,
    val category: String,
    val emoji: String,
    val bgStart: String,
    val bgEnd: String,
    val keyColor: String,
    val keyTextColor: String,
    val premium: Boolean = false,
    /** Third gradient stop + badge colour for the rich preview. */
    val accent: String = "#EC4899",
    /** Emoji/symbols scattered over the keyboard preview (original art). */
    val decorations: String = "✨ 💜 ✨",
    /** Keyboard letter font for this theme (see KeyboardFonts). */
    val font: String = "Baloo 2",
    /** Gradient direction 0..3 (v4 variety; default = v3 look). */
    val gradientDir: Int = 0,
    /** Key look: Glossy (v3 default) / Flat / Outline / Translucent / Dark / Plush. */
    val keyStyle: String = "Glossy",
    /** v8 plush: alternating key colour (odd keys), "" = single colour. */
    val altKeyColor: String = "",
    /** v8 plush: cute mascot emoji shown at the keyboard corner. */
    val mascot: String = "",
    /** v8 plush: tiny decoration emoji printed on some keys. */
    val keyDeco: String = ""
)

object Themes {

    /** Category chips shown on the Themes tab (label includes its emoji). */
    val categories: List<Pair<String, String>> = listOf(
        "All" to "✨ All",
        "Trending" to "🔥 Trending",
        "Fancy Keyboard" to "🧸 Fancy Keyboard",
        "Christmas" to "🎄 Christmas",
        "Cute" to "🐱 Cute",
        "Anime" to "🌸 Anime",
        "Neon" to "💜 Neon",
        "Aesthetic" to "🌿 Aesthetic",
        "Cartoon" to "🎈 Cartoon",
        "Holiday" to "🎉 Holiday",
        "Sport" to "⚽ Sport",
        "Game" to "🎮 Game",
        "Space" to "🚀 Space",
        "Halloween" to "🎃 Halloween",
        "Rainbow" to "🌈 Rainbow",
        "Nature" to "🌲 Nature",
        "Ocean" to "🌊 Ocean",
        "Sunset" to "🌇 Sunset",
        "Candy" to "🍬 Candy",
        "Galaxy" to "🌌 Galaxy",
        "Dark" to "🖤 Dark"
    )

    private val handcrafted: List<ThemeItem> = listOf(
        // Trending
        ThemeItem("Lavender Dream", "Trending", "💜", "#EDE7FF", "#FBCFE8", "#FFFFFF", "#5B21B6", accent = "#A78BFA", decorations = "💜 ✨ 🌸 💧", font = "Comfortaa"),
        ThemeItem("Pink Soda", "Trending", "💧", "#FCE7F3", "#F9A8D4", "#FFFFFF", "#9D174D", accent = "#EC4899", decorations = "💧 💗 🍓 ✨", font = "Baloo 2"),
        ThemeItem("Purple Galaxy Glow", "Trending", "✨", "#4C1D95", "#DB2777", "#2E1065", "#F5D0FE", premium = true, accent = "#F472B6", decorations = "✨ 🌌 💜 ⭐", font = "Orbitron"),

        // Christmas
        ThemeItem("Christmas Snow", "Christmas", "🎄", "#DCFCE7", "#FECACA", "#FFFFFF", "#166534", accent = "#22C55E", decorations = "🎄 ❄️ ⭐ 🔔", font = "Mountains of Christmas"),
        ThemeItem("Santa Red", "Christmas", "🎅", "#FEE2E2", "#FCA5A5", "#FFFFFF", "#991B1B", accent = "#DC2626", decorations = "🎅 🎄 ❄️ 🎁", font = "Lobster"),
        ThemeItem("Winter Night Lights", "Christmas", "⭐", "#1E3A8A", "#065F46", "#172554", "#FEF3C7", premium = true, accent = "#F59E0B", decorations = "⭐ 🎄 🌙 ❄️", font = "Playfair Display"),

        // Cute
        ThemeItem("Kitty Pastel", "Cute", "🐱", "#FFF1F2", "#FBCFE8", "#FFFFFF", "#BE185D", accent = "#F472B6", decorations = "🐱 🎀 🌸 💗", font = "Fredoka"),
        ThemeItem("Bunny Cloud", "Cute", "🐰", "#EFF6FF", "#FCE7F3", "#FFFFFF", "#7C3AED", accent = "#A78BFA", decorations = "🐰 ☁️ 🌸 ✨", font = "Patrick Hand"),
        ThemeItem("Strawberry Milk", "Cute", "🍓", "#FFF7ED", "#FECDD3", "#FFFFFF", "#9F1239", premium = true, accent = "#F43F5E", decorations = "🍓 🥛 💗 🌸", font = "Pacifico"),

        // Anime (original pastel art style, no characters)
        ThemeItem("Sakura Sky", "Anime", "🌸", "#FDF2F8", "#BFDBFE", "#FFFFFF", "#9D174D", accent = "#F9A8D4", decorations = "🌸 🌸 ☁️ 💗", font = "Shojumaru"),
        ThemeItem("Peach Sunset", "Anime", "🍑", "#FFEDD5", "#FBCFE8", "#FFFFFF", "#9A3412", accent = "#FB923C", decorations = "🍑 🌅 🌸 ✨", font = "Dancing Script"),
        ThemeItem("Moonlight Garden", "Anime", "🌙", "#312E81", "#7C3AED", "#1E1B4B", "#E0E7FF", premium = true, accent = "#818CF8", decorations = "🌙 🌸 ⭐ 🦋", font = "Rakkas"),

        // Neon
        ThemeItem("Neon Purple", "Neon", "💜", "#2E1065", "#7C3AED", "#1E1B4B", "#E9D5FF", accent = "#C084FC", decorations = "💜 ⚡ ✨ 🔮", font = "Audiowide"),
        ThemeItem("Neon Pink Nights", "Neon", "💗", "#500724", "#DB2777", "#831843", "#FCE7F3", accent = "#F472B6", decorations = "💗 ⚡ 🌃 ✨", font = "Orbitron"),
        ThemeItem("Cyber Mint", "Neon", "💚", "#022C22", "#059669", "#064E3B", "#A7F3D0", premium = true, accent = "#34D399", decorations = "💚 ⚡ 🔋 ✨", font = "Pixelify Sans"),

        // Aesthetic
        ThemeItem("Cream Minimal", "Aesthetic", "🤍", "#FFFBEB", "#FDE68A", "#FFFFFF", "#92400E", accent = "#F59E0B", decorations = "🤍 ☀️ 🌼 ✨", font = "Playfair Display"),
        ThemeItem("Sage Calm", "Aesthetic", "🌿", "#ECFDF5", "#A7F3D0", "#FFFFFF", "#065F46", accent = "#34D399", decorations = "🌿 🍃 🤍 🌼", font = "Patrick Hand"),
        ThemeItem("Coffee Corner", "Aesthetic", "☕", "#FEF3C7", "#D6A05A", "#FFFBEB", "#78350F", premium = true, accent = "#B45309", decorations = "☕ 🤎 🥐 ✨", font = "Caveat"),

        // Game
        ThemeItem("Arcade Pop", "Game", "🎮", "#1E1B4B", "#2563EB", "#312E81", "#BFDBFE", accent = "#38BDF8", decorations = "🎮 🕹️ ⭐ 👾", font = "Press Start 2P"),
        ThemeItem("Pixel Green", "Game", "👾", "#052E16", "#16A34A", "#14532D", "#BBF7D0", accent = "#4ADE80", decorations = "👾 🟩 ⭐ 🎮", font = "Pixelify Sans"),
        ThemeItem("Champion Gold", "Game", "🏆", "#451A03", "#D97706", "#78350F", "#FDE68A", premium = true, accent = "#FBBF24", decorations = "🏆 ⭐ 👑 ✨", font = "Anton"),

        // Space
        ThemeItem("Starry Sky", "Space", "🌌", "#0F172A", "#334155", "#1E293B", "#E2E8F0", accent = "#94A3B8", decorations = "🌌 ⭐ 🌙 ✨", font = "Orbitron"),
        ThemeItem("Rocket Trip", "Space", "🚀", "#1E3A8A", "#7C3AED", "#172554", "#DBEAFE", accent = "#818CF8", decorations = "🚀 🪐 ⭐ 🌙", font = "Audiowide"),
        ThemeItem("Planet Ring", "Space", "🪐", "#3B0764", "#9333EA", "#581C87", "#F3E8FF", premium = true, accent = "#C084FC", decorations = "🪐 ✨ 🌌 ⭐", font = "Righteous"),

        // Halloween
        ThemeItem("Pumpkin Patch", "Halloween", "🎃", "#431407", "#EA580C", "#7C2D12", "#FFEDD5", accent = "#FB923C", decorations = "🎃 🍂 🦇 🌙", font = "Creepster"),
        ThemeItem("Spooky Purple", "Halloween", "🦇", "#2E1065", "#581C87", "#3B0764", "#E9D5FF", accent = "#A855F7", decorations = "🦇 🌙 🎃 ✨", font = "Metal Mania"),
        ThemeItem("Ghost Party", "Halloween", "👻", "#111827", "#374151", "#1F2937", "#F9FAFB", premium = true, accent = "#E5E7EB", decorations = "👻 🎃 🌙 ⭐", font = "Fredoka"),

        // Rainbow
        ThemeItem("Rainbow Candy", "Rainbow", "🌈", "#FCE7F3", "#BFDBFE", "#FFFFFF", "#7C3AED", accent = "#F472B6", decorations = "🌈 🍬 ☁️ ✨", font = "Coiny"),
        ThemeItem("Sunset Rainbow", "Rainbow", "🌅", "#FFEDD5", "#F9A8D4", "#FFFFFF", "#9A3412", accent = "#FB7185", decorations = "🌅 🌈 🌸 ✨", font = "Pacifico"),
        ThemeItem("Prism Shine", "Rainbow", "💎", "#E0E7FF", "#FBCFE8", "#FFFFFF", "#4338CA", premium = true, accent = "#818CF8", decorations = "💎 🌈 ✨ 💜", font = "Fredoka"),

        // Cartoon (original pop colours, no characters)
        ThemeItem("Comic Pop", "Cartoon", "💥", "#FEF08A", "#FCA5A5", "#FFFFFF", "#B91C1C", accent = "#F59E0B", decorations = "💥 ⭐ 🎈 ✨", font = "Coiny"),
        ThemeItem("Bubble Toon", "Cartoon", "💧", "#BAE6FD", "#FBCFE8", "#FFFFFF", "#0369A1", accent = "#38BDF8", decorations = "💧 🎈 🌈 💗", font = "Baloo 2"),
        ThemeItem("Retro Toon", "Cartoon", "📺", "#FFFBEB", "#99F6E4", "#FFFFFF", "#0F766E", premium = true, accent = "#14B8A6", decorations = "📺 ⭐ 🎈 ✨", font = "Irish Grover"),

        // Holiday / festival
        ThemeItem("Golden Festival", "Holiday", "🏮", "#7F1D1D", "#DC2626", "#991B1B", "#FDE68A", accent = "#F59E0B", decorations = "🏮 ✨ 🎉 ⭐", font = "Rakkas"),
        ThemeItem("Fireworks Night", "Holiday", "🎆", "#111827", "#6D28D9", "#1F2937", "#FDE68A", accent = "#F472B6", decorations = "🎆 ✨ 🎉 ⭐", font = "Anton"),
        ThemeItem("Snow Party", "Holiday", "⛄", "#EFF6FF", "#BFDBFE", "#FFFFFF", "#1D4ED8", premium = true, accent = "#60A5FA", decorations = "⛄ ❄️ 🎉 ⭐", font = "Mountains of Christmas"),

        // Sport
        ThemeItem("Stadium Green", "Sport", "⚽", "#052E16", "#16A34A", "#14532D", "#FFFFFF", accent = "#4ADE80", decorations = "⚽ 🏆 ⭐ ✨", font = "Anton"),
        ThemeItem("Champion Blue", "Sport", "🏅", "#1E3A8A", "#38BDF8", "#172554", "#E0F2FE", accent = "#FACC15", decorations = "🏅 ⚽ ⭐ ✨", font = "Righteous"),
        ThemeItem("Racing Red", "Sport", "🏎️", "#450A0A", "#DC2626", "#7F1D1D", "#FEE2E2", premium = true, accent = "#F97316", decorations = "🏎️ 🏁 ⭐ ✨", font = "Silkscreen"),

        // Extra colour families seen in the reference grid
        ThemeItem("Mono Black White", "Aesthetic", "🖤", "#111827", "#4B5563", "#FFFFFF", "#111827", accent = "#9CA3AF", decorations = "🖤 🤍 ✨ ⭐", font = "Anton"),
        ThemeItem("Gold Luxury", "Trending", "👑", "#451A03", "#B45309", "#78350F", "#FEF3C7", premium = true, accent = "#FBBF24", decorations = "👑 ✨ 💎 ⭐", font = "Playfair Display"),
        ThemeItem("Mint Fresh", "Cute", "🍃", "#ECFDF5", "#A7F3D0", "#FFFFFF", "#047857", accent = "#34D399", decorations = "🍃 🌿 ✨ 💚", font = "Comfortaa")
    )

    /** All themes: 42 handcrafted first (stable identity/order for saved
     *  selections), then 288 generated (v4), then 70 premium-quality
     *  themes appended (v5), then 50 plush/felt themes appended (v8)
     * = 450 total. Existing order never changes. */
    val allThemes: List<ThemeItem> by lazy {
        handcrafted + generatedThemes() + premiumThemes() + plushThemes()
    }

    private data class Palette(
        val category: String, val emoji: String, val bgStart: String,
        val bgEnd: String, val keyColor: String, val keyText: String,
        val accent: String, val decorations: String
    )

    private val palettes: List<Palette> = listOf(
        Palette("Trending", "💜", "#EDE9FE", "#FBCFE8", "#FFFFFF", "#6D28D9", "#EC4899", "💜 ✨ 🌸 💧"),
        Palette("Trending", "🔥", "#FFF7ED", "#FDBA74", "#FFFFFF", "#9A3412", "#F97316", "🔥 ⭐ ✨ 🧡"),
        Palette("Christmas", "🎄", "#F0FDF4", "#FECACA", "#FFFFFF", "#166534", "#DC2626", "🎄 ❄️ 🎁 ⭐"),
        Palette("Christmas", "❄️", "#EFF6FF", "#A5F3FC", "#FFFFFF", "#155E75", "#06B6D4", "❄️ ⛄ ⭐ 🔔"),
        Palette("Cute", "🐱", "#FFF1F2", "#F9A8D4", "#FFFFFF", "#BE185D", "#F472B6", "🐱 🎀 💗 🌸"),
        Palette("Cute", "🧸", "#FFFBEB", "#FDE68A", "#FFFFFF", "#92400E", "#F59E0B", "🧸 🎀 ✨ 💛"),
        Palette("Anime", "🌸", "#FDF2F8", "#C7D2FE", "#FFFFFF", "#9D174D", "#818CF8", "🌸 ☁️ 💗 ✨"),
        Palette("Anime", "🦋", "#EEF2FF", "#FBCFE8", "#FFFFFF", "#4338CA", "#F472B6", "🦋 🌸 ⭐ 💜"),
        Palette("Neon", "💜", "#1E1B4B", "#7C3AED", "#312E81", "#E9D5FF", "#C084FC", "💜 ⚡ ✨ 🔮"),
        Palette("Neon", "💚", "#022C22", "#10B981", "#064E3B", "#D1FAE5", "#34D399", "💚 ⚡ ✨ 🔋"),
        Palette("Aesthetic", "🤍", "#FFFBEB", "#FEF3C7", "#FFFFFF", "#92400E", "#FBBF24", "🤍 🌼 ☀️ ✨"),
        Palette("Aesthetic", "🌿", "#F0FDF4", "#BBF7D0", "#FFFFFF", "#166534", "#4ADE80", "🌿 🍃 🤍 🌼"),
        Palette("Cartoon", "🎈", "#FEF9C3", "#FCA5A5", "#FFFFFF", "#B91C1C", "#F59E0B", "🎈 ⭐ 💥 ✨"),
        Palette("Cartoon", "🍩", "#FDF2F8", "#FDE68A", "#FFFFFF", "#9D174D", "#FBBF24", "🍩 🎈 🌈 💗"),
        Palette("Holiday", "🎉", "#7F1D1D", "#B91C1C", "#991B1B", "#FDE68A", "#F59E0B", "🎉 🏮 ✨ ⭐"),
        Palette("Holiday", "🎆", "#111827", "#6D28D9", "#1F2937", "#FDE68A", "#F472B6", "🎆 ✨ 🎉 ⭐"),
        Palette("Sport", "⚽", "#052E16", "#22C55E", "#14532D", "#FFFFFF", "#FACC15", "⚽ 🏆 ⭐ ✨"),
        Palette("Sport", "🏀", "#431407", "#EA580C", "#7C2D12", "#FFEDD5", "#FBBF24", "🏀 🏆 ⭐ 🔥"),
        Palette("Game", "🎮", "#1E1B4B", "#2563EB", "#312E81", "#BFDBFE", "#38BDF8", "🎮 👾 ⭐ 🕹️"),
        Palette("Game", "👾", "#052E16", "#16A34A", "#14532D", "#BBF7D0", "#4ADE80", "👾 🟩 🎮 ⭐"),
        Palette("Space", "🚀", "#0F172A", "#1D4ED8", "#1E293B", "#DBEAFE", "#60A5FA", "🚀 ⭐ 🌙 ✨"),
        Palette("Space", "🪐", "#3B0764", "#9333EA", "#581C87", "#F3E8FF", "#C084FC", "🪐 🌌 ✨ ⭐"),
        Palette("Halloween", "🎃", "#431407", "#F97316", "#7C2D12", "#FFEDD5", "#FB923C", "🎃 🦇 🌙 🍂"),
        Palette("Halloween", "👻", "#111827", "#4B5563", "#1F2937", "#F9FAFB", "#A855F7", "👻 🎃 🌙 ⭐"),
        Palette("Rainbow", "🌈", "#FCE7F3", "#BFDBFE", "#FFFFFF", "#7C3AED", "#F472B6", "🌈 ☁️ 🍬 ✨"),
        Palette("Rainbow", "🦄", "#F5F3FF", "#FBCFE8", "#FFFFFF", "#6D28D9", "#F472B6", "🦄 🌈 ✨ 💗"),
        Palette("Nature", "🌲", "#ECFDF5", "#6EE7B7", "#FFFFFF", "#065F46", "#10B981", "🌲 🍃 🌿 ✨"),
        Palette("Nature", "🌻", "#FEFCE8", "#FDE047", "#FFFFFF", "#854D0E", "#EAB308", "🌻 ☀️ 🌿 💛"),
        Palette("Ocean", "🌊", "#ECFEFF", "#67E8F9", "#FFFFFF", "#155E75", "#06B6D4", "🌊 🐚 ⭐ 💙"),
        Palette("Ocean", "🐬", "#EFF6FF", "#93C5FD", "#FFFFFF", "#1E40AF", "#38BDF8", "🐬 🌊 🐚 ✨"),
        Palette("Sunset", "🌇", "#FFF7ED", "#FB7185", "#FFFFFF", "#9F1239", "#F97316", "🌇 🌅 ✨ 🧡"),
        Palette("Sunset", "🌅", "#451A03", "#DB2777", "#78350F", "#FDE68A", "#FB7185", "🌅 ✨ 🌴 ⭐"),
        Palette("Candy", "🍬", "#FDF2F8", "#F9A8D4", "#FFFFFF", "#BE185D", "#EC4899", "🍬 🍭 💗 ✨"),
        Palette("Candy", "🍭", "#F5F3FF", "#FDA4AF", "#FFFFFF", "#9F1239", "#A78BFA", "🍭 🍬 🌈 💜"),
        Palette("Galaxy", "🌌", "#0B0620", "#4C1D95", "#1E1B4B", "#E9D5FF", "#F472B6", "🌌 ⭐ 💜 ✨"),
        Palette("Galaxy", "⭐", "#111827", "#3730A3", "#1F2937", "#E0E7FF", "#818CF8", "⭐ 🌙 🌌 ✨"),
        Palette("Dark", "🖤", "#09090B", "#27272A", "#18181B", "#FAFAFA", "#71717A", "🖤 🤍 ✨ ⭐"),
        Palette("Dark", "🌙", "#0F172A", "#1E293B", "#1E293B", "#E2E8F0", "#64748B", "🌙 ⭐ 🖤 ✨"),
        Palette("Trending", "💎", "#ECFEFF", "#A5F3FC", "#FFFFFF", "#0E7490", "#22D3EE", "💎 ✨ 💧 💙"),
        Palette("Cute", "🍓", "#FFF1F2", "#FDA4AF", "#FFFFFF", "#9F1239", "#FB7185", "🍓 💗 🌸 ✨"),
        Palette("Aesthetic", "☕", "#FEF3C7", "#D6A05A", "#FFFBEB", "#78350F", "#B45309", "☕ 🤎 🥐 ✨"),
        Palette("Neon", "💗", "#500724", "#EC4899", "#831843", "#FCE7F3", "#F472B6", "💗 ⚡ 🌃 ✨"),
        Palette("Ocean", "🏖️", "#FFFBEB", "#7DD3FC", "#FFFFFF", "#0369A1", "#FBBF24", "🏖️ 🌊 ☀️ 🐚"),
        Palette("Nature", "🍂", "#FFF7ED", "#FDBA74", "#FFFFFF", "#9A3412", "#EA580C", "🍂 🍁 🌿 ✨"),
        Palette("Galaxy", "🔮", "#2E1065", "#DB2777", "#3B0764", "#F5D0FE", "#E879F9", "🔮 ✨ 🌌 💜"),
        Palette("Candy", "🧁", "#FDF4FF", "#F0ABFC", "#FFFFFF", "#86198F", "#E879F9", "🧁 🍬 💗 ✨"),
        Palette("Sunset", "🍑", "#FFEDD5", "#FBCFE8", "#FFFFFF", "#9A3412", "#FB923C", "🍑 🌅 🌸 ✨"),
        Palette("Dark", "👑", "#1C1005", "#92400E", "#451A03", "#FDE68A", "#F59E0B", "👑 ✨ 💎 ⭐")
    )

    private fun generatedThemes(): List<ThemeItem> {
        val adjectives = listOf(
            "Peach", "Velvet", "Crystal", "Golden", "Misty", "Coral",
            "Lavender", "Mint", "Ruby", "Sapphire", "Amber", "Ivory",
            "Blush", "Cosmic", "Electric", "Honey", "Pearl", "Scarlet",
            "Turquoise", "Violet", "Creamy", "Dreamy", "Royal", "Sunny"
        )
        val nouns = listOf(
            "Sorbet", "Glow", "Breeze", "Garden", "Sky", "Dream",
            "Shine", "Wave", "Bloom", "Star", "Cloud", "Sparkle",
            "Meadow", "Aurora"
        )
        val fonts = KeyboardFonts.all.map { it.name }
        val taken = handcrafted.map { it.name }.toMutableSet()
        val out = ArrayList<ThemeItem>()
        val keyStyles = listOf("Glossy", "Flat", "Translucent", "Outline", "Dark")
        val extraDeco = listOf("✨", "⭐", "💫", "🌟", "💧", "💎", "🎀", "🌸")
        var index = 0
        // Noun-outer loop + coprime strides through palettes/fonts, so
        // neighbouring cards in the grid contrast strongly (different
        // colour family, font, gradient direction and key look) instead
        // of looking like near-identical recolours.
        for (noun in nouns) {
            for (adjective in adjectives) {
                if (out.size >= 288) return out
                val name = adjective + " " + noun
                if (!taken.add(name)) continue
                val palette = palettes[(index * 7) % palettes.size]
                val swap = (index / palettes.size) % 2 == 1
                val keyStyle = keyStyles[index % keyStyles.size]
                val keyColor = when (keyStyle) {
                    "Dark" -> blendHex(palette.keyColor, "#111827", 0.72f)
                    "Translucent" -> blendHex(palette.keyColor, palette.accent, 0.35f)
                    else -> palette.keyColor
                }
                val keyText = if (keyStyle == "Dark") "#FFFFFF" else palette.keyText
                out.add(
                    ThemeItem(
                        name = name,
                        category = palette.category,
                        emoji = palette.emoji,
                        bgStart = if (swap) palette.bgEnd else palette.bgStart,
                        bgEnd = if (swap) palette.bgStart else palette.bgEnd,
                        keyColor = keyColor,
                        keyTextColor = keyText,
                        premium = index % 3 == 2,
                        accent = palette.accent,
                        decorations = palette.decorations + " " +
                            extraDeco[index % extraDeco.size],
                        font = fonts[(index * 13) % fonts.size],
                        gradientDir = index % 4,
                        keyStyle = keyStyle
                    )
                )
                index++
            }
        }
        return out
    }

    /**
     * 70 premium-quality themes (v5, user request 330 -> 400): richest
     * palettes (gold luxury, jewel tones, galaxy, royal, neon premium,
     * pastel premium, seasonal premium), layered 5-emoji decorations,
     * best display fonts, glossy/dark/translucent key contrast variants.
     * premium = true is data only for later re-gating; UI locks stay OFF
     * during the user's test period, so all 70 apply free like the rest.
     * Families are interleaved round-robin so neighbouring cards in the
     * grid contrast strongly; names always match their palette family.
     */
    private fun premiumThemes(): List<ThemeItem> {
        val families: List<Pair<Palette, List<String>>> = listOf(
            Palette("Trending", "👑", "#1C1005", "#92400E", "#451A03", "#FDE68A", "#F59E0B", "👑 💎 ✨ 🏆 ⭐") to
                listOf("Imperial Gold Noir", "Champagne Diamonds", "Obsidian Gold", "Golden Crown Luxe", "24K Royal Shine"),
            Palette("Nature", "💚", "#022C22", "#065F46", "#064E3B", "#D1FAE5", "#34D399", "💚 💎 🌿 ✨ ⭐") to
                listOf("Royal Emerald", "Jade Emperor", "Emerald Velvet", "Forest Jewel", "Malachite Royale"),
            Palette("Galaxy", "💙", "#0B1030", "#1D4ED8", "#172554", "#DBEAFE", "#60A5FA", "💙 💎 ⭐ 🌌 ✨") to
                listOf("Sapphire Crown", "Midnight Sapphire", "Blue Diamond Sky", "Celestial Sapphire", "Sapphire Nebula"),
            Palette("Holiday", "❤️", "#2A060B", "#9F1239", "#4C0519", "#FFE4E6", "#FB7185", "❤️ 💎 🌹 ✨ ⭐") to
                listOf("Ruby Velvet", "Crimson Royale", "Ruby Heart Luxe", "Garnet Night", "Scarlet Jewel Box"),
            Palette("Galaxy", "🔮", "#1E0633", "#7C3AED", "#3B0764", "#F5D0FE", "#E879F9", "🔮 💜 ✨ 🌌 💎") to
                listOf("Amethyst Royale", "Violet Nebula Luxe", "Purple Crystal Palace", "Amethyst Aurora", "Royal Violet Mist"),
            Palette("Candy", "🌹", "#FFF1F2", "#F9A8D4", "#FFFFFF", "#9D174D", "#E11D48", "🌹 💎 🎀 ✨ 💗") to
                listOf("Rose Gold Blush", "Pearl Opulence", "Blush Diamond", "Rose Quartz Luxe", "Pink Champagne"),
            Palette("Space", "🌌", "#05010F", "#4C1D95", "#1E1B4B", "#E9D5FF", "#F472B6", "🌌 ⭐ 💫 🪐 ✨") to
                listOf("Galaxy Emperor", "Nebula Diamond", "Starlight Royale", "Cosmos Velvet", "Milky Way Luxe"),
            Palette("Neon", "⚡", "#0A001F", "#6D28D9", "#1E1B4B", "#A5F3FC", "#22D3EE", "⚡ 💜 💙 ✨ 🔮") to
                listOf("Neon Royale", "Electric Violet Luxe", "Cyber Diamond", "Ultraviolet Nights", "Neon Crown City"),
            Palette("Dark", "🏰", "#0A1128", "#1E3A8A", "#111827", "#FDE68A", "#F59E0B", "🏰 👑 ⭐ ✨ 💎") to
                listOf("Royal Navy Gold", "Palace Midnight", "Kingdom Velvet", "Majestic Indigo", "Crown Jewel Navy"),
            Palette("Aesthetic", "🪻", "#F5F3FF", "#C4B5FD", "#FFFFFF", "#5B21B6", "#A78BFA", "🪻 🤍 ✨ 🌸 💎") to
                listOf("Lavender Opulence", "Pastel Pearl Dream", "Lilac Diamond Mist", "Silk Lavender Luxe", "Porcelain Violet"),
            Palette("Christmas", "🎄", "#052E16", "#991B1B", "#14532D", "#FEF3C7", "#F59E0B", "🎄 👑 ⭐ 🔔 ✨") to
                listOf("Christmas Royale", "Golden Pine Luxe", "Velvet Santa Night", "Emerald Christmas Gold", "Royal Winter Festival"),
            Palette("Halloween", "🎃", "#0D0208", "#7C2D12", "#1F2937", "#FFEDD5", "#A855F7", "🎃 🦇 🌙 👑 ✨") to
                listOf("Halloween Royale", "Midnight Pumpkin Luxe", "Gothic Velvet Night", "Phantom Gold Moon", "Royal Haunted Castle"),
            Palette("Ocean", "🐚", "#042F2E", "#0F766E", "#134E4A", "#CCFBF1", "#2DD4BF", "🐚 💎 🌊 ✨ ⭐") to
                listOf("Ocean Jewel", "Turquoise Royale", "Pearl Lagoon Luxe", "Aquamarine Palace", "Deep Sea Diamond"),
            Palette("Sunset", "🌅", "#2A0A12", "#DB2777", "#500724", "#FDE68A", "#FB923C", "🌅 💎 ✨ 🌴 ⭐") to
                listOf("Sunset Opulence", "Coral Gold Dusk", "Amber Royale Sky", "Twilight Diamond", "Golden Hour Luxe")
        )
        val premiumFonts = listOf(
            "Playfair Display", "Lobster", "Monoton", "Bungee", "Sacramento",
            "Alfa Slab One", "Pacifico", "Orbitron", "Dancing Script",
            "Titan One", "Rakkas", "Audiowide", "Courgette", "Righteous"
        )
        val keyStyles = listOf("Glossy", "Dark", "Translucent", "Outline", "Glossy")
        val out = ArrayList<ThemeItem>()
        var index = 0
        // Round-robin across families: neighbours always differ in colour
        // family, font (stride 5), gradient direction and key look.
        for (round in 0 until 5) {
            for ((palette, names) in families) {
                val keyStyle = keyStyles[(index + round) % keyStyles.size]
                val keyColor = when (keyStyle) {
                    "Dark" -> blendHex(palette.keyColor, "#09090B", 0.65f)
                    "Translucent" -> blendHex(palette.keyColor, palette.accent, 0.30f)
                    else -> palette.keyColor
                }
                val keyText = if (keyStyle == "Dark") "#FFFFFF" else palette.keyText
                val swap = round % 2 == 1
                out.add(
                    ThemeItem(
                        name = names[round],
                        category = palette.category,
                        emoji = palette.emoji,
                        bgStart = if (swap) palette.bgEnd else palette.bgStart,
                        bgEnd = if (swap) palette.bgStart else palette.bgEnd,
                        keyColor = keyColor,
                        keyTextColor = keyText,
                        premium = true,
                        accent = palette.accent,
                        decorations = palette.decorations,
                        font = premiumFonts[(index * 5 + round) % premiumFonts.size],
                        gradientDir = index % 4,
                        keyStyle = keyStyle
                    )
                )
                index++
            }
        }
        return out
    }

    /**
     * 50 plush/felt themes (v8, user reference images 2026-12-13:
     * soft fuzzy pastel backgrounds, puffy rounded stitched keys,
     * alternating key colours, tiny decorations on keys, cute mascot
     * at the corner, distinct number-row colour). Code-drawn
     * approximation of that 3D felt look — no copied artwork.
     * 10 moods (Christmas penguin, snowman, teddy, kitty, bunny,
     * candy, whale ocean, spring lamb, autumn fox, starry) x 5
     * colour variants, interleaved so neighbours contrast.
     * premium = true is data only; UI locks stay OFF in test period.
     */
    private fun plushThemes(): List<ThemeItem> = listOf(
ThemeItem("Cozy Christmas Penguin Plush", "Fancy Keyboard", "🐧", "#B8DBFF", "#9188F7", "#E6EEFF", "#1B436B", premium = true, accent = "#EB3B3B", decorations = "🎄 ❄️ 🎀 ⭐", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#D489FA", mascot = "🐧", keyDeco = "❄️"),
            ThemeItem("Cozy Snowman Cuddle Plush", "Fancy Keyboard", "⛄", "#B8E4FF", "#888CF7", "#E6F1FF", "#1B4C6B", premium = true, accent = "#EB3B4F", decorations = "⛄ ❄️ 🎄 ⭐", font = "Comfortaa", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#C789FA", mascot = "⛄", keyDeco = "❄️"),
            ThemeItem("Cozy Teddy Hug Plush", "Fancy Keyboard", "🧸", "#FFE2B8", "#E3F788", "#FFF9E6", "#6B4B1B", premium = true, accent = "#3BD9EB", decorations = "🧸 🎀 💛 ✨", font = "Caveat", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#A4FA89", mascot = "🧸", keyDeco = "🎀"),
            ThemeItem("Cozy Kitty Cuddle Plush", "Fancy Keyboard", "🐱", "#FFB8CB", "#F7AB88", "#FFE6E8", "#6B1B30", premium = true, accent = "#3BEB64", decorations = "🐱 🎀 🌸 💗", font = "Courgette", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FAEF89", mascot = "🐱", keyDeco = "🐾"),
            ThemeItem("Cozy Bunny Fluff Plush", "Fancy Keyboard", "🐰", "#FBB8FF", "#F788BC", "#FFE6FC", "#671B6B", premium = true, accent = "#9BEB3B", decorations = "🐰 🌸 ☁️ ✨", font = "Patrick Hand", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FA9789", mascot = "🐰", keyDeco = "🌸"),
            ThemeItem("Cozy Candy Felt Plush", "Fancy Keyboard", "🍬", "#FFB8D5", "#F79B88", "#FFE6EC", "#6B1B3C", premium = true, accent = "#3BEB49", decorations = "🍬 🍭 💗 ✨", font = "Pacifico", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FADE89", mascot = "🍬", keyDeco = "🍭"),
            ThemeItem("Cozy Whale Ocean Plush", "Fancy Keyboard", "🐳", "#B8D8FF", "#9788F7", "#E6EDFF", "#1B3F6B", premium = true, accent = "#EB433B", decorations = "🐳 🌊 🐚 ✨", font = "Gochi Hand", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#DA89FA", mascot = "🐳", keyDeco = "🐚"),
            ThemeItem("Cozy Spring Lamb Plush", "Fancy Keyboard", "🐑", "#B8FFC5", "#88F7DD", "#E6FFEE", "#1B6B2A", premium = true, accent = "#B33BEB", decorations = "🐑 🌷 🌿 ✨", font = "Baloo 2", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#89D3FA", mascot = "🐑", keyDeco = "🌷"),
            ThemeItem("Cozy Autumn Fox Plush", "Fancy Keyboard", "🦊", "#FFF2B8", "#CBF788", "#FFFFE6", "#6B5C1B", premium = true, accent = "#3BB3EB", decorations = "🦊 🍂 🍁 ✨", font = "Coiny", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#8BFA89", mascot = "🦊", keyDeco = "🍂"),
            ThemeItem("Cozy Starry Night Plush", "Fancy Keyboard", "⭐", "#EAB8FF", "#F788D8", "#FCE6FF", "#531B6B", premium = true, accent = "#C7EB3B", decorations = "⭐ 🌙 ☁️ ✨", font = "Architects Daughter", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FA8998", mascot = "⭐", keyDeco = "🌙"),
            ThemeItem("Fluffy Christmas Penguin Plush", "Fancy Keyboard", "🐧", "#D5B8FF", "#F788F7", "#F4E6FF", "#3C1B6B", premium = true, accent = "#EBDC3B", decorations = "🐧 ❄️ 🔔 🎁", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FA89B8", mascot = "🐧", keyDeco = "❄️"),
            ThemeItem("Fluffy Snowman Cuddle Plush", "Fancy Keyboard", "⛄", "#CDB8FF", "#EA88F7", "#F1E6FF", "#331B6B", premium = true, accent = "#EBC73B", decorations = "❄️ 🧣 ⛄ ✨", font = "Comfortaa", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FA89C5", mascot = "⛄", keyDeco = "❄️"),
            ThemeItem("Fluffy Teddy Hug Plush", "Fancy Keyboard", "🧸", "#DAFFB8", "#88F793", "#EEFFE6", "#426B1B", premium = true, accent = "#3E3BEB", decorations = "🧸 🍯 🌼 💗", font = "Caveat", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#89FAD6", mascot = "🧸", keyDeco = "🎀"),
            ThemeItem("Fluffy Kitty Cuddle Plush", "Fancy Keyboard", "🐱", "#FFE6B8", "#DDF788", "#FFFAE6", "#6B4F1B", premium = true, accent = "#3BD0EB", decorations = "🐾 🧶 🐱 ✨", font = "Courgette", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#9EFA89", mascot = "🐱", keyDeco = "🐾"),
            ThemeItem("Fluffy Bunny Fluff Plush", "Fancy Keyboard", "🐰", "#FFB8C1", "#F7BA88", "#FFE6E6", "#6B1B25", premium = true, accent = "#3BEB7B", decorations = "🥕 🐰 🎀 💜", font = "Patrick Hand", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F6FA89", mascot = "🐰", keyDeco = "🌸"),
            ThemeItem("Fluffy Candy Felt Plush", "Fancy Keyboard", "🍬", "#FFDBB8", "#EEF788", "#FFF6E6", "#6B431B", premium = true, accent = "#3BEBEB", decorations = "🧁 🍬 🌈 💖", font = "Pacifico", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#AFFA89", mascot = "🍬", keyDeco = "🍭"),
            ThemeItem("Fluffy Whale Ocean Plush", "Fancy Keyboard", "🐳", "#D9B8FF", "#F788F2", "#F6E6FF", "#401B6B", premium = true, accent = "#EBE53B", decorations = "🐠 💙 🌊 ⭐", font = "Gochi Hand", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FA89B3", mascot = "🐳", keyDeco = "🐚"),
            ThemeItem("Fluffy Spring Lamb Plush", "Fancy Keyboard", "🐑", "#B8F8FF", "#88ABF7", "#E6F8FF", "#1B636B", premium = true, accent = "#EB3B81", decorations = "🌼 🐑 🦋 💚", font = "Baloo 2", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#A789FA", mascot = "🐑", keyDeco = "🌷"),
            ThemeItem("Fluffy Autumn Fox Plush", "Fancy Keyboard", "🦊", "#CBFFB8", "#88F7AB", "#E8FFE6", "#306B1B", premium = true, accent = "#643BEB", decorations = "🍄 🦊 🌻 🧡", font = "Coiny", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#89FAEF", mascot = "🦊", keyDeco = "🍂"),
            ThemeItem("Fluffy Starry Night Plush", "Fancy Keyboard", "⭐", "#FFB8D3", "#F79E88", "#FFE6EB", "#6B1B3A", premium = true, accent = "#3BEB4F", decorations = "🪐 ⭐ 💜 🌟", font = "Architects Daughter", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FAE289", mascot = "⭐", keyDeco = "🌙"),
            ThemeItem("Soft Christmas Penguin Plush", "Fancy Keyboard", "🐧", "#FFB8E7", "#F78891", "#FFE6F2", "#6B1B50", premium = true, accent = "#58EB3B", decorations = "🎄 ❄️ 🎀 ⭐", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FAC289", mascot = "🐧", keyDeco = "❄️"),
            ThemeItem("Soft Snowman Cuddle Plush", "Fancy Keyboard", "⛄", "#FFB8F0", "#F7889E", "#FFE6F5", "#6B1B5A", premium = true, accent = "#6DEB3B", decorations = "⛄ ❄️ 🎄 ⭐", font = "Comfortaa", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FAB589", mascot = "⛄", keyDeco = "❄️"),
            ThemeItem("Soft Teddy Hug Plush", "Fancy Keyboard", "🧸", "#B8FFD7", "#88F5F7", "#E6FFF5", "#1B6B3E", premium = true, accent = "#DF3BEB", decorations = "🧸 🎀 💛 ✨", font = "Caveat", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#89B6FA", mascot = "🧸", keyDeco = "🎀"),
            ThemeItem("Soft Kitty Cuddle Plush", "Fancy Keyboard", "🐱", "#D7FFB8", "#88F799", "#ECFFE6", "#3E6B1B", premium = true, accent = "#463BEB", decorations = "🐱 🎀 🌸 💗", font = "Courgette", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#89FADC", mascot = "🐱", keyDeco = "🐾"),
            ThemeItem("Soft Bunny Fluff Plush", "Fancy Keyboard", "🐰", "#FFF0B8", "#CFF788", "#FFFEE6", "#6B5A1B", premium = true, accent = "#3BB9EB", decorations = "🐰 🌸 ☁️ ✨", font = "Patrick Hand", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#8FFA89", mascot = "🐰", keyDeco = "🌸"),
            ThemeItem("Soft Candy Felt Plush", "Fancy Keyboard", "🍬", "#E1FFB8", "#88F788", "#F0FFE6", "#4A6B1B", premium = true, accent = "#3B49EB", decorations = "🍬 🍭 💗 ✨", font = "Pacifico", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#89FACB", mascot = "🍬", keyDeco = "🍭"),
            ThemeItem("Soft Whale Ocean Plush", "Fancy Keyboard", "🐳", "#FFB8E4", "#F7888C", "#FFE6F1", "#6B1B4C", premium = true, accent = "#4FEB3B", decorations = "🐳 🌊 🐚 ✨", font = "Gochi Hand", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FAC789", mascot = "🐳", keyDeco = "🐚"),
            ThemeItem("Soft Spring Lamb Plush", "Fancy Keyboard", "🐑", "#B9B8FF", "#CB88F7", "#EAE6FF", "#1C1B6B", premium = true, accent = "#EB963B", decorations = "🐑 🌷 🌿 ✨", font = "Baloo 2", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FA89E5", mascot = "🐑", keyDeco = "🌷"),
            ThemeItem("Soft Autumn Fox Plush", "Fancy Keyboard", "🦊", "#B8FFE6", "#88DDF7", "#E6FFFA", "#1B6B4F", premium = true, accent = "#EB3BD0", decorations = "🦊 🍂 🍁 ✨", font = "Coiny", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#899EFA", mascot = "🦊", keyDeco = "🍂"),
            ThemeItem("Soft Starry Night Plush", "Fancy Keyboard", "⭐", "#FFDEB8", "#EAF788", "#FFF7E6", "#6B461B", premium = true, accent = "#3BE5EB", decorations = "⭐ 🌙 ☁️ ✨", font = "Architects Daughter", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#ABFA89", mascot = "⭐", keyDeco = "🌙"),
            ThemeItem("Dreamy Christmas Penguin Plush", "Fancy Keyboard", "🐧", "#FFDBB8", "#EEF788", "#FFF6E6", "#6B431B", premium = true, accent = "#3BEBEB", decorations = "🐧 ❄️ 🔔 🎁", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#AFFA89", mascot = "🐧", keyDeco = "❄️"),
            ThemeItem("Dreamy Snowman Cuddle Plush", "Fancy Keyboard", "⛄", "#FFD3B8", "#F7F488", "#FFF4E6", "#6B3A1B", premium = true, accent = "#3BEBD6", decorations = "❄️ 🧣 ⛄ ✨", font = "Comfortaa", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#BCFA89", mascot = "⛄", keyDeco = "❄️"),
            ThemeItem("Dreamy Teddy Hug Plush", "Fancy Keyboard", "🧸", "#B8D4FF", "#9C88F7", "#E6EBFF", "#1B3B6B", premium = true, accent = "#EB4C3B", decorations = "🧸 🍯 🌼 💗", font = "Caveat", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#E089FA", mascot = "🧸", keyDeco = "🎀"),
            ThemeItem("Dreamy Kitty Cuddle Plush", "Fancy Keyboard", "🐱", "#B8FFEC", "#88D4F7", "#E6FFFC", "#1B6B56", premium = true, accent = "#EB3BC2", decorations = "🐾 🧶 🐱 ✨", font = "Courgette", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#8995FA", mascot = "🐱", keyDeco = "🐾"),
            ThemeItem("Dreamy Bunny Fluff Plush", "Fancy Keyboard", "🐰", "#BBFFB8", "#88F7C3", "#E6FFE8", "#1F6B1B", premium = true, accent = "#8A3BEB", decorations = "🥕 🐰 🎀 💜", font = "Patrick Hand", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#89EDFA", mascot = "🐰", keyDeco = "🌸"),
            ThemeItem("Dreamy Candy Felt Plush", "Fancy Keyboard", "🍬", "#B8FFE1", "#88E5F7", "#E6FFF9", "#1B6B4A", premium = true, accent = "#EB3BDC", decorations = "🧁 🍬 🌈 💖", font = "Pacifico", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#89A6FA", mascot = "🍬", keyDeco = "🍭"),
            ThemeItem("Dreamy Whale Ocean Plush", "Fancy Keyboard", "🐳", "#FFDFB8", "#E9F788", "#FFF8E6", "#6B471B", premium = true, accent = "#3BE2EB", decorations = "🐠 💙 🌊 ⭐", font = "Gochi Hand", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#A9FA89", mascot = "🐳", keyDeco = "🐚"),
            ThemeItem("Dreamy Spring Lamb Plush", "Fancy Keyboard", "🐑", "#FFB8F2", "#F788A2", "#FFE6F6", "#6B1B5C", premium = true, accent = "#72EB3B", decorations = "🌼 🐑 🦋 💚", font = "Baloo 2", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FAB189", mascot = "🐑", keyDeco = "🌷"),
            ThemeItem("Dreamy Autumn Fox Plush", "Fancy Keyboard", "🦊", "#B8C5FF", "#B588F7", "#E6E6FF", "#1B2A6B", premium = true, accent = "#EB723B", decorations = "🍄 🦊 🌻 🧡", font = "Coiny", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F889FA", mascot = "🦊", keyDeco = "🍂"),
            ThemeItem("Dreamy Starry Night Plush", "Fancy Keyboard", "⭐", "#CDFFB8", "#88F7A8", "#E9FFE6", "#336B1B", premium = true, accent = "#5E3BEB", decorations = "🪐 ⭐ 💜 🌟", font = "Architects Daughter", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#89FAEB", mascot = "⭐", keyDeco = "🌙"),
            ThemeItem("Velvet Christmas Penguin Plush", "Fancy Keyboard", "🐧", "#4C8C3F", "#43BF77", "#E6FFE6", "#286B1B", premium = true, accent = "#753BEB", decorations = "🎄 ❄️ 🎀 ⭐", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#89FAFA", mascot = "🐧", keyDeco = "❄️"),
            ThemeItem("Velvet Snowman Cuddle Plush", "Fancy Keyboard", "⛄", "#CCFFB8", "#88F7A9", "#E8FFE6", "#326B1B", premium = true, accent = "#613BEB", decorations = "⛄ ❄️ 🎄 ⭐", font = "Comfortaa", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#89FAED", mascot = "⛄", keyDeco = "❄️"),
            ThemeItem("Velvet Teddy Hug Plush", "Fancy Keyboard", "🧸", "#873F8C", "#BF437F", "#FFE6FC", "#661B6B", premium = true, accent = "#9EEB3B", decorations = "🧸 🎀 💛 ✨", font = "Caveat", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FA9589", mascot = "🧸", keyDeco = "🎀"),
            ThemeItem("Velvet Kitty Cuddle Plush", "Fancy Keyboard", "🐱", "#BCB8FF", "#D088F7", "#EBE6FF", "#201B6B", premium = true, accent = "#EB9E3B", decorations = "🐱 🎀 🌸 💗", font = "Courgette", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FA89E0", mascot = "🐱", keyDeco = "🐾"),
            ThemeItem("Velvet Bunny Fluff Plush", "Fancy Keyboard", "🐰", "#3F768C", "#4354BF", "#E6F4FF", "#1B546B", premium = true, accent = "#EB3B61", decorations = "🐰 🌸 ☁️ ✨", font = "Patrick Hand", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#BC89FA", mascot = "🐰", keyDeco = "🌸"),
            ThemeItem("Velvet Candy Felt Plush", "Fancy Keyboard", "🍬", "#B8BEFF", "#C088F7", "#E8E6FF", "#1B216B", premium = true, accent = "#EB843B", decorations = "🍬 🍭 💗 ✨", font = "Pacifico", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FA89F1", mascot = "🍬", keyDeco = "🍭"),
            ThemeItem("Velvet Whale Ocean Plush", "Fancy Keyboard", "🐳", "#488C3F", "#43BF7D", "#E6FFE7", "#246B1B", premium = true, accent = "#7E3BEB", decorations = "🐳 🌊 🐚 ✨", font = "Gochi Hand", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#89F4FA", mascot = "🐳", keyDeco = "🐚"),
            ThemeItem("Velvet Spring Lamb Plush", "Fancy Keyboard", "🐑", "#FFDCB8", "#ECF788", "#FFF7E6", "#6B441B", premium = true, accent = "#3BE8EB", decorations = "🐑 🌷 🌿 ✨", font = "Baloo 2", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#ADFA89", mascot = "🐑", keyDeco = "🌷"),
            ThemeItem("Velvet Autumn Fox Plush", "Fancy Keyboard", "🦊", "#8C3F81", "#BF4364", "#FFE6F7", "#6B1B5F", premium = true, accent = "#78EB3B", decorations = "🦊 🍂 🍁 ✨", font = "Coiny", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FAAD89", mascot = "🦊", keyDeco = "🍂"),
            ThemeItem("Velvet Starry Night Plush", "Fancy Keyboard", "⭐", "#B8FDFF", "#88B3F7", "#E6FAFF", "#1B686B", premium = true, accent = "#EB3B8D", decorations = "⭐ 🌙 ☁️ ✨", font = "Architects Daughter", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#A089FA", mascot = "⭐", keyDeco = "🌙")
    )

    private fun blendHex(hex: String, other: String, ratio: Float): String {
        fun channel(value: String, start: Int): Int =
            value.substring(start, start + 2).toInt(16)
        val r = (channel(hex, 1) * (1 - ratio) + channel(other, 1) * ratio).toInt()
        val g = (channel(hex, 3) * (1 - ratio) + channel(other, 3) * ratio).toInt()
        val b = (channel(hex, 5) * (1 - ratio) + channel(other, 5) * ratio).toInt()
        return String.format("#%02X%02X%02X", r, g, b)
    }

    fun byName(name: String?): ThemeItem =
        allThemes.firstOrNull { it.name == name } ?: allThemes.first()

    /**
     * v6: per-theme number-row colour (user request 2026-12-13 — in the
     * reference app the number row shows inside every theme preview in
     * its own colour, and every theme's number colour must be different
     * and attractive, never one uniform colour for all).
     *
     * Derived from the theme's accent hue, rotated by 47 degrees per
     * theme index (golden-angle style stride), with saturation/value
     * also varying by index — so neighbouring themes in the grid always
     * show clearly different number colours and no two of the 450 themes
     * share the same one. If the result would sit too close to a vivid
     * key colour, the hue is pushed another 90 degrees so the numbers
     * always contrast with the letter keys. Same function is used by
     * the app previews (grid/dialog/Mine/DIY) and the real keyboard, so
     * preview and keyboard always match.
     */
    fun numberRowColorHex(theme: ThemeItem): String {
        val index = allThemes.indexOfFirst { it.name == theme.name }
            .coerceAtLeast(0)
        val accentHsv = rgbToHsv(hexToRgb(theme.accent))
        var hue = (accentHsv[0] + index * 47.0) % 360.0
        val keyHsv = rgbToHsv(hexToRgb(theme.keyColor))
        if (keyHsv[1] > 0.35) {
            var diff = kotlin.math.abs(hue - keyHsv[0]) % 360.0
            if (diff > 180.0) diff = 360.0 - diff
            if (diff < 45.0) hue = (hue + 90.0) % 360.0
        }
        val saturation = 0.70 + ((index * 29) % 27) / 100.0
        val value = 0.76 + ((index * 17) % 22) / 100.0
        val rgb = hsvToRgb(hue, saturation, value)
        return String.format("#%02X%02X%02X", rgb[0], rgb[1], rgb[2])
    }

    /** Readable digit colour on top of [numberRowColorHex]. */
    fun numberRowTextColorHex(theme: ThemeItem): String {
        val rgb = hexToRgb(numberRowColorHex(theme))
        val luminance =
            (0.299 * rgb[0] + 0.587 * rgb[1] + 0.114 * rgb[2]) / 255.0
        return if (luminance > 0.62) "#1F2937" else "#FFFFFF"
    }

    private fun hexToRgb(hex: String): IntArray {
        val clean = hex.removePrefix("#")
        return intArrayOf(
            clean.substring(0, 2).toInt(16),
            clean.substring(2, 4).toInt(16),
            clean.substring(4, 6).toInt(16)
        )
    }

    /** Returns hue 0..360, saturation 0..1, value 0..1. */
    private fun rgbToHsv(rgb: IntArray): DoubleArray {
        val r = rgb[0] / 255.0
        val g = rgb[1] / 255.0
        val b = rgb[2] / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min
        var hue = when {
            delta == 0.0 -> 0.0
            max == r -> 60.0 * (((g - b) / delta) % 6.0)
            max == g -> 60.0 * ((b - r) / delta + 2.0)
            else -> 60.0 * ((r - g) / delta + 4.0)
        }
        if (hue < 0.0) hue += 360.0
        val saturation = if (max == 0.0) 0.0 else delta / max
        return doubleArrayOf(hue, saturation, max)
    }

    private fun hsvToRgb(hue: Double, saturation: Double, value: Double): IntArray {
        val c = value * saturation
        val x = c * (1.0 - kotlin.math.abs((hue / 60.0) % 2.0 - 1.0))
        val m = value - c
        val (r, g, b) = when {
            hue < 60.0 -> Triple(c, x, 0.0)
            hue < 120.0 -> Triple(x, c, 0.0)
            hue < 180.0 -> Triple(0.0, c, x)
            hue < 240.0 -> Triple(0.0, x, c)
            hue < 300.0 -> Triple(x, 0.0, c)
            else -> Triple(c, 0.0, x)
        }
        return intArrayOf(
            ((r + m) * 255).toInt().coerceIn(0, 255),
            ((g + m) * 255).toInt().coerceIn(0, 255),
            ((b + m) * 255).toInt().coerceIn(0, 255)
        )
    }
}
