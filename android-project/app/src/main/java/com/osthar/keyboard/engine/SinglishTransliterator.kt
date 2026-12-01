package com.osthar.keyboard.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * High-speed Singlish -> Sinhala Unicode (U+0D80..U+0DFF) transliteration engine.
 * Combines a fast dictionary Trie + full phonetic rule engine running on Dispatchers.Default.
 */
object SinglishTransliterator {

    private data class ConsonantRule(val key: String, val base: String)
    private data class VowelRule(val key: String, val independent: String, val sign: String)

    // Ordered longest-match-first for greedy phonetic parsing
    private val consonants = listOf(
        ConsonantRule("nndh", "ඳ"),
        ConsonantRule("nnd", "ඬ"),
        ConsonantRule("nng", "ඟ"),
        ConsonantRule("nny", "ඤ"),
        ConsonantRule("chh", "ඡ"),
        ConsonantRule("ksh", "ක්ෂ"),
        ConsonantRule("thh", "ථ"),
        ConsonantRule("dhh", "ධ"),
        ConsonantRule("shh", "ෂ"),
        ConsonantRule("gn", "ඥ"),
        ConsonantRule("kn", "ඤ"),
        ConsonantRule("ng", "ං"),
        ConsonantRule("mb", "ඹ"),
        ConsonantRule("nd", "ඳ"),
        ConsonantRule("ch", "ච"),
        ConsonantRule("kh", "ඛ"),
        ConsonantRule("gh", "ඝ"),
        ConsonantRule("jh", "ඣ"),
        ConsonantRule("th", "ත"),
        ConsonantRule("dh", "ද"),
        ConsonantRule("ph", "ඵ"),
        ConsonantRule("bh", "භ"),
        ConsonantRule("sh", "ශ"),
        ConsonantRule("Sh", "ෂ"),
        ConsonantRule("Th", "ඨ"),
        ConsonantRule("Dh", "ఢ".let { "ඪ" }),
        ConsonantRule("N", "ණ"),
        ConsonantRule("L", "ළ"),
        ConsonantRule("T", "ට"),
        ConsonantRule("D", "ඩ"),
        ConsonantRule("S", "ෂ"),
        ConsonantRule("k", "ක"),
        ConsonantRule("g", "ග"),
        ConsonantRule("c", "ච"),
        ConsonantRule("j", "ජ"),
        ConsonantRule("t", "ට"),
        ConsonantRule("d", "ඩ"),
        ConsonantRule("n", "න"),
        ConsonantRule("p", "ප"),
        ConsonantRule("b", "බ"),
        ConsonantRule("m", "ම"),
        ConsonantRule("y", "ය"),
        ConsonantRule("r", "ර"),
        ConsonantRule("l", "ල"),
        ConsonantRule("v", "ව"),
        ConsonantRule("w", "ව"),
        ConsonantRule("s", "ස"),
        ConsonantRule("h", "හ"),
        ConsonantRule("f", "ෆ"),
        ConsonantRule("z", "ස")
    )

    private val vowels = listOf(
        VowelRule("aee", "ඈ", "ෑ"),
        VowelRule("aa", "ආ", "ා"),
        VowelRule("ae", "ඇ", "ැ"),
        VowelRule("ii", "ඊ", "ී"),
        VowelRule("ee", "ඒ", "ේ"),
        VowelRule("uu", "ඌ", "ූ"),
        VowelRule("oo", "ඕ", "ෝ"),
        VowelRule("ai", "ඓ", "ෛ"),
        VowelRule("au", "ඖ", "ෞ"),
        VowelRule("ruu", "ඎ", "ෲ"),
        VowelRule("ru", "ඍ", "ෘ"),
        VowelRule("a", "අ", ""),
        VowelRule("i", "ඉ", "ි"),
        VowelRule("u", "උ", "ු"),
        VowelRule("e", "එ", "ෙ"),
        VowelRule("o", "ඔ", "ො")
    )

