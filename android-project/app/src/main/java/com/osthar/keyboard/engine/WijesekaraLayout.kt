package com.osthar.keyboard.engine

import com.osthar.keyboard.perf.KeyboardCache.KeySpec

/**
 * Standard SLS 1134 Sinhala Wijesekara Keyboard Layout (Unshifted + Shifted).
 * Supports direct Sinhala vowel signs, hal kirima, kombuwa, and consonant rows.
 */
object WijesekaraLayout {

    const val CODE_SHIFT = -1
    const val CODE_BACKSPACE = -5
    const val CODE_SYMBOLS = -2
    const val CODE_SPACE = 32
    const val CODE_ENTER = 10
    const val CODE_LANG_SWITCH = -101

    fun getRows(shifted: Boolean, includeNumberRow: Boolean): List<List<KeySpec>> {
        val rows = ArrayList<List<KeySpec>>(5)

        if (includeNumberRow) {
            rows.add(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { num ->
                    KeySpec(code = num[0].code, label = num)
                }
            )
        }

        if (!shifted) {
            // Row 1 (Unshifted)
            rows.add(
                listOf(
                    KeySpec('ු'.code, "ු", "ූ", arrayOf("ූ", "උ", "ඌ")),
                    KeySpec('අ'.code, "අ", "ආ", arrayOf("ආ", "ඇ", "ඈ")),
                    KeySpec('ැ'.code, "ැ", "ෑ", arrayOf("ෑ", "ඇ", "ඈ")),
                    KeySpec('ර'.code, "ර", "ඍ", arrayOf("ඍ", "්‍ර")),
                    KeySpec('එ'.code, "එ", "ඒ", arrayOf("ඒ", "ඓ")),
                    KeySpec('හ'.code, "හ", "ඟ", arrayOf("ඟ")),
                    KeySpec('ම'.code, "ම", "ඹ", arrayOf("ඹ")),
                    KeySpec('ස'.code, "ස", "ශ", arrayOf("ශ", "ෂ")),
                    KeySpec('ද'.code, "ද", "ධ", arrayOf("ධ", "ඳ")),
                    KeySpec('ච'.code, "ච", "ඡ", arrayOf("ඡ"))
                )
            )
            // Row 2 (Unshifted)
            rows.add(
                listOf(
                    KeySpec('්'.code, "්", "ං", arrayOf("ං", "ඃ")),
                    KeySpec('ි'.code, "ි", "ී", arrayOf("ී", "ඉ", "ඊ")),
                    KeySpec('ල'.code, "ල", "ළ", arrayOf("ළ")),
                    KeySpec('ෙ'.code, "ෙ", "ේ", arrayOf("ේ", "ෛ")),
                    KeySpec('ා'.code, "ා", "ආ", arrayOf("ා", "ෝ")),
                    KeySpec('ත'.code, "ත", "ථ", arrayOf("ථ")),
                    KeySpec('න'.code, "න", "ණ", arrayOf("ණ", "ඤ")),
                    KeySpec('ක'.code, "ක", "ඛ", arrayOf("ඛ")),
                    KeySpec('ප'.code, "ප", "ඵ", arrayOf("ඵ")),
                    KeySpec('බ'.code, "බ", "භ", arrayOf("භ"))
                )
            )
            // Row 3 (Unshifted)
            rows.add(
                listOf(
                    KeySpec(CODE_SHIFT, "⇧", weight = 1.4f, isSpecial = true, isShift = true),
                    KeySpec('ං'.code, "ං", "ඃ", arrayOf("ඃ")),
                    KeySpec('ජ'.code, "ජ", "ඣ", arrayOf("ඣ", "ඦ")),
                    KeySpec('ඩ'.code, "ඩ", "ඪ", arrayOf("ඪ", "ඬ")),
                    KeySpec('ඉ'.code, "ඉ", "ඊ", arrayOf("ඊ")),
                    KeySpec('ට'.code, "ට", "ඨ", arrayOf("ඨ")),
                    KeySpec('ව'.code, "ව", "ඌ", arrayOf("ඌ")),
                    KeySpec('ය'.code, "ය", "්‍ය", arrayOf("්‍ය")),
                    KeySpec(CODE_BACKSPACE, "⌫", weight = 1.4f, isSpecial = true, isBackspace = true)
                )
            )
        } else {
            // Row 1 (Shifted - Mahaprana & long vowels)
            rows.add(
                listOf(
                    KeySpec('ූ'.code, "ූ", "ඌ", arrayOf("ඌ")),
                    KeySpec('ආ'.code, "ආ", "ඇ", arrayOf("ඇ", "ඈ")),
                    KeySpec('ෑ'.code, "ෑ", "ඈ", arrayOf("ඈ")),
                    KeySpec('ඍ'.code, "ඍ", "ඎ", arrayOf("ඎ")),
                    KeySpec('ඒ'.code, "ඒ", "ඓ", arrayOf("ඓ")),
                    KeySpec('ඟ'.code, "ඟ", "ඞ", arrayOf("ඞ")),
                    KeySpec('ඹ'.code, "ඹ", "", emptyArray()),
                    KeySpec('ශ'.code, "ශ", "ෂ", arrayOf("ෂ")),
                    KeySpec('ධ'.code, "ධ", "ඳ", arrayOf("ඳ")),
                    KeySpec('ඡ'.code, "ඡ", "", emptyArray())
                )
            )
            // Row 2 (Shifted)
            rows.add(
                listOf(
                    KeySpec('ඃ'.code, "ඃ", "", emptyArray()),
                    KeySpec('ී'.code, "ී", "ඊ", arrayOf("ඊ")),
                    KeySpec('ළ'.code, "ළ", "ළු", arrayOf("ළු")),
                    KeySpec('ේ'.code, "ේ", "ෛ", arrayOf("ෛ")),
                    KeySpec('ෝ'.code, "ෝ", "ඕ", arrayOf("ඕ", "ඖ")),
                    KeySpec('ථ'.code, "ථ", "", emptyArray()),
                    KeySpec('ණ'.code, "ණ", "ඤ", arrayOf("ඤ", "ඥ")),
                    KeySpec('ඛ'.code, "ඛ", "", emptyArray()),
                    KeySpec('ඵ'.code, "ඵ", "", emptyArray()),
                    KeySpec('භ'.code, "භ", "", emptyArray())
                )
            )
            // Row 3 (Shifted)
            rows.add(
                listOf(
                    KeySpec(CODE_SHIFT, "⇧", weight = 1.4f, isSpecial = true, isShift = true),
                    KeySpec('ග'.code, "ග", "ඝ", arrayOf("ඝ")),
                    KeySpec('ඣ'.code, "ඣ", "ඦ", arrayOf("ඦ")),
                    KeySpec('ඪ'.code, "ඪ", "ඬ", arrayOf("ඬ")),
                    KeySpec('ඔ'.code, "ඔ", "ඕ", arrayOf("ඕ", "ඖ")),
                    KeySpec('ඨ'.code, "ඨ", "", emptyArray()),
                    KeySpec('ෂ'.code, "ෂ", "", emptyArray()),
                    KeySpec('ෆ'.code, "ෆ", "", emptyArray()),
                    KeySpec(CODE_BACKSPACE, "⌫", weight = 1.4f, isSpecial = true, isBackspace = true)
                )
            )
        }

        // Row 4 (Bottom control bar)
        rows.add(
            listOf(
                KeySpec(CODE_SYMBOLS, "123", weight = 1.4f, isSpecial = true),
                KeySpec(CODE_LANG_SWITCH, "සිං/EN", weight = 1.2f, isSpecial = true),
                KeySpec(CODE_SPACE, "Osthar Keyboard", weight = 4.6f, isSpace = true),
                KeySpec('.'.code, ".", ",", arrayOf(",", "?", "!", "෴"), weight = 1.0f),
                KeySpec(CODE_ENTER, "➔", weight = 1.8f, isSpecial = true, isEnter = true)
            )
        )

        return rows
    }
}
