package com.osthar.keyboard.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.osthar.keyboard.databinding.ActivityThemesBinding
import com.osthar.keyboard.prefs.OstharPrefs

/**
 * Title: Themes
 * Themes: Serif, BUTTONS, Medieval, GUMMY, Dark Mode, Neon, Gradient.
 * Each theme changes key color, background, and font with 300ms cross-fade animation.
 */
class ThemesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThemesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThemesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.cardThemeSerif.setOnClickListener { selectTheme("serif", "Serif") }
        binding.cardThemeButtons.setOnClickListener { selectTheme("buttons", "BUTTONS") }
        binding.cardThemeMedieval.setOnClickListener { selectTheme("medieval", "Medieval") }
        binding.cardThemeGummy.setOnClickListener { selectTheme("gummy", "GUMMY") }
        binding.cardThemeDarkMode.setOnClickListener { selectTheme("dark_mode", "Dark Mode") }
        binding.cardThemeNeon.setOnClickListener { selectTheme("neon", "Neon") }
        binding.cardThemeGradient.setOnClickListener { selectTheme("gradient", "Gradient") }

        updateActiveIndicators()
    }

    private fun selectTheme(id: String, label: String) {
        OstharPrefs.setActiveTheme(id)
        updateActiveIndicators()
        Toast.makeText(this, "$label theme applied", Toast.LENGTH_SHORT).show()
    }

    private fun updateActiveIndicators() {
        val active = OstharPrefs.activeThemeId
        binding.activeSerif.isVisible = active == "serif"
        binding.activeButtons.isVisible = active == "buttons"
        binding.activeMedieval.isVisible = active == "medieval"
        binding.activeGummy.isVisible = active == "gummy"
        binding.activeDarkMode.isVisible = active == "dark_mode"
        binding.activeNeon.isVisible = active == "neon"
        binding.activeGradient.isVisible = active == "gradient"
    }
}