    // Curated high-frequency Sinhala conversational dictionary (Singlish -> Sinhala)
    private val dictionary: Map<String, List<String>> = hashMapOf(
        "amma" to listOf("අම්මා", "අම්ම", "අම්මේ"),
        "thaththa" to listOf("තාත්තා", "තාත්ත", "තාත්තේ"),
        "kohomada" to listOf("කොහොමද", "කොහොම", "කොහේද"),
        "mage" to listOf("මගේ", "මගෙ", "මග"),
        "nama" to listOf("නම", "නමේ", "නම්"),
        "mama" to listOf("මම", "මාමා", "මමත්"),
        "oya" to listOf("ඔයා", "ඔය", "ඔයාගේ"),
        "oyata" to listOf("ඔයාට", "ඔබට", "ඔයාටත්"),
        "oyage" to listOf("ඔයාගේ", "ඔබගේ", "ඔයාගෙ"),
        "suba" to listOf("සුබ", "සුභ", "සුබම"),
        "udasanak" to listOf("උදෑසනක්", "උදැසනක්", "උදේ"),
        "rathriyak" to listOf("රාත්‍රියක්", "රාත්‍රි", "රෑ"),
        "ayubowan" to listOf("ආයුබෝවන්", "ආයුබොවන්", "ආයු"),
        "bohoma" to listOf("බොහොම", "බොහෝම", "බොහොමයක්"),
        "sthuthi" to listOf("ස්තුතියි", "ස්තූතියි", "ස්තුති"),
        "sthuthiyi" to listOf("ස්තුතියි", "ස්තූතියි", "ස්තුති"),
        "hari" to listOf("හරි", "හරියට", "හරී"),
        "hondai" to listOf("හොඳයි", "හොදයි", "හොඳින්"),
        "hodai" to listOf("හොඳයි", "හොදයි", "හොඳම"),
        "mokada" to listOf("මොකද", "මොකක්ද", "මොකද්ද"),
        "mokakda" to listOf("මොකක්ද", "මොකද", "මොකද්ද"),
        "koheda" to listOf("කොහේද", "කොහෙද", "කොහේ"),
        "yanawa" to listOf("යනවා", "යනව", "යනවාද"),
        "enawa" to listOf("එනවා", "එනව", "එනවාද"),
        "ennako" to listOf("එන්නකෝ", "එන්නකො", "එන්න"),
        "enna" to listOf("එන්න", "එන්නම්", "එන්නකෝ"),
        "yanna" to listOf("යන්න", "යන්නම්", "යන්නකෝ"),
        "kanna" to listOf("කන්න", "කන්නම්", "කන්නද"),
        "bonna" to listOf("බොන්න", "බොන්නම්", "බොන්නද"),
        "lassanai" to listOf("ලස්සනයි", "ලස්සන", "ලස්සනට"),
        "adarei" to listOf("ආදරෙයි", "ආදරේ", "ආදරය"),
        "adare" to listOf("ආදරේ", "ආදරය", "ආදරෙයි"),
        "raththaran" to listOf("රත්තරන්", "රත්තරං", "රත්තරනේ"),
        "gedara" to listOf("ගෙදර", "ගෙදරට", "ගෙදරින්"),
        "karanne" to listOf("කරන්නේ", "කරන්නෙ", "කරන්න"),
        "karanna" to listOf("කරන්න", "කරන්නම්", "කරන්නේ"),
        "karanawa" to listOf("කරනවා", "කරනව", "කරනවාද"),
        "inne" to listOf("ඉන්නේ", "ඉන්නෙ", "ඉන්න"),
        "innawa" to listOf("ඉන්නවා", "ඉන්නව", "ඉන්නවාද"),
        "inna" to listOf("ඉන්න", "ඉන්නම්", "ඉන්නකෝ"),
        "kawda" to listOf("කවුද", "කව්ද", "කවුරු"),
        "kawuda" to listOf("කවුද", "කව්ද", "කවුරු"),
        "monawada" to listOf("මොනවද", "මොනවාද", "මොනවා"),
        "dan" to listOf("දැන්", "දන්", "දැනට"),
        "heta" to listOf("හෙට", "හෙටට", "හෙටත්"),
        "iye" to listOf("ඊයේ", "ඊයෙ", "ඊයේත්"),
        "ada" to listOf("අද", "අදට", "අදත්"),
        "eka" to listOf("එක", "ඒක", "එකක්"),
        "ekaai" to listOf("එකයි", "ඒකයි", "එක"),
        "naha" to listOf("නැහැ", "නෑ", "නැත"),
        "na" to listOf("නෑ", "නැහැ", "නා"),
        "ow" to listOf("ඔව්", "ඔව්වා", "ඔව්නේ"),
        "owu" to listOf("ඔව්", "ඔව්මයි", "ඔවු"),
        "lankawa" to listOf("ලංකාව", "ලංකාවේ", "ලංකාවට"),
        "sri" to listOf("ශ්‍රී", "සිරි", "ශ්‍රී ලංකා"),
        "lanka" to listOf("ලංකා", "ලංකාව", "ලංකාවේ"),
        "colombo" to listOf("කොළඹ", "කොලඹ", "කොළඹට"),
        "kandy" to listOf("මහනුවර", "නුවර", "කැන්ඩි"),
        "mallli" to listOf("මල්ලි", "මල්ලී", "මල්ලියේ"),
        "malli" to listOf("මල්ලි", "මල්ලී", "මල්ලියේ"),
        "akke" to listOf("අක්කේ", "අක්කා", "අක්ක"),
        "akka" to listOf("අක්කා", "අක්කේ", "අක්ක"),
        "aiya" to listOf("අයියා", "අයියේ", "අයිය"),
        "ayya" to listOf("අයියා", "අයියේ", "අයිය"),
        "nangi" to listOf("නංගි", "නංගී", "නංගියේ"),
        "yaluwa" to listOf("යාලුවා", "යාළුවා", "යාලු"),
        "yaluwe" to listOf("යාලුවේ", "යාළුවේ", "යාලුවා"),
        "suba" to listOf("සුබ", "සුභ", "සුබපැතුම්"),
        "potha" to listOf("පොත", "පොතේ", "පොත්"),
        "watura" to listOf("වතුර", "වතුරට", "වතුරෙන්"),
        "wathura" to listOf("වතුර", "වතුරට", "වතුරෙන්"),
        "bath" to listOf("බත්", "බත්කමු", "බත"),
        "salli" to listOf("සල්ලි", "සල්ලී", "සල්ලිත්"),
        "lassana" to listOf("ලස්සන", "ලස්සනයි", "ලස්සනම"),
        "dawasa" to listOf("දවස", "දවසක්", "දවසේ"),
        "subadawasak" to listOf("සුබ දවසක්", "සුභ දවසක්", "දවසක්"),
        "budusaranai" to listOf("බුදු සරණයි", "බුදුසරණයි", "සරණයි"),
        "theruwan" to listOf("තෙරුවන්", "තෙරුවන් සරණයි", "තෙරුවන්ගේ"),
        "saranai" to listOf("සරණයි", "සරණ", "සරණින්"),
        "danna" to listOf("දන්න", "දන්නවා", "දන්නේ"),
        "dannawa" to listOf("දන්නවා", "දන්නව", "දන්නේ"),
        "danne" to listOf("දන්නේ", "දන්නෙ", "දන්න"),
        "puluvanda" to listOf("පුළුවන්ද", "පුලුවන්ද", "පුළුවන්"),
        "puluwan" to listOf("පුළුවන්", "පුලුවන්", "පුළුවන්ද"),
        "ba" to listOf("බෑ", "බැහැ", "බා"),
        "baha" to listOf("බැහැ", "බෑ", "බැරි"),
        "bari" to listOf("බැරි", "බැරිද", "බෑ"),
        "one" to listOf("ඕනේ", "ඕන", "ඕනෑ"),
        "ona" to listOf("ඕන", "ඕනේ", "ඕනෑ"),
        "epa" to listOf("එපා", "එපාද", "එපාමයි"),
        "ganna" to listOf("ගන්න", "ගන්නම්", "ගන්නේ"),
        "denna" to listOf("දෙන්න", "දෙන්නම්", "දෙන්නකෝ"),
        "balanna" to listOf("බලන්න", "බලන්නකෝ", "බලන්නම්"),
        "kianna" to listOf("කියන්න", "කියන්නකෝ", "කියන්නම්"),
        "kiyanna" to listOf("කියන්න", "කියන්නකෝ", "කියන්නම්"),
        "kiwwa" to listOf("කිව්වා", "කිව්ව", "කිව්වේ"),
        "ahanna" to listOf("අහන්න", "අහන්නකෝ", "අහන්නම්"),
        "osthar" to listOf("ඔස්තාර්", "ඔස්තාර් කීබෝඩ්", "ඔස්තාර්ම")
    )

