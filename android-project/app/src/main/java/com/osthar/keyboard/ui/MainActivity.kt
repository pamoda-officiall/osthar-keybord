package com.osthar.keyboard.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import com.osthar.keyboard.R
import com.osthar.keyboard.databinding.ActivityMainBinding
import com.osthar.keyboard.databinding.ItemEmojiBinding
import com.osthar.keyboard.emoji.EmojiCatalog
import com.osthar.keyboard.emoji.EmojiCategory
import com.osthar.keyboard.prefs.OstharPrefs

/**
 * Main Companion Screen:
 * - Home Tab: 4 Cards (Layouts, Themes, Settings, Share App) + Quick Test Input Box
 * - Bottom Nav: Keyboard, Emoji, Stickers, Settings
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHomeCards()
        setupEmojiQuickBrowser()
        setupBottomNav()
        showTab(R.id.nav_keyboard)
    }

    private fun setupHomeCards() {
        binding.cardLayouts.setOnClickListener {
            startActivity(Intent(this, LayoutsActivity::class.java))
        }
        binding.cardThemes.setOnClickListener {
            startActivity(Intent(this, ThemesActivity::class.java))
        }
        binding.cardSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.cardShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Try Osthar Keyboard — ultra-fast Sinhala (Singlish & Wijesekara) + English keyboard! https://play.google.com/store/apps/details?id=$packageName"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share Osthar Keyboard"))
        }

        binding.btnToggleSinglish.setOnClickListener {
            OstharPrefs.setTypingMode(OstharPrefs.TypingMode.SINGLISH)
            binding.etTestKeyboard.hint = "Singlish active: type 'kohomada'..."
        }
        binding.btnToggleWijesekara.setOnClickListener {
            OstharPrefs.setTypingMode(OstharPrefs.TypingMode.WIJESEKARA)
            binding.etTestKeyboard.hint = "Wijesekara Sinhala active..."
        }
    }

    private fun setupEmojiQuickBrowser() {
        val sampleEmojis = EmojiCatalog.getCategorySlice(EmojiCategory.SMILEYS_PEOPLE, 0, 70)
        binding.rvHomeEmojis.layoutManager = GridLayoutManager(this, 7)
        binding.rvHomeEmojis.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            inner class Holder(val b: ItemEmojiBinding) : RecyclerView.ViewHolder(b.root)
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                Holder(ItemEmojiBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            override fun getItemCount() = sampleEmojis.size
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = sampleEmojis[position]
                (holder as Holder).b.tvEmoji.text = item.emoji
                holder.b.root.setOnClickListener {
                    binding.etTestKeyboard.append(item.emoji)
                }
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_keyboard -> {
                    showTab(R.id.nav_keyboard)
                    true
                }
                R.id.nav_emoji -> {
                    showTab(R.id.nav_emoji)
                    true
                }
                R.id.nav_stickers -> {
                    showTab(R.id.nav_stickers)
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun showTab(tabId: Int) {
        binding.homeScrollContainer.isVisible = (tabId == R.id.nav_keyboard)
        binding.emojiBrowserContainer.isVisible = (tabId == R.id.nav_emoji)
        binding.stickersFragmentContainer.isVisible = (tabId == R.id.nav_stickers)

        if (tabId == R.id.nav_stickers && supportFragmentManager.findFragmentById(R.id.stickersFragmentContainer) == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.stickersFragmentContainer, StickersFragment())
                .commit()
        }
    }
}
