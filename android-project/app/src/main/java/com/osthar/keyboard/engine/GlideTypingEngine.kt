package com.osthar.keyboard.engine

import com.osthar.keyboard.perf.KeyObjectPool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Lightweight Glide / Swipe Typing Decoder.
 * Maps continuous finger trajectory across key centers to candidate English or Singlish words.
 */
object GlideTypingEngine {

    private val commonWords = listOf(
        // Conversational English + Singlish glide vocabulary
        "amma", "kohomada", "mage", "nama", "mama", "oyata", "oyage", "hari", "hondai",
        "lassanai", "adarei", "bohoma", "sthuthi", "ayubowan", "gedara", "yanawa", "enawa",
        "mokada", "koheda", "innawa", "puluwan", "lankawa", "colombo", "osthar", "keyboard",
        "hello", "thanks", "please", "morning", "night", "good", "great", "awesome",
        "friend", "family", "love", "happy", "today", "tomorrow", "water", "coffee",
        "music", "phone", "message", "typing", "fast", "super", "premium", "android",
        "work", "home", "time", "world", "people", "smile", "heart", "what", "where", "when"
    )

    suspend fun decodeSwipe(
        samples: List<KeyObjectPool.TouchSample>,
        keys: List<KeyObjectPool.KeyRenderNode>,
        isSinhala: Boolean
    ): List<String> = withContext(Dispatchers.Default) {
        if (samples.size < 4 || keys.isEmpty()) return@withContext emptyList()

        val seq = StringBuilder()
        var lastChar = '\u0000'

        for (sample in samples) {
            val hit = keys.firstOrNull { node ->
                !node.isSpecial && !node.isSpace && node.bounds.contains(sample.x, sample.y)
            } ?: continue
            val ch = hit.label.firstOrNull()?.lowercaseChar() ?: continue
            if (ch != lastChar && ch.isLetter()) {
                seq.append(ch)
                lastChar = ch
            }
        }

        val rawPath = seq.toString()
        if (rawPath.length < 2) return@withContext emptyList()

        val firstChar = rawPath.first()
        val lastPathChar = rawPath.last()

        val scored = commonWords
            .asSequence()
            .filter { w -> w.first() == firstChar && (w.last() == lastPathChar || abs(w.length - rawPath.length) <= 3) }
            .map { w -> w to subsequenceScore(rawPath, w) }
            .filter { it.second > 0.45f }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(3)
            .toList()

        val finalList = if (scored.isNotEmpty()) scored else listOf(rawPath)
        if (isSinhala) {
            finalList.map { SinglishTransliterator.transliterateWord(it) }.distinct()
        } else {
            finalList
        }
    }

    private fun subsequenceScore(path: String, word: String): Float {
        var wi = 0
        var pi = 0
        var matches = 0
        while (pi < path.length && wi < word.length) {
            if (path[pi] == word[wi]) {
                matches++
                wi++
            }
            pi++
        }
        if (wi < word.length && word.length - wi > 2) return 0f
        return matches.toFloat() / word.length.toFloat()
    }
}
