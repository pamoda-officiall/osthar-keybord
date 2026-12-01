package com.osthar.keyboard.prefs

import android.content.Context
import android.content.SharedPreferences

/**
 * Atomic in-memory backed SharedPreferences wrapper.
 * Writes persist asynchronously via apply(); reads hit volatile fields with zero disk I/O.
 */
object OstharPrefs {

    private const val PREF_NAME = "osthar_keyboard_prefs"

    private const val KEY_VIBRATION = "vibration_enabled"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_AUTO_CAP = "auto_capitalize"
    private const val KEY_SUGGESTIONS = "suggestions_enabled"
    private const val KEY_NUMBER_ROW = "show_number_row"
    private const val KEY_EMOJI_BTN = "show_emoji_button"
    private const val KEY_REDUCE_ANIM = "reduce_animation"
    private const val KEY_HIGH_PERF = "high_performance_mode"
    private const val KEY_CLIPBOARD = "clipboard_enabled"
    private const val KEY_LAYOUT_ID = "active_layout_id"
    private const val KEY_THEME_ID = "active_theme_id"
    private const val KEY_TYPING_MODE = "typing_mode"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"

    enum class TypingMode {
        SINGLISH,
        WIJESEKARA,
        ENGLISH
    }

    private lateinit var prefs: SharedPreferences

    @Volatile var vibrationEnabled: Boolean = true; private set
    @Volatile var soundEnabled: Boolean = false; private set
    @Volatile var autoCapitalize: Boolean = true; private set
    @Volatile var suggestionsEnabled: Boolean = true; private set
    @Volatile var showNumberRow: Boolean = true; private set
    @Volatile var showEmojiButton: Boolean = true; private set
    @Volatile var reduceAnimation: Boolean = false; private set
    @Volatile var highPerformanceMode: Boolean = true; private set
    @Volatile var clipboardEnabled: Boolean = true; private set
    @Volatile var activeLayoutId: String = "white_green"; private set
    @Volatile var activeThemeId: String = "buttons"; private set
    @Volatile var typingMode: TypingMode = TypingMode.SINGLISH; private set
    @Volatile var onboardingDone: Boolean = false; private set

    private val listeners = HashSet<() -> Unit>()

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        reloadFromDisk()
    }

    fun reloadFromDisk() {
        if (!::prefs.isInitialized) return
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true)
        soundEnabled = prefs.getBoolean(KEY_SOUND, false)
        autoCapitalize = prefs.getBoolean(KEY_AUTO_CAP, true)
        suggestionsEnabled = prefs.getBoolean(KEY_SUGGESTIONS, true)
        showNumberRow = prefs.getBoolean(KEY_NUMBER_ROW, true)
        showEmojiButton = prefs.getBoolean(KEY_EMOJI_BTN, true)
        reduceAnimation = prefs.getBoolean(KEY_REDUCE_ANIM, false)
        highPerformanceMode = prefs.getBoolean(KEY_HIGH_PERF, true)
        clipboardEnabled = prefs.getBoolean(KEY_CLIPBOARD, true)
        activeLayoutId = prefs.getString(KEY_LAYOUT_ID, "white_green") ?: "white_green"
        activeThemeId = prefs.getString(KEY_THEME_ID, "buttons") ?: "buttons"
        val modeName = prefs.getString(KEY_TYPING_MODE, TypingMode.SINGLISH.name) ?: TypingMode.SINGLISH.name
        typingMode = runCatching { TypingMode.valueOf(modeName) }.getOrDefault(TypingMode.SINGLISH)
        onboardingDone = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    }

    fun registerListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun unregisterListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        listeners.forEach { it.invoke() }
    }

    fun setVibration(enabled: Boolean) {
        vibrationEnabled = enabled
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        notifyListeners()
    }

    fun setSound(enabled: Boolean) {
        soundEnabled = enabled
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        notifyListeners()
    }

    fun setAutoCapitalize(enabled: Boolean) {
        autoCapitalize = enabled
        prefs.edit().putBoolean(KEY_AUTO_CAP, enabled).apply()
        notifyListeners()
    }

    fun setSuggestions(enabled: Boolean) {
        suggestionsEnabled = enabled
        prefs.edit().putBoolean(KEY_SUGGESTIONS, enabled).apply()
        notifyListeners()
    }

    fun setShowNumberRow(enabled: Boolean) {
        showNumberRow = enabled
        prefs.edit().putBoolean(KEY_NUMBER_ROW, enabled).apply()
        notifyListeners()
    }

    fun setShowEmojiButton(enabled: Boolean) {
        showEmojiButton = enabled
        prefs.edit().putBoolean(KEY_EMOJI_BTN, enabled).apply()
        notifyListeners()
    }

    fun setReduceAnimation(enabled: Boolean) {
        reduceAnimation = enabled
        prefs.edit().putBoolean(KEY_REDUCE_ANIM, enabled).apply()
        notifyListeners()
    }

    fun setHighPerformanceMode(enabled: Boolean) {
        highPerformanceMode = enabled
        prefs.edit().putBoolean(KEY_HIGH_PERF, enabled).apply()
        notifyListeners()
    }

    fun setClipboardEnabled(enabled: Boolean) {
        clipboardEnabled = enabled
        prefs.edit().putBoolean(KEY_CLIPBOARD, enabled).apply()
        notifyListeners()
    }

    fun setActiveLayout(layoutId: String) {
        activeLayoutId = layoutId
        prefs.edit().putString(KEY_LAYOUT_ID, layoutId).apply()
        notifyListeners()
    }

    fun setActiveTheme(themeId: String) {
        activeThemeId = themeId
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
        notifyListeners()
    }

    fun setTypingMode(mode: TypingMode) {
        typingMode = mode
        prefs.edit().putString(KEY_TYPING_MODE, mode.name).apply()
        notifyListeners()
    }

    fun setOnboardingDone(done: Boolean) {
        onboardingDone = done
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
        notifyListeners()
    }
}
