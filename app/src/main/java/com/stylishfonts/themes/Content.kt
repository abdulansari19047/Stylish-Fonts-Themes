package com.stylishfonts.themes

/**
* Symbols, kaomoji and templates for Phase 1.
* All content here is written for this app (standard Unicode symbols and
* original template lines). Hindi content is a small starter pack; English
* is the main focus, German/French templates are included for those markets.
*/
object Content {

val symbolGroups: List<Pair<String, List<String>>> = listOf(
"Stars & Sparkles" to listOf(
"★", "☆", "✦", "✧", "✩", "✪", "✫", "✬", "✭", "✮", "✯", "✰",
"⭐", "🌟", "✨", "💫", "☄", "✴", "❇", "✳", "✱", "✲"
),
"Hearts" to listOf(
"♡", "♥", "❤", "💖", "💗", "💓", "💕", "💞", "💘", "💝",
"🖤", "🤍", "💜", "💙", "💚", "💛", "🧡", "❣", "💟", "ღ"
),
"Flowers & Nature" to listOf(
"✿", "❀", "❁", "✾", "🌸", "🌺", "🌷", "🌹", "🌻", "🌼",
"🍀", "🌿", "🍃", "🌱", "🦋", "🐝", "☀", "☁", "☂", "❄",
"☾", "☽", "🌙", "🌈", "⚡", "🔥", "💧", "🌊"
),
"Crowns & Royal" to listOf(
"♛", "♚", "♜", "♝", "♞", "♟", "👑", "꧁", "꧂", "༺",
"༻", "亗", "⚜", "✠", "†", "‡", "☩", "♱", "⚔", "🛡"
),
"Arrows & Shapes" to listOf(
"➤", "➜", "➔", "➙", "➛", "➠", "➥", "➦", "➧", "➨",
"◆", "◇", "■", "□", "▲", "△", "●", "○", "◉", "◎",
"⬟", "⬢", "✚", "✖", "✔", "✘", "☑", "☒"
),
"Music & Fun" to listOf(
"♪", "♫", "♬", "♩", "🎵", "🎶", "🎧", "🎤", "🎸", "🎹",
"☺", "☹", "☻", "㋡", "ツ", "シ", "ッ", "ヅ", "♨", "☕"
),
"Brackets & Frames" to listOf(
"【", "】", "『", "』", "「", "」", "〖", "〗", "《", "》",
"〈", "〉", "«", "»", "‹", "›", "❝", "❞", "❛", "❜",
"༄", "༅", "࿐", "ꦿ", "꧃", "꧄", "꧅", "꧆"
),
"Zodiac & Signs" to listOf(
"♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑",
"♒", "♓", "☮", "☯", "☸", "✡", "☪", "✝", "ॐ", "🕉"
)
)


val emojiGroups: List<Pair<String, List<String>>> = listOf(
"Faces" to listOf(
"😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😎", "🤩", "🥳",
"😇", "🙂", "😉", "😋", "😜", "🤪", "😴", "🤔", "🥺", "😭",
"🔥", "💯", "👍", "👏", "🙏", "💪", "✌️", "🤞", "👌", "🫶"
),
"Hearts & Love" to listOf(
"❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💖",
"💗", "💓", "💕", "💞", "💘", "💝", "💟", "♥️", "💌", "💋"
),
"Animals" to listOf(
"🐱", "🐶", "🐰", "🦊", "🐼", "🐨", "🦁", "🐯", "🦄", "🐸",
"🐵", "🐷", "🐥", "🦋", "🐝", "🐢", "🐠", "🦉", "🐾", "🦩"
),
"Food & Drink" to listOf(
"🍎", "🍓", "🍒", "🍑", "🍋", "🍉", "🍇", "🥑", "🍰", "🧁",
"🍩", "🍪", "🍫", "🍭", "☕", "🧋", "🥤", "🍕", "🍔", "🍟"
),
"Nature & Sky" to listOf(
"🌸", "🌺", "🌻", "🌷", "🌹", "🌼", "🍀", "🌿", "🌈", "☀️",
"🌙", "⭐", "🌟", "✨", "☁️", "❄️", "🌊", "🍁", "🌴", "🪐"
),
"Celebration" to listOf(
"🎉", "🎊", "🎂", "🎁", "🎈", "🏆", "👑", "💎", "🎄", "🎃",
"🎮", "🎵", "🎧", "📸", "🚀", "⚽", "🏏", "🎸", "🎬", "💡"
)
)

val kaomoji: List<String> = listOf(
"(◕‿◕)", "(｡♥‿♥｡)", "(✿◠‿◠)", "(◠‿◠✿)", "ヽ(>∀<☆)ノ",
"(≧◡≦)", "(⌒‿⌒)", "(´｡• ᵕ •｡`)", "(˶ᵔᵕᵔ˶)", "(¬‿¬)",
"( ͡° ͜ʖ ͡°)", "¯\\_(ツ)_/¯", "(╯°□°)╯︵ ┻━┻", "┬─┬ ノ( ゜-゜ノ)",
"(ಥ﹏ಥ)", "(╥﹏╥)", "(；一_一)", "(눈_눈)", "(¬_¬)",
"(•_•)", "( •_•)>⌐■-■", "(⌐■_■)", "ᕙ(⇀‸↼‶)ᕗ", "(ง'̀-'́)ง",
"ᕦ(ò_óˇ)ᕤ", "(づ｡◕‿‿◕｡)づ", "(つ≧▽≦)つ", "(っ˘з(˘⌣˘)",
"(˘³˘)♥", "( ˘ ³˘)♥", "ʕ•ᴥ•ʔ", "ʕ•́ᴥ•̀ʔっ", "(=^･ω･^=)",
"(=^･ｪ･^=)", "ฅ^•ﻌ•^ฅ", "(ᵔᴥᵔ)", "(●´ω｀●)", "(´• ω •`)",
"(◕‿◕✿)", "(✿◕‿◕)", "❀◕ ‿ ◕❀", "(づ￣ ³￣)づ", "(〜￣▽￣)〜",
"ヾ(⌐■_■)ノ♪", "♪┌|∵|┘♪", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "✧･ﾟ: *✧･ﾟ:*",
"(ﾉ≧∀≦)ﾉ", "٩(◕‿◕｡)۶", "ヽ(o＾▽＾o)ノ", "(☆▽☆)"
)

data class TemplateGroup(val title: String, val items: List<String>)

/**
* Templates may contain {name}, replaced with the text the user typed
* (or a friendly placeholder when the input box is empty).
*/
val templateGroups: List<TemplateGroup> = listOf(
TemplateGroup(
"English Bio & Captions",
listOf(
"✨ {name} ✨\nDream big, stay humble 🌿",
"♡ {name} ♡\nLiving my best life, one day at a time",
"🌸 {name} 🌸\nCoffee • Music • Good vibes",
"⚡ {name} ⚡\nBorn to stand out, not to fit in",
"🦋 {name} 🦋\nGrowing through what I go through",
"☀ {name} ☀\nGood morning, good mood, good day",
"🌙 {name} 🌙\nMoon child with a sunshine soul",
"💖 {name} 💖\nSpread love everywhere you go",
"🔥 {name} 🔥\nFocused. Fearless. Unstoppable.",
"🎵 {name} 🎵\nLife is better with music"
)
),
TemplateGroup(
"Gaming Names",
listOf(
"꧁༺ {name} ༻꧂",
"亗 {name} 亗",
"♛ {name} ♛",
"⚡ {name} ⚡",
"『 {name} 』",
"【 {name} 】",
"☠ {name} ☠",
"★ {name} ★"
)
),
TemplateGroup(
"Hindi Status & Frames",
listOf(
"꧁༺ {name} ༻꧂",
"❀ {name} ❀",
"॥ राधे राधे ॥",
"॥ जय श्री राम ॥",
"🙏 सुप्रभात 🙏\nआपका दिन शुभ हो",
"🌸 शुभ रात्रि 🌸\nमीठे सपने",
"मुस्कुराओ, ज़िंदगी छोटी है 😊",
"मेहनत इतनी खामोशी से करो\nकि सफलता शोर मचा दे 🔥",
"दिल से दिल तक ❤️",
"॥ हर हर महादेव ॥"
)
),
TemplateGroup(
"Hinglish Status",
listOf(
"✨ {name} ✨\nApni life, apne rules 😎",
"🔥 {name} 🔥\nAttitude toh bachpan se hai",
"♡ {name} ♡\nDil ka accha, dimaag se tez",
"🌿 Sukoon wali life 🌿",
"Mehnat meri, pehchan meri 💪",
"Chhoti si zindagi, bade sapne ✨"
)
),
TemplateGroup(
"German (Deutsch)",
listOf(
"✨ {name} ✨\nTräume groß, bleib bescheiden 🌿",
"♡ {name} ♡\nGuten Morgen, schönen Tag ☀",
"🌸 {name} 🌸\nKaffee • Musik • Gute Laune",
"🦋 {name} 🦋\nAlles wird gut",
"☀ Schönen Tag euch allen ☀"
)
),
TemplateGroup(
"French (Français)",
listOf(
"✨ {name} ✨\nRêve grand, reste humble 🌿",
"♡ {name} ♡\nBonjour, belle journée ☀",
"🌸 {name} 🌸\nCafé • Musique • Bonne humeur",
"🦋 {name} 🦋\nLa vie est belle",
"☀ Belle journée à tous ☀"
)
)
)
}