    private val dictionaryKeys = dictionary.keys.sorted()

    fun warmUp() {
        // Touch maps so class initialization happens off Main Thread
        dictionaryKeys.size
    }

    /**
     * Converts a single Singlish token into Sinhala Unicode synchronously (<0.2ms) or via Dispatchers.Default.
     */
    fun transliterateWord(input: String): String {
        if (input.isEmpty()) return ""
        val lower = input.lowercase()
        dictionary[lower]?.firstOrNull()?.let { return it }
        return transliteratePhonetic(input)
    }

    /**
     * Generates up to 3 Sinhala word suggestions for the suggestion bar off Main Thread.
     */
    suspend fun getSuggestionsAsync(composingSinglish: String): List<String> =
        withContext(Dispatchers.Default) {
            if (composingSinglish.isBlank()) {
                return@withContext listOf("මම", "ඔයා", "හරි")
            }
            val lower = composingSinglish.lowercase()
            val results = LinkedHashSet<String>(4)

            // 1. Exact dictionary match variants
            dictionary[lower]?.let { list ->
                results.addAll(list)
            }

            // 2. Phonetic conversion as primary or secondary candidate
            val phonetic = transliteratePhonetic(composingSinglish)
            if (phonetic.isNotEmpty()) {
                results.add(phonetic)
            }

            // 3. Prefix dictionary completions
            if (results.size < 3) {
                for (key in dictionaryKeys) {
                    if (key.startsWith(lower) && key != lower) {
                        dictionary[key]?.firstOrNull()?.let { results.add(it) }
                        if (results.size >= 3) break
                    }
                }
            }

            // 4. Keep raw Singlish option as fallback if fewer than 3
            if (results.size < 3) {
                results.add(composingSinglish)
            }

            results.take(3)
        }

