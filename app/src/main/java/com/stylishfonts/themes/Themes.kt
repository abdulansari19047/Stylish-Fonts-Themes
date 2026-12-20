package com.stylishfonts.themes

/**
 * Keyboard themes for Stylish Fonts & Themes (Phase 1 v9 — 450 themes).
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
    val keyDeco: String = "",
    /** v9 Fancy plush: background image asset (fancy_XX.webp), "" = none. */
    val imageAsset: String = ""
)

object Themes {

    /** Category chips shown on the Themes tab (label includes its emoji). */
    val categories: List<Pair<String, String>> = listOf(
        "All" to "✨ All",
        "Trending" to "🔥 Trending",
        "Fancy Keyboard" to "🧸 Fancy Keyboard",
        "Cute Plush" to "🎀 Cute Plush",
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
        handcrafted + generatedThemes() + premiumThemes() + plushThemes() + cutePlushThemes()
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
     * 50 Fancy Keyboard plush themes (v11): first 20 colours from
     * the user reference images (pink/sky-blue/cream/deep-green/
     * purple festive + texture swatches), next 30 own colours.
     * Cream puffy keys, black/dark-green letters, RED accent char
     * keys (W, G) and RED function keys (shift, enter, delete),
     * distinct number-row colour = accent. Baked previews +
     * plush background images in assets. premium = true is data
     * only; UI locks stay OFF in test period.
     */
    private fun plushThemes(): List<ThemeItem> = listOf(
        ThemeItem("Reference Pink Penguin Plush", "Fancy Keyboard", "🐧", "#F7A8C4", "#B2798D", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🎄 ❄️ 🎀 ⭐", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FBD3E0", imageAsset = "fancy_01.webp"),
        ThemeItem("Reference Sky Blue Penguin Plush", "Fancy Keyboard", "🐧", "#8ECDF0", "#6694AD", "#FFF8EE", "#1A1A1A", premium = true, accent = "#1565C0", decorations = "❄️ ⛄ 🎄 ⭐", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#BFE3F7", imageAsset = "fancy_02.webp"),
        ThemeItem("Reference Cream Fox Plush", "Fancy Keyboard", "🦊", "#EAD9B8", "#A89C84", "#FFF8EE", "#14532D", premium = true, accent = "#B91C1C", decorations = "🦊 🎁 ❄️ ⭐", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#D9B380", imageAsset = "fancy_03.webp"),
        ThemeItem("Reference Deep Green Snowman Plush", "Fancy Keyboard", "⛄", "#14532D", "#0E3C20", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "⛄ ❄️ 🎄 ⭐", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#BFE3C6", imageAsset = "fancy_04.webp"),
        ThemeItem("Reference Purple Festive Plush", "Fancy Keyboard", "🎄", "#7C3AED", "#592AAB", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🎄 ⭐ 🔔 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#DDD6FE", imageAsset = "fancy_05.webp"),
        ThemeItem("Texture Green Fur Plush", "Fancy Keyboard", "🌲", "#2E7D4F", "#215A39", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🌲 ❄️ ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#BFE3C6", imageAsset = "fancy_06.webp"),
        ThemeItem("Texture Pink Fur Plush", "Fancy Keyboard", "🌸", "#F9C6D8", "#B38F9C", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C2185B", decorations = "🌸 🎀 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FDE7F0", imageAsset = "fancy_07.webp"),
        ThemeItem("Texture Brown Fur Plush", "Fancy Keyboard", "🧸", "#B07D4F", "#7F5A39", "#FFF8EE", "#1A1A1A", premium = true, accent = "#6D3B12", decorations = "🧸 🍯 🌼 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#E4C08A", imageAsset = "fancy_08.webp"),
        ThemeItem("Texture Red Velvet Plush", "Fancy Keyboard", "❤️", "#B91C1C", "#851414", "#FFF8EE", "#1A1A1A", premium = true, accent = "#14532D", decorations = "❤️ 🎀 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#F3C2C2", imageAsset = "fancy_09.webp"),
        ThemeItem("Texture Blue Fur Plush", "Fancy Keyboard", "💙", "#93C5FD", "#6A8EB6", "#FFF8EE", "#1A1A1A", premium = true, accent = "#1D4ED8", decorations = "💙 ❄️ ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#D6EEFB", imageAsset = "fancy_10.webp"),
        ThemeItem("Texture Cream Wool Plush", "Fancy Keyboard", "🤍", "#F5EEDD", "#B0AB9F", "#FFF8EE", "#14532D", premium = true, accent = "#B45309", decorations = "🤍 🌼 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#EAD9B8", imageAsset = "fancy_11.webp"),
        ThemeItem("Texture Quilt Pink Plush", "Fancy Keyboard", "🎀", "#F7B6C8", "#B28390", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C2185B", decorations = "🎀 💗 🌸 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FDE7F0", imageAsset = "fancy_12.webp"),
        ThemeItem("Texture Knit Burgundy Plush", "Fancy Keyboard", "🧶", "#8E2A3C", "#661E2B", "#FFF8EE", "#1A1A1A", premium = true, accent = "#14532D", decorations = "🧶 ❤️ ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#E8C4CC", imageAsset = "fancy_13.webp"),
        ThemeItem("Texture White Snow Plush", "Fancy Keyboard", "❄️", "#F1F5F9", "#AEB0B3", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "❄️ ⛄ ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#DCE9F5", imageAsset = "fancy_14.webp"),
        ThemeItem("Texture Sage Green Plush", "Fancy Keyboard", "🌿", "#A8C3A0", "#798C73", "#FFF8EE", "#14532D", premium = true, accent = "#2E7D4F", decorations = "🌿 🍃 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#DCEBD6", imageAsset = "fancy_15.webp"),
        ThemeItem("Candy Pink Plush", "Fancy Keyboard", "🍬", "#F472B6", "#B05283", "#FFF8EE", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🍬 🍭 💗 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FBD3E0", imageAsset = "fancy_16.webp"),
        ThemeItem("Holly Green Plush", "Fancy Keyboard", "🎄", "#166534", "#104925", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🎄 🔔 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#BFE3C6", imageAsset = "fancy_17.webp"),
        ThemeItem("Santa Red Plush", "Fancy Keyboard", "🎅", "#DC2626", "#9E1B1B", "#FFF8EE", "#1A1A1A", premium = true, accent = "#14532D", decorations = "🎅 🎄 ❄️ 🎁", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#F3C2C2", imageAsset = "fancy_18.webp"),
        ThemeItem("Ice Blue Plush", "Fancy Keyboard", "🧊", "#BAE6FD", "#86A6B6", "#FFF8EE", "#1A1A1A", premium = true, accent = "#0277BD", decorations = "🧊 ❄️ ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#E3F3FE", imageAsset = "fancy_19.webp"),
        ThemeItem("Golden Garland Plush", "Fancy Keyboard", "⭐", "#D97706", "#9C5604", "#FFF8EE", "#1A1A1A", premium = true, accent = "#8E2A3C", decorations = "⭐ 🎄 🔔 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#F5DEB0", imageAsset = "fancy_20.webp"),
        ThemeItem("Black Lamb Plush", "Fancy Keyboard", "🐑", "#23232D", "#191920", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🐑 🌙 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#C9CBD6", imageAsset = "fancy_21.webp"),
        ThemeItem("White Kitten Plush", "Fancy Keyboard", "🐱", "#FAF7F0", "#B4B2AD", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🐱 🎀 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#EAD9B8", imageAsset = "fancy_22.webp"),
        ThemeItem("Lavender Bunny Plush", "Fancy Keyboard", "🐰", "#B79CED", "#8470AB", "#FFF8EE", "#1A1A1A", premium = true, accent = "#6A1B9A", decorations = "🐰 🌸 ☁️ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#E9DFFB", imageAsset = "fancy_23.webp"),
        ThemeItem("Mint Whale Plush", "Fancy Keyboard", "🐳", "#7FD1BE", "#5B9689", "#FFF8EE", "#14532D", premium = true, accent = "#00695C", decorations = "🐳 🌊 🐚 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#D9F5EC", imageAsset = "fancy_24.webp"),
        ThemeItem("Orange Fox Plush", "Fancy Keyboard", "🦊", "#F08A3C", "#AD632B", "#FFF8EE", "#1A1A1A", premium = true, accent = "#BF360C", decorations = "🦊 🍂 🍁 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FBE0C8", imageAsset = "fancy_25.webp"),
        ThemeItem("Navy Starry Plush", "Fancy Keyboard", "⭐", "#1E3A6E", "#162A4F", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "⭐ 🌙 ☁️ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#B9CBE8", imageAsset = "fancy_26.webp"),
        ThemeItem("Rose Gold Plush", "Fancy Keyboard", "🌹", "#E8B4A6", "#A78278", "#FFF8EE", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🌹 💗 ✨ ⭐", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F7DDD5", imageAsset = "fancy_27.webp"),
        ThemeItem("Teal Ocean Plush", "Fancy Keyboard", "🌊", "#14919B", "#0E6870", "#FFF8EE", "#1A1A1A", premium = true, accent = "#004D5A", decorations = "🌊 🐚 ⭐ ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#BDE8EC", imageAsset = "fancy_28.webp"),
        ThemeItem("Mustard Teddy Plush", "Fancy Keyboard", "🧸", "#D9A62E", "#9C7821", "#FFF8EE", "#1A1A1A", premium = true, accent = "#7A4A00", decorations = "🧸 🍯 🌻 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#F2DFAC", imageAsset = "fancy_29.webp"),
        ThemeItem("Coral Candy Plush", "Fancy Keyboard", "🍭", "#F8836B", "#B35E4D", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🍭 🍬 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FBD3C8", imageAsset = "fancy_30.webp"),
        ThemeItem("Indigo Night Plush", "Fancy Keyboard", "🌙", "#3F4FA8", "#2D3979", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🌙 ⭐ ☁️ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#C3CAF0", imageAsset = "fancy_31.webp"),
        ThemeItem("Plum Velvet Plush", "Fancy Keyboard", "💜", "#7E3A7E", "#5B2A5B", "#FFF8EE", "#1A1A1A", premium = true, accent = "#4A145A", decorations = "💜 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#E3C6E3", imageAsset = "fancy_32.webp"),
        ThemeItem("Emerald Plush", "Fancy Keyboard", "💚", "#0E9F6E", "#0A724F", "#FFF8EE", "#14532D", premium = true, accent = "#065F46", decorations = "💚 🌿 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#BDEBD6", imageAsset = "fancy_33.webp"),
        ThemeItem("Lemon Bunny Plush", "Fancy Keyboard", "🍋", "#F2D24B", "#AE9736", "#FFF8EE", "#1A1A1A", premium = true, accent = "#B45309", decorations = "🍋 🌼 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FAEDB0", imageAsset = "fancy_34.webp"),
        ThemeItem("Peach Kitten Plush", "Fancy Keyboard", "🍑", "#F7BE98", "#B2896D", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C2410C", decorations = "🍑 🌸 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FBE3D0", imageAsset = "fancy_35.webp"),
        ThemeItem("Charcoal Plush", "Fancy Keyboard", "🖤", "#3A3F4A", "#2A2D35", "#FFF8EE", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🖤 ⭐ ✨ 🌙", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#C9CBD6", imageAsset = "fancy_36.webp"),
        ThemeItem("Silver Snow Plush", "Fancy Keyboard", "✨", "#C7CEDA", "#8F949D", "#FFF8EE", "#1A1A1A", premium = true, accent = "#455A7A", decorations = "✨ ❄️ ⭐ ⛄", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#E8EDF4", imageAsset = "fancy_37.webp"),
        ThemeItem("Copper Fox Plush", "Fancy Keyboard", "🦊", "#B87333", "#845325", "#FFF8EE", "#1A1A1A", premium = true, accent = "#6D3B12", decorations = "🦊 🍂 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#EBC9A8", imageAsset = "fancy_38.webp"),
        ThemeItem("Denim Blue Plush", "Fancy Keyboard", "👖", "#5B7FB4", "#425B82", "#FFF8EE", "#1A1A1A", premium = true, accent = "#1E3A6E", decorations = "💙 ⭐ ✨ 🌊", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#C3D4EE", imageAsset = "fancy_39.webp"),
        ThemeItem("Blush Rose Plush", "Fancy Keyboard", "🌷", "#F2C4CE", "#AE8D94", "#FFF8EE", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🌷 💗 🎀 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FBE3E8", imageAsset = "fancy_40.webp"),
        ThemeItem("Olive Garden Plush", "Fancy Keyboard", "🫒", "#7A8B3D", "#58642C", "#FFF8EE", "#14532D", premium = true, accent = "#3E4A14", decorations = "🌿 🍃 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#DCE3BC", imageAsset = "fancy_41.webp"),
        ThemeItem("Turquoise Whale Plush", "Fancy Keyboard", "🐳", "#2BB3A3", "#1F8175", "#FFF8EE", "#1A1A1A", premium = true, accent = "#00695C", decorations = "🐳 🌊 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#BDEBE4", imageAsset = "fancy_42.webp"),
        ThemeItem("Magenta Party Plush", "Fancy Keyboard", "🎉", "#C93A9E", "#912A72", "#FFF8EE", "#1A1A1A", premium = true, accent = "#7B1FA2", decorations = "🎉 💗 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F3C2E2", imageAsset = "fancy_43.webp"),
        ThemeItem("Maroon Velvet Plush", "Fancy Keyboard", "🍷", "#6E1423", "#4F0E19", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🍷 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#E3B7BE", imageAsset = "fancy_44.webp"),
        ThemeItem("Forest Pine Plush", "Fancy Keyboard", "🌲", "#1E5631", "#163E23", "#FFF8EE", "#14532D", premium = true, accent = "#C62828", decorations = "🌲 ❄️ ⭐ 🎄", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#BFE3C6", imageAsset = "fancy_45.webp"),
        ThemeItem("Apricot Teddy Plush", "Fancy Keyboard", "🧸", "#F2B880", "#AE845C", "#FFF8EE", "#1A1A1A", premium = true, accent = "#B45309", decorations = "🧸 🍯 🌼 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FBE3D0", imageAsset = "fancy_46.webp"),
        ThemeItem("Slate Lamb Plush", "Fancy Keyboard", "🐑", "#5A6B84", "#414D5F", "#FFF8EE", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🐑 ☁️ ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#CBD6E6", imageAsset = "fancy_47.webp"),
        ThemeItem("Hot Pink Plush", "Fancy Keyboard", "💗", "#EC407A", "#AA2E58", "#FFF8EE", "#1A1A1A", premium = true, accent = "#880E4F", decorations = "💗 🎀 ⭐ ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#F8BBD0", imageAsset = "fancy_48.webp"),
        ThemeItem("Aqua Bubble Plush", "Fancy Keyboard", "🫧", "#6FD3E7", "#5098A6", "#FFF8EE", "#1A1A1A", premium = true, accent = "#0277BD", decorations = "🫧 🌊 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#D2F2F9", imageAsset = "fancy_49.webp"),
        ThemeItem("Ivory Pearl Plush", "Fancy Keyboard", "🤍", "#F7F1E3", "#B2AEA3", "#FFF8EE", "#14532D", premium = true, accent = "#B45309", decorations = "🤍 ✨ 🌼 ⭐", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#EAD9B8", imageAsset = "fancy_50.webp")
    )

    /**
     * 50 Cute Plush themes (v18, user-approved samples 2026-12-20):
     * 22 pink + 28 other colours, own "Cute Plush" section. Baked
     * preview, Customize start and real IME all render from these
     * same values + cute_XX plush asset (accent = number colour,
     * red W/G + shift/delete/enter, square puffy keys, uppercase).
     * premium = true is data only; UI locks stay OFF in test period.
     */
    private fun cutePlushThemes(): List<ThemeItem> = listOf(
        ThemeItem("Baby Pink Bunny", "Cute Plush", "🐰", "#F7A8C8", "#B27990", "#FDE7F1", "#1A1A1A", premium = true, accent = "#C2185B", decorations = "🎀 🌸 💗 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐰", imageAsset = "cute_01.webp"),
        ThemeItem("Hot Pink Kitty", "Cute Plush", "🐱", "#E91E7A", "#A81658", "#F9B7D3", "#1A1A1A", premium = true, accent = "#7B0D3E", decorations = "💗 🎀 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐱", imageAsset = "cute_02.webp"),
        ThemeItem("Rose Gold Teddy", "Cute Plush", "🧸", "#E39AA6", "#A36F78", "#F6D7CE", "#1A1A1A", premium = true, accent = "#B8860B", decorations = "⭐ 🌹 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🧸", imageAsset = "cute_03.webp"),
        ThemeItem("Blush Penguin", "Cute Plush", "🐧", "#F6C6B8", "#B18F84", "#FDEBE3", "#14532D", premium = true, accent = "#00796B", decorations = "❄️ 🎀 💗 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#BFE8D2", mascot = "🐧", imageAsset = "cute_04.webp"),
        ThemeItem("Lavender-Pink Lamb", "Cute Plush", "🐑", "#D8A0D8", "#9C739C", "#F0DFF5", "#1A1A1A", premium = true, accent = "#6A1B9A", decorations = "🌸 💜 🎀 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#B39DDB", mascot = "🐑", imageAsset = "cute_05.webp"),
        ThemeItem("Candy Pink Fox", "Cute Plush", "🦊", "#F472B6", "#B05283", "#FBD3E8", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🍬 🍭 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🦊", imageAsset = "cute_06.webp"),
        ThemeItem("Bubblegum Bear", "Cute Plush", "🧸", "#F78FB3", "#B26781", "#FCE0EC", "#1A1A1A", premium = true, accent = "#C2185B", decorations = "🫧 🍬 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#BDE8F5", mascot = "🧸", imageAsset = "cute_07.webp"),
        ThemeItem("Sakura Pink Kitty", "Cute Plush", "🐱", "#F8BBD0", "#B38796", "#FDEBF2", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🌸 🎀 💗 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#C8E6C9", mascot = "🐱", imageAsset = "cute_08.webp"),
        ThemeItem("Strawberry Milk Bunny", "Cute Plush", "🍓", "#F48FB1", "#B0677F", "#FDE8EF", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🍓 🎀 💗 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐰", imageAsset = "cute_09.webp"),
        ThemeItem("Coral Pink Panda", "Cute Plush", "🐼", "#F8837A", "#B35E58", "#FBD9D3", "#1A1A1A", premium = true, accent = "#D84315", decorations = "🌸 💗 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF3C4", mascot = "🐼", imageAsset = "cute_10.webp"),
        ThemeItem("Magenta Party Cat", "Cute Plush", "🎉", "#C93A9E", "#912A72", "#F3C2E2", "#1A1A1A", premium = true, accent = "#7B1FA2", decorations = "🎉 ⭐ 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🐱", imageAsset = "cute_11.webp"),
        ThemeItem("Powder Pink Lamb", "Cute Plush", "🐑", "#F5C6D6", "#B08F9A", "#FDEBF1", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🎀 🌸 💗 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#D1C4E9", mascot = "🐑", imageAsset = "cute_12.webp"),
        ThemeItem("Raspberry Teddy", "Cute Plush", "🧸", "#C2185B", "#8C1142", "#F3B8CE", "#1A1A1A", premium = true, accent = "#6A0D2E", decorations = "🍓 💗 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🧸", imageAsset = "cute_13.webp"),
        ThemeItem("Peach Pink Fox", "Cute Plush", "🍑", "#F7A98B", "#B27A64", "#FBE3D5", "#1A1A1A", premium = true, accent = "#C2410C", decorations = "🍑 🌸 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FBD3E0", mascot = "🦊", imageAsset = "cute_14.webp"),
        ThemeItem("Fuchsia Penguin", "Cute Plush", "🐧", "#CE2A9E", "#941E72", "#F5BFE3", "#1A1A1A", premium = true, accent = "#6A1B9A", decorations = "❄️ 💗 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#BDE8F5", mascot = "🐧", imageAsset = "cute_15.webp"),
        ThemeItem("Rose Quartz Bunny", "Cute Plush", "🌹", "#E8A2B8", "#A77584", "#F9E1E8", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🌹 🎀 💗 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐰", imageAsset = "cute_16.webp"),
        ThemeItem("Pink Velvet Reindeer", "Cute Plush", "🦌", "#B03A5B", "#7F2A42", "#EFC3D0", "#1A1A1A", premium = true, accent = "#6E1423", decorations = "🎄 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🦌", imageAsset = "cute_17.webp"),
        ThemeItem("Cotton Candy Kitty", "Cute Plush", "🍭", "#F9A8D4", "#B37999", "#FCE4F3", "#1A1A1A", premium = true, accent = "#C2185B", decorations = "🍭 ☁️ 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#BDE8F5", mascot = "🐱", imageAsset = "cute_18.webp"),
        ThemeItem("Watermelon Pink Panda", "Cute Plush", "🍉", "#F95D7A", "#B34358", "#FBCBD6", "#1A1A1A", premium = true, accent = "#2E7D32", decorations = "🍉 🌸 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#C8E6C9", mascot = "🐼", imageAsset = "cute_19.webp"),
        ThemeItem("Ballet Pink Lamb", "Cute Plush", "🩰", "#F2C4CE", "#AE8D94", "#FBE9EE", "#1A1A1A", premium = true, accent = "#AD1457", decorations = "🩰 🎀 🌸 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐑", imageAsset = "cute_20.webp"),
        ThemeItem("Neon Pink Fox", "Cute Plush", "🦊", "#FF2E93", "#B8216A", "#FFB9D9", "#1A1A1A", premium = true, accent = "#880E4F", decorations = "💗 ⭐ ✨ 🎀", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF3C4", mascot = "🦊", imageAsset = "cute_21.webp"),
        ThemeItem("Pearl Pink Bear", "Cute Plush", "🤍", "#F6D5DC", "#B1999E", "#FCF0F2", "#14532D", premium = true, accent = "#AD1457", decorations = "🤍 ✨ 🌸 ⭐", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#EAD9B8", mascot = "🧸", imageAsset = "cute_22.webp"),
        ThemeItem("Sky Blue Penguin", "Cute Plush", "🐧", "#6EC1E8", "#4F8BA7", "#CDEAF8", "#1A1A1A", premium = true, accent = "#1565C0", decorations = "❄️ ⛄ ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐧", imageAsset = "cute_23.webp"),
        ThemeItem("Mint Panda", "Cute Plush", "🐼", "#7FD1BE", "#5B9689", "#D9F5EC", "#14532D", premium = true, accent = "#C62828", decorations = "🌿 🎄 ⭐ ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐼", imageAsset = "cute_24.webp"),
        ThemeItem("Lavender Kitty", "Cute Plush", "🐱", "#B79CED", "#8470AB", "#E9DFFB", "#1A1A1A", premium = true, accent = "#6A1B9A", decorations = "🌸 🎀 ☁️ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FBD3E0", mascot = "🐱", imageAsset = "cute_25.webp"),
        ThemeItem("Red Cream Reindeer", "Cute Plush", "🦌", "#C62828", "#8F1D1D", "#F3C2C2", "#1A1A1A", premium = true, accent = "#14532D", decorations = "🎄 ⭐ ❄️ 🎁", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🦌", imageAsset = "cute_26.webp"),
        ThemeItem("Navy Night Fox", "Cute Plush", "🦊", "#1E3A6E", "#162A4F", "#B9CBE8", "#B8860B", premium = true, accent = "#D97706", decorations = "🌙 ⭐ ☁️ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🦊", imageAsset = "cute_27.webp"),
        ThemeItem("Deep Green Snowman", "Cute Plush", "⛄", "#14532D", "#0E3C20", "#BFE3C6", "#14532D", premium = true, accent = "#C62828", decorations = "⛄ ❄️ 🎄 ⭐", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "⛄", imageAsset = "cute_28.webp"),
        ThemeItem("Cream Teddy", "Cute Plush", "🧸", "#EAD9B8", "#A89C84", "#F7EEDD", "#14532D", premium = true, accent = "#B45309", decorations = "🧸 🍯 🌼 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#E4C08A", mascot = "🧸", imageAsset = "cute_29.webp"),
        ThemeItem("Purple Bunny", "Cute Plush", "🐰", "#7C3AED", "#592AAB", "#DDD6FE", "#1A1A1A", premium = true, accent = "#4A148C", decorations = "🐰 🌙 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FBD3E0", mascot = "🐰", imageAsset = "cute_30.webp"),
        ThemeItem("White Kitten", "Cute Plush", "🐱", "#FAF7F0", "#B4B2AD", "#FDFBF7", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🐱 🎀 💗 ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FBD3E0", mascot = "🐱", imageAsset = "cute_31.webp"),
        ThemeItem("Teal Whale", "Cute Plush", "🐳", "#14919B", "#0E6870", "#BDE8EC", "#1A1A1A", premium = true, accent = "#004D5A", decorations = "🐳 🌊 🐚 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐳", imageAsset = "cute_32.webp"),
        ThemeItem("Orange Fox", "Cute Plush", "🦊", "#F08A3C", "#AD632B", "#FBE0C8", "#1A1A1A", premium = true, accent = "#BF360C", decorations = "🦊 🍂 🍁 ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🦊", imageAsset = "cute_33.webp"),
        ThemeItem("Mustard Bear", "Cute Plush", "🧸", "#D9A62E", "#9C7821", "#F2DFAC", "#1A1A1A", premium = true, accent = "#7A4A00", decorations = "🧸 🍯 🌻 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🧸", imageAsset = "cute_34.webp"),
        ThemeItem("Emerald Panda", "Cute Plush", "🐼", "#0E9F6E", "#0A724F", "#BDEBD6", "#14532D", premium = true, accent = "#065F46", decorations = "💚 🌿 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐼", imageAsset = "cute_35.webp"),
        ThemeItem("Burgundy Reindeer", "Cute Plush", "🦌", "#8E2A3C", "#661E2B", "#E8C4CC", "#1A1A1A", premium = true, accent = "#4A0E1C", decorations = "🍷 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🦌", imageAsset = "cute_36.webp"),
        ThemeItem("Ice Blue Penguin", "Cute Plush", "🧊", "#BAE6FD", "#86A6B6", "#E3F3FE", "#1A1A1A", premium = true, accent = "#0277BD", decorations = "🧊 ❄️ ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐧", imageAsset = "cute_37.webp"),
        ThemeItem("Chocolate Teddy", "Cute Plush", "🍫", "#7B4A2B", "#59351F", "#E4C8B0", "#1A1A1A", premium = true, accent = "#4E2A14", decorations = "🍫 🧸 💗 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🧸", imageAsset = "cute_38.webp"),
        ThemeItem("Sage Lamb", "Cute Plush", "🌿", "#A8C3A0", "#798C73", "#DCEBD6", "#14532D", premium = true, accent = "#2E7D4F", decorations = "🌿 🍃 ⭐ ✨", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐑", imageAsset = "cute_39.webp"),
        ThemeItem("Indigo Owl", "Cute Plush", "🦉", "#3F4FA8", "#2D3979", "#C3CAF0", "#1A1A1A", premium = true, accent = "#1A237E", decorations = "🦉 🌙 ⭐ ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🦉", imageAsset = "cute_40.webp"),
        ThemeItem("Turquoise Whale", "Cute Plush", "🐳", "#2BB3A3", "#1F8175", "#BDEBE4", "#1A1A1A", premium = true, accent = "#00695C", decorations = "🐳 🌊 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐳", imageAsset = "cute_41.webp"),
        ThemeItem("Lemon Bunny", "Cute Plush", "🍋", "#F2D24B", "#AE9736", "#FAEDB0", "#1A1A1A", premium = true, accent = "#B45309", decorations = "🍋 🌼 ⭐ ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐰", imageAsset = "cute_42.webp"),
        ThemeItem("Charcoal Cat", "Cute Plush", "🐱", "#3A3F4A", "#2A2D35", "#C9CBD6", "#1A1A1A", premium = true, accent = "#C62828", decorations = "🖤 ⭐ ✨ 🌙", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐱", imageAsset = "cute_43.webp"),
        ThemeItem("Plum Kitty", "Cute Plush", "💜", "#7E3A7E", "#5B2A5B", "#E3C6E3", "#1A1A1A", premium = true, accent = "#4A145A", decorations = "💜 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐱", imageAsset = "cute_44.webp"),
        ThemeItem("Aqua Whale", "Cute Plush", "🫧", "#6FD3E7", "#5098A6", "#D2F2F9", "#1A1A1A", premium = true, accent = "#0277BD", decorations = "🫧 🌊 ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐳", imageAsset = "cute_45.webp"),
        ThemeItem("Maroon Reindeer", "Cute Plush", "🦌", "#6E1423", "#4F0E19", "#E3B7BE", "#1A1A1A", premium = true, accent = "#3E0A13", decorations = "🍷 ⭐ 🎀 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#F2D38A", mascot = "🦌", imageAsset = "cute_46.webp"),
        ThemeItem("Forest Fox", "Cute Plush", "🌲", "#1E5631", "#163E23", "#BFE3C6", "#14532D", premium = true, accent = "#C62828", decorations = "🌲 ❄️ ⭐ 🎄", font = "Fredoka", gradientDir = 2, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🦊", imageAsset = "cute_47.webp"),
        ThemeItem("Apricot Teddy", "Cute Plush", "🧸", "#F2B880", "#AE845C", "#FBE3D0", "#1A1A1A", premium = true, accent = "#B45309", decorations = "🧸 🍯 🌼 ✨", font = "Fredoka", gradientDir = 3, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🧸", imageAsset = "cute_48.webp"),
        ThemeItem("Slate Lamb", "Cute Plush", "🐑", "#5A6B84", "#414D5F", "#CBD6E6", "#1A1A1A", premium = true, accent = "#D97706", decorations = "🐑 ☁️ ⭐ ✨", font = "Fredoka", gradientDir = 0, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🐑", imageAsset = "cute_49.webp"),
        ThemeItem("Golden Garland Bear", "Cute Plush", "⭐", "#D97706", "#9C5604", "#F5DEB0", "#1A1A1A", premium = true, accent = "#8E2A3C", decorations = "⭐ 🎄 🔔 ✨", font = "Fredoka", gradientDir = 1, keyStyle = "Plush", altKeyColor = "#FFF8EE", mascot = "🧸", imageAsset = "cute_50.webp")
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
    private val numberColorCache = HashMap<String, String>()

    fun numberRowColorHex(theme: ThemeItem): String {
        // v11 Fancy plush: exact reference number colour (accent).
        if (theme.imageAsset.isNotEmpty()) return theme.accent
        // v18: cached — was indexOfFirst over all themes + HSV math
        // for every number key on every keyboard build.
        numberColorCache[theme.name]?.let { return it }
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
        val hex = String.format("#%02X%02X%02X", rgb[0], rgb[1], rgb[2])
        numberColorCache[theme.name] = hex
        return hex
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
