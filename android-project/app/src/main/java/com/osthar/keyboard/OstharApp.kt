package com.osthar.keyboard

import android.app.Application
import androidx.emoji2.bundled.BundledEmojiCompatConfig
import androidx.emoji2.text.EmojiCompat
import com.osthar.keyboard.data.db.OstharDatabase
import com.osthar.keyboard.emoji.EmojiCatalog
import com.osthar.keyboard.engine.SinglishTransliterator
import com.osthar.keyboard.perf.KeyObjectPool
import com.osthar.keyboard.perf.KeyboardCache
import com.osthar.keyboard.prefs.OstharPrefs
import com.osthar.keyboard.theme.KeyboardThemes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class OstharApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Instant in-memory SharedPreferences mirror (<1ms access during typing)
        OstharPrefs.init(this)

        // Pre-warm ObjectPool for zero-allocation key presses
        KeyObjectPool.prewarm(128)

        // Pre-warm LruCache for active theme & layout
        KeyboardCache.init(this)
        KeyboardThemes.preload(OstharPrefs.activeLayoutId, OstharPrefs.activeThemeId)

        // Initialize EmojiCompat with bundled fallback so Unicode 15.1 emojis render cleanly on API 24+
        val emojiConfig = BundledEmojiCompatConfig(this).apply {
            setReplaceAll(true)
        }
        EmojiCompat.init(emojiConfig)

        // Warm Room DB, Singlish dictionary Trie, and Emoji search index off Main Thread
        appScope.launch(Dispatchers.IO) {
            OstharDatabase.getInstance(this@OstharApp)
        }
        appScope.launch(Dispatchers.Default) {
            SinglishTransliterator.warmUp()
            EmojiCatalog.warmUpIndex()
        }
    }

    companion object {
        @Volatile
        lateinit var instance: OstharApp
            private set
    }
}
