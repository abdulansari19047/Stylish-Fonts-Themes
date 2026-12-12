package com.stylishfonts.themes

/**
 * Real keyboard letter fonts bundled with the app (Phase 1 v4).
 *
 * User feedback on v2: every theme preview showed the same letter style.
 * Like the reference app, each theme now has its own letter font, and the
 * Fonts tab lists these fonts written in themselves.
 *
 * All 40 fonts are open-license (SIL Open Font License 1.1, except
 * Mountains of Christmas and Irish Grover under Apache License 2.0) from Google
 * Fonts — see FONTS-LICENSE.md in the project root. No proprietary fonts
 * from any other app are used.
 */
data class KeyboardFont(
    val name: String,
    /** Short mood label shown under the font name in the Fonts tab. */
    val mood: String,
    val resId: Int
)

object KeyboardFonts {

    val all: List<KeyboardFont> = listOf(
        KeyboardFont("Baloo 2", "Rounded & cute", R.font.baloo2),
        KeyboardFont("Fredoka", "Soft & friendly", R.font.fredoka),
        KeyboardFont("Patrick Hand", "Handwritten", R.font.patrickhand),
        KeyboardFont("Caveat", "Handwriting script", R.font.caveat),
        KeyboardFont("Dancing Script", "Elegant script", R.font.dancingscript),
        KeyboardFont("Pacifico", "Retro script", R.font.pacifico),
        KeyboardFont("Lobster", "Bold display", R.font.lobster),
        KeyboardFont("Righteous", "Strong display", R.font.righteous),
        KeyboardFont("Playfair Display", "Classic serif", R.font.playfair),
        KeyboardFont("Nunito", "Soft & clean", R.font.nunito),
        KeyboardFont("Comfortaa", "Round & modern", R.font.comfortaa),
        KeyboardFont("Orbitron", "Futuristic", R.font.orbitron),
        KeyboardFont("Audiowide", "Neon tech", R.font.audiowide),
        KeyboardFont("Pixelify Sans", "Pixel game", R.font.pixelify),
        KeyboardFont("Press Start 2P", "Arcade game", R.font.pressstart),
        KeyboardFont("Creepster", "Spooky horror", R.font.creepster),
        KeyboardFont("Silkscreen", "Tiny pixel", R.font.silkscreen),
        KeyboardFont("Anton", "Condensed bold", R.font.anton),
        KeyboardFont("Coiny", "Chunky bubble", R.font.coiny),
        KeyboardFont("Metal Mania", "Rock metal", R.font.metalmania),
        KeyboardFont("Shojumaru", "Brush display", R.font.shojumaru),
        KeyboardFont("Rakkas", "Festival display", R.font.rakkas),
        KeyboardFont("Mountains of Christmas", "Christmas festive", R.font.mountains),
        KeyboardFont("Irish Grover", "Retro decorative", R.font.irishgrover),
        KeyboardFont("Bungee", "Bold city display", R.font.bungee),
        KeyboardFont("Monoton", "Neon sign", R.font.monoton),
        KeyboardFont("Alfa Slab One", "Heavy slab", R.font.alfaslabone),
        KeyboardFont("Sacramento", "Thin elegant script", R.font.sacramento),
        KeyboardFont("Architects Daughter", "Notebook handwriting", R.font.architectsdaughter),
        KeyboardFont("Gochi Hand", "Playful handwriting", R.font.gochihand),
        KeyboardFont("Russo One", "Sport tech", R.font.russoone),
        KeyboardFont("Faster One", "Racing speed", R.font.fasterone),
        KeyboardFont("Courgette", "Soft script", R.font.courgette),
        KeyboardFont("Rubik Mono One", "Chunky mono", R.font.rubikmonoone),
        KeyboardFont("Titan One", "Big rounded display", R.font.titanone),
        KeyboardFont("Lilita One", "Poster display", R.font.lilitaone),
        KeyboardFont("Boogaloo", "Retro pop", R.font.boogaloo),
        KeyboardFont("Pirata One", "Pirate gothic", R.font.pirataone),
        KeyboardFont("Ewert", "Ornamental vintage", R.font.ewert),
        KeyboardFont("Ribeye", "Cute decorative", R.font.ribeye)
    )

    fun byName(name: String?): KeyboardFont =
        all.firstOrNull { it.name == name } ?: all.first()
}
