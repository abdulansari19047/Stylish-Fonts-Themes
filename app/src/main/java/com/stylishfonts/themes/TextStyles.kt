package com.stylishfonts.themes

/**
 * Fancy text styles for Stylish Fonts & Themes (Phase 1).
 *
 * How it works: these are Unicode look-alike characters (for example the
 * mathematical bold letter), not real fonts. That is why styled text can be
 * pasted into Instagram bios, WhatsApp, TikTok and similar apps.
 *
 * Rules used by every style:
 *  - A-Z, a-z and (where Unicode allows) 0-9 are converted.
 *  - German/French accented letters (ä ö ü ß é è ê à ç ...) are converted by
 *    styling the base letter and keeping the accent as a combining mark,
 *    because Unicode has no ready-made fancy versions of them. The German
 *    sharp S (ß) has no fancy version, so it is kept as ß.
 *  - Hindi (Devanagari) and every other unsupported character pass through
 *    unchanged. Devanagari has no fancy Unicode letters at all; Hindi is
 *    supported with frames and templates instead (see Content.kt).
 *
 * Premium: StyleItem.premium marks styles that will be Premium in Phase 4.
 * In Phase 1 a few styles are marked premium only as placeholders; tapping
 * them shows a "Premium coming soon" dialog. No payment, no hard paywall.
 *
 * Phase 1 v2: 100 styles (88 free + 12 premium placeholders), grouped into
 * categories for the Fonts tab chips: Cursive, Bold, Gothic, Bubble,
 * Classic, Decorated, Small Caps, Symbols.
 */

data class StyleItem(
    val name: String,
    val premium: Boolean = false,
    val category: String = "Decorated",
    val transform: (String) -> String
)

private data class AlphabetStyle(
    val name: String,
    val upper: String,
    val lower: String,
    val digits: String,
    val premium: Boolean = false
)

object TextStyles {

    // Accented Latin letters -> base letter + combining accent mark.
    // Written with unicode escapes so the combining marks stay visible in code.
    private val accentBase: Map<Char, Pair<Char, String>> = mapOf(
        'ä' to ('a' to "\u0308"), 'ö' to ('o' to "\u0308"), 'ü' to ('u' to "\u0308"),
        'Ä' to ('A' to "\u0308"), 'Ö' to ('O' to "\u0308"), 'Ü' to ('U' to "\u0308"),
        'é' to ('e' to "\u0301"), 'É' to ('E' to "\u0301"),
        'è' to ('e' to "\u0300"), 'à' to ('a' to "\u0300"), 'ù' to ('u' to "\u0300"),
        'È' to ('E' to "\u0300"), 'À' to ('A' to "\u0300"), 'Ù' to ('U' to "\u0300"),
        'ê' to ('e' to "\u0302"), 'â' to ('a' to "\u0302"), 'î' to ('i' to "\u0302"),
        'ô' to ('o' to "\u0302"), 'û' to ('u' to "\u0302"),
        'Ê' to ('E' to "\u0302"), 'Â' to ('A' to "\u0302"), 'Î' to ('I' to "\u0302"),
        'Ô' to ('O' to "\u0302"), 'Û' to ('U' to "\u0302"),
        'ç' to ('c' to "\u0327"), 'Ç' to ('C' to "\u0327"),
        'ñ' to ('n' to "\u0303"), 'Ñ' to ('N' to "\u0303"),
        'á' to ('a' to "\u0301"), 'í' to ('i' to "\u0301"), 'ó' to ('o' to "\u0301"),
        'ú' to ('u' to "\u0301"), 'ý' to ('y' to "\u0301"), 'Ý' to ('Y' to "\u0301"),
        'Á' to ('A' to "\u0301"), 'Í' to ('I' to "\u0301"), 'Ó' to ('O' to "\u0301"),
        'Ú' to ('U' to "\u0301"),
        'ë' to ('e' to "\u0308"), 'ï' to ('i' to "\u0308"), 'ÿ' to ('y' to "\u0308"), 'Ÿ' to ('Y' to "\u0308"),
        'Ë' to ('E' to "\u0308"), 'Ï' to ('I' to "\u0308")
    )

