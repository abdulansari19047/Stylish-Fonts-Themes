package com.stylishfonts.themes

/**
* Special Characters panel data (v5), like the reference keyboard:
* bottom category tabs — Recently Used (handled by KeyboardService),
* Special, Game, Number, Arrow, Music, Tick, Currency, Other.
* Standard Unicode symbols only; chosen to render on Android 12.
*/
object SpecialChars {

private fun chars(text: String): List<String> =
text.split(" ").filter { it.isNotEmpty()}

private fun rangeChars(from: Int, to: Int): List<String> =
(from..to).map { String(Character.toChars(it))}

val categories: List<Pair<String, List<String>>> = listOf(
"Special" to chars(
"★ ☆ ✦ ✧ ✩ ✪ ✫ ✬ ✭ ✮ ✯ ✰ ✴ ✵ ✶ ✷ ✸ ✹ ✺ ✻ ✼ ✽ ✾ ✿ ❀ ❁ ❂ ❃ ❄ ❅ ❆ ❇ ❈ ❉ ❊ ❋ " +
"♡ ♥ ❤ ღ 💟 ❣ ☮ ☯ ☸ ☯ ⚜ ♛ ♚ ♜ ♝ ♞ ♟ ⚔ 🛡 † ‡ ✠ ☩ ☦ ☨ " +
"꧁ ꧂ ༺ ༻ 亗 『 』 「 」 〖 〗 《 》 〈 〉 « » ‹ › ❝ ❞ " +
"☀ ☁ ☂ ☃ ☄ ★ ☆ ☇ ☈ ☉ ☊ ☋ ☌ ☍ ☎ ☏ ☐ ☑ ☒ ☓ ☔ ☕ ☖ ☗ ☘ ☙ ☚ ☛ ☜ ☝ ☞ ☟ " +
"☠ ☡ ☢ ☣ ☤ ☥ ☦ ☧ ☨ ☩ ☪ ☫ ☬ ☭ ☮ ☯ ☰ ☱ ☲ ☳ ☴ ☵ ☶ ☷ ☸ ☹ ☺ ☻ ☼ ☽ ☾ ☿ ♀ ♁ ♂ ♃ ♄"
),
"Game" to chars(
"♠ ♡ ♢ ♣ ♤ ♥ ♦ ♧ ⚀ ⚁ ⚂ ⚃ ⚄ ⚅ 🎮 🎲 🃏 🀄 🎯 🏆 ⚽ 🏀 🏈 ⚾ 🎾 🏐 🏉 🎱 " +
"🏓 🏸 🥅 🏒 🏑 🏏 ⛳ 🏹 🎣 🥊 🥋 🛹 🛼 ⛸ 🥌 🎿 ⛷ 🏂 🏋 🤸 🤾 🏌 🏇 🧘 🏄 🏊 " +
"🚗 🚕 🚙 🚌 🚎 🏎 🚓 🚑 🚒 🚐 🚚 🚛 🚜 🏍 🛵 🚲 🛴 🚀 ✈ 🚁 ⛵ 🚤 🛳 🚢 ⚓"
),
"Number" to (
chars("① ② ③ ④ ⑤ ⑥ ⑦ ⑧ ⑨ ⑩ ⑪ ⑫ ⑬ ⑭ ⑮ ⑯ ⑰ ⑱ ⑲ ⑳ ⓪ ⓵ ⓶ ⓷ ⓸ ⓹ ⓺ ⓻ ⓼ ⓽ ⓾") +
chars("⑴ ⑵ ⑶ ⑷ ⑸ ⑹ ⑺ ⑻ ⑼ ⑽ ⑾ ⑿ ⒀ ⒁ ⒂ ⒃ ⒄ ⒅ ⒆ ⒇ ⒈ ⒉ ⒊ ⒋ ⒌ ⒍ ⒎ ⒏ ⒐ ⒑ ⒒ ⒓ ⒔ ⒕ ⒖ ⒗ ⒘ ⒙ ⒚ ⒛") +
chars("⁰ ¹ ² ³ ⁴ ⁵ ⁶ ⁷ ⁸ ⁹ ₀ ₁ ₂ ₃ ₄ ₅ ₆ ₇ ₈ ₉ ½ ⅓ ⅔ ¼ ¾ ⅕ ⅖ ⅗ ⅘ ⅙ ⅚ ⅛ ⅜ ⅝ ⅞ ⅐ ⅑ ⅒") +
chars("Ⅰ Ⅱ Ⅲ Ⅳ Ⅴ Ⅵ Ⅶ Ⅷ Ⅸ Ⅹ Ⅺ Ⅻ Ⅼ Ⅽ Ⅾ Ⅿ ⅰ ⅱ ⅲ ⅳ ⅴ ⅵ ⅶ ⅷ ⅸ ⅹ")
),
"Arrow" to (
rangeChars(0x2190, 0x21FF).filter {
// Skip a few rarely-rendered arrows on older phones.
it!in listOf("↭", "↮", "↯", "↰", "↱", "↲", "↳", "↴", "↵")
} + chars("➔ ➜ ➤ ➥ ➦ ➧ ➨ ➩ ➪ ➫ ➬ ➭ ➮ ➯ ➱ ➲ ➳ ➴ ➵ ➶ ➷ ➸ ➹ ➺ ➻ ➼ ➽ ➾ ⬅ ⬆ ⬇ ⬈ ⬉ ⬊ ⬋ ⬌ ⬍ ⬎ ⬏ ⬐ ⬑ ⬒ ⬓ ⬔ ⬕ ⬖ ⬗ ⬘ ⬙ ⬚ ⬛ ⬜")
),
"Music" to chars(
"♪ ♫ ♬ ♭ ♮ ♯ 🎵 🎶 🎼 🎹 🎸 🎺 🎻 🎷 🥁 🎤 🎧 📻 🎙 🎚 🎛 " +
"𝄞 𝄢 𝄡 𝄟 𝄠 𝄤 𝄥 𝄦 𝄧 𝄨 𝄩 𝄪 𝄫 𝄬 𝄭 𝄮 𝄯 𝄰 𝄱 𝄲 𝄳 𝄴 𝄵 𝄶 𝄷 𝄸 𝄹 𝄺 𝄻 𝄼 𝄽 𝄾 𝄿"
),
"Tick" to chars(
"✓ ✔ ✕ ✖ ✗ ✘ ☑ ☒ ☐ ☓ ✔︎ ✓︎ ✚ ✛ ✜ ✝ ✞ ✟ ✠ ✡ ✢ ✣ ✤ ✥ ✦ ✧ " +
"✔ ✓ ☑ ✅ ❌ ❎ ➕ ➖ ➗ ✖️ ♾ 💯 🔘 🔴 🟠 🟡 🟢 🔵 🟣 🟤 ⚫ ⚪"
),
"Currency" to chars(
"₹ $ € £ ¥ ¢ ₽ ₩ ₺ ₴ ₸ ₼ ₽ ₾ ₿ ₠ ₡ ₢ ₣ ₤ ₥ ₦ ₧ ₨ ₩ ₪ ₫ € ₭ ₮ ₯ ₰ ₱ ₲ ₳ ₴ ₵ ₶ ₷ ₸ ₹ ₺ ₻ ₼ ₽ ₾ ₿ " +
"💰 💵 💴 💶 💷 💸 💳 🧾 💎 🏦 📈 📉"
),
"Other" to chars(
"♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ⛎ 🔯 🕉 ☸ ☯ ☮ ✝ ☪ 🛐 ⛪ 🕌 🕍 ⛩ " +
"🌸 🌺 🌻 🌹 🌷 🌼 🍀 🌿 🍃 🍂 🍁 🌴 🌵 🌲 🌳 🦋 🐝 🐞 🐢 🐠 🐳 🦉 🦩 " +
"☀ 🌙 ⭐ 🌟 ✨ 💫 ☁ 🌈 ❄ ⛄ ⚡ 🔥 💧 🌊 🌍 🌎 🌏 🪐 🌌 🌠 🎆 🎇 " +
"⌚ 📱 💻 ⌨ 🖥 🖨 🖱 💾 💿 📀 📷 📸 📹 🎥 📺 📻 ⏰ ⏱ ⏲ ⌛ ⏳ 🔋 🔌 💡 🔦 🕯"
)
)

/** Bottom-tab icons like the reference panel. */
val categoryIcons: Map<String, String> = mapOf(
"Recent" to "🕘",
"Special" to "✦",
"Game" to "🎮",
"Number" to "123",
"Arrow" to "➤",
"Music" to "♪",
"Tick" to "✓",
"Currency" to "₹",
"Other" to "☰"
)
}