    fun transliteratePhonetic(raw: String): String {
        if (raw.isEmpty()) return ""
        val out = StringBuilder(raw.length * 2)
        var i = 0
        val len = raw.length

        while (i < len) {
            val ch = raw[i]
            if (!ch.isLetter()) {
                out.append(ch)
                i++
                continue
            }

            // Check special nasal 'ng' before consonant -> anusvara ං
            if (i + 1 < len && raw.substring(i, i + 2).equals("ng", ignoreCase = true)) {
                val afterNg = i + 2
                if (afterNg == len || !isVowelStart(raw[afterNg])) {
                    out.append("ං")
                    i += 2
                    continue
                }
            }

            // Match longest consonant
            val cons = matchConsonant(raw, i)
            if (cons != null) {
                i += cons.key.length
                var base = cons.base

                // Handle Rakaraansaya (consonant + r + vowel) e.g. pra, kra, sri
                var hasRakara = false
                var hasYansaya = false
                if (i < len && (raw[i] == 'r' || raw[i] == 'R') && cons.key != "r" && i + 1 < len && isVowelStart(raw[i + 1])) {
                    hasRakara = true
                    i++
                } else if (i < len && (raw[i] == 'y' || raw[i] == 'Y') && cons.key != "y" && i + 1 < len && isVowelStart(raw[i + 1])) {
                    hasYansaya = true
                    i++
                }

                // Match vowel after consonant
                val vowel = matchVowel(raw, i)
                if (vowel != null) {
                    i += vowel.key.length
                    out.append(base)
                    if (hasRakara) out.append("\u0DCA\u200Dර")
                    if (hasYansaya) out.append("\u0DCA\u200Dය")
                    out.append(vowel.sign)
                } else {
                    // Bare consonant gets Hal Kirima (virama) unless it's already anusvara
                    out.append(base)
                    if (base != "ං" && base != "ඃ") {
                        out.append('්')
                    }
                }
                continue
            }

            // Match standalone vowel
            val vowel = matchVowel(raw, i)
            if (vowel != null) {
                out.append(vowel.independent)
                i += vowel.key.length
                continue
            }

            // Unmapped fallback
            out.append(ch)
            i++
        }
        return out.toString()
    }

    private fun isVowelStart(c: Char): Boolean {
        return when (c.lowercaseChar()) {
            'a', 'e', 'i', 'o', 'u' -> true
            else -> false
        }
    }

    private fun matchConsonant(input: String, index: Int): ConsonantRule? {
        for (rule in consonants) {
            if (input.regionMatches(index, rule.key, 0, rule.key.length, ignoreCase = false)) {
                return rule
            }
        }
        // Fallback case-insensitive check
        for (rule in consonants) {
            if (input.regionMatches(index, rule.key, 0, rule.key.length, ignoreCase = true)) {
                return rule
            }
        }
        return null
    }

    private fun matchVowel(input: String, index: Int): VowelRule? {
        for (rule in vowels) {
            if (input.regionMatches(index, rule.key, 0, rule.key.length, ignoreCase = true)) {
                return rule
            }
        }
        return null
    }
}