    private fun codePointStrings(s: String): List<String> {
        val out = ArrayList<String>()
        var i = 0
        while (i < s.length) {
            val cp = Character.codePointAt(s, i)
            out.add(String(Character.toChars(cp)))
            i += Character.charCount(cp)
        }
        return out
    }

    private fun mapAlphabet(style: AlphabetStyle, text: String): String {
        val upper = codePointStrings(style.upper)
        val lower = codePointStrings(style.lower)
        val digits = codePointStrings(style.digits)
        val sb = StringBuilder()
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.append(upper[ch - 'A'])
                ch in 'a'..'z' -> sb.append(lower[ch - 'a'])
                ch in '0'..'9' && digits.size == 10 -> sb.append(digits[ch - '0'])
                accentBase.containsKey(ch) -> {
                    val (base, mark) = accentBase.getValue(ch)
                    sb.append(mapAlphabet(style, base.toString()))
                    sb.append(mark)
                }
                else -> sb.append(ch) // Hindi and everything else: unchanged
            }
        }
        return sb.toString()
    }

    private fun mapChars(map: Map<Char, String>, text: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            val mapped = map[ch]
            if (mapped != null) {
                sb.append(mapped)
            } else if (accentBase.containsKey(ch)) {
                val (base, mark) = accentBase.getValue(ch)
                sb.append(map[base] ?: base.toString())
                sb.append(mark)
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun combining(text: String, mark: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            sb.append(ch)
            if (!ch.isWhitespace()) sb.append(mark)
        }
        return sb.toString()
    }

    private val alphabets: List<AlphabetStyle> = listOf(
        AlphabetStyle("Bold", "𝐀𝐁𝐂𝐃𝐄𝐅𝐆𝐇𝐈𝐉𝐊𝐋𝐌𝐍𝐎𝐏𝐐𝐑𝐒𝐓𝐔𝐕𝐖𝐗𝐘𝐙", "𝐚𝐛𝐜𝐝𝐞𝐟𝐠𝐡𝐢𝐣𝐤𝐥𝐦𝐧𝐨𝐩𝐪𝐫𝐬𝐭𝐮𝐯𝐰𝐱𝐲𝐳", "𝟎𝟏𝟐𝟑𝟒𝟓𝟔𝟕𝟖𝟗", premium = false),
        AlphabetStyle("Italic", "𝐴𝐵𝐶𝐷𝐸𝐹𝐺𝐻𝐼𝐽𝐾𝐿𝑀𝑁𝑂𝑃𝑄𝑅𝑆𝑇𝑈𝑉𝑊𝑋𝑌𝑍", "𝑎𝑏𝑐𝑑𝑒𝑓𝑔ℎ𝑖𝑗𝑘𝑙𝑚𝑛𝑜𝑝𝑞𝑟𝑠𝑡𝑢𝑣𝑤𝑥𝑦𝑧", "", premium = false),
        AlphabetStyle("Bold Italic", "𝑨𝑩𝑪𝑫𝑬𝑭𝑮𝑯𝑰𝑱𝑲𝑳𝑴𝑵𝑶𝑷𝑸𝑹𝑺𝑻𝑼𝑽𝑾𝑿𝒀𝒁", "𝒂𝒃𝒄𝒅𝒆𝒇𝒈𝒉𝒊𝒋𝒌𝒍𝒎𝒏𝒐𝒑𝒒𝒓𝒔𝒕𝒖𝒗𝒘𝒙𝒚𝒛", "", premium = false),
        AlphabetStyle("Script Cursive", "𝒜ℬ𝒞𝒟ℰℱ𝒢ℋℐ𝒥𝒦ℒℳ𝒩𝒪𝒫𝒬ℛ𝒮𝒯𝒰𝒱𝒲𝒳𝒴𝒵", "𝒶𝒷𝒸𝒹ℯ𝒻ℊ𝒽𝒾𝒿𝓀𝓁𝓂𝓃ℴ𝓅𝓆𝓇𝓈𝓉𝓊𝓋𝓌𝓍𝓎𝓏", "", premium = false),
        AlphabetStyle("Bold Script", "𝓐𝓑𝓒𝓓𝓔𝓕𝓖𝓗𝓘𝓙𝓚𝓛𝓜𝓝𝓞𝓟𝓠𝓡𝓢𝓣𝓤𝓥𝓦𝓧𝓨𝓩", "𝓪𝓫𝓬𝓭𝓮𝓯𝓰𝓱𝓲𝓳𝓴𝓵𝓶𝓷𝓸𝓹𝓺𝓻𝓼𝓽𝓾𝓿𝔀𝔁𝔂𝔃", "", premium = false),
        AlphabetStyle("Gothic Fraktur", "𝔄𝔅ℭ𝔇𝔈𝔉𝔊ℌℑ𝔍𝔎𝔏𝔐𝔑𝔒𝔓𝔔ℜ𝔖𝔗𝔘𝔙𝔚𝔛𝔜ℨ", "𝔞𝔟𝔠𝔡𝔢𝔣𝔤𝔥𝔦𝔧𝔨𝔩𝔪𝔫𝔬𝔭𝔮𝔯𝔰𝔱𝔲𝔳𝔴𝔵𝔶𝔷", "", premium = false),
        AlphabetStyle("Bold Gothic", "𝕬𝕭𝕮𝕯𝕰𝕱𝕲𝕳𝕴𝕵𝕶𝕷𝕸𝕹𝕺𝕻𝕼𝕽𝕾𝕿𝖀𝖁𝖂𝖃𝖄𝖅", "𝖆𝖇𝖈𝖉𝖊𝖋𝖌𝖍𝖎𝖏𝖐𝖑𝖒𝖓𝖔𝖕𝖖𝖗𝖘𝖙𝖚𝖛𝖜𝖝𝖞𝖟", "", premium = false),
        AlphabetStyle("Double Struck", "𝔸𝔹ℂ𝔻𝔼𝔽𝔾ℍ𝕀𝕁𝕂𝕃𝕄ℕ𝕆ℙℚℝ𝕊𝕋𝕌𝕍𝕎𝕏𝕐ℤ", "𝕒𝕓𝕔𝕕𝕖𝕗𝕘𝕙𝕚𝕛𝕜𝕝𝕞𝕟𝕠𝕡𝕢𝕣𝕤𝕥𝕦𝕧𝕨𝕩𝕪𝕫", "𝟘𝟙𝟚𝟛𝟜𝟝𝟞𝟟𝟠𝟡", premium = false),
        AlphabetStyle("Sans", "𝖠𝖡𝖢𝖣𝖤𝖥𝖦𝖧𝖨𝖩𝖪𝖫𝖬𝖭𝖮𝖯𝖰𝖱𝖲𝖳𝖴𝖵𝖶𝖷𝖸𝖹", "𝖺𝖻𝖼𝖽𝖾𝖿𝗀𝗁𝗂𝗃𝗄𝗅𝗆𝗇𝗈𝗉𝗊𝗋𝗌𝗍𝗎𝗏𝗐𝗑𝗒𝗓", "𝟢𝟣𝟤𝟥𝟦𝟧𝟨𝟩𝟪𝟫", premium = false),
        AlphabetStyle("Sans Bold", "𝗔𝗕𝗖𝗗𝗘𝗙𝗚𝗛𝗜𝗝𝗞𝗟𝗠𝗡𝗢𝗣𝗤𝗥𝗦𝗧𝗨𝗩𝗪𝗫𝗬𝗭", "𝗮𝗯𝗰𝗱𝗲𝗳𝗴𝗵𝗶𝗷𝗸𝗹𝗺𝗻𝗼𝗽𝗾𝗿𝘀𝘁𝘂𝘃𝘄𝘅𝘆𝘇", "𝟬𝟭𝟮𝟯𝟰𝟱𝟲𝟳𝟴𝟵", premium = false),
        AlphabetStyle("Sans Italic", "𝘈𝘉𝘊𝘋𝘌𝘍𝘎𝘏𝘐𝘑𝘒𝘓𝘔𝘕𝘖𝘗𝘘𝘙𝘚𝘛𝘜𝘝𝘞𝘟𝘠𝘡", "𝘢𝘣𝘤𝘥𝘦𝘧𝘨𝘩𝘪𝘫𝘬𝘭𝘮𝘯𝘰𝘱𝘲𝘳𝘴𝘵𝘶𝘷𝘸𝘹𝘺𝘻", "", premium = false),
        AlphabetStyle("Sans Bold Italic", "𝘼𝘽𝘾𝘿𝙀𝙁𝙂𝙃𝙄𝙅𝙆𝙇𝙈𝙉𝙊𝙋𝙌𝙍𝙎𝙏𝙐𝙑𝙒𝙓𝙔𝙕", "𝙖𝙗𝙘𝙙𝙚𝙛𝙜𝙝𝙞𝙟𝙠𝙡𝙢𝙣𝙤𝙥𝙦𝙧𝙨𝙩𝙪𝙫𝙬𝙭𝙮𝙯", "", premium = false),
        AlphabetStyle("Monospace", "𝙰𝙱𝙲𝙳𝙴𝙵𝙶𝙷𝙸𝙹𝙺𝙻𝙼𝙽𝙾𝙿𝚀𝚁𝚂𝚃𝚄𝚅𝚆𝚇𝚈𝚉", "𝚊𝚋𝚌𝚍𝚎𝚏𝚐𝚑𝚒𝚓𝚔𝚕𝚖𝚗𝚘𝚙𝚚𝚛𝚜𝚝𝚞𝚟𝚠𝚡𝚢𝚣", "𝟶𝟷𝟸𝟹𝟺𝟻𝟼𝟽𝟾𝟿", premium = false),
        AlphabetStyle("Fullwidth Wide", "ＡＢＣＤＥＦＧＨＩＪＫＬＭＮＯＰＱＲＳＴＵＶＷＸＹＺ", "ａｂｃｄｅｆｇｈｉｊｋｌｍｎｏｐｑｒｓｔｕｖｗｘｙｚ", "０１２３４５６７８９", premium = false),
        AlphabetStyle("Bubble Circled", "ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏ", "ⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ", "⓪①②③④⑤⑥⑦⑧⑨", premium = false),
        AlphabetStyle("Dark Bubble", "🅐🅑🅒🅓🅔🅕🅖🅗🅘🅙🅚🅛🅜🅝🅞🅟🅠🅡🅢🅣🅤🅥🅦🅧🅨🅩", "ⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ", "⓪①②③④⑤⑥⑦⑧⑨", premium = false),
        AlphabetStyle("Squared", "🄰🄱🄲🄳🄴🄵🄶🄷🄸🄹🄺🄻🄼🄽🄾🄿🅀🅁🅂🅃🅄🅅🅆🅇🅈🅉", "🄰🄱🄲🄳🄴🄵🄶🄷🄸🄹🄺🄻🄼🄽🄾🄿🅀🅁🅂🅃🅄🅅🅆🅇🅈🅉", "", premium = false),
        AlphabetStyle("Dark Squared", "🅰🅱🅲🅳🅴🅵🅶🅷🅸🅹🅺🅻🅼🅽🅾🅿🆀🆁🆂🆃🆄🆅🆆🆇🆈🆉", "🅰🅱🅲🅳🅴🅵🅶🅷🅸🅹🅺🅻🅼🅽🅾🅿🆀🆁🆂🆃🆄🆅🆆🆇🆈🆉", "", premium = false),
        AlphabetStyle("Parenthesized", "⒜⒝⒞⒟⒠⒡⒢⒣⒤⒥⒦⒧⒨⒩⒪⒫⒬⒭⒮⒯⒰⒱⒲⒳⒴⒵", "⒜⒝⒞⒟⒠⒡⒢⒣⒤⒥⒦⒧⒨⒩⒪⒫⒬⒭⒮⒯⒰⒱⒲⒳⒴⒵", "⓪⑴⑵⑶⑷⑸⑹⑺⑻⑼", premium = false),
        AlphabetStyle("Flag Letters", "🇦🇧🇨🇩🇪🇫🇬🇭🇮🇯🇰🇱🇲🇳🇴🇵🇶🇷🇸🇹🇺🇻🇼🇽🇾🇿", "🇦🇧🇨🇩🇪🇫🇬🇭🇮🇯🇰🇱🇲🇳🇴🇵🇶🇷🇸🇹🇺🇻🇼🇽🇾🇿", "", premium = false),
    )

    private fun alphabetByName(name: String): AlphabetStyle =
        alphabets.first { it.name == name }

    private fun decorated(
        name: String,
        baseName: String,
        prefix: String,
        suffix: String,
        premium: Boolean = false,
        category: String = "Decorated"
    ): StyleItem {
        val base = alphabetByName(baseName)
        return StyleItem(name, premium, category) { text ->
            prefix + mapAlphabet(base, text) + suffix
        }
    }

    private fun plainDecorated(
        name: String,
        prefix: String,
        suffix: String,
        premium: Boolean = false,
        category: String = "Decorated"
    ): StyleItem = StyleItem(name, premium, category) { text -> prefix + text + suffix }

    // Category for each alphabet style (Fonts tab chips).
    private fun alphabetCategory(name: String): String = when (name) {
        "Script Cursive", "Bold Script" -> "Cursive"
        "Bold", "Bold Italic", "Sans Bold", "Sans Bold Italic" -> "Bold"
        "Gothic Fraktur", "Bold Gothic" -> "Gothic"
        "Bubble Circled", "Dark Bubble", "Squared", "Dark Squared",
        "Parenthesized", "Flag Letters" -> "Bubble"
        else -> "Classic"
    }

    private val leetMap: Map<Char, String> = mapOf(
        'a' to "4", 'A' to "4", 'b' to "8", 'B' to "8", 'e' to "3", 'E' to "3",
        'g' to "9", 'G' to "9", 'i' to "1", 'I' to "1", 'l' to "1", 'L' to "1",
        'o' to "0", 'O' to "0", 's' to "5", 'S' to "5", 't' to "7", 'T' to "7",
        'z' to "2", 'Z' to "2"
    )

    private val smallCapsMap: Map<Char, String> = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ꜰ",
        'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ",
        'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ꞯ", 'r' to "ʀ",
        's' to "ꜱ", 't' to "ᴛ", 'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private val superscriptMap: Map<Char, String> = mapOf(
        'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ", 'f' to "ᶠ",
        'g' to "ᵍ", 'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ", 'k' to "ᵏ", 'l' to "ˡ",
        'm' to "ᵐ", 'n' to "ⁿ", 'o' to "ᵒ", 'p' to "ᵖ", 'q' to "q", 'r' to "ʳ",
        's' to "ˢ", 't' to "ᵗ", 'u' to "ᵘ", 'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ",
        'y' to "ʸ", 'z' to "ᶻ",
        'A' to "ᴬ", 'B' to "ᴮ", 'D' to "ᴰ", 'E' to "ᴱ", 'G' to "ᴳ", 'H' to "ᴴ",
        'I' to "ᴵ", 'J' to "ᴶ", 'K' to "ᴷ", 'L' to "ᴸ", 'M' to "ᴹ", 'N' to "ᴺ",
        'O' to "ᴼ", 'P' to "ᴾ", 'R' to "ᴿ", 'T' to "ᵀ", 'U' to "ᵁ", 'V' to "ⱽ",
        'W' to "ᵂ",
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹"
    )

    private val subscriptMap: Map<Char, String> = mapOf(
        'a' to "ₐ", 'e' to "ₑ", 'h' to "ₕ", 'i' to "ᵢ", 'j' to "ⱼ", 'k' to "ₖ",
        'l' to "ₗ", 'm' to "ₘ", 'n' to "ₙ", 'o' to "ₒ", 'p' to "ₚ", 'r' to "ᵣ",
        's' to "ₛ", 't' to "ₜ", 'u' to "ᵤ", 'v' to "ᵥ", 'x' to "ₓ",
        '0' to "₀", '1' to "₁", '2' to "₂", '3' to "₃", '4' to "₄",
        '5' to "₅", '6' to "₆", '7' to "₇", '8' to "₈", '9' to "₉"
    )

    private val upsideDownMap: Map<Char, String> = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ", 'f' to "ɟ",
        'g' to "ƃ", 'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ", 'k' to "ʞ", 'l' to "l",
        'm' to "ɯ", 'n' to "u", 'o' to "o", 'p' to "d", 'q' to "b", 'r' to "ɹ",
        's' to "s", 't' to "ʇ", 'u' to "n", 'v' to "ʌ", 'w' to "ʍ", 'x' to "x",
        'y' to "ʎ", 'z' to "z",
        'A' to "∀", 'B' to "B", 'C' to "Ɔ", 'D' to "D", 'E' to "Ǝ", 'F' to "Ⅎ",
        'G' to "פ", 'H' to "H", 'I' to "I", 'J' to "ſ", 'K' to "K", 'L' to "˥",
        'M' to "W", 'N' to "N", 'O' to "O", 'P' to "Ԁ", 'Q' to "Q", 'R' to "ᴚ",
        'S' to "S", 'T' to "⊥", 'U' to "∩", 'V' to "Λ", 'W' to "M", 'X' to "X",
        'Y' to "⅄", 'Z' to "Z",
        '0' to "0", '1' to "Ɩ", '2' to "ᄅ", '3' to "Ɛ", '4' to "ㄣ",
        '5' to "ϛ", '6' to "9", '7' to "ㄥ", '8' to "8", '9' to "6",
        '.' to "˙", ',' to "'", '?' to "¿", '!' to "¡"
    )

    val allStyles: List<StyleItem> = buildList {
        // Alphabet styles (bold, cursive, gothic, bubble, ...)
        for (style in alphabets) {
            add(
                StyleItem(style.name, style.premium, alphabetCategory(style.name)) { text ->
                    mapAlphabet(style, text)
                }
            )
        }

        // Letter-shape styles
        add(StyleItem("Small Caps", category = "Small Caps") { text ->
            mapChars(smallCapsMap, text.lowercase())
        })
        add(StyleItem("Superscript", category = "Small Caps") { text -> mapChars(superscriptMap, text) })
        add(StyleItem("Subscript", category = "Small Caps") { text -> mapChars(subscriptMap, text.lowercase()) })
        add(StyleItem("Upside Down", category = "Classic") { text ->
            mapChars(upsideDownMap, text.reversed())
        })
        add(StyleItem("Spaced Letters", category = "Classic") { text ->
            text.toCharArray().joinToString(" ")
        })
        add(StyleItem("Dotted Letters", category = "Classic") { text ->
            text.toCharArray().joinToString("·")
        })

        // Combining-mark styles (marks are unicode escapes on purpose)
        add(StyleItem("Strikethrough", category = "Symbols") { text -> combining(text, "\u0336") })
        add(StyleItem("Underline", category = "Symbols") { text -> combining(text, "\u0332") })
        add(StyleItem("Double Underline", category = "Symbols") { text -> combining(text, "\u0333") })
        add(StyleItem("Slash Through", category = "Symbols") { text -> combining(text, "\u0338") })
        add(StyleItem("Wavy Line", category = "Symbols") { text -> combining(text, "\u0334") })
        add(StyleItem("Dots Above", category = "Symbols") { text -> combining(text, "\u0307") })
        add(StyleItem("Hearts Above", category = "Symbols") { text -> combining(text, "\u20e5") })
        add(StyleItem("Sparkle Above", category = "Symbols") { text -> combining(text, "\u20e6") })

        // Decorated styles: fancy base + frame symbols
        add(decorated("Royal Frame", "Bold Script", "꧁༺ ", " ༻꧂", category = "Cursive"))
        add(decorated("Star Frame", "Bold", "★ ", " ★"))
        add(decorated("Heart Frame", "Script Cursive", "♡ ", " ♡"))
        add(decorated("Crown Style", "Bold Gothic", "♛ ", " ♛", category = "Gothic"))
        add(decorated("Bracket Style", "Sans Bold", "【", "】"))
        add(decorated("Corner Brackets", "Monospace", "『", "』"))
        add(decorated("Flower Frame", "Script Cursive", "✿ ", " ✿"))
        add(decorated("Music Style", "Bold Italic", "♪ ", " ♪"))
        add(decorated("Lightning Style", "Sans Bold Italic", "⚡ ", " ⚡"))
        add(decorated("Moon Style", "Italic", "☾ ", " ☽"))
        add(decorated("Diamond Style", "Double Struck", "◆ ", " ◆"))
        add(decorated("Arrow Style", "Sans", "➤ ", ""))
        add(decorated("Wave Frame", "Script Cursive", "〜 ", " 〜"))
        add(decorated("Sparkle Frame", "Bold Script", "✨ ", " ✨"))
        add(decorated("Butterfly Frame", "Script Cursive", "🦋 ", " 🦋"))
        add(decorated("Fire Style", "Bold", "🔥 ", " 🔥"))
        add(decorated("VIP Style", "Bold Gothic", "꧁༺ VIP ༻꧂ ", "", category = "Gothic"))
        add(decorated("Pro Gamer", "Sans Bold", "亗 ", " 亗"))
        add(plainDecorated("Hindi Royal Frame", "꧁༺ ", " ༻꧂"))
        add(plainDecorated("Hindi Flower Frame", "❀ ", " ❀"))
        add(plainDecorated("Hindi Om Frame", "॥ ", " ॥"))
        add(plainDecorated("Quote Style", "❝ ", " ❞"))
        add(plainDecorated("Leaf Frame", "🌿 ", " 🌿"))
        add(plainDecorated("Sunshine Frame", "☀ ", " ☀"))


        // ---- Phase 1 v2 additions (36 more styles: 100 total) ----

        // More combining-mark styles (Symbols)
        add(StyleItem("Ring Above", category = "Symbols") { text -> combining(text, "\u030a") })
        add(StyleItem("Tilde Above", category = "Symbols") { text -> combining(text, "\u0303") })
        add(StyleItem("Macron Line", category = "Symbols") { text -> combining(text, "\u0304") })
        add(StyleItem("Breve Curve", category = "Symbols") { text -> combining(text, "\u0306") })
        add(StyleItem("Caron Hat", category = "Symbols") { text -> combining(text, "\u030c") })
        add(StyleItem("Enclosing Circle", category = "Symbols") { text -> combining(text, "\u20dd") })
        add(StyleItem("Enclosing Square", category = "Symbols") { text -> combining(text, "\u20de") })
        add(StyleItem("Keycap Style", category = "Symbols") { text -> combining(text, "\u20e3") })

        // Fun transforms
        add(StyleItem("Leet Speak", category = "Classic") { text -> mapChars(leetMap, text) })
        add(StyleItem("Alternating Case", category = "Classic") { text ->
            text.mapIndexed { index, ch ->
                if (index % 2 == 0) ch.lowercaseChar() else ch.uppercaseChar()
            }.joinToString("")
        })
        add(StyleItem("Reverse Text", category = "Classic") { text -> text.reversed() })
        add(StyleItem("Aesthetic Spaced", category = "Classic") { text ->
            text.uppercase().toCharArray().joinToString(" ")
        })
        add(StyleItem("Star Between", category = "Decorated") { text ->
            text.toCharArray().joinToString("★")
        })
        add(StyleItem("Heart Between", category = "Decorated") { text ->
            text.toCharArray().joinToString("♡")
        })

        // More decorated frames (original combinations)
        add(decorated("Snow Frame", "Bold", "❄ ", " ❄"))
        add(decorated("Cherry Blossom", "Script Cursive", "🌸 ", " 🌸"))
        add(decorated("Cat Style", "Bubble Circled", "🐱 ", " 🐱"))
        add(decorated("Paw Style", "Sans Bold", "🐾 ", " 🐾"))
        add(decorated("Coffee Style", "Italic", "☕ ", " ☕"))
        add(decorated("Rainbow Frame", "Bold", "🌈 ", " 🌈"))
        add(decorated("Ocean Frame", "Script Cursive", "🌊 ", " 🌊"))
        add(decorated("Rocket Style", "Sans Bold Italic", "🚀 ", " 🚀"))
        add(decorated("Game Style", "Monospace", "🎮 ", " 🎮"))
        add(decorated("Christmas Frame", "Bold", "🎄 ", " 🎄"))
        add(decorated("Halloween Frame", "Gothic Fraktur", "🎃 ", " 🎃", category = "Gothic"))
        add(decorated("Birthday Frame", "Bold Script", "🎂 ", " 🎂"))
        add(decorated("Angel Frame", "Script Cursive", "😇 ", " 😇"))
        add(decorated("Queen Style", "Bold Script", "👸 ", " 👸"))
        add(decorated("King Style", "Bold Gothic", "🤴 ", " 🤴", category = "Gothic"))
        add(decorated("Legend Style", "Sans Bold", "🏆 ", " 🏆"))

        // Premium placeholders (Phase 4 will add real Premium).
        // Phase 1: crown shown, tapping opens "Premium coming soon".
        add(decorated("Premium Royal Gold", "Bold Script", "👑 ꧁༺ ", " ༻꧂ 👑", premium = true))
        add(decorated("Premium Neon", "Sans Bold Italic", "💜 ", " 💜", premium = true))
        add(decorated("Premium Galaxy", "Double Struck", "🌌 ", " 🌌", premium = true))
        add(decorated("Premium Rose", "Script Cursive", "🌹 ", " 🌹", premium = true))
        add(decorated("Premium Diamond Crown", "Bold Gothic", "💎 ♛ ", " ♛ 💎", premium = true))
        add(decorated("Premium Aesthetic", "Italic", "🦢 ", " 🦢", premium = true))
        add(decorated("Premium Midnight", "Bold Gothic", "🌙✨ ", " ✨🌙", premium = true))
        add(decorated("Premium Candy", "Bubble Circled", "🍬 ", " 🍬", premium = true))
        add(decorated("Premium Ocean Pearl", "Script Cursive", "🐚 ", " 🐚", premium = true))
        add(decorated("Premium Fire Dragon", "Bold", "🐉🔥 ", " 🔥🐉", premium = true))
        add(decorated("Premium Starlight", "Italic", "🌟 ", " 🌟", premium = true))
        add(decorated("Premium Royal Rose", "Bold Script", "🌹👑 ", " 👑🌹", premium = true))
    }
}
