package com.osthar.keyboard.perf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.util.LruCache
import com.osthar.keyboard.theme.ThemePalette

/**
 * Unified Memory Cache for themes, parsed key layouts, typefaces, and sticker/emoji bitmaps.
 * Keeps IME cold-open latency under 100ms.
 */
object KeyboardCache {

    private lateinit var bitmapCache: LruCache<String, Bitmap>
    private val themeCache = LruCache<String, ThemePalette>(16)
    private val typefaceCache = LruCache<String, Typeface>(12)
    private val layoutRowsCache = LruCache<String, List<List<KeySpec>>>(16)

    data class KeySpec(
        val code: Int,
        val label: String,
        val secondary: String = "",
        val longPress: Array<String> = emptyArray(),
        val weight: Float = 1f,
        val isSpecial: Boolean = false,
        val isEnter: Boolean = false,
        val isSpace: Boolean = false,
        val isBackspace: Boolean = false,
        val isShift: Boolean = false
    )

    fun init(context: Context) {
        val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024).toInt()
        val cacheSizeKb = (maxMemoryKb / 8).coerceIn(4096, 24576)
        bitmapCache = object : LruCache<String, Bitmap>(cacheSizeKb) {
            override fun sizeOf(key: String, bitmap: Bitmap): Int {
                return bitmap.byteCount / 1024
            }
        }
        // Pre-cache system & Sinhala typefaces
        typefaceCache.put("sans", Typeface.create("sans-serif-medium", Typeface.NORMAL))
        typefaceCache.put("serif", Typeface.create("serif", Typeface.NORMAL))
        typefaceCache.put("medieval", Typeface.create("serif", Typeface.BOLD))
        typefaceCache.put("mono", Typeface.create("monospace", Typeface.BOLD))
        typefaceCache.put("bold", Typeface.create("sans-serif", Typeface.BOLD))
    }

    fun getBitmap(key: String): Bitmap? = if (::bitmapCache.isInitialized) bitmapCache.get(key) else null

    fun putBitmap(key: String, bitmap: Bitmap) {
        if (::bitmapCache.isInitialized) {
            bitmapCache.put(key, bitmap)
        }
    }

    fun getTheme(id: String): ThemePalette? = themeCache.get(id)

    fun putTheme(id: String, palette: ThemePalette) {
        themeCache.put(id, palette)
    }

    fun getTypeface(name: String): Typeface {
        return typefaceCache.get(name) ?: Typeface.DEFAULT
    }

    fun getLayoutRows(layoutKey: String): List<List<KeySpec>>? = layoutRowsCache.get(layoutKey)

    fun putLayoutRows(layoutKey: String, rows: List<List<KeySpec>>) {
        layoutRowsCache.put(layoutKey, rows)
    }

    fun clearTransient() {
        if (::bitmapCache.isInitialized) {
            bitmapCache.evictAll()
        }
    }
}
