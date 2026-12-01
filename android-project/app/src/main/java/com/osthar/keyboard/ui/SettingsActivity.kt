package com.osthar.keyboard.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.osthar.keyboard.databinding.ActivitySettingsBinding
import com.osthar.keyboard.prefs.OstharPrefs

/**
 * Title: KEYBOARD SETTINGS
 * Toggles: VIBRATION, KEYBOARD SOUND, AUTO CAPITALIZE, SUGGESTION,
 * Show Numbers Row, Show Emoji Button, Reduce Animation, High Performance Mode.
 * All save to SharedPreferences and update the active IME immediately.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.switchVibration.isChecked = OstharPrefs.vibrationEnabled
        binding.switchSound.isChecked = OstharPrefs.soundEnabled
        binding.switchAutoCapitalize.isChecked = OstharPrefs.autoCapitalize
        binding.switchSuggestion.isChecked = OstharPrefs.suggestionsEnabled
        binding.switchNumbersRow.isChecked = OstharPrefs.showNumberRow
        binding.switchEmojiButton.isChecked = OstharPrefs.showEmojiButton
        binding.switchReduceAnimation.isChecked = OstharPrefs.reduceAnimation
        binding.switchHighPerf.isChecked = OstharPrefs.highPerformanceMode
        binding.switchClipboard.isChecked = OstharPrefs.clipboardEnabled

        binding.switchVibration.setOnCheckedChangeListener { _, v -> OstharPrefs.setVibration(v) }
        binding.switchSound.setOnCheckedChangeListener { _, v -> OstharPrefs.setSound(v) }
        binding.switchAutoCapitalize.setOnCheckedChangeListener { _, v -> OstharPrefs.setAutoCapitalize(v) }
        binding.switchSuggestion.setOnCheckedChangeListener { _, v -> OstharPrefs.setSuggestions(v) }
        binding.switchNumbersRow.setOnCheckedChangeListener { _, v -> OstharPrefs.setShowNumberRow(v) }
        binding.switchEmojiButton.setOnCheckedChangeListener { _, v -> OstharPrefs.setShowEmojiButton(v) }
        binding.switchReduceAnimation.setOnCheckedChangeListener { _, v -> OstharPrefs.setReduceAnimation(v) }
        binding.switchHighPerf.setOnCheckedChangeListener { _, v -> OstharPrefs.setHighPerformanceMode(v) }
        binding.switchClipboard.setOnCheckedChangeListener { _, v -> OstharPrefs.setClipboardEnabled(v) }
    }
}
