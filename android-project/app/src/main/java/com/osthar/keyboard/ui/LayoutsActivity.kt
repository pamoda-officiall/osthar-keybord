package com.osthar.keyboard.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.osthar.keyboard.databinding.ActivityLayoutsBinding
import com.osthar.keyboard.prefs.OstharPrefs

/**
 * Title: Layouts
 * Tabs: [Emoji] [Keyboard]
 * 4 previews: White/Green, Black, Pink, Dark. Click -> instant apply & save in SharedPreferences.
 */
class LayoutsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLayoutsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLayoutsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.tabKeyboardLayout.setOnClickListener {
            binding.gridKeyboardLayouts.isVisible = true
            binding.panelEmojiLayoutOptions.isVisible = false
        }
        binding.tabEmojiLayout.setOnClickListener {
            binding.gridKeyboardLayouts.isVisible = false
            binding.panelEmojiLayoutOptions.isVisible = true
        }

        binding.cardLayoutWhiteGreen.setOnClickListener { applyLayout("white_green", "White / Green") }
        binding.cardLayoutBlack.setOnClickListener { applyLayout("black", "Black") }
        binding.cardLayoutPink.setOnClickListener { applyLayout("pink", "Pink") }
        binding.cardLayoutDark.setOnClickListener { applyLayout("dark", "Dark") }

        binding.switchShowEmojiBtn.isChecked = OstharPrefs.showEmojiButton
        binding.switchShowEmojiBtn.setOnCheckedChangeListener { _, checked ->
            OstharPrefs.setShowEmojiButton(checked)
        }

        highlightSelected()
    }

    private fun applyLayout(id: String, title: String) {
        OstharPrefs.setActiveLayout(id)
        highlightSelected()
        Toast.makeText(this, "$title layout applied", Toast.LENGTH_SHORT).show()
    }

    private fun highlightSelected() {
        val active = OstharPrefs.activeLayoutId
        binding.badgeWhiteGreen.isVisible = (active == "white_green")
        binding.badgeBlack.isVisible = (active == "black")
        binding.badgePink.isVisible = (active == "pink")
        binding.badgeDark.isVisible = (active == "dark")
    }
}
